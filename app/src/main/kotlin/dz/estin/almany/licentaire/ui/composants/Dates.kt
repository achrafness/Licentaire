package dz.estin.almany.licentaire.ui.composants

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** Date et heure courtes, en français comme toute l'interface, dans le fuseau du téléphone. */
fun Instant.enTexte(): String = DateTimeFormatter
    .ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
    .withLocale(Locale.FRENCH)
    .withZone(ZoneId.systemDefault())
    .format(this)
