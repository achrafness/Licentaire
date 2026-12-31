package dz.estin.almany.licentaire.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Relation

/** Un inventaire enregistré. Ses lignes sont dans [LigneEntite]. */
@Entity(tableName = "inventaire")
data class InventaireEntite(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nomProjet: String,
    val nomFichier: String,
    val dateMs: Long,
    val remarques: List<RemarqueEntite>,
)

/** Une dépendance d'un inventaire, avec la réponse du registre et la correction de l'utilisateur. */
@Entity(
    tableName = "ligne",
    primaryKeys = ["inventaireId", "cle"],
    foreignKeys = [
        ForeignKey(
            entity = InventaireEntite::class,
            parentColumns = ["id"],
            childColumns = ["inventaireId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class LigneEntite(
    val inventaireId: Long,
    val cle: String,
    val rang: Int,
    val nom: String,
    val registre: String,
    val usage: String,
    val versionTexte: String?,
    val versionReference: String?,
    val versionFixee: Boolean,
    val publiee: Boolean,
    @Embedded val reponse: ReponseEntite,
    val correctionLicence: String? = null,
    val correctionNote: String? = null,
)

/** Réponse d'un registre, écrite de la même façon dans les lignes et dans la mémoire des licences. */
data class ReponseEntite(
    val etat: String,
    val textes: List<TexteEntite>,
    val versionConsultee: String?,
)

/** Nouvelle réponse d'un registre pour une ligne déjà enregistrée. */
data class ReponseDeLigne(
    val inventaireId: Long,
    val cle: String,
    @Embedded val reponse: ReponseEntite,
)

/** Licence déjà trouvée : elle évite de redemander la même information au registre. */
@Entity(tableName = "licence_connue")
data class LicenceConnueEntite(
    @PrimaryKey val cle: String,
    val dateMs: Long,
    @Embedded val reponse: ReponseEntite,
)

data class InventaireAvecLignes(
    @Embedded val inventaire: InventaireEntite,
    @Relation(parentColumn = "id", entityColumn = "inventaireId") val lignes: List<LigneEntite>,
)
