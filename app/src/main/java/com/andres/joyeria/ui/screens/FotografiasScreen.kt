package com.andres.joyeria.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
    var searchQuery by remember { mutableStateOf("") }
    var soloPrincipales by remember { mutableStateOf(false) }

    val imagenesFiltradas = remember(listaGlobalImagenes, searchQuery, soloPrincipales) {
        listaGlobalImagenes.filter { item ->
            val matchesSearch = searchQuery.isBlank() ||
                item.producto.nombre.contains(searchQuery, ignoreCase = true) ||
                item.producto.sku.contains(searchQuery, ignoreCase = true)

            val matchesPrincipal = !soloPrincipales || item.imagen.es_principal

            matchesSearch && matchesPrincipal
        }.sortedByDescending { it.producto.imagenes.size }
    }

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

            // ==================================
            // BARRA DE BÚSQUEDA
            // ==================================
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text("Buscar por nombre o SKU", color = JoyeriaGris)
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Buscar",
                        tint = JoyeriaGris
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = JoyeriaDorado,
                    unfocusedBorderColor = JoyeriaBorde,
                    focusedContainerColor = JoyeriaBlancoCampo,
                    unfocusedContainerColor = JoyeriaBlancoCampo
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // ==================================
            // CHIPS DE FILTRO DE IMÁGENES
            // ==================================
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                val filtros = listOf(false to "Todas", true to "Solo principales")
                items(filtros.size) { index ->
                    val filtro = filtros[index]
                    val valorFiltro = filtro.first
                    val etiqueta = filtro.second
                    val isSelected = valorFiltro == soloPrincipales
                    Surface(
                        onClick = { soloPrincipales = valorFiltro },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) JoyeriaOscuro else JoyeriaBlancoCampo,
                        border = if (isSelected) null else BorderStroke(1.dp, JoyeriaBorde),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = etiqueta,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isSelected) JoyeriaBlancoCampo else JoyeriaOscuro,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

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

                imagenesFiltradas.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Text("No se encontraron fotografías con los filtros aplicados.", color = JoyeriaGris)
                    }
                }

                else -> {
                    Text(
                        text = "${imagenesFiltradas.size} fotografía${if (imagenesFiltradas.size == 1) "" else "s"} encontrada${if (imagenesFiltradas.size == 1) "" else "s"}",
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
                            items = imagenesFiltradas,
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
                                            color = JoyeriaGris,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (item.imagen.es_principal) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "★ Principal",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = JoyeriaDorado,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                softWrap = false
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
