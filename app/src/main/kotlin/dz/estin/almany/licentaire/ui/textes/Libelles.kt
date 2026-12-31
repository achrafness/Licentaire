package dz.estin.almany.licentaire.ui.textes

import androidx.annotation.StringRes
import dz.estin.almany.licentaire.R
import dz.estin.almany.licentaire.coeur.analyse.ManifesteIllisible.Defaut
import dz.estin.almany.licentaire.coeur.inventaire.Decision
import dz.estin.almany.licentaire.coeur.inventaire.EtatRecherche
import dz.estin.almany.licentaire.coeur.inventaire.PointAVerifier
import dz.estin.almany.licentaire.coeur.licence.Certitude
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import dz.estin.almany.licentaire.coeur.modele.Usage

/*
 * Le module `coeur` ne connaît que des codes. Leurs textes sont dans les ressources de chaque langue,
 * et ce fichier fait le lien. Un code sans texte empêche la compilation.
 */

@get:StringRes
val FamilleLicence.libelle: Int
    get() = when (this) {
        FamilleLicence.PERMISSIVE -> R.string.famille_permissive
        FamilleLicence.COPYLEFT_FAIBLE -> R.string.famille_copyleft_faible
        FamilleLicence.COPYLEFT_FORT -> R.string.famille_copyleft_fort
        FamilleLicence.COPYLEFT_RESEAU -> R.string.famille_copyleft_reseau
        FamilleLicence.NON_LIBRE -> R.string.famille_non_libre
        FamilleLicence.INCONNUE -> R.string.famille_inconnue
    }

/** Ce que la famille demande à celui qui utilise la bibliothèque. */
@get:StringRes
val FamilleLicence.explication: Int
    get() = when (this) {
        FamilleLicence.PERMISSIVE -> R.string.famille_permissive_explication
        FamilleLicence.COPYLEFT_FAIBLE -> R.string.famille_copyleft_faible_explication
        FamilleLicence.COPYLEFT_FORT -> R.string.famille_copyleft_fort_explication
        FamilleLicence.COPYLEFT_RESEAU -> R.string.famille_copyleft_reseau_explication
        FamilleLicence.NON_LIBRE -> R.string.famille_non_libre_explication
        FamilleLicence.INCONNUE -> R.string.famille_inconnue_explication
    }

@get:StringRes
val PointAVerifier.libelle: Int
    get() = when (this) {
        PointAVerifier.LICENCE_NON_RENSEIGNEE -> R.string.licence_non_renseignee
        PointAVerifier.INTROUVABLE -> R.string.absente_du_registre
        PointAVerifier.HORS_REGISTRE -> R.string.hors_registre
        PointAVerifier.REGISTRE_INJOIGNABLE -> R.string.recherche_incomplete
        PointAVerifier.LICENCE_NON_RECONNUE -> R.string.licence_non_reconnue
        PointAVerifier.FAMILLE_REFUSEE -> R.string.famille_refusee
        PointAVerifier.FAMILLE_A_DISCUTER -> R.string.famille_a_discuter
        PointAVerifier.VARIANTE_NON_PRECISEE -> R.string.variante_non_precisee
        PointAVerifier.VERSION_NON_INDIQUEE -> R.string.version_non_indiquee
    }

@get:StringRes
val PointAVerifier.conseil: Int
    get() = when (this) {
        PointAVerifier.LICENCE_NON_RENSEIGNEE -> R.string.licence_non_renseignee_conseil
        PointAVerifier.INTROUVABLE -> R.string.absente_du_registre_conseil
        PointAVerifier.HORS_REGISTRE -> R.string.hors_registre_conseil
        PointAVerifier.REGISTRE_INJOIGNABLE -> R.string.recherche_incomplete_conseil
        PointAVerifier.LICENCE_NON_RECONNUE -> R.string.licence_non_reconnue_conseil
        PointAVerifier.FAMILLE_REFUSEE -> R.string.famille_refusee_conseil
        PointAVerifier.FAMILLE_A_DISCUTER -> R.string.famille_a_discuter_conseil
        PointAVerifier.VARIANTE_NON_PRECISEE -> R.string.variante_non_precisee_conseil
        PointAVerifier.VERSION_NON_INDIQUEE -> R.string.version_non_indiquee_conseil
    }

@get:StringRes
val EtatRecherche.libelle: Int
    get() = when (this) {
        EtatRecherche.DECLAREE -> R.string.licence_declaree
        EtatRecherche.NON_RENSEIGNEE -> R.string.licence_non_renseignee
        EtatRecherche.INTROUVABLE -> R.string.absente_du_registre
        EtatRecherche.HORS_REGISTRE -> R.string.hors_registre
        EtatRecherche.INDISPONIBLE -> R.string.registre_injoignable
    }

@get:StringRes
val Certitude.libelle: Int
    get() = when (this) {
        Certitude.EXACTE -> R.string.certitude_exacte
        Certitude.DEDUITE -> R.string.certitude_deduite
        Certitude.PARTIELLE -> R.string.variante_non_precisee
        Certitude.INCONNUE -> R.string.certitude_inconnue
    }

@get:StringRes
val Decision.libelle: Int
    get() = when (this) {
        Decision.ACCEPTEE -> R.string.decision_acceptee
        Decision.A_DISCUTER -> R.string.decision_a_discuter
        Decision.REFUSEE -> R.string.decision_refusee
    }

@get:StringRes
val Usage.libelle: Int
    get() = when (this) {
        Usage.EXECUTION -> R.string.usage_execution
        Usage.DEVELOPPEMENT -> R.string.usage_developpement
    }

@get:StringRes
val Defaut.libelle: Int
    get() = when (this) {
        Defaut.JSON_INVALIDE -> R.string.defaut_json_invalide
        Defaut.OBJET_JSON_ATTENDU -> R.string.defaut_objet_json_attendu
        Defaut.YAML_INVALIDE -> R.string.defaut_yaml_invalide
        Defaut.CHAMPS_YAML_ATTENDUS -> R.string.defaut_champs_yaml_attendus
    }
