package dz.estin.almany.licentaire.coeur.licence

import dz.estin.almany.licentaire.coeur.modele.FamilleLicence

/**
 * Pourquoi un texte donne une famille, mais pas un identifiant SPDX.
 *
 * @property precision ce qui est ajouté au nom dans le fichier exporté.
 */
enum class Imprecision(val precision: String = "") {
    /** « GPL » : la version manque. */
    VERSION(" (version non précisée)"),

    /** « BSD » : il en existe plusieurs. */
    VARIANTE(" (variante non précisée)"),
    DOMAINE_PUBLIC,
    PROPRIETAIRE,
    NON_COMMERCIAL,
}

/**
 * Une licence, ou plusieurs licences reliées par `AND` et `OR`.
 *
 * L'expression forme un arbre : `(MIT OR GPL-3.0-only) AND Apache-2.0` est un [Et] dont la branche
 * gauche est un [Ou]. Chaque nœud sait calculer sa famille à partir de celle de ses branches.
 */
sealed interface ExpressionLicence {
    val famille: FamilleLicence

    /** L'expression écrite dans la forme SPDX. */
    val ecriture: String get() = ecrire(Simple::nom)

    /** Écrit l'expression en donnant à chaque licence le nom choisi par [nommer], par exemple traduit. */
    fun ecrire(nommer: (Simple) -> String): String

    /** Licences à respecter si l'on prend, à chaque `OR`, le côté le moins contraignant. */
    fun licencesARespecter(): List<Simple>

    /** @property imprecision ce qui manque pour donner un identifiant SPDX, ou `null` si rien ne manque. */
    data class Simple(
        val identifiant: String,
        val familleSansException: FamilleLicence,
        val exception: String? = null,
        val imprecision: Imprecision? = null,
    ) : ExpressionLicence {

        /** Une exception de liaison ramène un copyleft fort à un copyleft faible. */
        override val famille: FamilleLicence
            get() {
                val allegee = exception != null && CatalogueSpdx.estExceptionDeLiaison(exception)
                return if (allegee && familleSansException == FamilleLicence.COPYLEFT_FORT) {
                    FamilleLicence.COPYLEFT_FAIBLE
                } else {
                    familleSansException
                }
            }

        /** Nom écrit dans le fichier exporté : le même dans toutes les langues. */
        val nom: String get() = identifiant + (imprecision?.precision ?: exception?.let { " WITH $it" }).orEmpty()

        override fun ecrire(nommer: (Simple) -> String) = nommer(this)

        override fun licencesARespecter() = listOf(this)
    }

    /** Les deux licences s'appliquent en même temps : la plus contraignante décide. */
    data class Et(val gauche: ExpressionLicence, val droite: ExpressionLicence) : ExpressionLicence {
        override val famille: FamilleLicence get() = maxOf(gauche.famille, droite.famille, PAR_NIVEAU)

        override fun ecrire(nommer: (Simple) -> String) = listOf(gauche, droite).joinToString(" AND ") {
            if (it is Ou) "(${it.ecrire(nommer)})" else it.ecrire(nommer)
        }

        override fun licencesARespecter() =
            (gauche.licencesARespecter() + droite.licencesARespecter()).distinct()
    }

    /** On choisit l'une des deux licences : la moins contraignante est possible. */
    data class Ou(val gauche: ExpressionLicence, val droite: ExpressionLicence) : ExpressionLicence {
        override val famille: FamilleLicence get() = minOf(gauche.famille, droite.famille, PAR_NIVEAU)

        override fun ecrire(nommer: (Simple) -> String) = "${gauche.ecrire(nommer)} OR ${droite.ecrire(nommer)}"

        override fun licencesARespecter(): List<Simple> {
            val choix = if (gauche.famille.niveau <= droite.famille.niveau) gauche else droite
            return choix.licencesARespecter()
        }
    }

    private companion object {
        val PAR_NIVEAU = compareBy<FamilleLicence> { it.niveau }
    }
}
