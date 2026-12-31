package dz.estin.almany.licentaire.veille

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.os.Build
import androidx.core.content.getSystemService
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.ListenableWorker.Result
import androidx.work.testing.TestListenableWorkerBuilder
import dz.estin.almany.licentaire.ApplicationDeTest
import dz.estin.almany.licentaire.ConteneurDeTest
import dz.estin.almany.licentaire.R
import dz.estin.almany.licentaire.coeur.analyse.AnalyseurPackageJson
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Exécute la vérification hebdomadaire tout de suite, avec un registre dont la réponse change. */
@RunWith(AndroidJUnit4::class)
class VeilleWorkerTest {

    private val application = ApplicationProvider.getApplicationContext<ApplicationDeTest>()
    private val conteneur = application.conteneur
    private val notifications = checkNotNull(application.getSystemService<NotificationManager>())

    @Before
    fun preparer(): Unit = runBlocking {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            InstrumentationRegistry.getInstrumentation().uiAutomation
                .grantRuntimePermission(application.packageName, Manifest.permission.POST_NOTIFICATIONS)
        }
        nettoyer()
        conteneur.inventaires.creer(
            "boutique",
            "package.json",
            AnalyseurPackageJson().analyser(ConteneurDeTest.PACKAGE),
        )
    }

    @After
    fun nettoyer(): Unit = runBlocking {
        conteneur.source.licences["react"] = "MIT"
        conteneur.oublierLicences()
        conteneur.inventaires.inventaires.first().forEach { conteneur.inventaires.supprimer(it.id) }
        notifications.cancelAll()
    }

    private fun verifier() = runBlocking {
        assertEquals(Result.success(), TestListenableWorkerBuilder<VeilleWorker>(application).build().doWork())
    }

    private fun textesAffiches() = notifications.activeNotifications
        .map { it.notification.extras.getCharSequence(Notification.EXTRA_TEXT).toString() }

    @Test
    fun sans_changement_la_veille_ne_derange_pas() {
        verifier()
        assertTrue(textesAffiches().isEmpty())
    }

    @Test
    fun un_changement_de_licence_est_annonce_une_seule_fois() {
        conteneur.source.licences["react"] = "SSPL-1.0"
        verifier()
        val attendu = conteneur.textes.ressources.getString(R.string.veille_changement, "react", "MIT", "SSPL-1.0")
        assertEquals(listOf(attendu), textesAffiches())

        notifications.cancelAll()
        verifier()
        assertTrue(textesAffiches().isEmpty())
    }
}
