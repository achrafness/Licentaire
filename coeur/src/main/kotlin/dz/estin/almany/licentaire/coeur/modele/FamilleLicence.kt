package dz.estin.almany.licentaire.coeur.modele

/**
 * Familles de licences, de la moins contraignante à la plus contraignante.
 *
 * Le [niveau] sert à l'algorithme de classement : avec `OR` on garde le plus petit,
 * avec `AND` on garde le plus grand. `INCONNUE` a le niveau le plus haut, car on ne peut
 * pas promettre qu'une licence inconnue est facile à respecter.
 */
enum class FamilleLicence(val niveau: Int) {
    PERMISSIVE(1),
    COPYLEFT_FAIBLE(2),
    COPYLEFT_FORT(3),
    COPYLEFT_RESEAU(4),
    NON_LIBRE(5),
    INCONNUE(6),
}
