package dz.estin.almany.licentaire.coeur.inventaire

import dz.estin.almany.licentaire.coeur.modele.FamilleLicence

/** Ce que l'équipe a décidé pour une famille de licences. */
enum class Decision(val libelle: String) {
    ACCEPTEE("Acceptée"),
    A_DISCUTER("À discuter"),
    REFUSEE("Refusée"),
}

/** Décision du projet pour chaque famille. La famille inconnue n'a pas de réglage : elle est toujours à vérifier. */
data class Politique(private val decisions: Map<FamilleLicence, Decision> = emptyMap()) {

    operator fun get(famille: FamilleLicence): Decision =
        decisions[famille] ?: PAR_DEFAUT.getOrDefault(famille, Decision.A_DISCUTER)

    fun avec(famille: FamilleLicence, decision: Decision) = Politique(decisions + (famille to decision))

    companion object {
        val FAMILLES_REGLABLES = FamilleLicence.entries - FamilleLicence.INCONNUE

        private val PAR_DEFAUT = mapOf(
            FamilleLicence.PERMISSIVE to Decision.ACCEPTEE,
            FamilleLicence.COPYLEFT_FAIBLE to Decision.ACCEPTEE,
            FamilleLicence.COPYLEFT_FORT to Decision.A_DISCUTER,
            FamilleLicence.COPYLEFT_RESEAU to Decision.A_DISCUTER,
            FamilleLicence.NON_LIBRE to Decision.REFUSEE,
        )
    }
}
