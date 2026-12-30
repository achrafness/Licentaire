package dz.estin.almany.licentaire.coeur.inventaire

/** Une bibliothèque présente dans les deux inventaires, mais différente. */
data class Changement(val avant: Ligne, val apres: Ligne) {
    val nom: String get() = apres.dependance.nom
}

/** Différences entre deux inventaires, du plus ancien au plus récent. */
data class Comparaison(
    val ajoutees: List<Ligne>,
    val retirees: List<Ligne>,
    val licencesChangees: List<Changement>,
    val versionsChangees: List<Changement>,
    val identiques: Int,
) {
    val sansDifference: Boolean
        get() = ajoutees.isEmpty() && retirees.isEmpty() && licencesChangees.isEmpty() && versionsChangees.isEmpty()
}

/**
 * Compare deux inventaires.
 *
 * Une bibliothèque dont la licence et la version changent n'est rangée que dans les licences changées :
 * c'est le changement qui compte le plus ici.
 */
fun comparer(ancien: Inventaire, recent: Inventaire): Comparaison {
    val avant = ancien.lignes.associateBy { it.dependance.cle }
    val apres = recent.lignes.associateBy { it.dependance.cle }
    val communes = apres.filterKeys(avant::containsKey).map { (cle, ligne) -> Changement(avant.getValue(cle), ligne) }
    val (licences, memeLicence) = communes.partition { it.avant.resumeLicence != it.apres.resumeLicence }
    val (versions, identiques) = memeLicence.partition {
        it.avant.dependance.version.texte != it.apres.dependance.version.texte
    }
    return Comparaison(
        ajoutees = apres.filterKeys { it !in avant }.values.toList(),
        retirees = avant.filterKeys { it !in apres }.values.toList(),
        licencesChangees = licences,
        versionsChangees = versions,
        identiques = identiques.size,
    )
}
