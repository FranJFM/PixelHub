package com.example.versin11proyecto.modelo

data class JuegoComun(
    val id: Int,
    val titulo: String,
    val creador: String,
    val genero: String,
    val descripcion: String
)

// El catálogo es el mismo para todas las cuentas y no guarda estados de partida.
val juegosComunes = listOf(
    JuegoComun(1, "Stardew Valley", "ConcernedApe", "Simulación",
        "Recupera una granja abandonada, cultiva la tierra y conoce a los vecinos del valle."),
    JuegoComun(2, "Hades", "Supergiant Games", "Acción",
        "Intenta escapar del inframundo con la ayuda de los dioses del Olimpo."),
    JuegoComun(3, "Portal 2", "Valve", "Puzles",
        "Conecta dos puntos del espacio con portales para superar las pruebas de Aperture Science."),
    JuegoComun(4, "Terraria", "Re-Logic", "Aventura",
        "Explora un mundo en dos dimensiones, construye refugios y busca recursos bajo tierra."),
    JuegoComun(5, "Cuphead", "Studio MDHR", "Plataformas",
        "Esquiva ataques y derrota a los jefes para saldar una deuda con el diablo.")
)
