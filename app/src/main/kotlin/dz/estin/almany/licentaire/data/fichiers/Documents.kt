package dz.estin.almany.licentaire.data.fichiers

import android.net.Uri

/** Un fichier choisi par l'utilisateur et lu en entier. */
data class DocumentLu(val nom: String, val contenu: String)

/** Un fichier de dépendances repéré dans un dossier. [chemin] est relatif au dossier choisi. */
data class DocumentTrouve(val uri: Uri, val nom: String, val chemin: String)

/** Le fichier n'a pas pu être lu ou écrit. [raison] sert à choisir le message affiché. */
class DocumentInaccessible(val raison: Raison, cause: Throwable? = null) : Exception(raison.name, cause) {
    enum class Raison { TROP_GROS, ILLISIBLE, ECRITURE_IMPOSSIBLE }
}

/** Accès aux fichiers par le sélecteur du système. L'interface permet un faux accès dans les tests. */
interface Documents {
    /** @throws DocumentInaccessible si le fichier est trop gros ou ne peut pas être ouvert. */
    suspend fun lire(uri: Uri): DocumentLu

    /** Cherche les fichiers de dépendances dans un dossier et ses sous-dossiers proches. */
    suspend fun chercher(dossier: Uri): List<DocumentTrouve>

    /** @throws DocumentInaccessible si l'emplacement refuse l'écriture. */
    suspend fun ecrire(uri: Uri, texte: String)
}
