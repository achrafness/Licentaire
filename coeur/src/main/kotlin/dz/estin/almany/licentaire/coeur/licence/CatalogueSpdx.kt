package dz.estin.almany.licentaire.coeur.licence

import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence.COPYLEFT_FAIBLE
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence.COPYLEFT_FORT
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence.COPYLEFT_RESEAU
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence.NON_LIBRE
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence.PERMISSIVE

/** Une licence de la liste SPDX : identifiant court, nom complet et famille. */
data class LicenceSpdx(val id: String, val nom: String, val famille: FamilleLicence)

/**
 * Licences que l'application sait reconnaître.
 *
 * Les identifiants et les noms viennent de la liste SPDX (https://spdx.org/licenses/).
 * Le rangement par famille est un choix de Licentaire : SPDX ne classe pas les licences.
 */
object CatalogueSpdx {

    private val LICENCES = listOf(
        LicenceSpdx("0BSD", "BSD Zero Clause License", PERMISSIVE),
        LicenceSpdx("AFL-2.1", "Academic Free License v2.1", PERMISSIVE),
        LicenceSpdx("AFL-3.0", "Academic Free License v3.0", PERMISSIVE),
        LicenceSpdx("Apache-1.1", "Apache License 1.1", PERMISSIVE),
        LicenceSpdx("Apache-2.0", "Apache License 2.0", PERMISSIVE),
        LicenceSpdx("Artistic-2.0", "Artistic License 2.0", PERMISSIVE),
        LicenceSpdx("BlueOak-1.0.0", "Blue Oak Model License 1.0.0", PERMISSIVE),
        LicenceSpdx("BSD-2-Clause", "BSD 2-Clause \"Simplified\" License", PERMISSIVE),
        LicenceSpdx("BSD-3-Clause", "BSD 3-Clause \"New\" or \"Revised\" License", PERMISSIVE),
        LicenceSpdx("BSD-4-Clause", "BSD 4-Clause \"Original\" or \"Old\" License", PERMISSIVE),
        LicenceSpdx("BSL-1.0", "Boost Software License 1.0", PERMISSIVE),
        LicenceSpdx("CC-BY-3.0", "Creative Commons Attribution 3.0 Unported", PERMISSIVE),
        LicenceSpdx("CC-BY-4.0", "Creative Commons Attribution 4.0 International", PERMISSIVE),
        LicenceSpdx("CC0-1.0", "Creative Commons Zero v1.0 Universal", PERMISSIVE),
        LicenceSpdx("HPND", "Historical Permission Notice and Disclaimer", PERMISSIVE),
        LicenceSpdx("ISC", "ISC License", PERMISSIVE),
        LicenceSpdx("MIT", "MIT License", PERMISSIVE),
        LicenceSpdx("MIT-0", "MIT No Attribution", PERMISSIVE),
        LicenceSpdx("MIT-CMU", "CMU License", PERMISSIVE),
        LicenceSpdx("NCSA", "University of Illinois/NCSA Open Source License", PERMISSIVE),
        LicenceSpdx("PostgreSQL", "PostgreSQL License", PERMISSIVE),
        LicenceSpdx("PSF-2.0", "Python Software Foundation License 2.0", PERMISSIVE),
        LicenceSpdx("Python-2.0", "Python License 2.0", PERMISSIVE),
        LicenceSpdx("Unicode-3.0", "Unicode License v3", PERMISSIVE),
        LicenceSpdx("Unicode-DFS-2016", "Unicode License Agreement - Data Files and Software (2016)", PERMISSIVE),
        LicenceSpdx("Unlicense", "The Unlicense", PERMISSIVE),
        LicenceSpdx("UPL-1.0", "Universal Permissive License v1.0", PERMISSIVE),
        LicenceSpdx("W3C", "W3C Software Notice and License (2002-12-31)", PERMISSIVE),
        LicenceSpdx("WTFPL", "Do What The F*ck You Want To Public License", PERMISSIVE),
        LicenceSpdx("X11", "X11 License", PERMISSIVE),
        LicenceSpdx("Zlib", "zlib License", PERMISSIVE),
        LicenceSpdx("ZPL-2.1", "Zope Public License 2.1", PERMISSIVE),

        LicenceSpdx("CC-BY-SA-4.0", "Creative Commons Attribution Share Alike 4.0 International", COPYLEFT_FAIBLE),
        LicenceSpdx("CDDL-1.0", "Common Development and Distribution License 1.0", COPYLEFT_FAIBLE),
        LicenceSpdx("CDDL-1.1", "Common Development and Distribution License 1.1", COPYLEFT_FAIBLE),
        LicenceSpdx("CPL-1.0", "Common Public License 1.0", COPYLEFT_FAIBLE),
        LicenceSpdx("EPL-1.0", "Eclipse Public License 1.0", COPYLEFT_FAIBLE),
        LicenceSpdx("EPL-2.0", "Eclipse Public License 2.0", COPYLEFT_FAIBLE),
        LicenceSpdx("LGPL-2.0-only", "GNU Library General Public License v2 only", COPYLEFT_FAIBLE),
        LicenceSpdx("LGPL-2.0-or-later", "GNU Library General Public License v2 or later", COPYLEFT_FAIBLE),
        LicenceSpdx("LGPL-2.1-only", "GNU Lesser General Public License v2.1 only", COPYLEFT_FAIBLE),
        LicenceSpdx("LGPL-2.1-or-later", "GNU Lesser General Public License v2.1 or later", COPYLEFT_FAIBLE),
        LicenceSpdx("LGPL-3.0-only", "GNU Lesser General Public License v3.0 only", COPYLEFT_FAIBLE),
        LicenceSpdx("LGPL-3.0-or-later", "GNU Lesser General Public License v3.0 or later", COPYLEFT_FAIBLE),
        LicenceSpdx("MPL-1.1", "Mozilla Public License 1.1", COPYLEFT_FAIBLE),
        LicenceSpdx("MPL-2.0", "Mozilla Public License 2.0", COPYLEFT_FAIBLE),
        LicenceSpdx("MS-PL", "Microsoft Public License", COPYLEFT_FAIBLE),
        LicenceSpdx("OFL-1.1", "SIL Open Font License 1.1", COPYLEFT_FAIBLE),

        LicenceSpdx("EUPL-1.2", "European Union Public License 1.2", COPYLEFT_FORT),
        LicenceSpdx("GPL-1.0-only", "GNU General Public License v1.0 only", COPYLEFT_FORT),
        LicenceSpdx("GPL-1.0-or-later", "GNU General Public License v1.0 or later", COPYLEFT_FORT),
        LicenceSpdx("GPL-2.0-only", "GNU General Public License v2.0 only", COPYLEFT_FORT),
        LicenceSpdx("GPL-2.0-or-later", "GNU General Public License v2.0 or later", COPYLEFT_FORT),
        LicenceSpdx("GPL-3.0-only", "GNU General Public License v3.0 only", COPYLEFT_FORT),
        LicenceSpdx("GPL-3.0-or-later", "GNU General Public License v3.0 or later", COPYLEFT_FORT),

        LicenceSpdx("AGPL-3.0-only", "GNU Affero General Public License v3.0 only", COPYLEFT_RESEAU),
        LicenceSpdx("AGPL-3.0-or-later", "GNU Affero General Public License v3.0 or later", COPYLEFT_RESEAU),

        LicenceSpdx("BUSL-1.1", "Business Source License 1.1", NON_LIBRE),
        LicenceSpdx("CC-BY-NC-4.0", "Creative Commons Attribution Non Commercial 4.0 International", NON_LIBRE),
        LicenceSpdx("Elastic-2.0", "Elastic License 2.0", NON_LIBRE),
        LicenceSpdx("JSON", "JSON License", NON_LIBRE),
        LicenceSpdx("PolyForm-Noncommercial-1.0.0", "PolyForm Noncommercial License 1.0.0", NON_LIBRE),
        LicenceSpdx("SSPL-1.0", "Server Side Public License, v 1", NON_LIBRE),
    )

    private val PAR_IDENTIFIANT = LICENCES.associateBy { it.id.lowercase() }
    private val PAR_NOM = LICENCES.associateBy { it.nom.lowercase() }

    /** Anciens identifiants GNU, encore très présents dans les registres. */
    private val ANCIEN_GNU = Regex("""(?i)(A?GPL|LGPL)-(\d\.\d)(\+)?""")

    /**
     * Exceptions qui permettent de lier la bibliothèque à un programme sous une autre licence.
     * Avec l'une d'elles, un copyleft fort se comporte comme un copyleft faible.
     */
    private val EXCEPTIONS_DE_LIAISON = setOf(
        "classpath-exception-2.0", "gcc-exception-2.0", "gcc-exception-3.1", "openjdk-assembly-exception-1.0",
        "universal-foss-exception-1.0", "llvm-exception", "openvpn-openssl-exception", "linux-syscall-note",
    )

    val toutes: List<LicenceSpdx> get() = LICENCES

    /** Cherche un identifiant sans tenir compte des majuscules, comme le demande la norme SPDX. */
    fun parIdentifiant(identifiant: String): LicenceSpdx? {
        val ancien = ANCIEN_GNU.matchEntire(identifiant)
        val cle = if (ancien == null) {
            identifiant
        } else {
            val suite = if (ancien.groupValues[3].isEmpty()) "only" else "or-later"
            "${ancien.groupValues[1]}-${ancien.groupValues[2]}-$suite"
        }
        return PAR_IDENTIFIANT[cle.lowercase()] ?: PAR_IDENTIFIANT[cle.removeSuffix("+").lowercase()]
    }

    fun parNom(nom: String): LicenceSpdx? = PAR_NOM[nom.trim().lowercase()]

    fun estExceptionDeLiaison(exception: String): Boolean = exception.lowercase() in EXCEPTIONS_DE_LIAISON
}
