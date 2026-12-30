package dz.estin.almany.licentaire.data.remote

import java.io.File
import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import okhttp3.Cache
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create

/** Construit le client réseau et les deux services. */
object Reseau {
    private const val DELAI_CONNEXION_S = 10L
    private const val DELAI_TOTAL_S = 20L
    private const val TAILLE_CACHE_OCTETS = 5L * 1024 * 1024

    /** Les registres ajoutent souvent des champs : ceux que l'application ne connaît pas sont ignorés. */
    private val json = Json { ignoreUnknownKeys = true }

    fun client(dossierCache: File, agent: String): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(DELAI_CONNEXION_S, TimeUnit.SECONDS)
        .callTimeout(DELAI_TOTAL_S, TimeUnit.SECONDS)
        .cache(Cache(File(dossierCache, "http"), TAILLE_CACHE_OCTETS))
        .addInterceptor { chaine ->
            chaine.proceed(chaine.request().newBuilder().header("User-Agent", agent).build())
        }
        .build()

    fun registres(
        client: OkHttpClient,
        adresseNpm: String = ServiceNpm.ADRESSE,
        adressePubDev: String = ServicePubDev.ADRESSE,
    ): SourceLicences = RegistresPublics(
        npm = LecteurNpm(service<ServiceNpm>(client, adresseNpm)),
        pubDev = LecteurPubDev(service<ServicePubDev>(client, adressePubDev)),
    )

    private inline fun <reified T : Any> service(client: OkHttpClient, adresse: String): T = Retrofit.Builder()
        .baseUrl(adresse)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create<T>()
}
