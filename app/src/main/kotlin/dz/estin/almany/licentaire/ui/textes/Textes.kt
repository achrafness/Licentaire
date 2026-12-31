package dz.estin.almany.licentaire.ui.textes

import android.content.Context
import android.content.res.Resources
import androidx.core.content.ContextCompat
import dz.estin.almany.licentaire.R
import dz.estin.almany.licentaire.coeur.analyse.Remarque
import dz.estin.almany.licentaire.coeur.inventaire.Ligne
import dz.estin.almany.licentaire.coeur.licence.ExpressionLicence
import dz.estin.almany.licentaire.coeur.licence.Imprecision
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence

/** Textes demandés hors des écrans, dans la langue choisie pour l'application. */
class Textes(private val contexte: Context) {
    val ressources: Resources get() = ContextCompat.getContextForLanguage(contexte).resources
}

/** Texte court d'une ligne : sa licence, ou la raison de son absence. */
fun Resources.resumer(ligne: Ligne): String =
    ligne.licence?.let { ecrire(it.expression) } ?: getString(ligne.recherche.etat.libelle)

/** Les identifiants SPDX sont les mêmes dans toutes les langues ; seules les licences imprécises sont traduites. */
fun Resources.ecrire(expression: ExpressionLicence): String = expression.ecrire { licence ->
    when (licence.imprecision) {
        null -> licence.nom
        Imprecision.VERSION -> getString(R.string.licence_sans_version, licence.identifiant)
        Imprecision.VARIANTE -> getString(R.string.licence_sans_variante, licence.identifiant)
        Imprecision.DOMAINE_PUBLIC -> getString(R.string.licence_domaine_public)
        Imprecision.PROPRIETAIRE -> getString(R.string.licence_proprietaire)
        Imprecision.NON_COMMERCIAL -> getString(R.string.licence_non_commerciale)
    }
}

fun Resources.ecrire(remarque: Remarque): String = when (remarque) {
    is Remarque.ModuleInterne -> getString(R.string.remarque_module_interne, remarque.nom)
    is Remarque.FournieAvecSdk -> getString(R.string.remarque_sdk, remarque.nom, remarque.sdk)
}

/** La répartition en une phrase, lue par TalkBack à la place du dessin. */
fun Resources.decrire(repartition: Map<FamilleLicence, Int>): String =
    repartition.entries.joinToString { (famille, nombre) ->
        getString(R.string.famille_et_nombre, getString(famille.libelle), nombre)
    }
