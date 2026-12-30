package dz.estin.almany.licentaire.data.fichiers

import android.content.ContentResolver
import android.database.Cursor
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import android.provider.OpenableColumns
import dz.estin.almany.licentaire.coeur.analyse.Analyseurs
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Lit et écrit des documents avec le Storage Access Framework.
 *
 * L'application ne demande aucune permission : elle ne voit que ce que l'utilisateur lui montre.
 */
class DocumentsAndroid(
    private val resolveur: ContentResolver,
    private val repartiteur: CoroutineDispatcher = Dispatchers.IO,
) : Documents {

    override suspend fun lire(uri: Uri): DocumentLu = withContext(repartiteur) {
        proteger(DocumentInaccessible.Raison.ILLISIBLE) {
            val octets = resolveur.openInputStream(uri)?.use(::lireAvecLimite)
                ?: throw DocumentInaccessible(DocumentInaccessible.Raison.ILLISIBLE)
            DocumentLu(nom = nom(uri), contenu = octets.toString(Charsets.UTF_8))
        }
    }

    /** La taille annoncée peut être absente ou fausse : on compte les octets pendant la lecture. */
    private fun lireAvecLimite(flux: InputStream): ByteArray {
        val resultat = ByteArrayOutputStream()
        val tampon = ByteArray(TAILLE_TAMPON)
        while (true) {
            val lus = flux.read(tampon)
            if (lus < 0) return resultat.toByteArray()
            resultat.write(tampon, 0, lus)
            if (resultat.size() > TAILLE_MAXIMUM) {
                throw DocumentInaccessible(DocumentInaccessible.Raison.TROP_GROS)
            }
        }
    }

    private fun nom(uri: Uri): String =
        resolveur.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { curseur -> if (curseur.moveToFirst()) curseur.getString(0) else null }
            ?: uri.lastPathSegment?.substringAfterLast('/').orEmpty()

    override suspend fun chercher(dossier: Uri): List<DocumentTrouve> = withContext(repartiteur) {
        proteger(DocumentInaccessible.Raison.ILLISIBLE) {
            val racine = DocumentsContract.getTreeDocumentId(dossier)
            val trouves = mutableListOf<DocumentTrouve>()
            parcourir(dossier, racine, chemin = "", profondeur = 0, trouves)
            trouves.sortedBy { it.chemin.count { c -> c == '/' } }
        }
    }

    private fun parcourir(
        arbre: Uri,
        idDossier: String,
        chemin: String,
        profondeur: Int,
        trouves: MutableList<DocumentTrouve>,
    ) {
        for (enfant in enfants(arbre, idDossier)) {
            if (trouves.size >= NOMBRE_MAXIMUM) return
            val cheminEnfant = chemin + enfant.nom
            if (enfant.estDossier) {
                val utile =
                    profondeur < PROFONDEUR_MAXIMUM && enfant.nom !in DOSSIERS_IGNORES && !enfant.nom.startsWith(".")
                if (utile) parcourir(arbre, enfant.id, "$cheminEnfant/", profondeur + 1, trouves)
            } else if (Analyseurs.pour(enfant.nom) != null) {
                val uri = DocumentsContract.buildDocumentUriUsingTree(arbre, enfant.id)
                trouves += DocumentTrouve(uri, enfant.nom, cheminEnfant)
            }
        }
    }

    private data class Enfant(val id: String, val nom: String, val estDossier: Boolean)

    private fun enfants(arbre: Uri, idDossier: String): List<Enfant> {
        val adresse = DocumentsContract.buildChildDocumentsUriUsingTree(arbre, idDossier)
        return resolveur.query(adresse, COLONNES, null, null, null)?.use(::lireEnfants).orEmpty()
    }

    private fun lireEnfants(curseur: Cursor): List<Enfant> = buildList {
        while (curseur.moveToNext()) {
            add(
                Enfant(
                    id = curseur.getString(0),
                    nom = curseur.getString(1).orEmpty(),
                    estDossier = curseur.getString(2) == Document.MIME_TYPE_DIR,
                ),
            )
        }
    }

    override suspend fun ecrire(uri: Uri, texte: String) = withContext(repartiteur) {
        proteger(DocumentInaccessible.Raison.ECRITURE_IMPOSSIBLE) {
            // "wt" efface l'ancien contenu : sinon, la fin d'un fichier plus long resterait en place.
            val flux = resolveur.openOutputStream(uri, "wt")
                ?: throw DocumentInaccessible(DocumentInaccessible.Raison.ECRITURE_IMPOSSIBLE)
            flux.use { it.write(texte.toByteArray(Charsets.UTF_8)) }
        }
    }

    /** Chaque fournisseur de fichiers a ses propres erreurs : on les ramène à une seule. */
    private inline fun <T> proteger(raison: DocumentInaccessible.Raison, action: () -> T): T = try {
        action()
    } catch (e: IOException) {
        throw DocumentInaccessible(raison, e)
    } catch (e: SecurityException) {
        throw DocumentInaccessible(raison, e)
    } catch (e: IllegalArgumentException) {
        throw DocumentInaccessible(raison, e)
    }

    private companion object {
        const val TAILLE_MAXIMUM = 1024 * 1024
        const val TAILLE_TAMPON = 8 * 1024
        const val PROFONDEUR_MAXIMUM = 3
        const val NOMBRE_MAXIMUM = 20
        val DOSSIERS_IGNORES = setOf("node_modules", "build", "dist", "ios", "android", "Pods")
        val COLONNES = arrayOf(Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME, Document.COLUMN_MIME_TYPE)
    }
}
