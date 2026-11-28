package com.prototipo.view.section2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prototipo.ui.theme.BackgroundColor
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import java.text.SimpleDateFormat
import java.util.*

data class RecomendacionPsicologo(
    val id: String,
    val titulo: String,
    val descripcion: String,
    val categoria: CategoriaRecomendacion,
    val autorPsicologo: String,
    val fechaCreacion: String,
    val isFavorito: Boolean = false
)

enum class CategoriaRecomendacion(val titulo: String, val color: Color, val icono: ImageVector) {
    BIENESTAR("Bienestar", Color(0xFF4CAF50), Icons.Default.Favorite),
    PRODUCTIVIDAD("Productividad", Color(0xFF2196F3), Icons.Default.Person),
    SALUD_MENTAL("Salud Mental", Color(0xFF9C27B0), Icons.Default.Person),
    HABITOS("Hábitos Saludables", Color(0xFFFF9800), Icons.Default.Star)
}


@Composable
fun FormExtrasUser(hazeState: HazeState) {
    val recomendaciones = remember { getSampleRecomendaciones() }

    val fechaActual = remember {
        SimpleDateFormat("EEEE, d MMMM yyyy", Locale("es", "ES"))
            .format(Date())
            .replaceFirstChar { it.uppercase() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .haze(
                hazeState,
                backgroundColor = BackgroundColor,
                tint = BackgroundColor.copy(alpha = .2f),
                blurRadius = 16.dp,
            )
            .background(BackgroundColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            WelcomeSection(fechaActual)
            Spacer(modifier = Modifier.height(24.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "Consejos para hoy",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Text(
                            text = "${recomendaciones.size} recomendaciones disponibles",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }
                    items(recomendaciones) { recomendacion ->
                        RecomendacionCard(recomendacion)
                    }
                    item {
                        Spacer(modifier = Modifier.height(40.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun WelcomeSection(fecha: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.9f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Recomendaciones",
                tint = Color(0xFF8B4513),
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = fecha,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
            Text(
                text = "¡Descubre nuevos consejos para tu bienestar!",
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
fun RecomendacionCard(
    recomendacion: RecomendacionPsicologo
) {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.Top
            ) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = recomendacion.categoria.color.copy(alpha = 0.1f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = recomendacion.categoria.icono,
                            contentDescription = recomendacion.categoria.titulo,
                            tint = recomendacion.categoria.color,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = recomendacion.categoria.titulo,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = recomendacion.categoria.color
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = recomendacion.titulo,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black,
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = recomendacion.descripcion,
                fontSize = 14.sp,
                color = Color.Gray,
                maxLines = 3,
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE0E0E0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Psicólogo",
                            tint = Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = recomendacion.autorPsicologo,
                        fontSize = 12.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

fun getSampleRecomendaciones(): List<RecomendacionPsicologo> {
    return listOf(
        RecomendacionPsicologo(
            id = "1",
            titulo = "5 minutos de meditación matutina",
            descripcion = "Comienza tu día con una breve sesión de meditación para reducir el estrés y mejorar tu concentración. La práctica constante te ayudará a mantener la calma durante todo el día.",
            categoria = CategoriaRecomendacion.BIENESTAR,
            autorPsicologo = "Dra. María García",
            fechaCreacion = "Hoy",
            isFavorito = true
        ),
        RecomendacionPsicologo(
            id = "2",
            titulo = "Técnica Pomodoro para mejor productividad",
            descripcion = "Organiza tu trabajo en intervalos de 25 minutos seguidos de descansos de 5 minutos. Esta técnica mejora la concentración y reduce la fatiga mental.",
            categoria = CategoriaRecomendacion.PRODUCTIVIDAD,
            autorPsicologo = "Dr. Carlos López",
            fechaCreacion = "Hoy",
        ),
        RecomendacionPsicologo(
            id = "3",
            titulo = "Manejo de la ansiedad con respiración",
            descripcion = "Aprende técnicas de respiración profunda para controlar los episodios de ansiedad. La respiración 4-7-8 es especialmente efectiva para calmar el sistema nervioso.",
            categoria = CategoriaRecomendacion.SALUD_MENTAL,
            autorPsicologo = "Dra. Ana Martínez",
            fechaCreacion = "Hoy",
            isFavorito = true
        ),
        RecomendacionPsicologo(
            id = "4",
            titulo = "Rutina de ejercicio para el bienestar mental",
            descripcion = "30 minutos de ejercicio moderado pueden mejorar significativamente tu estado de ánimo y reducir los síntomas de depresión y ansiedad.",
            categoria = CategoriaRecomendacion.HABITOS,
            autorPsicologo = "Dr. Roberto Silva",
            fechaCreacion = "Hoy",
        ),
        RecomendacionPsicologo(
            id = "5",
            titulo = "Gratitud diaria: un hábito transformador",
            descripcion = "Escribir tres cosas por las que te sientes agradecido cada día puede mejorar tu bienestar emocional y cambiar tu perspectiva hacia lo positivo.",
            categoria = CategoriaRecomendacion.BIENESTAR,
            autorPsicologo = "Dra. Laura Fernández",
            fechaCreacion = "Hoy",
        )
    )
}