package dz.estin.almany.licentaire.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface InventaireDao {

    @Transaction
    @Query("SELECT * FROM inventaire ORDER BY dateMs DESC, id DESC")
    fun observerTous(): Flow<List<InventaireAvecLignes>>

    @Transaction
    @Query("SELECT * FROM inventaire WHERE id = :id")
    fun observer(id: Long): Flow<InventaireAvecLignes?>

    @Transaction
    @Query("SELECT * FROM inventaire WHERE id = :id")
    suspend fun lire(id: Long): InventaireAvecLignes?

    @Query("SELECT id FROM inventaire ORDER BY dateMs DESC, id DESC LIMIT 1")
    suspend fun idLePlusRecent(): Long?

    /** Lignes dont la licence a été saisie à la main, celles de l'inventaire le plus récent d'abord. */
    @Query(
        "SELECT ligne.* FROM ligne JOIN inventaire ON inventaire.id = ligne.inventaireId " +
            "WHERE correctionLicence IS NOT NULL ORDER BY dateMs DESC, inventaire.id DESC",
    )
    suspend fun lignesCorrigees(): List<LigneEntite>

    @Insert
    suspend fun insererInventaire(inventaire: InventaireEntite): Long

    @Insert
    suspend fun insererLignes(lignes: List<LigneEntite>)

    /** L'inventaire et ses lignes sont enregistrés ensemble, ou pas du tout. */
    @Transaction
    suspend fun inserer(inventaire: InventaireEntite, lignes: (Long) -> List<LigneEntite>): Long {
        val id = insererInventaire(inventaire)
        insererLignes(lignes(id))
        return id
    }

    /** Change seulement la réponse du registre : une correction saisie pendant la recherche n'est pas perdue. */
    @Update(entity = LigneEntite::class)
    suspend fun modifierReponses(reponses: List<ReponseDeLigne>)

    @Query(
        "UPDATE ligne SET correctionLicence = :licence, correctionNote = :note " +
            "WHERE inventaireId = :inventaireId AND cle = :cle",
    )
    suspend fun corriger(inventaireId: Long, cle: String, licence: String?, note: String?)

    @Query("DELETE FROM inventaire WHERE id = :id")
    suspend fun supprimer(id: Long)
}

@Dao
interface LicenceConnueDao {

    @Query("SELECT * FROM licence_connue WHERE cle = :cle")
    suspend fun lire(cle: String): LicenceConnueEntite?

    @Upsert
    suspend fun enregistrer(licence: LicenceConnueEntite)

    @Query("DELETE FROM licence_connue")
    suspend fun vider()
}
