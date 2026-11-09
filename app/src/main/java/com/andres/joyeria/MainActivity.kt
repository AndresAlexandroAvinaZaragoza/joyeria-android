
package com.andres.joyeria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*

import com.andres.joyeria.data.api.Producto

import com.andres.joyeria.ui.screens.HomeScreen
import com.andres.joyeria.ui.screens.LoginScreen
import com.andres.joyeria.ui.screens.ProductosScreen
import com.andres.joyeria.ui.screens.AgregarProductoScreen
import com.andres.joyeria.ui.screens.AgregarFotoScreen
import com.andres.joyeria.ui.screens.EditarProductoScreen
import com.andres.joyeria.ui.screens.AdministrarImagenesScreen

import com.andres.joyeria.ui.screens.DetalleProductoScreen
import com.andres.joyeria.ui.screens.InventarioScreen
import com.andres.joyeria.ui.screens.FotografiasScreen
import com.andres.joyeria.ui.theme.JoyeriaAppTheme
import com.andres.joyeria.ui.screens.PedidosScreen
import com.andres.joyeria.ui.screens.DetallePedidoScreen
import com.andres.joyeria.ui.screens.EnviosScreen
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            JoyeriaAppTheme {

                // ==========================================
                // VARIABLES DE ESTADO
                // ==========================================

                var token by remember {
                    mutableStateOf<String?>(null)
                }

                var nombre by remember {
                    mutableStateOf("")
                }

                var pantalla by remember {
                    mutableStateOf("home")
                }

                var productoSeleccionado by remember {
                    mutableStateOf<Producto?>(null)
                }
                var pedidoSeleccionadoId by remember {
                    mutableStateOf<Int?>(null)
                }

                // ==========================================
                // LOGIN
                // ==========================================

                if (token == null) {

                    LoginScreen(
                        onLoginSuccess = { nuevoToken, nuevoNombre ->
                            token = nuevoToken
                            nombre = nuevoNombre
                            pantalla = "home"
                        }
                    )

                } else {

                    // ======================================
                    // PANTALLA PRINCIPAL
                    // ======================================

                    if (pantalla == "home") {

                        HomeScreen(
                            nombre = nombre,

                            onProductosClick = {
                                pantalla = "productos"
                            },

                            onFotografiasClick = {
                                pantalla = "productos"
                            },

                            onPedidosClick = {
                                pantalla = "pedidos"
                            },
                            onEnviosClick = {
                                pantalla = "envios"
                            },
                            onCerrarSesion = {
                                token = null
                                nombre = ""
                                productoSeleccionado = null
                                pantalla = "home"
                            },


                        )

                        // ======================================
                        // LISTA DE PRODUCTOS
                        // ======================================

                    } else if (pantalla == "productos") {

                        ProductosScreen(
                            token = token!!,

                            onVolver = {
                                pantalla = "home"
                            },

                            onAgregarProducto = {
                                pantalla = "agregar_producto"
                            },

                            onAgregarFoto = { producto ->
                                productoSeleccionado = producto
                                pantalla = "agregar_foto"
                            },

                            onEditarProducto = { producto ->
                                productoSeleccionado = producto
                                pantalla = "editar_producto"
                            },

                            onAdministrarImagenes = { producto ->
                                productoSeleccionado = producto
                                pantalla = "administrar_imagenes"
                            },

                            onVerDetalle = { producto ->
                                productoSeleccionado = producto
                                pantalla = "detalle_producto"
                            },

                            onNavigateTab = { destino ->
                                if (destino == "home") pantalla = "home"
                                else pantalla = destino
                            }
                        )

                        // ======================================
                        // DETALLE DE PRODUCTO
                        // ======================================

                    } else if (pantalla == "detalle_producto") {

                        val producto = productoSeleccionado

                        if (producto != null) {

                            DetalleProductoScreen(
                                token = token!!,
                                producto = producto,

                                onVolver = {
                                    pantalla = "productos"
                                },

                                onEditarProducto = { prod ->
                                    productoSeleccionado = prod
                                    pantalla = "editar_producto"
                                },

                                onAgregarFoto = { prod ->
                                    productoSeleccionado = prod
                                    pantalla = "agregar_foto"
                                },

                                onAdministrarImagenes = { prod ->
                                    productoSeleccionado = prod
                                    pantalla = "administrar_imagenes"
                                },

                                onProductoEliminado = {
                                    productoSeleccionado = null
                                    pantalla = "productos"
                                },

                                onVerInventario = {
                                    pantalla = "inventario"
                                }
                            )
                        }

                        // ======================================
                        // GESTIÓN DE INVENTARIO (NUEVO)
                        // ======================================

                    } else if (pantalla == "inventario") {

                        InventarioScreen(
                            token = token!!,
                            onVolver = {
                                pantalla = if (productoSeleccionado != null) "detalle_producto" else "productos"
                            },
                            onNavigateTab = { destino ->
                                if (destino == "home") pantalla = "home"
                                else pantalla = destino
                            }
                        )

                        // ======================================
                        // AGREGAR PRODUCTO
                        // ======================================

                    } else if (pantalla == "agregar_producto") {

                        AgregarProductoScreen(
                            token = token!!,

                            onVolver = {
                                pantalla = "productos"
                            },

                            onProductoCreado = {
                                pantalla = "productos"
                            }
                        )

                        // ======================================
                        // AGREGAR FOTOGRAFÍA
                        // ======================================

                    } else if (pantalla == "agregar_foto") {

                        val producto = productoSeleccionado

                        if (producto != null) {

                            AgregarFotoScreen(
                                token = token!!,
                                productoId = producto.id_productos,
                                productoNombre = producto.nombre,

                                onVolver = {
                                    pantalla = "productos"
                                },

                                onImagenSubida = {
                                    pantalla = "productos"
                                }
                            )
                        }

                        // ======================================
                        // EDITAR PRODUCTO
                        // ======================================

                    } else if (pantalla == "editar_producto") {

                        val producto = productoSeleccionado

                        if (producto != null) {

                            EditarProductoScreen(
                                token = token!!,
                                producto = producto,

                                onVolver = {
                                    pantalla = "productos"
                                },

                                onProductoActualizado = {
                                    productoSeleccionado = null
                                    pantalla = "productos"
                                }
                            )
                        }

                        // ======================================
                        // ADMINISTRAR FOTOGRAFÍAS (NUEVO)
                        // ======================================

                    } else if (pantalla == "administrar_imagenes") {

                        val producto = productoSeleccionado

                        if (producto != null) {

                            AdministrarImagenesScreen(
                                token = token!!,
                                producto = producto,

                                onVolver = {
                                    pantalla = "productos"
                                }
                            )
                        }
                    }else if (pantalla == "pedidos") {

                        PedidosScreen(
                            token = token!!,
                            onVolver = {
                                pantalla = "home"
                            },
                            onVerDetalle = { pedido ->
                                pedidoSeleccionadoId = pedido.id_pedidos
                                pantalla = "detalle_pedido"
                            },
                            onNavigateTab = { destino ->
                                pantalla = destino
                            }
                        )

                    } else if (pantalla == "detalle_pedido") {

                        pedidoSeleccionadoId?.let { pedidoId ->
                            DetallePedidoScreen(
                                token = token!!,
                                pedidoId = pedidoId,
                                onVolver = {
                                    pantalla = "pedidos"
                                },
                                onNavigateTab = { destino ->
                                    pantalla = destino
                                }
                            )
                        }
                    } else if (pantalla == "envios") {

                        EnviosScreen(
                            token = token!!,
                            onVolver = {
                                pantalla = "home"
                            },
                            onNavigateTab = { destino ->
                                pantalla = destino
                            }
                        )
                    } else if (pantalla == "fotografias") {

                        FotografiasScreen(
                            token = token!!,
                            onVolver = {
                                pantalla = "home"
                            },
                            onVerProducto = { producto ->
                                productoSeleccionado = producto
                                pantalla = "detalle_producto"
                            },
                            onNavigateTab = { destino ->
                                pantalla = destino
                            }
                        )
                    }
                }
            }
        }
    }
}
