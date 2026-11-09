package com.andres.joyeria.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.andres.joyeria.data.api.Producto
import com.andres.joyeria.data.api.ProductoImagen
import com.andres.joyeria.data.api.RetrofitClient
import com.andres.joyeria.ui.theme.*
import kotlinx.coroutines.launch

data class ProductoImagenGlobal(
    val producto: Producto,
    val imagen: ProductoImagen
)

@Composable
fun FotografiasScreen(
    token: String,
    onVolver: () -> Unit,
    onVerProducto: (Producto) -> Unit,
    onNavigateTab: (String) -> Unit = {}
) {
    val context = LocalContext.current
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var listaGlobalImagenes by remember { mutableStateOf<List<ProductoImagenGlobal>>(emptyList()) }

    LaunchedEffect(token) {
        cargando = true
        error = null
        try {
            val respuesta = RetrofitClient.api.obtenerProductos("Bearer $token")
            val galeria = mutableListOf<ProductoImagenGlobal>()
            for (producto in respuesta.productos) {
                for (img in producto.imagenes) {
                    galeria.add(ProductoImagenGlobal(producto, img))
                }
            }
            listaGlobalImagenes = galeria
        } catch (e: Exception) {
            error = "Error al cargar fotografías: ${e.message}"
        } finally {
            cargando = false
        }
    }

    Scaffold(
        bottomBar = {
            JoyeriaBottomBar(
                currentTab = "fotografias",
                onTabSelected = { tab ->
                    if (tab == "inicio") onVolver()
                    else onNavigateTab(tab)
                }
            )
        },
        containerColor = JoyeriaFondo
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(16.dp))

            // ==================================
            // TOP BAR
            // ==================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onVolver,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = JoyeriaOscuro,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Inicio",
                        style = MaterialTheme.typography.bodyLarge,
                        color = JoyeriaOscuro
                    )
                }

                Icon(
                    imageVector = Icons.Default.Diamond,
                    contentDescription = "Logo",
                    tint = JoyeriaDorado,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            // ==================================
            // HEADER TÍTULO
            // ==================================
            Text(
                text = "GALERÍA GLOBAL",
                style = MaterialTheme.typography.labelMedium,
                color = JoyeriaDorado,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Fotografías",
                style = MaterialTheme.typography.headlineLarge,
                color = JoyeriaOscuro,
                fontWeight = FontWeight.Normal
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Todas las imágenes de la colección de joyería.",
                style = MaterialTheme.typography.bodyMedium,
                color = JoyeriaGris
            )

            Spacer(Modifier.height(16.dp))

            when {
                cargando -> {
                    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = JoyeriaOscuro)
                    }
                }

                error != null -> {
                    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Text(text = error!!, color = MaterialTheme.colorScheme.error)
                    }
                }

                listaGlobalImagenes.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(imageVector = Icons.Default.PhotoLibrary, contentDescription = "Sin fotos", tint = JoyeriaGris, modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("No hay fotografías registradas.", color = JoyeriaGris)
                        }
                    }
                }

                else -> {
                    Text(
                        text = "${listaGlobalImagenes.size} fotografía${if (listaGlobalImagenes.size == 1) "" else "s"} en total",
                        style = MaterialTheme.typography.bodySmall,
                        color = JoyeriaGris
                    )

                    Spacer(Modifier.height(12.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(
                            items = listaGlobalImagenes,
                            key = { "${it.producto.id_productos}-${it.imagen.id_img}" }
                        ) { item ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onVerProducto(item.producto) },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = JoyeriaBlancoCampo),
                                border = BorderStroke(1.dp, JoyeriaBorde),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp)
                                ) {
                                    val ruta = item.imagen.url_img
                                        .substringAfter("/storage/", item.imagen.url_img)
                                        .removePrefix("storage/")
                                        .removePrefix("public/")
                                        .trimStart('/')
                                    val url = "http://127.0.0.1:8000/storage/$ruta"

                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(120.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        color = JoyeriaBlancoCampo
                                    ) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(context)
                                                .data(url)
                                                .crossfade(true)
                                                .build(),
                                            contentDescription = item.producto.nombre,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = item.producto.nombre,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = JoyeriaOscuro,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )

                                    Spacer(modifier = Modifier.height(2.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "SKU: ${item.producto.sku}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = JoyeriaGris
                                        )
                                        if (item.imagen.es_principal) {
                                            Text(
                                                text = "★ Principal",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = JoyeriaDorado,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
