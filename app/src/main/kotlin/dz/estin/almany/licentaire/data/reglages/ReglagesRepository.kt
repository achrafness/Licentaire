package dz.estin.almany.licentaire.data.reglages

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import dz.estin.almany.licentaire.coeur.inventaire.Decision
import dz.estin.almany.licentaire.coeur.inventaire.Politique
import dz.estin.almany.licentaire.coeur.modele.FamilleLicence
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

enum class ChoixTheme { SYSTEME, CLAIR, SOMBRE }

data class Reglages(
    val theme: ChoixTheme = ChoixTheme.SYSTEME,
    val politique: Politique = Politique(),
    val veilleActive: Boolean = false,
)

/** Réglages de l'application, gardés dans DataStore. */
class ReglagesRepository(private val stockage: DataStore<Preferences>) {

    val reglages: Flow<Reglages> = stockage.data
        // Un fichier de réglages abîmé ne doit pas empêcher l'application de s'ouvrir.
        .catch { erreur -> if (erreur is IOException) emit(emptyPreferences()) else throw erreur }
        .map(::lire)

    suspend fun choisirTheme(theme: ChoixTheme) {
        stockage.edit { it[THEME] = theme.name }
    }

    suspend fun decider(famille: FamilleLicence, decision: Decision) {
        stockage.edit { it[cleDecision(famille)] = decision.name }
    }

    suspend fun activerVeille(active: Boolean) {
        stockage.edit { it[VEILLE] = active }
    }

    private fun lire(preferences: Preferences) = Reglages(
        theme = enumOuNull<ChoixTheme>(preferences[THEME]) ?: ChoixTheme.SYSTEME,
        politique = Politique.FAMILLES_REGLABLES.fold(Politique()) { politique, famille ->
            enumOuNull<Decision>(preferences[cleDecision(famille)])
                ?.let { politique.avec(famille, it) } ?: politique
        },
        veilleActive = preferences[VEILLE] ?: false,
    )

    private inline fun <reified T : Enum<T>> enumOuNull(nom: String?): T? =
        enumValues<T>().firstOrNull { it.name == nom }

    private companion object {
        val THEME = stringPreferencesKey("theme")
        val VEILLE = booleanPreferencesKey("veille")

        fun cleDecision(famille: FamilleLicence) = stringPreferencesKey("politique_${famille.name}")
    }
}
