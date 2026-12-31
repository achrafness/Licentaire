package dz.estin.almany.licentaire.ui

import android.Manifest
import android.content.ActivityNotFoundException
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import dz.estin.almany.licentaire.BuildConfig
import dz.estin.almany.licentaire.R
import dz.estin.almany.licentaire.coeur.export.ExportJson
import dz.estin.almany.licentaire.data.reglages.ChoixLangue
import dz.estin.almany.licentaire.ui.accueil.ActionsAccueil
import dz.estin.almany.licentaire.ui.accueil.EcranAccueil
import dz.estin.almany.licentaire.ui.comparaison.EcranComparaison
import dz.estin.almany.licentaire.ui.detail.ActionsDetail
import dz.estin.almany.licentaire.ui.detail.EcranDetail
import dz.estin.almany.licentaire.ui.importation.ActionsImport
import dz.estin.almany.licentaire.ui.importation.EcranImport
import dz.estin.almany.licentaire.ui.inventaire.ActionsInventaire
import dz.estin.almany.licentaire.ui.inventaire.EcranInventaire
import dz.estin.almany.licentaire.ui.reglages.ActionsReglages
import dz.estin.almany.licentaire.ui.reglages.EcranReglages
import dz.estin.almany.licentaire.viewmodel.AccueilViewModel
import dz.estin.almany.licentaire.viewmodel.ComparaisonViewModel
import dz.estin.almany.licentaire.viewmodel.DetailViewModel
import dz.estin.almany.licentaire.viewmodel.Fabriques
import dz.estin.almany.licentaire.viewmodel.ImportEtat
import dz.estin.almany.licentaire.viewmodel.ImportViewModel
import dz.estin.almany.licentaire.viewmodel.InventaireEtat
import dz.estin.almany.licentaire.viewmodel.InventaireViewModel
import dz.estin.almany.licentaire.viewmodel.MessageInventaire
import dz.estin.almany.licentaire.viewmodel.ReglagesViewModel
import kotlinx.serialization.Serializable

/** Adresses des écrans. Les paramètres sont vérifiés à la compilation. */
sealed interface Destination {
    @Serializable data object Accueil : Destination
    @Serializable data class Import(val avecExemple: Boolean = false) : Destination
    @Serializable data class Inventaire(val id: Long) : Destination
    @Serializable data class Detail(val inventaireId: Long, val cle: String) : Destination
    @Serializable data object Comparaison : Destination
    @Serializable data object Reglages : Destination
}

/** Relie les écrans entre eux. Chaque écran reçoit un état et des actions, et ne connaît pas la navigation. */
@Composable
fun NavigationLicentaire(navigateur: NavHostController, fabriques: Fabriques) {
    NavHost(navigateur, startDestination = Destination.Accueil) {
        accueil(navigateur, fabriques)
        importation(navigateur, fabriques)
        inventaire(navigateur, fabriques)
        detail(navigateur, fabriques)
        comparaison(navigateur, fabriques)
        reglages(navigateur, fabriques)
    }
}

private fun NavGraphBuilder.accueil(navigateur: NavHostController, fabriques: Fabriques) =
    composable<Destination.Accueil> {
        val modele: AccueilViewModel = viewModel(factory = fabriques.accueil)
        val etat by modele.etat.collectAsStateWithLifecycle()
        val actions = remember(modele) {
            ActionsAccueil(
                nouvelInventaire = { navigateur.navigate(Destination.Import()) },
                essayerExemple = { navigateur.navigate(Destination.Import(avecExemple = true)) },
                ouvrir = { navigateur.navigate(Destination.Inventaire(it)) },
                comparer = { navigateur.navigate(Destination.Comparaison) },
                reglages = { navigateur.navigate(Destination.Reglages) },
                supprimer = modele::supprimer,
            )
        }
        EcranAccueil(etat, actions)
    }

private fun NavGraphBuilder.importation(navigateur: NavHostController, fabriques: Fabriques) =
    composable<Destination.Import> { entree ->
        val modele: ImportViewModel = viewModel(factory = fabriques.import)
        val etat by modele.etat.collectAsStateWithLifecycle()
        val ressources = LocalResources.current

        val choixFichier = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let(modele::ouvrirFichier)
        }
        val choixDossier = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
            uri?.let(modele::ouvrirDossier)
        }
        fun ouvrirExemple() {
            val contenu = ressources.openRawResource(R.raw.exemple).bufferedReader().use { it.readText() }
            modele.ouvrirExemple("package.json", contenu)
        }

        LaunchedEffect(Unit) {
            val premierPassage = modele.etat.value == ImportEtat.Choix()
            if (entree.toRoute<Destination.Import>().avecExemple && premierPassage) ouvrirExemple()
        }
        LaunchedEffect(etat) {
            // L'écran d'import est retiré de la pile : « retour » depuis l'inventaire mène à l'accueil.
            (etat as? ImportEtat.Termine)?.let {
                navigateur.navigate(Destination.Inventaire(it.id)) { popUpTo<Destination.Accueil>() }
            }
        }
        EcranImport(
            etat,
            ActionsImport(
                // Le type d'un fichier .yaml change d'un téléphone à l'autre : on les accepte tous, puis on vérifie le nom.
                choisirFichier = { choixFichier.launch(arrayOf("*/*")) },
                choisirDossier = { choixDossier.launch(null) },
                essayerExemple = ::ouvrirExemple,
                ouvrirTrouve = { modele.ouvrirFichier(it.uri) },
                renommer = modele::renommer,
                lancer = modele::lancerRecherche,
                recommencer = modele::recommencer,
                retour = { navigateur.popBackStack() },
            ),
        )
    }

private fun NavGraphBuilder.inventaire(navigateur: NavHostController, fabriques: Fabriques) =
    composable<Destination.Inventaire> { entree ->
        val id = entree.toRoute<Destination.Inventaire>().id
        val modele: InventaireViewModel = viewModel(factory = fabriques.inventaire(id))
        val etat by modele.etat.collectAsStateWithLifecycle()
        val barreMessages = remember { SnackbarHostState() }
        val ressources = LocalResources.current

        LaunchedEffect(modele) {
            modele.messages.collect { message ->
                val texte = when (message) {
                    MessageInventaire.EXPORT_REUSSI -> R.string.export_reussi
                    MessageInventaire.EXPORT_IMPOSSIBLE -> R.string.export_impossible
                    MessageInventaire.TOUJOURS_SANS_RESEAU -> R.string.toujours_sans_reseau
                }
                barreMessages.showSnackbar(ressources.getString(texte))
            }
        }
        val creationFichier = rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/json"),
        ) { uri -> uri?.let(modele::exporter) }

        EcranInventaire(
            etat,
            ActionsInventaire(
                retour = { navigateur.popBackStack() },
                exporter = {
                    (etat as? InventaireEtat.Pret)?.let {
                        val debut = ressources.getString(R.string.export_debut_du_nom)
                        creationFichier.launch(ExportJson.nomDeFichier(it.inventaire, debut))
                    }
                },
                completer = modele::completer,
                ouvrirLigne = { cle -> navigateur.navigate(Destination.Detail(id, cle)) },
                chercher = modele::chercher,
                choisirFamille = modele::choisirFamille,
                basculerAVerifier = modele::basculerAVerifier,
                effacerFiltre = modele::effacerFiltre,
            ),
            barreMessages,
        )
    }

private fun NavGraphBuilder.detail(navigateur: NavHostController, fabriques: Fabriques) =
    composable<Destination.Detail> { entree ->
        val destination = entree.toRoute<Destination.Detail>()
        val modele: DetailViewModel = viewModel(factory = fabriques.detail(destination.inventaireId, destination.cle))
        val etat by modele.etat.collectAsStateWithLifecycle()
        val navigateurWeb = LocalUriHandler.current
        EcranDetail(
            etat,
            ActionsDetail(
                retour = { navigateur.popBackStack() },
                ouvrirPage = navigateurWeb::ouvrirSiPossible,
                corriger = modele::corriger,
                retirerCorrection = modele::retirerCorrection,
            ),
        )
    }

/** Un téléphone sans navigateur web ne doit pas faire planter l'application. */
private fun UriHandler.ouvrirSiPossible(adresse: String) {
    try {
        openUri(adresse)
    } catch (_: ActivityNotFoundException) {
        // Rien à ouvrir : l'adresse reste visible dans le nom du registre.
    } catch (_: IllegalArgumentException) {
        // Compose lève cette erreur-ci pour la même raison.
    }
}

private fun NavGraphBuilder.comparaison(navigateur: NavHostController, fabriques: Fabriques) =
    composable<Destination.Comparaison> {
        val modele: ComparaisonViewModel = viewModel(factory = fabriques.comparaison)
        val etat by modele.etat.collectAsStateWithLifecycle()
        EcranComparaison(etat, modele::choisirAncien, modele::choisirRecent, retour = { navigateur.popBackStack() })
    }

private fun NavGraphBuilder.reglages(navigateur: NavHostController, fabriques: Fabriques) =
    composable<Destination.Reglages> {
        val modele: ReglagesViewModel = viewModel(factory = fabriques.reglages)
        val reglages by modele.reglages.collectAsStateWithLifecycle()
        var langue by remember { mutableStateOf(ChoixLangue.actuel()) }
        // La veille fonctionne même si l'utilisateur refuse : seules les notifications manquent alors.
        val demandeNotification = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
        EcranReglages(
            reglages,
            langue,
            BuildConfig.VERSION_NAME,
            ActionsReglages(
                retour = { navigateur.popBackStack() },
                choisirLangue = {
                    langue = it
                    it.appliquer()
                },
                choisirTheme = modele::choisirTheme,
                decider = modele::decider,
                activerVeille = { active ->
                    modele.activerVeille(active)
                    if (active && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        demandeNotification.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
            ),
        )
    }
