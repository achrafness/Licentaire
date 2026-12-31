package dz.estin.almany.licentaire.coeur.licence

import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import java.text.Normalizer

/**
 * Règles qui reconnaissent une licence dans un texte libre.
 *
 * L'ordre compte : « GNU Affero General Public License » contient aussi « General Public License »,
 * donc les cas particuliers passent avant les cas généraux.
 */
internal object ReglesTexte {

    /** Une règle s'applique si [motif] est présent ; elle choisit alors l'identifiant d'après le texte. */
    private class Regle(val motif: Regex, val choisir: (String) -> LicenceNormalisee?)

    fun appliquer(texte: String): LicenceNormalisee? {
        if (texte.isBlank()) return null
        if (texte.length > LONGUEUR_TEXTE_COMPLET) return texteComplet(texte)
        // Une phrase peut citer une licence sans la donner : « Why we don't use an MIT license: https://… ».
        // Au-delà d'un simple nom, il vaut mieux répondre « non reconnue » que se tromper.
        if (texte.length > LONGUEUR_NOM || "://" in texte) return null
        val propre = nettoyer(texte)
        return REGLES.firstOrNull { it.motif.containsMatchIn(propre) }?.choisir?.invoke(propre)
    }

    fun appliquerAdresse(adresse: String): LicenceNormalisee? {
        if (adresse.length > LONGUEUR_NOM) return null
        val propre = adresse.lowercase().substringAfter("://").removePrefix("www.").trimEnd('/', ')', '.')
        return ADRESSES.firstOrNull { (debut, _) -> propre.startsWith(debut) }?.let { (_, id) -> deduite(id) }
            ?: appliquer(propre.substringAfter('/', "").replace(Regex("""\.(html?|txt|php|md)$"""), ""))
                .takeIf { "licen" in propre || "legal" in propre }
    }

    /** Certains éditeurs collent le texte entier de la licence : on cherche ses phrases connues. */
    private fun texteComplet(texte: String): LicenceNormalisee? {
        val debut = nettoyer(texte.take(LONGUEUR_TITRE))
        val propre = nettoyer(texte)
        return when {
            "affero general public license" in debut -> gnu("AGPL", debut)
            "lesser general public license" in debut -> gnu("LGPL", debut)
            "general public license" in debut -> gnu("GPL", debut)
            "apache license" in debut && "2.0" in propre -> deduite("Apache-2.0")
            "mozilla public license" in debut -> deduite("MPL-2.0")
            "permission is hereby granted free of charge" in propre -> deduite("MIT")
            "permission to use copy modify and or distribute this software" in propre -> deduite("ISC")
            "redistribution and use in source and binary forms" in propre ->
                deduite(if ("neither the name" in propre) "BSD-3-Clause" else "BSD-2-Clause")
            else -> null
        }
    }

    /** Minuscules, sans accents ni ponctuation, un seul espace : les règles ont moins de cas à prévoir. */
    private fun nettoyer(texte: String): String = Normalizer.normalize(texte.lowercase(), Normalizer.Form.NFD)
        .replace(Regex("""\p{M}+"""), "")
        .replace("licence", "license")
        .replace(Regex("""[^a-z0-9.+>=]+"""), " ")
        .replace(Regex("""\.(?=\s|$)"""), "")
        .trim()

    private fun deduite(id: String): LicenceNormalisee {
        val licence = checkNotNull(CatalogueSpdx.parIdentifiant(id)) { "$id manque dans le catalogue" }
        return LicenceNormalisee(ExpressionLicence.Simple(licence.id, licence.famille), Certitude.DEDUITE)
    }

    private fun partielle(nom: String, famille: FamilleLicence, imprecision: Imprecision? = null) =
        LicenceNormalisee(ExpressionLicence.Simple(nom, famille, imprecision = imprecision), Certitude.PARTIELLE)

    private fun numero(texte: String): String? = NUMERO.find(texte)?.groupValues?.get(1)

    /** Licences GNU : la version, et « cette version seulement » ou « cette version ou une plus récente ». */
    private fun gnu(nom: String, texte: String): LicenceNormalisee {
        val famille = when (nom) {
            "AGPL" -> FamilleLicence.COPYLEFT_RESEAU
            "LGPL" -> FamilleLicence.COPYLEFT_FAIBLE
            else -> FamilleLicence.COPYLEFT_FORT
        }
        val version = numero(texte)?.let { if ('.' in it) it else "$it.0" }
        val suite = if (NormaliseurLicence.OU_PLUS_RECENTE.containsMatchIn(texte)) "or-later" else "only"
        val licence = version?.let { CatalogueSpdx.parIdentifiant("$nom-$it-$suite") }
            ?: return partielle(nom, famille, Imprecision.VERSION)
        val exception = "Classpath-exception-2.0".takeIf { EXCEPTION_CLASSPATH.containsMatchIn(texte) }
        return LicenceNormalisee(ExpressionLicence.Simple(licence.id, licence.famille, exception), Certitude.DEDUITE)
    }

    private fun versionnee(motif: String, nom: String, famille: FamilleLicence, vararg versions: Pair<String, String>) =
        Regle(Regex(motif)) { texte ->
            val version = numero(texte)
            versions.firstOrNull { (numero, _) -> version == numero || version == numero.removeSuffix(".0") }
                ?.let { (_, id) -> deduite(id) }
                ?: partielle(nom, famille, Imprecision.VERSION)
        }

    private fun simple(motif: String, id: String) = Regle(Regex(motif)) { deduite(id) }

    private fun nonLibre(motif: String, nom: String, imprecision: Imprecision? = null) =
        Regle(Regex(motif)) { partielle(nom, FamilleLicence.NON_LIBRE, imprecision) }

    private val REGLES = listOf(
        nonLibre("""commons clause""", "Commons Clause"),
        nonLibre(
            """^unlicensed$|proprietary|proprietaire|commercial license|all rights reserved""",
            "Licence propriétaire",
            Imprecision.PROPRIETAIRE,
        ),
        nonLibre("""non ?commercial""", "Usage non commercial", Imprecision.NON_COMMERCIAL),
        simple("""business source|\bbusl\b""", "BUSL-1.1"),
        simple("""server side public|\bsspl\b""", "SSPL-1.0"),
        simple("""elastic license""", "Elastic-2.0"),

        Regle(Regex("""affero|\bagpl""")) { gnu("AGPL", it) },
        Regle(Regex("""\blgpl|lesser general|library general|lesser gnu""")) { gnu("LGPL", it) },
        Regle(Regex("""\bgpl|general public|\bgnu\b""")) { gnu("GPL", it) },

        versionnee("""mozilla|\bmpl""", "MPL", FamilleLicence.COPYLEFT_FAIBLE, "1.1" to "MPL-1.1", "2.0" to "MPL-2.0"),
        simple("""eclipse distribution|\bedl\b""", "BSD-3-Clause"),
        versionnee(
            """eclipse public|\bepl""", "EPL", FamilleLicence.COPYLEFT_FAIBLE, "1.0" to "EPL-1.0",
            "2.0" to "EPL-2.0",
        ),
        versionnee(
            """common development and distribution|\bcddl""", "CDDL", FamilleLicence.COPYLEFT_FAIBLE,
            "1.0" to "CDDL-1.0", "1.1" to "CDDL-1.1",
        ),
        versionnee(
            """\bapache|\basl\b|\bal2\b""", "Apache", FamilleLicence.PERMISSIVE,
            "2.0" to "Apache-2.0", "1.1" to "Apache-1.1",
        ),

        simple("""\b0bsd\b|zero clause bsd|bsd zero""", "0BSD"),
        simple("""bsd.*\b(3|three)\b|\b(3|three) clause|bsd3""", "BSD-3-Clause"),
        simple("""(new|revised|modified) bsd|bsd (new|revised)""", "BSD-3-Clause"),
        simple("""bsd.*\b(2|two)\b|\b(2|two) clause|bsd2""", "BSD-2-Clause"),
        simple("""(simplified|freebsd) (bsd|license)|bsd simplified""", "BSD-2-Clause"),
        Regle(Regex("""\bbsd\b""")) { partielle("BSD", FamilleLicence.PERMISSIVE, Imprecision.VARIANTE) },

        simple("""\bmit 0\b|mit no attribution""", "MIT-0"),
        simple("""\bmit\b|\bexpat\b|bouncy castle""", "MIT"),
        simple("""\bisc\b|\biscl\b""", "ISC"),
        simple("""\bcc0\b|creative commons zero""", "CC0-1.0"),
        simple("""\bunlicense\b""", "Unlicense"),
        simple("""python software foundation|\bpsf""", "PSF-2.0"),
        simple("""\bboost\b""", "BSL-1.0"),
        simple("""\bzlib\b""", "Zlib"),
        simple("""\bwtfpl\b""", "WTFPL"),
        simple("""sil open font|\bofl\b""", "OFL-1.1"),
        simple("""\bjson license\b""", "JSON"),
        simple("""historical permission notice|\bhpnd\b""", "HPND"),
        simple("""zope public""", "ZPL-2.1"),
        simple("""universal permissive""", "UPL-1.0"),
        simple("""european union public|\beupl\b""", "EUPL-1.2"),
        Regle(Regex("""public domain|domaine public""")) {
            partielle("Domaine public", FamilleLicence.PERMISSIVE, Imprecision.DOMAINE_PUBLIC)
        },
    )

    private val ADRESSES = listOf(
        "apache.org/licenses/license-2.0" to "Apache-2.0",
        "opensource.org/licenses/apache-2.0" to "Apache-2.0",
        "opensource.org/licenses/mit" to "MIT",
        "opensource.org/license/mit" to "MIT",
        "opensource.org/licenses/bsd-3-clause" to "BSD-3-Clause",
        "opensource.org/licenses/bsd-2-clause" to "BSD-2-Clause",
        "gnu.org/licenses/old-licenses/lgpl-2.1" to "LGPL-2.1-only",
        "gnu.org/licenses/old-licenses/gpl-2.0" to "GPL-2.0-only",
        "eclipse.org/legal/epl-v10" to "EPL-1.0",
        "eclipse.org/legal/epl-2.0" to "EPL-2.0",
        "eclipse.org/legal/epl-v20" to "EPL-2.0",
        "creativecommons.org/publicdomain/zero/1.0" to "CC0-1.0",
        "unlicense.org" to "Unlicense",
        "json.org/license" to "JSON",
    )

    private val NUMERO = Regex("""(?:\bv|[a-z]|\b)(\d(?:\.\d)?)(?![\d])""")
    private val EXCEPTION_CLASSPATH = Regex("""classpath|\bcpe\b""")
    private const val LONGUEUR_NOM = 120
    private const val LONGUEUR_TEXTE_COMPLET = 250
    private const val LONGUEUR_TITRE = 400
}
