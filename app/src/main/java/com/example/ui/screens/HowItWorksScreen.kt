package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Web
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.engine.HtmlAnalyzer
import com.example.engine.HtmlToken
import com.example.ui.components.DomTreeView
import com.example.ui.components.HtmlCodeEditor
import com.example.ui.theme.CodeFontFamily

private data class ParserPreset(
    val id: String,
    val label: String,
    val explanation: String,
    val code: String
)

private val parserPresets = listOf(
    ParserPreset(
        id = "clean",
        label = "Kode Rapi",
        explanation = "Setiap tag dikenali bersih sebagai OpenTag, Text, dan CloseTag lalu tersusun jadi Pohon DOM.",
        code = "<html>\n<head>\n  <title>Webku</title>\n</head>\n<body>\n  <h1>Halo</h1>\n</body>\n</html>"
    ),
    ParserPreset(
        id = "space_open",
        label = "< head> (Salah)",
        explanation = "Karena ada spasi setelah '<', parser membatalkan pembacaan tag dan mencetak '< head>' sebagai teks biasa!",
        code = "< head>\n  <title>Webku</title>\n</head>"
    ),
    ParserPreset(
        id = "space_trailing",
        label = "<head > (Spasi)",
        explanation = "Spasi setelah nama tag membuat parser bersiap membaca atribut. Karena kosong, penulisan jadi tidak rapi.",
        code = "<head >\n  <title>Webku</title>\n</head>"
    ),
    ParserPreset(
        id = "quote_broken",
        label = "Lupa Kutip \"",
        explanation = "Tanpa tanda kutip penutup, parser menelan tanda '>' dan kode di belakangnya sebagai isi atribut!",
        code = "<a href=\"https://example.com>Klik</a>"
    )
)

private data class PipelineStage(
    val step: Int,
    val title: String,
    val icon: ImageVector,
    val summary: String,
    val detail: String
)

private val pipelineStages = listOf(
    PipelineStage(
        step = 1,
        title = "Baca Karakter",
        icon = Icons.Filled.Code,
        summary = "Browser membaca file HTML huruf demi huruf dari baris atas ke bawah.",
        detail = "Setiap kali ketemu '<', sistem bersiap membaca instruksi tag. Jika ada spasi tepat setelah '<', seperti '< h1>', mode tag langsung batal!"
    ),
    PipelineStage(
        step = 2,
        title = "Tokenizing",
        icon = Icons.Filled.Dns,
        summary = "Kode dipecah menjadi kepingan bermakna (Token): Tag Pembuka, Atribut, Teks, Tag Penutup.",
        detail = "Di tahap ini, sistem memisahkan nama tag dan atribut memakai spasi. Jika menulis <ahref=\"...\"> tanpa spasi, nama tag dianggap 'ahref' dan gagal!"
    ),
    PipelineStage(
        step = 3,
        title = "Pohon DOM",
        icon = Icons.Filled.AccountTree,
        summary = "Token disusun menjadi struktur pohon induk-anak (Document Object Model).",
        detail = "Tag <html> menjadi akar, lalu bercabang ke <head> (pengaturan) dan <body> (isi layar). Jika lupa menutup tag, cabang pohon bisa tertelan!"
    ),
    PipelineStage(
        step = 4,
        title = "Tampil di Layar",
        icon = Icons.Filled.Web,
        summary = "Browser menggambar elemen di dalam <body> menggunakan aturan gaya dari <head>.",
        detail = "Itulah sebabnya <title> dan <style> di <head> tidak dicetak sebagai paragraf, melainkan mengatur tab dan warna halaman."
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HowItWorksScreen(
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (onBack != null) {
        BackHandler { onBack() }
    }
    var selectedStage by remember { mutableIntStateOf(0) }
    var selectedPresetId by remember { mutableStateOf(parserPresets.first().id) }
    var xrayCode by remember { mutableStateOf(TextFieldValue(parserPresets.first().code)) }

    val analysis = remember(xrayCode.text) { HtmlAnalyzer.analyze(xrayCode.text) }
    val activePreset = parserPresets.find { it.id == selectedPresetId }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (onBack != null) {
                    androidx.compose.material3.IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("how_it_works_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali ke Lab HTML"
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Cara Kerja HTML & Browser",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Pahami bagaimana sistem membaca tag seperti <head>, kenapa spasi & kutip sangat menentukan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 4-Step Pipeline Interactive Explorer
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Alur Sistem Membaca Kode HTML",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        pipelineStages.forEachIndexed { idx, stage ->
                            FilterChip(
                                selected = selectedStage == idx,
                                onClick = { selectedStage = idx },
                                label = { Text("${stage.step}. ${stage.title}") },
                                leadingIcon = {
                                    Icon(stage.icon, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                modifier = Modifier.testTag("pipeline_stage_${stage.step}")
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    val stage = pipelineStages[selectedStage]
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Tahap ${stage.step}: ${stage.title}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = stage.summary,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = stage.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // <head> vs <body> Anatomy Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Fungsi <head> vs <body>",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "<head>",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = CodeFontFamily),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Otak & Identitas Halaman",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Berisi <title> (judul tab), <meta>, dan <style> (warna/font). Tidak muncul langsung di kanvas halaman. Hindari menulis <head > dengan spasi kosong!",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "<body>",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = CodeFontFamily),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Kanvas Tampilan Layar",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Semua yang ingin dilihat pengguna (<h1>, <p>, <img>, <a>, tombol) wajib diletakkan di dalam <body>...</body>.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }

        // Interactive X-Ray Tokenizer & DOM Simulator
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Simulator X-Ray Parser (Coba Ubah!)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Pilih contoh salah vs benar atau ketik sendiri untuk melihat bagaimana parser memecah kodemu:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        parserPresets.forEach { preset ->
                            FilterChip(
                                selected = selectedPresetId == preset.id,
                                onClick = {
                                    selectedPresetId = preset.id
                                    xrayCode = TextFieldValue(preset.code)
                                },
                                label = { Text(preset.label) },
                                modifier = Modifier.testTag("xray_preset_${preset.id}")
                            )
                        }
                    }

                    activePreset?.let { preset ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = preset.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    HtmlCodeEditor(
                        value = xrayCode,
                        onValueChange = { xrayCode = it },
                        issues = analysis.issues,
                        minHeightDp = 140,
                        fillAvailableHeight = false,
                        showQuickBar = false,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "1. Hasil Tokenizing Parser:",
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        analysis.tokens.forEach { token ->
                            TokenBadge(token = token)
                        }
                    }

                    if (analysis.issues.isNotEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = analysis.issues.first().howBrowserReadsIt,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }

                    Text(
                        text = "2. Hasil Pohon DOM:",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        DomTreeView(
                            nodes = analysis.domRoots,
                            scrollable = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TokenBadge(token: HtmlToken) {
    val (label, bg, fg) = when (token) {
        is HtmlToken.Doctype -> Triple(
            "DOCTYPE",
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer
        )
        is HtmlToken.OpenTag -> Triple(
            "Buka <${token.name}>",
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer
        )
        is HtmlToken.CloseTag -> Triple(
            "Tutup </${token.name}>",
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer
        )
        is HtmlToken.Text -> Triple(
            "Teks \"${token.content.take(18)}\"",
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
        is HtmlToken.Comment -> Triple(
            "Komentar",
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
        is HtmlToken.BrokenTag -> Triple(
            "RUSAK: ${token.raw.take(18)}",
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.error
        )
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = CodeFontFamily),
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
