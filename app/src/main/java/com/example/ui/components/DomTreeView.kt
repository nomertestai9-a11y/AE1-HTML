package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.DomNode
import com.example.ui.theme.CodeFontFamily

@Composable
fun DomTreeView(
    nodes: List<DomNode>,
    modifier: Modifier = Modifier,
    scrollable: Boolean = true
) {
    if (nodes.isEmpty()) {
        Box(
            modifier = modifier.padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Belum ada pohon elemen DOM. Tulis tag HTML seperti <h1>Halo</h1> untuk melihat cara browser menyusun strukturnya.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        val columnModifier = if (scrollable) {
            modifier
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        } else {
            modifier.padding(12.dp)
        }
        Column(
            modifier = columnModifier,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Struktur Pohon DOM (Hasil Baca Browser):",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(2.dp))
            nodes.forEach { node ->
                DomNodeRow(node = node, depth = 0)
            }
        }
    }
}

@Composable
private fun DomNodeRow(
    node: DomNode,
    depth: Int
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = (depth * 14).dp)
        ) {
            if (depth > 0) {
                Box(
                    modifier = Modifier
                        .width(10.dp)
                        .height(2.dp)
                        .background(MaterialTheme.colorScheme.outline)
                )
                Spacer(Modifier.width(4.dp))
            }
            Surface(
                color = if (node.hasError) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "<${node.tagName}>",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = CodeFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (node.hasError) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    },
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            if (node.attrsSummary.isNotBlank()) {
                Spacer(Modifier.width(6.dp))
                Text(
                    text = node.attrsSummary,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = CodeFontFamily),
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }

            if (node.textPreview.isNotBlank()) {
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "\"${node.textPreview}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }
        }

        if (node.children.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                node.children.forEach { child ->
                    DomNodeRow(node = child, depth = depth + 1)
                }
            }
        }
    }
}
