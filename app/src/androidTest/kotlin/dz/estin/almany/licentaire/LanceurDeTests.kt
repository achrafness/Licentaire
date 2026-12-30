package dz.estin.almany.licentaire

import android.app.Application
import android.content.Context
import androidx.test.runner.AndroidJUnitRunner

/** Démarre l'application avec un faux registre : les tests ne dépendent pas d'Internet. */
class LanceurDeTests : AndroidJUnitRunner() {
    override fun newApplication(chargeur: ClassLoader, nom: String, contexte: Context): Application =
        super.newApplication(chargeur, ApplicationDeTest::class.java.name, contexte)
}

class ApplicationDeTest : LicentaireApplication() {
    override val conteneur: ConteneurDeTest by lazy { ConteneurDeTest(this) }
}
