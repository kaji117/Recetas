package com.example.recetas // Coincide exactamente con tu imagen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val customColorScheme = lightColorScheme(
                primary = Color(0xFFE65100),
                secondary = Color(0xFFBF360C),
                background = Color(0xFFFAFAFA),
                surfaceVariant = Color(0xFFFFF3E0)
            )

            MaterialTheme(colorScheme = customColorScheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RecetasApp()
                }
            }
        }
    }
}

data class Receta(
    val id: Int,
    val nombre: String,
    val ingredientes: List<String>,
    val preparacion: String,
    val tiempo: String
)

val recetasEjemplo = listOf(
    Receta(
        id = 1,
        nombre = "Chilaquiles Verdes",
        ingredientes = listOf("Totopos", "Salsa verde tomatillo", "Pollo deshebrado", "Crema", "Queso fresco", "Cebolla"),
        preparacion = "Baña los totopos en la salsa verde caliente. Sirve inmediatamente y decora con pollo deshebrado, crema, queso fresco y rodajas de cebolla.",
        tiempo = "15 min"
    ),
    Receta(
        id = 2,
        nombre = "Quesadillas de Flor de Calabaza",
        ingredientes = listOf("Tortillas de maíz", "Queso Oaxaca", "Flor de calabaza limpia", "Epazote", "Sal"),
        preparacion = "Coloca queso y flores de calabaza con una hoja de epazote dentro de la tortilla. Calienta en el comal hasta que el queso se derrita por completo.",
        tiempo = "10 min"
    ),
    Receta(
        id = 3,
        nombre = "Agua de Horchata",
        ingredientes = listOf("Arroz", "Agua", "Leche condensada", "Leche evaporada", "Canela en polvo", "Vainilla"),
        preparacion = "Remoja el arroz con canela, licúalo bien y cuélalo. Mezcla el líquido con las leches, un toque de vainilla y sirve con bastantes hielos.",
        tiempo = "20 min"
    ),
    Receta(
        id = 4,
        nombre = "Enmoladas de Pollo",
        ingredientes = listOf("Tortillas de maíz", "Mole poblano listo", "Pollo cocido y deshebrado", "Cebolla en rodajas", "Ajonjolí tostado"),
        preparacion = "Pasa las tortillas por aceite caliente y luego sumérgelas en el mole caliente. Rellénalas con el pollo deshebrado, dóblalas y sírvelas decoradas con cebolla y ajonjolí.",
        tiempo = "25 min"
    )
)

data class RecetasUiState(
    val recetas: List<Receta> = recetasEjemplo,
    val recetaSeleccionada: Receta? = recetasEjemplo.first()
)

class RecetasViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(RecetasUiState())
    val uiState: StateFlow<RecetasUiState> = _uiState.asStateFlow()

    fun seleccionarReceta(id: Int) {
        _uiState.update { estado ->
            estado.copy(recetaSeleccionada = estado.recetas.firstOrNull { it.id == id })
        }
    }
}

@Composable
fun RecetasApp(viewModel: RecetasViewModel = viewModel()) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        if (maxWidth >= 600.dp) {
            PantallaAdaptable(viewModel = viewModel)
        } else {
            NavegacionRecetas(viewModel = viewModel)
        }
    }
}

@Composable
fun NavegacionRecetas(viewModel: RecetasViewModel) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            val estado by viewModel.uiState.collectAsStateWithLifecycle()
            ListaRecetasScreen(
                recetas = estado.recetas,
                onRecetaClick = { id ->
                    viewModel.seleccionarReceta(id)
                    navController.navigate("detail/$id")
                }
            )
        }
        composable(
            route = "detail/{recetaId}",
            arguments = listOf(navArgument("recetaId") { type = NavType.IntType })
        ) { backStackEntry ->
            val recetaId = backStackEntry.arguments?.getInt("recetaId") ?: 1
            LaunchedEffect(recetaId) { viewModel.seleccionarReceta(recetaId) }
            val estado by viewModel.uiState.collectAsStateWithLifecycle()
            DetalleRecetaScreen(
                receta = estado.recetaSeleccionada,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun PantallaAdaptable(viewModel: RecetasViewModel) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    Row(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ListaRecetasScreen(
            recetas = estado.recetas,
            onRecetaClick = { id -> viewModel.seleccionarReceta(id) },
            modifier = Modifier.weight(1.2f)
        )
        Box(modifier = Modifier.fillMaxHeight().width(1.dp).background(Color.LightGray))
        DetalleRecetaScreen(
            receta = estado.recetaSeleccionada,
            onBack = null,
            modifier = Modifier.weight(1.8f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaRecetasScreen(
    recetas: List<Receta>,
    onRecetaClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recetario Gourmet", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        modifier = modifier
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(recetas) { receta ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onRecetaClick(receta.id) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(55.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.RestaurantMenu,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = receta.nombre,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "⏱️ ${receta.tiempo} • Ver preparación",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleRecetaScreen(
    receta: Receta?,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            if (onBack != null) {
                TopAppBar(
                    title = { Text("Detalle", fontWeight = FontWeight.Medium) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                )
            }
        },
        modifier = modifier
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
        ) {
            if (receta == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Selecciona una receta de la lista", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                Text(
                    text = receta.nombre,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Tiempo estimado: ${receta.tiempo}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Ingredientes",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Cambiado por una lista simple vertical para evitar errores de renderizado de FlowRow
                receta.ingredientes.forEach { ingrediente ->
                    Text(
                        text = "• $ingrediente",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Preparación paso a paso",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = receta.preparacion,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}