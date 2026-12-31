package dz.estin.almany.licentaire.coeur.licence

import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NormaliseurLicenceTest {

    private fun ecriture(nom: String?, adresse: String? = null) =
        NormaliseurLicence.normaliser(TexteLicence(nom, adresse))?.expression?.ecriture

    @Test
    fun `reconnaît les textes libres les plus courants`() {
        val attendus = mapOf(
            "Apache License, Version 2.0" to "Apache-2.0",
            "The Apache Software License, Version 2.0" to "Apache-2.0",
            "Apache 2" to "Apache-2.0",
            "ASL 2.0" to "Apache-2.0",
            "Apache-2.0" to "Apache-2.0",
            "The MIT License (MIT)" to "MIT",
            "MIT Licence" to "MIT",
            "MIT License" to "MIT",
            "MIT/X11" to "MIT OR X11",
            "New BSD License" to "BSD-3-Clause",
            "3-Clause BSD License" to "BSD-3-Clause",
            "BSD 3-Clause" to "BSD-3-Clause",
            "The BSD 2-Clause License" to "BSD-2-Clause",
            "Simplified BSD License" to "BSD-2-Clause",
            "Eclipse Public License - v 2.0" to "EPL-2.0",
            "Eclipse Public License v1.0" to "EPL-1.0",
            "EDL 1.0" to "BSD-3-Clause",
            "Mozilla Public License Version 2.0" to "MPL-2.0",
            "MPL 2.0" to "MPL-2.0",
            "GNU Lesser General Public License, version 2.1" to "LGPL-2.1-only",
            "LGPLv3+" to "LGPL-3.0-or-later",
            "GNU GPL version 3 ou ultérieure" to "GPL-3.0-or-later",
            "GNU General Public License v3 or later (GPLv3+)" to "GPL-3.0-or-later",
            "GNU General Public License, version 2 with the GNU Classpath Exception" to
                "GPL-2.0-only WITH Classpath-exception-2.0",
            "GPL2 w/ CPE" to "GPL-2.0-only WITH Classpath-exception-2.0",
            "GNU Affero General Public License v3" to "AGPL-3.0-only",
            "Python Software Foundation License" to "PSF-2.0",
            "ISC License (ISCL)" to "ISC",
            "CC0" to "CC0-1.0",
            "MIT or Apache 2.0" to "MIT OR Apache-2.0",
            "Dual license: BSD-3-Clause / GPL v2" to "BSD-3-Clause OR GPL-2.0-only",
        )
        attendus.forEach { (texte, attendu) -> assertEquals(texte, attendu, ecriture(texte)) }
    }

    @Test
    fun `sans version, on donne la famille sans inventer d'identifiant`() {
        val bsd = NormaliseurLicence.normaliser(TexteLicence("BSD License"))
        assertEquals(Certitude.PARTIELLE, bsd?.certitude)
        assertEquals(FamilleLicence.PERMISSIVE, bsd?.famille)
        val gpl = NormaliseurLicence.normaliser(TexteLicence("GPL"))
        assertEquals(Certitude.PARTIELLE, gpl?.certitude)
        assertEquals(FamilleLicence.COPYLEFT_FORT, gpl?.famille)
        assertEquals("Apache (version non précisée)", ecriture("Apache Software License"))
    }

    @Test
    fun `une licence imprécise peut recevoir un nom traduit, à sa place dans l'expression`() {
        val expression = checkNotNull(NormaliseurLicence.normaliser(TexteLicence("MIT or BSD license"))).expression
        assertEquals("MIT OR BSD (variante non précisée)", expression.ecriture)
        val traduite = expression.ecrire { if (it.imprecision == null) it.nom else "${it.identifiant} (any)" }
        assertEquals("MIT OR BSD (any)", traduite)
        val imprecisions = listOf("GPL", "BSD", "Public domain", "Proprietary", "Non commercial", "MIT").associateWith {
            (NormaliseurLicence.normaliser(TexteLicence(it))?.expression as ExpressionLicence.Simple).imprecision
        }
        assertEquals(Imprecision.entries + null, imprecisions.values.toList())
    }

    @Test
    fun `les licences non libres sont repérées`() {
        listOf(
            "UNLICENSED", "Proprietary", "Licence propriétaire", "Commercial License", "SSPL-1.0",
            "Business Source License 1.1",
        ).forEach {
            assertEquals(it, FamilleLicence.NON_LIBRE, NormaliseurLicence.normaliser(TexteLicence(it))?.famille)
        }
        // Un seul « d » de différence avec UNLICENSED, mais un sens opposé.
        assertEquals("Unlicense", ecriture("Unlicense"))
    }

    @Test
    fun `l'adresse aide quand le nom ne suffit pas`() {
        assertEquals("Apache-2.0", ecriture(null, "https://www.apache.org/licenses/LICENSE-2.0.txt"))
        assertEquals("MIT", ecriture("Voir le site", "http://opensource.org/licenses/MIT"))
        assertEquals("BSD-3-Clause", ecriture("https://opensource.org/licenses/BSD-3-Clause"))
        assertNull(NormaliseurLicence.normaliser(TexteLicence("  ", null)))
    }

    @Test
    fun `plusieurs licences déclarées sont au choix`() {
        val resultat = NormaliseurLicence.normaliserAuChoix(
            listOf(TexteLicence("GPL-2.0"), TexteLicence("MIT", "https://exemple.org/licence"), TexteLicence("MIT")),
        )
        assertEquals("GPL-2.0-only OR MIT", resultat?.expression?.ecriture)
        assertEquals(FamilleLicence.PERMISSIVE, resultat?.famille)
        assertNull(NormaliseurLicence.normaliserAuChoix(emptyList()))
    }

    /** Textes relevés dans le registre npm le 30 décembre 2026. */
    @Test
    fun `reconnaît des déclarations relevées dans npm`() {
        mapOf(
            "(MIT OR GPL-3.0-or-later)" to FamilleLicence.PERMISSIVE,
            "(BSD-3-Clause OR GPL-2.0)" to FamilleLicence.PERMISSIVE,
            "(MPL-2.0 OR Apache-2.0)" to FamilleLicence.PERMISSIVE,
            "GPL-3.0-or-later" to FamilleLicence.COPYLEFT_FORT,
            "CC-BY-4.0" to FamilleLicence.PERMISSIVE,
            "MIT/X11" to FamilleLicence.PERMISSIVE,
            "Standard 'no charge' license: https://gsap.com/standard-license." to FamilleLicence.INCONNUE,
            "https://www.highcharts.com/license" to FamilleLicence.INCONNUE,
        ).forEach { (texte, famille) ->
            assertEquals(texte, famille, NormaliseurLicence.normaliser(TexteLicence(texte))?.famille)
        }
    }

    @Test
    fun `reconnaît le texte entier d'une licence`() {
        val mit = "Copyright (c) 2026 Exemple\n\nPermission is hereby granted, free of charge, to any person " +
            "obtaining a copy of this software and associated documentation files, to deal in the Software " +
            "without restriction, including without limitation the rights to use, copy, modify, merge, publish."
        assertEquals("MIT", ecriture(mit))
        val bsd = "Redistribution and use in source and binary forms, with or without modification, are permitted. " +
            "x".repeat(200)
        assertEquals("BSD-2-Clause", ecriture(bsd))
        assertEquals("BSD-3-Clause", ecriture("$bsd Neither the name of the author may be used."))
    }

    @Test
    fun `un texte inconnu reste inconnu`() {
        val resultat = NormaliseurLicence.normaliser(TexteLicence("SEE LICENSE IN LICENSE.md"))
        assertEquals(Certitude.INCONNUE, resultat?.certitude)
        assertEquals(FamilleLicence.INCONNUE, resultat?.famille)
    }

    /** Texte réel d'un paquet npm : il cite la licence MIT pour dire qu'il ne l'utilise pas. */
    @Test
    fun `citer une licence n'est pas la déclarer`() {
        val texte = "Standard 'no charge' license: https://exemple.org/standard. " +
            "Why we don't employ an MIT license: https://exemple.org/why"
        assertEquals(FamilleLicence.INCONNUE, NormaliseurLicence.normaliser(TexteLicence(texte))?.famille)
        assertEquals(FamilleLicence.INCONNUE, NormaliseurLicence.normaliser(TexteLicence("$texte $texte"))?.famille)
        assertEquals("MIT", ecriture("MIT (https://opensource.org/licenses/MIT)"))
        val limitee = NormaliseurLicence.normaliser(TexteLicence("Free for non-commercial use"))
        assertEquals(FamilleLicence.NON_LIBRE, limitee?.famille)
    }

    @Test
    fun `chaque licence du catalogue se retrouve par son identifiant et par son nom`() {
        CatalogueSpdx.toutes.forEach {
            assertEquals(it, CatalogueSpdx.parIdentifiant(it.id.uppercase()))
            assertEquals(it, CatalogueSpdx.parNom(it.nom))
        }
    }
}
