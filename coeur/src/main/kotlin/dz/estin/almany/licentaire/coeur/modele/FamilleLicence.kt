package dz.estin.almany.licentaire.coeur.modele

/**
 * Familles de licences, de la moins contraignante à la plus contraignante.
 *
 * Le [niveau] sert à l'algorithme de classement : avec `OR` on garde le plus petit,
 * avec `AND` on garde le plus grand. `INCONNUE` a le niveau le plus haut, car on ne peut
 * pas promettre qu'une licence inconnue est facile à respecter.
 */
enum class FamilleLicence(val niveau: Int, val libelle: String, val explication: String) {
    PERMISSIVE(
        niveau = 1,
        libelle = "Permissive",
        explication = "Vous pouvez utiliser, modifier et redistribuer la bibliothèque. " +
            "Gardez le texte de la licence et le nom des auteurs.",
    ),
    COPYLEFT_FAIBLE(
        niveau = 2,
        libelle = "Copyleft faible",
        explication = "Votre code reste le vôtre. Si vous modifiez la bibliothèque elle-même, " +
            "vous devez publier ces modifications sous la même licence.",
    ),
    COPYLEFT_FORT(
        niveau = 3,
        libelle = "Copyleft fort",
        explication = "Si vous distribuez un programme qui contient cette bibliothèque, " +
            "tout le programme doit être distribué sous la même licence, avec son code source.",
    ),
    COPYLEFT_RESEAU(
        niveau = 4,
        libelle = "Copyleft réseau",
        explication = "Comme le copyleft fort, et l'obligation s'applique aussi " +
            "quand le programme est seulement utilisé à travers un réseau.",
    ),
    NON_LIBRE(
        niveau = 5,
        libelle = "Non libre",
        explication = "La licence limite l'usage ou la redistribution. " +
            "Lisez ses conditions avant d'utiliser la bibliothèque.",
    ),
    INCONNUE(
        niveau = 6,
        libelle = "Inconnue",
        explication = "Aucune licence reconnue. Sans licence, le droit d'auteur s'applique : " +
            "rien n'autorise la réutilisation. Cherchez l'information sur le site du projet.",
    ),
}
