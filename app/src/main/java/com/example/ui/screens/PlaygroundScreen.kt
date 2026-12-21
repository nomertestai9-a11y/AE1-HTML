package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LearningContent
import com.example.engine.HtmlAnalysisResult
import com.example.engine.HtmlIssue
import com.example.ui.components.DiagnosticsList
import com.example.ui.components.HtmlCodeEditor
import com.example.ui.components.HtmlWebViewPreview

enum class PlaygroundLayoutMode(val label: String) {
    SPLIT("Split"),
    CODE_ONLY("Kode"),
    PREVIEW_ONLY("Preview")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaygroundScreen(
    code: TextFieldValue,
    analysis: HtmlAnalysisResult,
    bannerMessage: String?,
    onCodeChange: (TextFieldValue) -> Unit,
    onApplySingleFix: (HtmlIssue) -> Unit,
    onApplyAllFixes: () -> Unit,
    onLoadTemplate: (String, String) -> Unit,
    onDismissBanner: () -> Unit,
    onOpenHowItWorks: () -> Unit = {},
    onOpenPitfalls: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var layoutMode by remember { mutableStateOf(PlaygroundLayoutMode.SPLIT) }
    var showDiagnosticsSheet by remember { mutableStateOf(false) }
    var showTemplatesSheet by remember { mutableStateOf(false) }
    val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Header & Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Lab HTML",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Tulis kode & lihat preview langsung",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { showTemplatesSheet = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("template_picker_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.FolderOpen,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Contoh", style = MaterialTheme.typography.labelMedium)
                }

                val hasIssues = analysis.issues.isNotEmpty()
                Surface(
                    color = if (hasIssues) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .clickable { showDiagnosticsSheet = true }
                        .testTag("open_diagnostics_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (hasIssues) Icons.Filled.BugReport else Icons.Filled.CheckCircle,
                            contentDescription = "Periksa kode",
                            tint = if (hasIssues) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.secondary
                            },
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (hasIssues) "${analysis.issues.size} Cek" else "Rapi",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (hasIssues) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            }
                        )
                    }
                }
            }
        }

        // View Mode Switcher + Quick Auto-fix pill + Cara Kerja & Jebakan shortcuts
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PlaygroundLayoutMode.entries.forEach { mode ->
                FilterChip(
                    selected = layoutMode == mode,
                    onClick = { layoutMode = mode },
                    label = { Text(mode.label, style = MaterialTheme.typography.labelMedium) },
                    leadingIcon = {
                        val icon = when (mode) {
                            PlaygroundLayoutMode.SPLIT -> Icons.Filled.Code
                            PlaygroundLayoutMode.CODE_ONLY -> Icons.Filled.Code
                            PlaygroundLayoutMode.PREVIEW_ONLY -> Icons.Filled.Visibility
                        }
                        Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp))
                    },
                    modifier = Modifier.testTag("layout_mode_${mode.name.lowercase()}")
                )
            }

            if (analysis.fixableCount > 0) {
                AssistChip(
                    onClick = onApplyAllFixes,
                    label = { Text("Perbaiki (${analysis.fixableCount})") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.AutoFixHigh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.testTag("quick_fix_all_chip")
                )
            }

            AssistChip(
                onClick = onOpenHowItWorks,
                label = { Text("Cara Kerja") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Memory,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                modifier = Modifier.testTag("lab_open_how_it_works_chip")
            )

            AssistChip(
                onClick = onOpenPitfalls,
                label = { Text("Jebakan") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.ReportProblem,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                modifier = Modifier.testTag("lab_open_pitfalls_chip")
            )
        }

        // Banner confirmation when auto-fix or template loaded
        AnimatedVisibility(visible = bannerMessage != null) {
            bannerMessage?.let { msg ->
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onDismissBanner) {
                            Text("Tutup")
                        }
                    }
                }
            }
        }

        // Inline Top Issue Strip (gives instant feedback right above/between panes)
        val topIssue = analysis.issues.firstOrNull()
        AnimatedVisibility(visible = topIssue != null) {
            topIssue?.let { issue ->
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDiagnosticsSheet = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Baris ${issue.line}: ${issue.title}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!isImeVisible) {
                                Text(
                                    text = "Ketuk untuk penjelasan & koreksi (${analysis.issues.size} temuan)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                        if (issue.canAutoFix) {
                            Spacer(Modifier.width(6.dp))
                            Button(
                                onClick = { onApplySingleFix(issue) },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("inline_fix_button")
                            ) {
                                Text("Perbaiki", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        // Adaptive Editor + Preview Workspace
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val isWide = maxWidth >= 640.dp

            when (layoutMode) {
                PlaygroundLayoutMode.CODE_ONLY -> {
                    HtmlCodeEditor(
                        value = code,
                        onValueChange = onCodeChange,
                        issues = analysis.issues,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                PlaygroundLayoutMode.PREVIEW_ONLY -> {
                    HtmlWebViewPreview(
                        htmlCode = code.text,
                        analysisResult = analysis,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                PlaygroundLayoutMode.SPLIT -> {
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HtmlCodeEditor(
                                value = code,
                                onValueChange = onCodeChange,
                                issues = analysis.issues,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                            )
                            HtmlWebViewPreview(
                                htmlCode = code.text,
                                analysisResult = analysis,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HtmlCodeEditor(
                                value = code,
                                onValueChange = onCodeChange,
                                issues = analysis.issues,
                                minHeightDp = 150,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(if (isImeVisible) 1.65f else 1.05f)
                            )
                            HtmlWebViewPreview(
                                htmlCode = code.text,
                                analysisResult = analysis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(if (isImeVisible) 0.55f else 0.95f)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDiagnosticsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showDiagnosticsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Pemeriksa & Koreksi Kode HTML",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Lihat apa yang salah, bagaimana sistem membacanya, dan perbaiki langsung.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                DiagnosticsList(
                    analysis = analysis,
                    onApplySingleFix = onApplySingleFix,
                    onApplyAllFixes = onApplyAllFixes
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showTemplatesSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTemplatesSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Pilih Contoh & Latihan Kode",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Coba muat template rapi atau pilih 'Kode Rusak' untuk melatih pemeriksa kode otomatis.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LearningContent.playgroundTemplates.forEach { tpl ->
                    Card(
                        onClick = {
                            onLoadTemplate(tpl.code, tpl.title)
                            showTemplatesSheet = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (tpl.isBrokenDemo) {
                                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("template_item_${tpl.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = tpl.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tpl.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
