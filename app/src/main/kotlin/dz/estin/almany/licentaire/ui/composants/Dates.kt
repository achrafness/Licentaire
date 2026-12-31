package dz.estin.almany.licentaire.ui.composants

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dz.estin.almany.licentaire.R
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** Date dans la langue des textes affichés, qui n'est pas toujours celle du téléphone. */
@Composable
fun Instant.enTexte(): String = enTexte(Locale.forLanguageTag(stringResource(R.string.langue_des_textes)))

/** Date et heure courtes, dans le fuseau du téléphone. */
internal fun Instant.enTexte(langue: Locale): String = DateTimeFormatter
    .ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
    .withLocale(langue)
    .withZone(ZoneId.systemDefault())
    .format(this)
