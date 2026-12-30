package dz.estin.almany.licentaire.viewmodel

import dz.estin.almany.licentaire.coeur.inventaire.Inventaire
import dz.estin.almany.licentaire.coeur.inventaire.LicenceTrouvee
import dz.estin.almany.licentaire.coeur.inventaire.Ligne
import dz.estin.almany.licentaire.coeur.licence.TexteLicence
import dz.estin.almany.licentaire.coeur.modele.Dependance
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import dz.estin.almany.licentaire.coeur.modele.Registre
import dz.estin.almany.licentaire.coeur.modele.Usage
import dz.estin.almany.licentaire.coeur.modele.VersionDeclaree
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class BilanTest {

    private fun resume(projet: String, aVerifier: Int, vararg licences: String) = ResumeInventaire(
        Inventaire(
            id = 0,
            nomProjet = projet,
            nomFichier = "package.json",
            date = Instant.EPOCH,
            lignes = licences.mapIndexed { rang, licence ->
                Ligne(
                    Dependance("b$rang", VersionDeclaree.ABSENTE, Registre.NPM, Usage.EXECUTION),
                    LicenceTrouvee.depuis(listOf(TexteLicence(licence))),
                )
            },
        ),
        aVerifier,
    )

    @Test
    fun un_projet_importe_deux_fois_compte_une_fois() {
        val etat = AccueilEtat.Pret(
            listOf(
                resume("boutique", 1, "MIT", "GPL-3.0-only"),
                resume("carnet", 0, "MIT"),
                resume("boutique", 5, "MIT", "MIT", "MIT"),
            ),
        )

        assertEquals(
            Bilan(
                projets = 2,
                bibliotheques = 3,
                aVerifier = 1,
                repartition = mapOf(FamilleLicence.PERMISSIVE to 2, FamilleLicence.COPYLEFT_FORT to 1),
            ),
            etat.bilan,
        )
    }

    @Test
    fun sans_inventaire_le_bilan_est_vide() {
        assertEquals(Bilan(0, 0, 0, emptyMap()), AccueilEtat.Pret(emptyList()).bilan)
    }
}
