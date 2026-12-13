package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Grid4x4
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ai.CreationMode
import com.example.util.ArtifactExportHelper

data class CreativeTemplate(
    val id: String,
    val title: String,
    val description: String,
    val prompt: String,
    val mode: CreationMode,
    val categoryLabel: String,
    val icon: ImageVector
)

private val CREATIVE_TEMPLATES = listOf(
    // GAME
    CreativeTemplate(
        id = "space_shooter",
        title = "Space Shooter Neon",
        description = "Pesawat luar angkasa, boss wave, laser & suara synth retro",
        prompt = "Buatkan game Space Shooter Neon yang seru! Ada pesawat yang bisa digeser pakai sentuhan jari, tembakan otomatis + tombol bom spesial, musuh bergelombang dengan boss, efek partikel ledakan, screen shake, skor & combo, dan suara Web Audio.",
        mode = CreationMode.GAME,
        categoryLabel = "Game",
        icon = Icons.Rounded.RocketLaunch
    ),
    CreativeTemplate(
        id = "platformer_pixel",
        title = "Platformer Pixel Lompat",
        description = "Lompat rintangan, koin bercahaya, double jump & level progresif",
        prompt = "Buatkan game Platformer Pixel Lompat responsif untuk layar HP! Ada tombol virtual kiri, kanan, dan lompat (mendukung double jump), koin untuk dikumpulkan, musuh patroli, rintangan duri, partikel debu saat mendarat, dan beberapa stage.",
        mode = CreationMode.GAME,
        categoryLabel = "Game",
        icon = Icons.Rounded.SportsEsports
    ),
    CreativeTemplate(
        id = "puzzle_2048",
        title = "Puzzle 2048 Glow",
        description = "Geser ubin angka bercahaya dengan animasi mulus & skor terbaik",
        prompt = "Buatkan game Puzzle 2048 Neon Glow yang mendukung swipe jari di layar sentuh dan tombol panah, animasi penggabungan angka yang halus, tombol Undo 1 langkah, suara klik lembut Web Audio, dan penyimpanan high score di localStorage.",
        mode = CreationMode.GAME,
        categoryLabel = "Game",
        icon = Icons.Rounded.Grid4x4
    ),
    CreativeTemplate(
        id = "brick_breaker",
        title = "Brick Breaker Pro",
        description = "Pecahkan blok neon dengan power-up multi-bola & paddle lebar",
        prompt = "Buatkan game Brick Breaker Neon modern dengan kontrol geser paddle di layar sentuh, power-up multi-ball dan paddle lebar, efek percikan warna saat blok hancur, level berlanjut, dan suara pantulan retro.",
        mode = CreationMode.GAME,
        categoryLabel = "Game",
        icon = Icons.Rounded.SportsEsports
    ),
    // ANIMASI
    CreativeTemplate(
        id = "galaksi_partikel",
        title = "Galaksi Partikel Gravitasi",
        description = "Ratusan bintang bercahaya bereaksi pada tarikan gravitasi jari",
        prompt = "Buatkan animasi interaktif Galaksi Partikel dengan ratusan titik cahaya warna-warni yang mengorbit mulus. Saat jari menyentuh atau menggeser layar, partikel tertarik seperti lubang hitam dan meledak saat dilepas, lengkap dengan tombol ganti palet warna.",
        mode = CreationMode.ANIMATION,
        categoryLabel = "Animasi",
        icon = Icons.Rounded.AutoAwesome
    ),
    CreativeTemplate(
        id = "kembang_api_air",
        title = "Kembang Api & Fisika Air",
        description = "Ketuk layar untuk meluncurkan kembang api dengan pantulan air",
        prompt = "Buatkan animasi malam berombak dengan simulasi riak cahaya di permukaan air, plus setiap kali layar diketuk akan meluncurkan kembang api berwarna hangat dengan gravitasi partikel dan percikan lembut.",
        mode = CreationMode.ANIMATION,
        categoryLabel = "Animasi",
        icon = Icons.Rounded.Waves
    ),
    CreativeTemplate(
        id = "tata_surya",
        title = "Tata Surya Interaktif",
        description = "Orbit planet realistis, info tiap planet & kontrol kecepatan waktu",
        prompt = "Buatkan simulasi Tata Surya interaktif 60fps lengkap dengan matahari bersinar, lintasan orbit elips planet, slider pengatur kecepatan waktu, dan kartu informasi singkat saat pengguna mengetuk planet mana pun.",
        mode = CreationMode.ANIMATION,
        categoryLabel = "Animasi",
        icon = Icons.Rounded.Public
    ),
    CreativeTemplate(
        id = "audio_visualizer",
        title = "Visualizer Audio Gelombang",
        description = "Spektrum gelombang neon & generator beat synth interaktif",
        prompt = "Buatkan animasi Visualizer Audio Gelombang Neon 60fps dengan synthesizer loop internal (tombol Play Beat / Ganti Pola Nada) sehingga gelombang spektrum melingkar menari mengikuti irama musik Web Audio secara real-time.",
        mode = CreationMode.ANIMATION,
        categoryLabel = "Animasi",
        icon = Icons.Rounded.MusicNote
    ),
    // MINI APP
    CreativeTemplate(
        id = "synth_piano",
        title = "Synthesizer Piano & Drum Pad",
        description = "Tuts piano polifonik + drum pad Web Audio tanpa delay",
        prompt = "Buatkan Mini App Synthesizer Piano & Drum Pad! Ada 1 oktaf tuts piano yang bisa dimainkan dengan sentuhan jari + 4 pad drum (Kick, Snare, Hi-Hat, Clap), pilihan gelombang suara (Sine/Saw/Square), dan efek echo menggunakan Web Audio API.",
        mode = CreationMode.UI,
        categoryLabel = "Mini App",
        icon = Icons.Rounded.MusicNote
    ),
    CreativeTemplate(
        id = "pixel_art_studio",
        title = "Kanvas Pixel Art + Ekspor PNG",
        description = "Editor piksel 16x16 dengan palet warna, penghapus & unduh PNG",
        prompt = "Buatkan Mini App Kanvas Pixel Art 16x16 untuk HP! Lengkap dengan pilihan warna palet estetis, alat kuas, penghapus, fill bucket, tombol Undo/Clear, dan tombol Download Gambar PNG langsung dari canvas.",
        mode = CreationMode.UI,
        categoryLabel = "Mini App",
        icon = Icons.Rounded.Brush
    ),
    CreativeTemplate(
        id = "kalkulator_grafik",
        title = "Kalkulator Grafik Ilmiah",
        description = "Plot kurva matematika sin, cos, kuadrat dengan zoom & nilai titik",
        prompt = "Buatkan Mini App Kalkulator Grafik Ilmiah yang elegan! Pengguna bisa mengetik rumus seperti sin(x), x^2 - 4, atau cos(x)*2 (beserta tombol cepat fungsi), lalu melihat grafik koordinat interaktif yang bisa digeser/di-zoom.",
        mode = CreationMode.UI,
        categoryLabel = "Mini App",
        icon = Icons.Rounded.Calculate
    ),
    CreativeTemplate(
        id = "pomodoro_timer",
        title = "Pomodoro Focus Timer",
        description = "Timer fokus 25 menit dengan ring animasi, daftar tugas & alarm",
        prompt = "Buatkan Mini App Pomodoro Focus Timer bergaya editorial hangat! Ada timer melingkar animasi 25/5 menit, daftar tugas singkat yang tersimpan di localStorage, tombol Start/Pause/Reset, dan suara lonceng lembut saat waktu habis.",
        mode = CreationMode.UI,
        categoryLabel = "Mini App",
        icon = Icons.Rounded.Timer
    ),
    // DIAGRAM & SLIDE
    CreativeTemplate(
        id = "mindmap_interaktif",
        title = "Mind Map Proyek Interaktif",
        description = "Peta konsep bercabang dengan node yang dapat diketuk & diedit",
        prompt = "Buatkan Diagram Mind Map Interaktif bertema Perencanaan Proyek Aplikasi! Tampilkan node pusat dan cabang-cabangnya dalam kanvas SVG/HTML rapi; saat node diketuk, tampilkan panel detail/catatan dan tombol tambah cabang baru.",
        mode = CreationMode.DIAGRAM,
        categoryLabel = "Diagram",
        icon = Icons.Rounded.AccountTree
    ),
    CreativeTemplate(
        id = "slide_startup",
        title = "Slide Presentasi Startup",
        description = "Dek 6 slide profesional dengan transisi halus & indikator progres",
        prompt = "Buatkan Dek Slide Presentasi Startup Teknologi berisi 6 slide interaktif (Cover, Masalah, Solusi, Fitur Utama, Model Pertumbuhan, Penutup) lengkap dengan animasi transisi mulus, tombol Next/Prev, dan swipe sentuh.",
        mode = CreationMode.DIAGRAM,
        categoryLabel = "Diagram",
        icon = Icons.Rounded.Slideshow
    ),
    // APP & APK
    CreativeTemplate(
        id = "app_kasir_umkm",
        title = "Purwarupa App Kasir UMKM",
        description = "Simulasi Android Material 3 + kode Kotlin Jetpack Compose siap APK",
        prompt = "Buatkan purwarupa Aplikasi Kasir UMKM Material 3 yang interaktif (katalog produk, keranjang belanja, hitung kembalian, riwayat transaksi) lengkap dengan kode Kotlin Jetpack Compose MainActivity.kt untuk di-build menjadi APK.",
        mode = CreationMode.ANDROID_APK,
        categoryLabel = "App & APK",
        icon = Icons.Rounded.Android
    ),
    CreativeTemplate(
        id = "app_habit_tracker",
        title = "Pelacak Kebiasaan Material 3",
        description = "Simulasi checklist harian & streak + kode Kotlin Compose siap APK",
        prompt = "Buatkan purwarupa Aplikasi Pelacak Kebiasaan (Habit Tracker) Material 3 dengan checklist harian, grafik progres mingguan, dan tambah kebiasaan baru, lengkap dengan kode Kotlin Jetpack Compose MainActivity.kt siap build APK.",
        mode = CreationMode.ANDROID_APK,
        categoryLabel = "App & APK",
        icon = Icons.Rounded.Apps
    )
)

private val TEMPLATE_CATEGORIES = listOf("Semua", "Game", "Animasi", "Mini App", "Diagram", "App & APK")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateCatalogSheet(
    onDismiss: () -> Unit,
    onSelectTemplate: (prompt: String, mode: CreationMode) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCategory by remember { mutableStateOf("Semua") }

    val filtered = remember(selectedCategory) {
        if (selectedCategory == "Semua") {
            CREATIVE_TEMPLATES
        } else {
            CREATIVE_TEMPLATES.filter { it.categoryLabel == selectedCategory }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Katalog Ide & Template",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "16 purwarupa instan siap pakai & dimodifikasi gratis",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_templates_sheet_button")
                ) {
                    Icon(imageVector = Icons.Rounded.Close, contentDescription = "Tutup")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(TEMPLATE_CATEGORIES) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) },
                        modifier = Modifier.testTag("template_cat_${category.lowercase().replace(" ", "_")}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(filtered, key = { it.id }) { item ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onSelectTemplate(item.prompt, item.mode)
                                onDismiss()
                            }
                            .testTag("template_item_${item.id}"),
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
                                modifier = Modifier.size(42.dp)
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(9.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = item.categoryLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = item.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (selectedCategory == "Semua" || selectedCategory == "App & APK") {
                    item(key = "apk_workflow_helper_card") {
                        ApkWorkflowQuickCard(context = context)
                    }
                }
            }
        }
    }
}

@Composable
private fun ApkWorkflowQuickCard(context: Context) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Alat Build APK dari HP (GitHub Actions)",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Salin atau bagikan file workflow .github/workflows/build-apk.yml agar proyek Android buatan MirzzAiCode otomatis menjadi APK di GitHub.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(
                            ClipData.newPlainText(
                                "build-apk.yml",
                                ArtifactExportHelper.GITHUB_APK_WORKFLOW_TEMPLATE
                            )
                        )
                        Toast.makeText(context, "Workflow APK disalin ke clipboard.", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("copy_apk_workflow_template_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Salin YAML")
                }

                OutlinedButton(
                    onClick = {
                        ArtifactExportHelper.shareArtifactFile(
                            context = context,
                            title = "build-apk",
                            content = ArtifactExportHelper.GITHUB_APK_WORKFLOW_TEMPLATE,
                            extension = "yml",
                            mimeType = "text/yaml"
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("share_apk_workflow_template_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Bagikan .yml")
                }
            }
        }
    }
}
