package dz.estin.almany.licentaire.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [InventaireEntite::class, LigneEntite::class, LicenceConnueEntite::class],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Convertisseurs::class)
abstract class BaseLicentaire : RoomDatabase() {
    abstract fun inventaires(): InventaireDao
    abstract fun licencesConnues(): LicenceConnueDao

    companion object {
        fun ouvrir(contexte: Context): BaseLicentaire =
            Room.databaseBuilder(contexte, BaseLicentaire::class.java, "licentaire.db").build()
    }
}
