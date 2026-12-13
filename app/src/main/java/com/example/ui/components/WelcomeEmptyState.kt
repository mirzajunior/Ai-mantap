package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ai.CreationMode

data class StarterPrompt(
    val title: String,
    val subtitle: String,
    val prompt: String,
    val mode: CreationMode,
    val icon: ImageVector,
    val tag: String
)

private val STARTER_PROMPTS = listOf(
    StarterPrompt(
        title = "Space Shooter Neon",
        subtitle = "Game arcade pesawat luar angkasa, boss wave, partikel ledakan & synth",
        prompt = "Buatkan game Space Shooter Neon yang seru! Ada pesawat yang bisa digeser pakai sentuhan jari, tembakan otomatis + tombol bom spesial, musuh bergelombang dengan boss, efek partikel ledakan, screen shake, skor & combo, dan suara Web Audio.",
        mode = CreationMode.GAME,
        icon = Icons.Rounded.RocketLaunch,
        tag = "starter_space_shooter"
    ),
    StarterPrompt(
        title = "Purwarupa App Kasir & Kode APK",
        subtitle = "Simulasi Android Material 3 interaktif + Kotlin Compose siap APK",
        prompt = "Buatkan purwarupa Aplikasi Kasir UMKM Material 3 yang interaktif (katalog produk, keranjang belanja, hitung kembalian, riwayat transaksi) lengkap dengan kode Kotlin Jetpack Compose MainActivity.kt untuk di-build menjadi APK.",
        mode = CreationMode.ANDROID_APK,
        icon = Icons.Rounded.Android,
        tag = "starter_android_apk"
    ),
    StarterPrompt(
        title = "Synthesizer Piano & Drum Pad",
        subtitle = "Mini app studio musik Web Audio dengan tuts sentuh & beat pad",
        prompt = "Buatkan Mini App Synthesizer Piano & Drum Pad! Ada 1 oktaf tuts piano yang bisa dimainkan dengan sentuhan jari + 4 pad drum (Kick, Snare, Hi-Hat, Clap), pilihan gelombang suara, dan efek echo menggunakan Web Audio API.",
        mode = CreationMode.UI,
        icon = Icons.Rounded.MusicNote,
        tag = "starter_synth_piano"
    ),
    StarterPrompt(
        title = "Galaksi Partikel Sentuh",
        subtitle = "Animasi 60fps ratusan bintang yang bereaksi terhadap gravitasi jari",
        prompt = "Buatkan animasi interaktif Galaksi Partikel dengan ratusan titik cahaya warna-warni yang mengorbit mulus. Saat jari menyentuh atau menggeser layar, partikel tertarik seperti lubang hitam dan meledak saat dilepas, lengkap dengan tombol ganti mode warna.",
        mode = CreationMode.ANIMATION,
        icon = Icons.Rounded.AutoAwesome,
        tag = "starter_galaxy_particles"
    ),
    StarterPrompt(
        title = "Mind Map Proyek Interaktif",
        subtitle = "Diagram SVG bercabang dengan node detail & tambah ide baru",
        prompt = "Buatkan Diagram Mind Map Interaktif bertema Perencanaan Proyek Aplikasi! Tampilkan node pusat dan cabang-cabangnya dalam kanvas SVG/HTML rapi; saat node diketuk, tampilkan panel detail/catatan dan tombol tambah cabang baru.",
        mode = CreationMode.DIAGRAM,
        icon = Icons.Rounded.AccountTree,
        tag = "starter_mind_map"
    )
)

@Composable
fun WelcomeEmptyState(
    onSelectStarter: (prompt: String, mode: CreationMode) -> Unit,
    onOpenTemplates: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(136.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_studio_banner_1797136486193),
                        contentDescription = "Ilustrasi Karya AI Studio",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                ClaudeSparkMark(size = 36.dp)

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.welcome_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Buat Game, Animasi 60fps, Mini App, Diagram, hingga Purwarupa App & APK — atau lampirkan sketsa/foto!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = stringResource(R.string.tagline_free),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                FilledTonalButton(
                    onClick = onOpenTemplates,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_templates_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DashboardCustomize,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Jelajahi Katalog Ide (16+ Template & APK)")
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Coba langsung dengan 1 ketukan",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    STARTER_PROMPTS.forEach { starter ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectStarter(starter.prompt, starter.mode) }
                                .testTag(starter.tag),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = starter.icon,
                                        contentDescription = starter.title,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(9.dp)
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = starter.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = starter.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
