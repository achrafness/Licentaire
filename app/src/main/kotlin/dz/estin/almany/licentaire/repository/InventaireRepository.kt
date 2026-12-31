package dz.estin.almany.licentaire.repository

import dz.estin.almany.licentaire.coeur.analyse.Remarque
import dz.estin.almany.licentaire.coeur.analyse.ResultatAnalyse
import dz.estin.almany.licentaire.coeur.inventaire.Changement
import dz.estin.almany.licentaire.coeur.inventaire.Correction
import dz.estin.almany.licentaire.coeur.inventaire.EtatRecherche
import dz.estin.almany.licentaire.coeur.inventaire.Inventaire
import dz.estin.almany.licentaire.coeur.inventaire.Ligne
import dz.estin.almany.licentaire.coeur.modele.Dependance
import dz.estin.almany.licentaire.data.local.InventaireDao
import dz.estin.almany.licentaire.data.local.InventaireEntite
import dz.estin.almany.licentaire.data.local.ReponseDeLigne
import dz.estin.almany.licentaire.data.local.versEntite
import dz.estin.almany.licentaire.data.local.versModele
import java.time.Clock
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

/** Crée, met à jour et relit les inventaires. C'est la seule porte des écrans vers les données. */
class InventaireRepository(
    private val dao: InventaireDao,
    private val licences: LicenceRepository,
    private val horloge: Clock = Clock.systemUTC(),
) {
    val inventaires: Flow<List<Inventaire>> = dao.observerTous().map { liste -> liste.map { it.versModele() } }

    fun observer(id: Long): Flow<Inventaire?> = dao.observer(id).map { it?.versModele() }

    /**
     * Cherche les licences puis enregistre l'inventaire.
     *
     * @param progression appelée après chaque réponse avec le nombre de bibliothèques déjà traitées.
     * @return l'identifiant du nouvel inventaire.
     */
    suspend fun creer(
        nomProjet: String,
        nomFichier: String,
        analyse: ResultatAnalyse,
        progression: (Int) -> Unit = {},
    ): Long {
        val lignes = reprendreCorrections(chercherLicences(analyse.dependances, redemander = false, progression))
        val entete = InventaireEntite(
            nomProjet = nomProjet,
            nomFichier = nomFichier,
            dateMs = horloge.millis(),
            remarques = analyse.remarques.map(Remarque::versEntite),
        )
        return dao.inserer(entete) { id -> lignes.mapIndexed { rang, ligne -> ligne.versEntite(id, rang) } }
    }

    /** Relance la recherche pour les lignes restées sans réponse à cause du réseau. */
    suspend fun completer(id: Long) = remplacer(id, redemander = false) {
        it.recherche.etat == EtatRecherche.INDISPONIBLE
    }

    /**
     * Redemande toutes les licences et rend celles qui ont changé.
     *
     * Une panne n'est pas un changement : dans ce cas, l'ancienne réponse est gardée.
     */
    suspend fun reverifier(id: Long): List<Changement> =
        remplacer(id, redemander = true) { it.dependance.publiee }
            .filter { it.avant.recherche.etat != EtatRecherche.INDISPONIBLE }
            .filter { it.avant.recherche.texteDeclare != it.apres.recherche.texteDeclare }

    private suspend fun remplacer(id: Long, redemander: Boolean, choisir: (Ligne) -> Boolean): List<Changement> {
        val entites = dao.lire(id)?.lignes.orEmpty().associateWith { it.versModele() }.filterValues(choisir)
        val nouvelles = chercherLicences(entites.values.map(Ligne::dependance), redemander)
        val changements = entites.entries.zip(nouvelles) { (entite, avant), nouvelle ->
            entite to Changement(avant, avant.copy(recherche = nouvelle.recherche))
        }.filter { (_, changement) -> changement.apres.recherche.etat != EtatRecherche.INDISPONIBLE }
        dao.modifierReponses(
            changements.map { (entite, c) -> ReponseDeLigne(id, entite.cle, c.apres.recherche.versEntite()) },
        )
        return changements.map { (_, changement) -> changement }
    }

    /**
     * Une licence saisie à la main dans un autre inventaire est reprise, pour ne pas l'écrire deux fois.
     *
     * Elle ne l'est que si la version demandée et la réponse du registre sont les mêmes : sinon, il faut relire.
     */
    private suspend fun reprendreCorrections(lignes: List<Ligne>): List<Ligne> {
        val corrigees = dao.lignesCorrigees().map { it.versModele() }
        return lignes.map { ligne ->
            val pareille = corrigees.firstOrNull {
                it.dependance.cle == ligne.dependance.cle &&
                    it.dependance.version == ligne.dependance.version &&
                    it.recherche == ligne.recherche
            }
            ligne.copy(correction = pareille?.correction)
        }
    }

    suspend fun corriger(id: Long, cle: String, correction: Correction?) =
        dao.corriger(id, cle, correction?.licence, correction?.note)

    suspend fun supprimer(id: Long) = dao.supprimer(id)

    suspend fun idLePlusRecent(): Long? = dao.idLePlusRecent()

    /** Quelques demandes à la fois seulement, pour rester correct envers les registres publics. */
    private suspend fun chercherLicences(
        dependances: List<Dependance>,
        redemander: Boolean,
        progression: (Int) -> Unit = {},
    ): List<Ligne> = coroutineScope {
        val limite = Semaphore(DEMANDES_SIMULTANEES)
        val traitees = AtomicInteger()
        dependances.map { dependance ->
            async {
                val licence = limite.withPermit { licences.chercher(dependance, redemander) }
                progression(traitees.incrementAndGet())
                Ligne(dependance, licence)
            }
        }.awaitAll()
    }

    private companion object {
        const val DEMANDES_SIMULTANEES = 4
    }
}
