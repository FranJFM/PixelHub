package com.example.versin11proyecto

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.versin11proyecto.acceso.PantallaLogin
import com.example.versin11proyecto.acceso.PantallaRegistro
import com.example.versin11proyecto.acceso.PantallaRecuperar
import com.example.versin11proyecto.componentes.DialogoBorrar
import com.example.versin11proyecto.componentes.DialogoJuego
import com.example.versin11proyecto.modelo.AuthRepository
import com.example.versin11proyecto.modelo.JuegoRepository
import com.example.versin11proyecto.modelo.juegosComunes
import kotlinx.coroutines.launch

@Composable
fun AppPantallas() {
    // La sesión decide qué grafo existe. Al salir se elimina el grafo privado.
    var usuario by remember { mutableStateOf(AuthRepository.uidActual()) }
    val uid = usuario
    if (uid != null) {
        key(uid) {
            AreaPixelHub(uid, onCerrarSesion = {
                AuthRepository.cerrarSesion()
                usuario = null
            })
        }
    } else {
        AreaAcceso(onSesionIniciada = { usuario = AuthRepository.uidActual() })
    }
}

@Composable
private fun AreaAcceso(onSesionIniciada: () -> Unit) {
    val nav = rememberNavController()
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var exito by rememberSaveable { mutableStateOf<String?>(null) }
    fun limpiar() { error = null; exito = null }
    fun volver() { if (!cargando) { limpiar(); nav.popBackStack() } }

    BackHandler(enabled = cargando) { /* Evita salir mientras Firebase responde. */ }
    NavHost(navController = nav, startDestination = "login") {
        composable("login") {
            PantallaLogin(cargando, error, exito,
                onEntrar = { correo, clave ->
                    if (!cargando) {
                        limpiar(); cargando = true
                        AuthRepository.iniciarSesion(correo, clave,
                            onExito = { cargando = false; onSesionIniciada() },
                            onError = { cargando = false; error = it })
                    }
                },
                onIrRegistro = { if (!cargando) { limpiar(); nav.navigate("registro") { launchSingleTop = true } } },
                onIrRecuperar = { if (!cargando) { limpiar(); nav.navigate("recuperar") { launchSingleTop = true } } })
        }
        composable("registro") {
            BackHandler { volver() }
            PantallaRegistro(cargando, error,
                onRegistrar = { correo, clave ->
                    if (!cargando) {
                        limpiar(); cargando = true
                        AuthRepository.registrar(correo, clave,
                            onExito = {
                                // Firebase inicia sesión al registrar. La versión anterior vuelve al login.
                                AuthRepository.cerrarSesion()
                                cargando = false
                                error = null
                                exito = "Cuenta creada correctamente. Ya puedes iniciar sesión."
                                nav.popBackStack()
                            },
                            onError = { cargando = false; error = it })
                    }
                }, onVolver = { volver() })
        }
        composable("recuperar") {
            BackHandler { volver() }
            PantallaRecuperar(cargando, error, exito,
                onEnviar = { correo ->
                    if (!cargando) {
                        limpiar(); cargando = true
                        AuthRepository.recuperarContrasena(correo,
                            onExito = { cargando = false; exito = "Enlace enviado. Revisa también la carpeta de spam." },
                            onError = { cargando = false; error = it })
                    }
                }, onVolver = { volver() })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AreaPixelHub(uid: String, onCerrarSesion: () -> Unit) {
    val repositorio = remember(uid) { JuegoRepository.deUsuario(uid) }
    val nav = rememberNavController()
    val entrada by nav.currentBackStackEntryAsState()
    val ruta = entrada?.destination?.route ?: "inicio"
    val esPropio = ruta == "detalle/{id}"
    val esComun = ruta == "comunes" || ruta == "comun/{id}"
    val esDetalle = esPropio || ruta == "comun/{id}"
    val juego = if (esPropio) entrada?.arguments?.getInt("id")?.let { repositorio.obtenerPorId(it) } else null
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var menu by remember(ruta) { mutableStateOf(false) }
    var crear by rememberSaveable { mutableStateOf(false) }
    var editar by rememberSaveable { mutableStateOf(false) }
    var borrar by rememberSaveable { mutableStateOf(false) }
    var ordenar by rememberSaveable { mutableStateOf(false) }
    val correo = AuthRepository.correoActual()

    // Atrás vuelve del detalle a su lista y de ambas listas a Inicio.
    fun irA(destino: String) {
        if (ruta != destino) nav.navigate(destino) {
            popUpTo("inicio") { inclusive = false }
            launchSingleTop = true
        }
    }
    fun nuevoJuego() { irA("lista"); crear = true }
    fun desdeMenuLateral(destino: String) {
        scope.launch { drawer.close(); irA(destino) }
    }
    fun cerrarSesion() { menu = false; onCerrarSesion() }

    ModalNavigationDrawer(
        drawerState = drawer,
        gesturesEnabled = !esDetalle,
        drawerContent = {
            ModalDrawerSheet {
                Column(Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
                    AvatarPixel(correo.substringBefore('@').ifBlank { "P" })
                    Spacer(Modifier.height(12.dp))
                    Text(correo.substringBefore('@').ifBlank { "Jugador" }, style = MaterialTheme.typography.titleLarge)
                    Text(correo, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider()
                    NavigationDrawerItem(label = { Text("Inicio") }, selected = ruta == "inicio",
                        icon = { IconoPixel("inicio") }, onClick = { desdeMenuLateral("inicio") })
                    NavigationDrawerItem(label = { Text("Mis juegos") }, selected = ruta == "lista" || esPropio,
                        icon = { IconoPixel("lista") }, onClick = { desdeMenuLateral("lista") })
                    NavigationDrawerItem(label = { Text("Juegos comunes") }, selected = esComun,
                        icon = { IconoPixel("comunes") }, onClick = { desdeMenuLateral("comunes") })
                    HorizontalDivider(Modifier.padding(vertical = 8.dp))
                    NavigationDrawerItem(label = { Text("Cerrar sesión") }, selected = false,
                        icon = { IconoPixel("salir") }, onClick = { cerrarSesion() })
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(when (ruta) {
                            "lista" -> "Mis juegos"
                            "detalle/{id}" -> "Detalle del juego"
                            "comunes" -> "Juegos comunes"
                            "comun/{id}" -> "Juego común"
                            else -> "PixelHub"
                        })
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            if (esDetalle) nav.popBackStack() else scope.launch { drawer.open() }
                        }) { IconoPixel(if (esDetalle) "atras" else "menu", if (esDetalle) "Volver" else "Abrir menú lateral") }
                    },
                    actions = {
                        if (!esComun) IconButton(enabled = !esDetalle || juego != null, onClick = { if (esDetalle) editar = true else nuevoJuego() }) {
                            IconoPixel(if (esDetalle) "editar" else "mas", if (esDetalle) "Editar juego" else "Añadir juego")
                        }
                        Box {
                            IconButton(onClick = { menu = true }) { IconoPixel("opciones", "Más opciones") }
                            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                                if (esPropio) {
                                    DropdownMenuItem(text = { Text("Editar juego") }, enabled = juego != null,
                                        onClick = { menu = false; editar = true })
                                    DropdownMenuItem(text = { Text("Eliminar juego") }, enabled = juego != null,
                                        onClick = { menu = false; borrar = true })
                                } else if (!esComun) {
                                    DropdownMenuItem(text = { Text("Añadir juego") }, onClick = { menu = false; nuevoJuego() })
                                    DropdownMenuItem(text = { Text(if (ordenar) "Orden original" else "Ordenar por título") },
                                        onClick = { menu = false; ordenar = !ordenar; irA("lista") })
                                }
                                if (!esPropio) {
                                    DropdownMenuItem(text = { Text("Cerrar sesión") }, onClick = { menu = false; cerrarSesion() })
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        navigationIconContentColor = MaterialTheme.colorScheme.primary,
                        actionIconContentColor = MaterialTheme.colorScheme.secondary
                    )
                )
            },
            bottomBar = {
                if (!esDetalle) NavigationBar {
                    NavigationBarItem(selected = ruta == "inicio", onClick = { irA("inicio") },
                        icon = { IconoPixel("inicio") }, label = { Text("Inicio") })
                    NavigationBarItem(selected = ruta == "lista", onClick = { irA("lista") },
                        icon = { IconoPixel("lista") }, label = { Text("Mis juegos") })
                    NavigationBarItem(selected = ruta == "comunes", onClick = { irA("comunes") },
                        icon = { IconoPixel("comunes") }, label = { Text("Comunes") })
                }
            },
            floatingActionButton = {
                if (ruta == "lista") FloatingActionButton(onClick = { nuevoJuego() },
                    containerColor = MaterialTheme.colorScheme.secondary) { IconoPixel("mas", "Añadir juego") }
            }
        ) { padding ->
            NavHost(navController = nav, startDestination = "inicio",
                modifier = Modifier.padding(padding).consumeWindowInsets(padding)) {
                composable("inicio") {
                    InicioPixel(correo, repositorio.juegos, onVerJuegos = { irA("lista") }, onAgregar = { nuevoJuego() })
                }
                composable("lista") {
                    val juegos = if (ordenar) repositorio.juegos.sortedBy { it.titulo.lowercase() } else repositorio.juegos
                    ListaPixel(juegos, onJuegoClick = { id -> nav.navigate("detalle/$id") { launchSingleTop = true } })
                }
                composable("comunes") {
                    ListaComunes(juegosComunes, onJuegoClick = { id ->
                        nav.navigate("comun/$id") { launchSingleTop = true }
                    })
                }
                composable("comun/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) { backStack ->
                    val id = backStack.arguments?.getInt("id")
                    val comun = juegosComunes.find { it.id == id }
                    if (comun != null) DetalleComun(comun)
                    else LaunchedEffect(Unit) { nav.popBackStack() }
                }
                composable("detalle/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) { backStack ->
                    val seleccionado = backStack.arguments?.getInt("id")?.let { repositorio.obtenerPorId(it) }
                    if (seleccionado == null) {
                        LaunchedEffect(backStack) {
                            if (nav.currentBackStackEntry == backStack) nav.popBackStack()
                        }
                    } else {
                        DetallePixel(seleccionado, onEditar = { editar = true }, onBorrar = { borrar = true })
                    }
                }
            }
        }
        BackHandler(enabled = drawer.isOpen) { scope.launch { drawer.close() } }
    }
    if (crear && ruta == "lista") {
        DialogoJuego("Añadir juego", null, onGuardar = { titulo, autor, fecha, estado ->
            repositorio.agregar(titulo, autor, fecha, estado); crear = false
        }, onCancelar = { crear = false })
    }
    if (editar && juego != null) {
        DialogoJuego("Editar juego", juego, onGuardar = { titulo, autor, fecha, estado ->
            repositorio.actualizar(juego.copy(titulo = titulo, creador = autor, fechaLanzamiento = fecha, estado = estado)); editar = false
        }, onCancelar = { editar = false })
    }
    if (borrar && juego != null) {
        DialogoBorrar(juego.titulo, onConfirmar = {
            borrar = false; nav.popBackStack(); repositorio.eliminar(juego.id)
        }, onCancelar = { borrar = false })
    }
    LaunchedEffect(ruta) {
        if (!esDetalle) { editar = false; borrar = false }
    }
}
