package com.prototipo.ui.components.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prototipo.data.model.UiState
import com.prototipo.data.model.response.AlertItem
import com.prototipo.data.model.response.PredictionResponse
import com.prototipo.data.model.response.SentenceItem
import com.prototipo.ui.components.LoadingComponent
import com.prototipo.ui.components.clearFocusOnTap

@Composable
fun ModalPredictionView(predictionState: UiState<PredictionResponse>, onBack: () -> Unit) {
    var filter by remember { mutableStateOf("Todos") }
    var query by remember { mutableStateOf("") }

    when (val prediction = predictionState) {
        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                Text("Error: ${prediction.message}")
            }
        }

        is UiState.Loading -> {
            LoadingComponent()
        }

        is UiState.Success -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp, 16.dp)
                    .verticalScroll(rememberScrollState())
                    .clearFocusOnTap(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Titulo
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    IconButton(onClick = { onBack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Cerrar",
                            tint = Color.Black,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Análisis de sentimiento",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(8f)
                    )
                    Spacer(Modifier.weight(1f))
                }

                PredominantSentimentCard(prediction.data.analysis.predominant_sentiment)
                DistributionSection(prediction.data.analysis.sentiment_distribution)

                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    color = Color.LightGray,
                    thickness = 1.dp
                )

                FilterRow(filter = filter, onFilterChange = { filter = it })

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Buscar en oraciones") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Análisis de oraciones",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                val filtered = prediction.data.analysis.sentence_analysis.filter { s ->
                    (filter == "Todos" || s.predicted_label.equals(filter, ignoreCase = true)) &&
                            (query.isBlank() || s.sentence.contains(query, ignoreCase = true))
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    items(filtered, key = { it.hashCode() }) { item ->
                        SentenceCard(item)
                    }
                }

                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    color = Color.LightGray,
                    thickness = 1.dp
                )

                Text(
                    "Alertas",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    items(prediction.data.analysis.alerts, key = { it.hashCode() }) { alert ->
                        AlertCard(alert)
                    }
                }
                Spacer(Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun PredominantSentimentCard(label: String) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Sentimiento predominante", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                AssistChip(
                    onClick = {},
                    label = {
                        Text(label)
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = when (label.lowercase()) {
                                "positivo" -> Icons.Default.CheckCircle
                                "negativo" -> Icons.Default.Warning
                                else -> Icons.Default.Info
                            },
                            contentDescription = null
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = labelColor(label).copy(alpha = 0.15f),
                        labelColor = labelColor(label)
                    )
                )
            }
        }
    }
}

@Composable
fun DistributionSection(dist: Map<String, Int>) {
    val total = dist.values.sum().coerceAtLeast(1)
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Distribución de sentimientos", style = MaterialTheme.typography.titleSmall)
            // Barra apilada (100%)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.small
                    )
            ) {
                var start = 0f
                dist.entries.sortedBy { it.key }.forEach { (k, v) ->
                    val fraction = (v.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction)
                            .background(labelColor(k))
                            .align(Alignment.CenterStart)
                    )
                    start += fraction
                }
            }
            // Lista detallada
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                dist.forEach { (k, v) ->
                    val pct = (v * 100f / total)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(10.dp)
                                    .background(
                                        labelColor(k),
                                        shape = MaterialTheme.shapes.extraSmall
                                    )
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(k)
                        }
                        Text(String.format("%d (%.1f%%)", v, pct))
                    }
                }
            }
        }
    }
}

@Composable
fun FilterRow(filter: String, onFilterChange: (String) -> Unit) {
    val options = listOf("Todos", "Positivo", "Neutro/Ambivalente", "Negativo")
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(options) { opt ->
            FilterChip(
                selected = filter == opt,
                onClick = { onFilterChange(opt) },
                label = { Text(opt) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = labelColor(opt).copy(alpha = 0.15f),
                    selectedLabelColor = labelColor(opt)
                )
            )
        }
    }
}

@Composable
fun SentenceCard(item: SentenceItem) {
    ElevatedCard(modifier = Modifier
        .width(250.dp)
        .height(200.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = item.sentence,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis
            )
            AssistChip(
                modifier = Modifier.border(0.dp, Color.Transparent),
                onClick = {},
                label = { Text(item.predicted_label) },
                leadingIcon = {
                    Icon(
                        imageVector = when (item.predicted_label.lowercase()) {
                            "positivo" -> Icons.Default.CheckCircle
                            "negativo" -> Icons.Default.Warning
                            else -> Icons.Default.Info
                        },
                        contentDescription = null,
                        tint = labelColor(item.predicted_label)
                    )
                },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = labelColor(item.predicted_label).copy(alpha = 0.15f),
                    labelColor = labelColor(item.predicted_label)
                )
            )
            val pct = (item.score * 100).coerceIn(0.0, 100.0)

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = String.format("Confianza: %.1f%%", pct),
                    style = TextStyle(
                        fontSize = 12.5.sp,
                        color = Color.Gray
                    ),
                )
                LinearProgressIndicator(
                    progress = { (pct / 100.0).toFloat() },
                    modifier = Modifier
                        .width(160.dp)
                        .height(6.dp)
                )
            }
        }
    }
}

@Composable
fun AlertCard(alert: AlertItem) {
    ElevatedCard(modifier = Modifier
        .width(350.dp)
        .height(250.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    alert.type,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(alert.description)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    alert.context_sentence_1,
                    modifier = Modifier.weight(1f),
                    maxLines = 7,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall
                )
                Icon(Icons.Default.ArrowBack, contentDescription = null)
                Text(
                    alert.context_sentence_2,
                    modifier = Modifier.weight(1f),
                    maxLines = 7,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

fun labelColor(label: String): Color = when (label.lowercase()) {
    "positivo" -> PositiveColor
    "negativo" -> NegativeColor
    "Neutro/Ambivalente" -> All
    else -> NeutralColor
}
val PositiveColor = Color(0xFF43A047)
val All = Color(0xFF1E88E5)
val NeutralColor = Color(0xFF9E9E9E)
val NegativeColor = Color(0xFFE53935)