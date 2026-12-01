package com.tempusrevolve.app

import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class ArchivePhoto(
    @DrawableRes val image: Int,
    @StringRes val description: Int,
    @StringRes val credit: Int,
    val source: String
)

private val TheatrePhotos = listOf(
    ArchivePhoto(
        R.drawable.theatre_archive_courtyard,
        R.string.photo_courtyard_description, R.string.photo_courtyard_credit,
        "https://archive.neusatz.cc/i/02c24dec280f/"
    ),
    ArchivePhoto(
        R.drawable.theatre_archive_entrance,
        R.string.photo_entrance_description, R.string.photo_entrance_credit,
        "https://archive.neusatz.cc/i/ce81d81d49ac/"
    )
)

private val TheatreSources = listOf(
    R.string.source_encyclopedia to "https://snp.org.rs/enciklopedija/?p=17788",
    R.string.source_facade to "https://archive.neusatz.cc/i/ac195f71abc9/",
    R.string.source_research to "https://erasedmemory.home.blog/projekat-izbrisano-pamcenje/objekti/pozoriste-dunderskih/"
)

@Composable
internal fun TheatreCard(onOpenAr: () -> Unit, onReport: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val openSource: (String) -> Unit = { url ->
        try {
            uriHandler.openUri(url)
        } catch (_: IllegalArgumentException) {
            Toast.makeText(context, R.string.source_unavailable, Toast.LENGTH_SHORT).show()
        }
    }
    Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
        Text(
            text = stringResource(R.string.app_name),
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )
        HorizontalDivider()
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                stringResource(R.string.theatre_place),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge
            )
            Text(
                stringResource(R.string.theatre_name),
                style = MaterialTheme.typography.displaySmall.copy(fontFamily = FontFamily.Serif, lineHeight = 40.sp)
            )
            TheatrePhotoGallery(openSource)
            Text(stringResource(R.string.theatre_history), style = MaterialTheme.typography.bodyLarge)
            Surface(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f), shape = MaterialTheme.shapes.medium) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.model_title), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.model_notes), style = MaterialTheme.typography.bodyMedium)
                }
            }
            Column(Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.sources_title), style = MaterialTheme.typography.titleLarge)
                TheatreSources.forEach { (label, url) ->
                    Row(
                        Modifier.fillMaxWidth().clickable { openSource(url) }.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringResource(label), Modifier.weight(1f), color = MaterialTheme.colorScheme.primary)
                        Text("↗", color = MaterialTheme.colorScheme.primary)
                    }
                    HorizontalDivider()
                }
            }
            TextButton(onClick = onReport) { Text(stringResource(R.string.ar_report)) }
        }
        HorizontalDivider()
        Button(onClick = onOpenAr, modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 10.dp)) {
            Text(stringResource(R.string.open_ar), Modifier.padding(vertical = 4.dp))
        }
    }
}

@Composable
private fun TheatrePhotoGallery(openSource: (String) -> Unit) {
    val pager = rememberPagerState { TheatrePhotos.size }
    val selected = TheatrePhotos[pager.settledPage]
    Column(Modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pager,
            modifier = Modifier.fillMaxWidth().aspectRatio(1.62f)
                .clip(MaterialTheme.shapes.large).background(MaterialTheme.colorScheme.onSurface)
        ) { page ->
            val photo = TheatrePhotos[page]
            Image(
                painter = painterResource(photo.image),
                contentDescription = stringResource(photo.description),
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
        TextButton(onClick = { openSource(selected.source) }) {
            Text(stringResource(selected.credit))
        }
    }
}
