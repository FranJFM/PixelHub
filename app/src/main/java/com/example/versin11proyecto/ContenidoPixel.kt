package com.example.versin11proyecto

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.versin11proyecto.modelo.Juego
import com.example.versin11proyecto.modelo.JuegoComun
import com.example.versin11proyecto.ui.theme.colorDeEstado

@Composable
internal fun IconoPixel(tipo: String, descripcion: String? = null) {
    val color = LocalContentColor.current
    val modifier = Modifier.size(24.dp).then(if (descripcion != null) Modifier.semantics { contentDescription = descripcion } else Modifier)
    Canvas(modifier) {
        val u = size.width / 24f
        fun linea(x1: Float, y1: Float, x2: Float, y2: Float) {
            drawLine(color, Offset(x1*u, y1*u), Offset(x2*u, y2*u), 2*u, StrokeCap.Round)
        }
        when (tipo) {
            "menu" -> { linea(3f,6f,21f,6f); linea(3f,12f,21f,12f); linea(3f,18f,21f,18f) }
            "atras" -> { linea(20f,12f,4f,12f); linea(4f,12f,11f,5f); linea(4f,12f,11f,19f) }
            "mas" -> { linea(12f,4f,12f,20f); linea(4f,12f,20f,12f) }
            "opciones" -> for (y in listOf(5f,12f,19f)) drawCircle(color, 1.7f*u, Offset(12*u,y*u))
            "inicio" -> { linea(3f,11f,12f,3f); linea(12f,3f,21f,11f); linea(6f,9f,6f,21f); linea(18f,9f,18f,21f); linea(6f,21f,18f,21f); linea(10f,21f,10f,15f); linea(14f,21f,14f,15f); linea(10f,15f,14f,15f) }
            "lista" -> for (y in listOf(5f,12f,19f)) { drawCircle(color,1.4f*u,Offset(4*u,y*u)); linea(8f,y,21f,y) }
            "comunes" -> for (x in listOf(4f, 14f)) for (y in listOf(4f, 14f)) {
                linea(x,y,x+6,y); linea(x+6,y,x+6,y+6)
                linea(x+6,y+6,x,y+6); linea(x,y+6,x,y)
            }
            "editar" -> { linea(4f,20f,5f,14f); linea(5f,14f,17f,2f); linea(17f,2f,22f,7f); linea(22f,7f,10f,19f); linea(10f,19f,4f,20f); linea(14f,5f,19f,10f) }
            "salir" -> { linea(11f,3f,4f,3f); linea(4f,3f,4f,21f); linea(4f,21f,11f,21f); linea(9f,12f,21f,12f); linea(16f,7f,21f,12f); linea(21f,12f,16f,17f) }
        }
    }
}

@Composable
private fun Modifier.fondoPixel(): Modifier = background(
    Brush.verticalGradient(listOf(MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.colorScheme.background))
)

@Composable
internal fun AvatarPixel(nombre: String, grande: Boolean = false) {
    Box(Modifier.size(if (grande) 96.dp else 56.dp).background(
        Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)),
        RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
        Text(nombre.take(1).uppercase().ifBlank { "P" }, color = Color(0xFF15102B),
            style = if (grande) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.titleLarge)
    }
}

@Composable
internal fun InicioPixel(correo: String, juegos: List<Juego>, onVerJuegos: () -> Unit, onAgregar: () -> Unit) {
    Column(Modifier.fillMaxSize().fondoPixel().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        AvatarPixel("PixelHub", true)
        Text("Bienvenido a PixelHub", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
        Text("Sesión: $correo", style = MaterialTheme.typography.bodySmall)
        Text("Organiza tu colección de videojuegos y lleva un seguimiento de tus partidas.")
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Tu colección", style = MaterialTheme.typography.titleLarge)
                Text("Total de juegos: ${juegos.size}")
                listOf("Pendiente", "Jugando", "Terminado").forEach { estado ->
                    Text("$estado: ${juegos.count { it.estado == estado }}", color = colorDeEstado(estado))
                }
            }
        }
        Button(onClick = onVerJuegos, modifier = Modifier.fillMaxWidth()) { Text("Ver mis juegos") }
        OutlinedButton(onClick = onAgregar, modifier = Modifier.fillMaxWidth()) { Text("Añadir juego") }
    }
}

@Composable
internal fun ListaPixel(juegos: List<Juego>, onJuegoClick: (Int) -> Unit) {
    var busqueda by rememberSaveable { mutableStateOf("") }
    val filtrados = juegos.filter { it.titulo.contains(busqueda.trim(), ignoreCase = true) }
    Column(Modifier.fillMaxSize().fondoPixel().padding(horizontal = 16.dp)) {
        OutlinedTextField(value = busqueda, onValueChange = { busqueda = it }, singleLine = true,
            label = { Text("Buscar juegos") }, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp))
        if (filtrados.isEmpty()) Text("No hay juegos que mostrar", modifier = Modifier.padding(vertical = 12.dp))
        LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtrados, key = { it.id }) { juego ->
                Card(onClick = { onJuegoClick(juego.id) }, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AvatarPixel(juego.titulo)
                        Column(Modifier.weight(1f)) {
                            Text(juego.titulo, style = MaterialTheme.typography.titleMedium)
                            Text("Creador: ${juego.creador}", style = MaterialTheme.typography.bodySmall)
                            Text("Lanzamiento: ${juego.fechaLanzamiento}", style = MaterialTheme.typography.bodySmall)
                            Text("• ${juego.estado}", color = colorDeEstado(juego.estado))
                        }
                        Text("★", color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
        }
    }
}

@Composable
internal fun DetallePixel(juego: Juego, onEditar: () -> Unit, onBorrar: () -> Unit) {
    Column(Modifier.fillMaxSize().fondoPixel().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        AvatarPixel(juego.titulo, true)
        Text(juego.titulo, style = MaterialTheme.typography.headlineMedium)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Creador: ${juego.creador}")
                Text("Lanzamiento: ${juego.fechaLanzamiento}")
                Text("Estado: ${juego.estado}", color = colorDeEstado(juego.estado))
            }
        }
        Button(onClick = onEditar, modifier = Modifier.fillMaxWidth()) { Text("Editar juego") }
        OutlinedButton(onClick = onBorrar, modifier = Modifier.fillMaxWidth()) { Text("Eliminar juego", color = MaterialTheme.colorScheme.error) }
    }
}

@Composable
internal fun ListaComunes(juegos: List<JuegoComun>, onJuegoClick: (Int) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().fondoPixel(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text("Catálogo compartido · Solo lectura", style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(bottom = 4.dp))
        }
        items(juegos, key = { it.id }) { juego ->
            Card(onClick = { onJuegoClick(juego.id) }, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AvatarPixel(juego.titulo)
                    Column(Modifier.weight(1f)) {
                        Text(juego.titulo, style = MaterialTheme.typography.titleMedium)
                        Text("Creador: ${juego.creador}", style = MaterialTheme.typography.bodySmall)
                        Text(juego.genero, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
internal fun DetalleComun(juego: JuegoComun) {
    Column(Modifier.fillMaxSize().fondoPixel().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        AvatarPixel(juego.titulo, true)
        Text(juego.titulo, style = MaterialTheme.typography.headlineMedium)
        Text("Solo lectura", color = MaterialTheme.colorScheme.primary)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Creador: ${juego.creador}")
                Text("Género: ${juego.genero}")
                Text(juego.descripcion)
            }
        }
    }
}
