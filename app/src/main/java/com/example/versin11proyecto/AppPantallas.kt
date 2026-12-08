package com.example.versin11proyecto

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.versin11proyecto.acceso.PantallaLogin
import com.example.versin11proyecto.acceso.PantallaRecuperar
import com.example.versin11proyecto.acceso.PantallaRegistro
import com.example.versin11proyecto.componentes.DialogoBorrar
import com.example.versin11proyecto.componentes.DialogoJuego
import com.example.versin11proyecto.modelo.AuthRepository
import com.example.versin11proyecto.modelo.JuegoRepository
import com.example.versin11proyecto.pantalla1.PantallaPrincipal
import com.example.versin11proyecto.pantalla2.PantallaDetalle

@Composable
fun AppPantallas() {
    val repositorio = remember { JuegoRepository() }

    val navController = rememberNavController()

    val pantallaInicio = remember { if (AuthRepository.haySesion()) "lista" else "login" }

    var mensajeLogin by remember { mutableStateOf<String?>(null) }

    fun irAlLogin() {
        navController.navigate("login") {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = pantallaInicio
    ) {

        composable("login") {
            var cargando by remember { mutableStateOf(false) }
            var error by remember { mutableStateOf<String?>(null) }

            PantallaLogin(
                cargando = cargando,
                mensajeError = error,
                mensajeExito = mensajeLogin,
                onEntrar = { correo, contrasena ->
                    cargando = true
                    error = null
                    mensajeLogin = null
                    AuthRepository.iniciarSesion(
                        correo = correo,
                        contrasena = contrasena,
                        onExito = {
                            cargando = false
                            navController.navigate("lista") {
                                popUpTo("login") { inclusive = true }
                            }
                        },
                        onError = { texto ->
                            cargando = false
                            error = texto
                        }
                    )
                },
                onIrRegistro = {
                    error = null
                    mensajeLogin = null
                    navController.navigate("registro")
                },
                onIrRecuperar = {
                    error = null
                    mensajeLogin = null
                    navController.navigate("recuperar")
                }
            )
        }

        composable("registro") {
            var cargando by remember { mutableStateOf(false) }
            var error by remember { mutableStateOf<String?>(null) }

            PantallaRegistro(
                cargando = cargando,
                mensajeError = error,
                onRegistrar = { correo, contrasena ->
                    cargando = true
                    error = null
                    AuthRepository.registrar(
                        correo = correo,
                        contrasena = contrasena,
                        onExito = {
                            cargando = false
                            AuthRepository.cerrarSesion()
                            mensajeLogin = "Cuenta creada correctamente. Ya puedes iniciar sesión."
                            navController.navigate("login") {
                                popUpTo("login") { inclusive = true }
                            }
                        },
                        onError = { texto ->
                            cargando = false
                            error = texto
                        }
                    )
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable("recuperar") {
            var cargando by remember { mutableStateOf(false) }
            var error by remember { mutableStateOf<String?>(null) }
            var exito by remember { mutableStateOf<String?>(null) }

            PantallaRecuperar(
                cargando = cargando,
                mensajeError = error,
                mensajeExito = exito,
                onEnviar = { correo ->
                    cargando = true
                    error = null
                    exito = null
                    AuthRepository.recuperarContrasena(
                        correo = correo,
                        onExito = {
                            cargando = false
                            exito = "Si existe una cuenta con ese correo, te hemos enviado un enlace para cambiar la contraseña. Revisa también la carpeta de spam."
                        },
                        onError = { texto ->
                            cargando = false
                            error = texto
                        }
                    )
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable("lista") {
            var mostrarCrear by remember { mutableStateOf(false) }

            if (!AuthRepository.haySesion()) {
                LaunchedEffect(Unit) {
                    irAlLogin()
                }
            } else {
                PantallaPrincipal(
                    juegos = repositorio.juegos,
                    correoUsuario = AuthRepository.correoActual(),
                    onJuegoClick = { id -> navController.navigate("detalle/$id") },
                    onAgregar = { mostrarCrear = true },
                    onCerrarSesion = {
                        AuthRepository.cerrarSesion()
                        irAlLogin()
                    }
                )

                if (mostrarCrear) {
                    DialogoJuego(
                        titulo = "Añadir juego",
                        juegoInicial = null,
                        onGuardar = { titulo, creador,fecha, estado ->
                            repositorio.agregar(titulo,creador, fecha, estado)
                            mostrarCrear = false
                        },
                        onCancelar = { mostrarCrear = false }
                    )
                }
            }
        }

        composable(
            route = "detalle/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entrada ->
            val id = entrada.arguments?.getInt("id")
            val juego = id?.let { repositorio.obtenerPorId(it) }

            var mostrarEditar by remember { mutableStateOf(false) }
            var mostrarBorrar by remember { mutableStateOf(false) }

            if (juego == null) {
                LaunchedEffect(Unit) {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    }
                }
            } else {
                PantallaDetalle(
                    juego = juego,
                    onVolver = { navController.popBackStack() },
                    onEditar = { mostrarEditar = true },
                    onBorrar = { mostrarBorrar = true }
                )

                if (mostrarEditar) {
                    DialogoJuego(
                        titulo = "Editar juego",
                        juegoInicial = juego,
                        onGuardar = { titulo, creador,fecha, estado ->
                            repositorio.actualizar(
                                juego.copy(
                                    titulo = titulo,
                                    creador = creador,
                                    fechaLanzamiento = fecha,
                                    estado = estado
                                )
                            )
                            mostrarEditar = false
                        },
                        onCancelar = { mostrarEditar = false }
                    )
                }

                if (mostrarBorrar) {
                    DialogoBorrar(
                        nombreJuego = juego.titulo,
                        onConfirmar = {
                            mostrarBorrar = false
                            navController.popBackStack()
                            repositorio.eliminar(juego.id)
                        },
                        onCancelar = { mostrarBorrar = false }
                    )
                }
            }
        }
    }
}