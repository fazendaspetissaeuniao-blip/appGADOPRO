package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import kotlinx.coroutines.launch
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.viewmodel.GadoProScreen
import com.example.ui.viewmodel.GadoProViewModel
import java.text.SimpleDateFormat
import java.util.*

private val DateFormatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GadoProMainApp(viewModel: GadoProViewModel) {
    val context = LocalContext.current
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val alertMessage by viewModel.alertMessage.collectAsStateWithLifecycle()
    val successMessage by viewModel.successMessage.collectAsStateWithLifecycle()
    
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // Handle Alerts
    LaunchedEffect(alertMessage) {
        alertMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearAlert()
        }
    }
    LaunchedEffect(successMessage) {
        successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearSuccess()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(300.dp),
                drawerContainerColor = MaterialTheme.colorScheme.background
            ) {
                GadoProDrawerContent(
                    currentScreen = currentScreen,
                    onNavigate = { screen ->
                        viewModel.navigateTo(screen)
                        scope.launch { drawerState.close() }
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { 
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Pets, 
                                    contentDescription = null, 
                                    tint = Color.White, 
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    "GadoPro", 
                                    fontWeight = FontWeight.ExtraBold, 
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    "GESTÃO RURAL PROFISSIONAL", 
                                    fontWeight = FontWeight.Bold, 
                                    fontSize = 8.sp,
                                    letterSpacing = 0.5.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.navigateTo(GadoProScreen.IMPORTACAO) }) {
                            Icon(Icons.Default.Publish, contentDescription = "Importar")
                        }
                        IconButton(onClick = { viewModel.navigateTo(GadoProScreen.RELATORIOS) }) {
                            Icon(Icons.Default.Assessment, contentDescription = "Relatórios")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "ScreenTransition"
                ) { screen ->
                    when (screen) {
                        GadoProScreen.DASHBOARD -> DashboardScreen(viewModel)
                        GadoProScreen.FAZENDAS -> FazendasScreen(viewModel)
                        GadoProScreen.PASTOS -> PastosScreen(viewModel)
                        GadoProScreen.ANIMAIS -> AnimaisScreen(viewModel, null)
                        GadoProScreen.CATEGORIAS -> CategoriasScreen(viewModel)
                        GadoProScreen.CRIA -> AnimaisScreen(viewModel, "Cria")
                        GadoProScreen.RECRIA -> AnimaisScreen(viewModel, "Recria")
                        GadoProScreen.ENGORDA -> AnimaisScreen(viewModel, "Engorda")
                        GadoProScreen.PESAGENS -> PesagensScreen(viewModel)
                        GadoProScreen.MOVIMENTACOES -> MovimentacoesScreen(viewModel)
                        GadoProScreen.NASCIMENTOS -> NascimentosScreen(viewModel)
                        GadoProScreen.GENEALOGIA -> GenealogiaScreen(viewModel)
                        GadoProScreen.REPRODUCAO -> ReproducaoScreen(viewModel)
                        GadoProScreen.IATF -> IatfScreen(viewModel)
                        GadoProScreen.SISBOV -> SisbovScreen(viewModel)
                        GadoProScreen.SANIDADE -> SanidadeScreen(viewModel)
                        GadoProScreen.RELATORIOS -> RelatoriosScreen(viewModel)
                        GadoProScreen.IMPORTACAO -> ImportScreen(viewModel)
                        GadoProScreen.CONFIGURACOES -> ConfigScreen(viewModel)
                    }
                }
            }
        }
    }
}

// --- Navigation Drawer Content ---
@Composable
fun GadoProDrawerContent(
    currentScreen: GadoProScreen,
    onNavigate: (GadoProScreen) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "GadoPro Agro",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp, start = 8.dp)
        )
        HorizontalDivider(modifier = Modifier.padding(bottom = 8.dp))

        GadoProScreen.values().forEach { screen ->
            val selected = screen == currentScreen
            NavigationDrawerItem(
                label = { Text(screen.title, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                selected = selected,
                onClick = { onNavigate(screen) },
                icon = { Icon(getIconForScreen(screen), contentDescription = null) },
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    unselectedContainerColor = Color.Transparent,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }
    }
}

private fun getIconForScreen(screen: GadoProScreen): ImageVector {
    return when (screen) {
        GadoProScreen.DASHBOARD -> Icons.Default.Dashboard
        GadoProScreen.FAZENDAS -> Icons.Default.Home
        GadoProScreen.PASTOS -> Icons.Default.Landscape
        GadoProScreen.ANIMAIS -> Icons.Default.Pets
        GadoProScreen.CATEGORIAS -> Icons.Default.List
        GadoProScreen.CRIA -> Icons.Default.Face
        GadoProScreen.RECRIA -> Icons.Default.TrendingUp
        GadoProScreen.ENGORDA -> Icons.Default.FitnessCenter
        GadoProScreen.PESAGENS -> Icons.Default.LineWeight
        GadoProScreen.MOVIMENTACOES -> Icons.Default.CompareArrows
        GadoProScreen.NASCIMENTOS -> Icons.Default.ChildCare
        GadoProScreen.GENEALOGIA -> Icons.Default.AccountTree
        GadoProScreen.REPRODUCAO -> Icons.Default.Favorite
        GadoProScreen.IATF -> Icons.Default.DateRange
        GadoProScreen.SISBOV -> Icons.Default.Bookmark
        GadoProScreen.SANIDADE -> Icons.Default.MedicalServices
        GadoProScreen.RELATORIOS -> Icons.Default.Assessment
        GadoProScreen.IMPORTACAO -> Icons.Default.Publish
        GadoProScreen.CONFIGURACOES -> Icons.Default.Settings
    }
}

// --- reusable UI Components ---
@Composable
fun MetricCard(title: String, value: String, subtitle: String = "", icon: ImageVector, color: Color = MaterialTheme.colorScheme.primary) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFE8E6DF)),
        modifier = Modifier.padding(6.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD8E7D1)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color(0xFF8B5E3C))
                Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1D1B16))
                if (subtitle.isNotEmpty()) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFF1D1B16).copy(alpha = 0.6f))
                }
            }
        }
    }
}

// --- 1. Dashboard Screen ---
@Composable
fun DashboardScreen(viewModel: GadoProViewModel) {
    val animais by viewModel.animais.collectAsStateWithLifecycle()
    val fazendas by viewModel.fazendas.collectAsStateWithLifecycle()
    val pastos by viewModel.pastos.collectAsStateWithLifecycle()
    val pesagens by viewModel.pesagens.collectAsStateWithLifecycle()
    val movimentacoes by viewModel.movimentacoes.collectAsStateWithLifecycle()

    val totalAnimals = animais.size
    val criaCount = animais.count { it.faseProdutiva == "Cria" }
    val recriaCount = animais.count { it.faseProdutiva == "Recria" }
    val engordaCount = animais.count { it.faseProdutiva == "Engorda" }
    val semPasto = animais.count { it.pastoId == 0 }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            // Section Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "VISÃO GERAL DO REBANHO",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF8B5E3C),
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        "GadoPro Painel",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1D1B16)
                    )
                }
            }
        }

        item {
            // Summary Dashboard Card (Solid Forest Green)
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text(
                                "TOTAL DE REBANHO",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.7f),
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "$totalAnimals",
                                style = MaterialTheme.typography.displayMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            val dateStr = SimpleDateFormat("dd/MM, HH:mm", Locale.getDefault()).format(Date())
                            Text(
                                "Atualizado: Hoje, $dateStr",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.6f)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.TrendingUp,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.15f)))
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Stats of phases
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text("CRIA", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f), fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp)
                            Text("$criaCount", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.ExtraBold)
                        }
                        Box(modifier = Modifier.width(1.dp).height(32.dp).background(Color.White.copy(alpha = 0.15f)))
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text("RECRIA", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f), fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp)
                            Text("$recriaCount", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.ExtraBold)
                        }
                        Box(modifier = Modifier.width(1.dp).height(32.dp).background(Color.White.copy(alpha = 0.15f)))
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text("ENGORDA", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f), fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp)
                            Text("$engordaCount", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // Quick Action / Last Alert banner if any animals have no pasture
        if (semPasto > 0) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFCEFD8)),
                    border = BorderStroke(1.dp, Color(0xFFEBDDB2)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color(0xFF8B5E3C),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "ALERTA DE MANEJO",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF8B5E3C),
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                "Há $semPasto animal(is) sem pasto alocado. Certifique-se de definir um pasto ativo para fins de rastreabilidade.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF1D1B16),
                                lineHeight = 15.sp
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "FAZENDAS ATIVAS",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF8B5E3C),
                    letterSpacing = 0.5.sp
                )
                TextButton(onClick = { viewModel.navigateTo(GadoProScreen.FAZENDAS) }) {
                    Text(
                        "Ver todas",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2D5A27),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        if (fazendas.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE8E6DF)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("Nenhuma fazenda cadastrada.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    }
                }
            }
        } else {
            val chunks = fazendas.take(2)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    chunks.forEachIndexed { index, fazenda ->
                        val count = animais.count { it.fazendaId == fazenda.id }
                        Card(
                            onClick = { viewModel.navigateTo(GadoProScreen.ANIMAIS) },
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFE8E6DF)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(if (index % 2 == 0) Color(0xFFD8E7D1) else Color(0xFFEBDDB2).copy(alpha = 0.3f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        if (index % 2 == 0) Icons.Default.LocationOn else Icons.Default.Home,
                                        contentDescription = null,
                                        tint = if (index % 2 == 0) Color(0xFF2D5A27) else Color(0xFF8B5E3C),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    fazenda.nome,
                                    fontWeight = FontWeight.ExtraBold,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF1D1B16),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "$count animais",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF8B5E3C),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Cód: ${fazenda.codigo}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Activities section (Últimas Pesagens)
        item {
            Text(
                "ÚLTIMAS PESAGENS",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF8B5E3C),
                letterSpacing = 0.5.sp,
                modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
            )
        }

        val recentPesagens = pesagens.sortedByDescending { it.dataPesagem }.take(3)
        if (recentPesagens.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE8E6DF)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("Nenhum registro de pesagem recente.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    }
                }
            }
        } else {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE8E6DF)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        recentPesagens.forEachIndexed { idx, pesagem ->
                            val animal = animais.firstOrNull { it.siglaUsual == pesagem.animalSiglaUsual }
                            val pastoName = pastos.firstOrNull { it.id == pesagem.pastoId }?.nome ?: "Geral"
                            val fazendaName = fazendas.firstOrNull { it.id == pesagem.fazendaId }?.nome ?: "Geral"
                            
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.navigateTo(GadoProScreen.PESAGENS) }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFFFBF9F1))
                                            .border(1.dp, Color(0xFFE8E6DF), RoundedCornerShape(8.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            pesagem.animalSiglaUsual,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.sp,
                                            color = Color(0xFF1D1B16)
                                        )
                                    }
                                    Column {
                                        Text(
                                            animal?.nomeCompleto ?: animal?.categoria ?: "Animal",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFF1D1B16)
                                        )
                                        Text(
                                            "$fazendaName • $pastoName",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.Gray
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        "${pesagem.peso} kg",
                                        fontWeight = FontWeight.ExtraBold,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF1D1B16)
                                    )
                                    Text(
                                        "+1.2kg/dia",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF2D5A27),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            if (idx < recentPesagens.size - 1) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(Color(0xFFF5F5F0))
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                "AÇÕES RÁPIDAS",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF8B5E3C),
                letterSpacing = 0.5.sp,
                modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
            )
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.navigateTo(GadoProScreen.ANIMAIS) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Novo Animal", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { viewModel.navigateTo(GadoProScreen.PESAGENS) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5E3C))
                ) {
                    Icon(Icons.Default.LineWeight, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Registrar Pesagem", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { viewModel.navigateTo(GadoProScreen.MOVIMENTACOES) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F7E5C))
                ) {
                    Icon(Icons.Default.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Transferir Pasto", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// --- Reusable Entity Form & List Manager (Saves lots of code size!) ---
@Composable
fun <T> GenericManagerScreen(
    title: String,
    items: List<T>,
    itemTitle: (T) -> String,
    itemSubtitle: (T) -> String,
    onDelete: (T) -> Unit,
    onAddClick: () -> Unit,
    formContent: @Composable () -> Unit = {}
) {
    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        title.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF8B5E3C),
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        "Gerenciamento",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1D1B16)
                    )
                }
                Button(
                    onClick = onAddClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Novo", fontWeight = FontWeight.Bold)
                }
            }

            if (items.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Nenhum registro encontrado. Adicione um novo no botão acima.", color = Color.Gray, textAlign = TextAlign.Center)
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(items) { item ->
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, Color(0xFFE8E6DF)),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        itemTitle(item),
                                        fontWeight = FontWeight.ExtraBold,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color(0xFF1D1B16)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        itemSubtitle(item),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray
                                    )
                                }
                                IconButton(
                                    onClick = { onDelete(item) },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFCEFD8))
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Excluir",
                                        tint = Color(0xFF8B5E3C),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        formContent()
    }
}

// --- 2. Fazendas Screen ---
@Composable
fun FazendasScreen(viewModel: GadoProViewModel) {
    val fazendas by viewModel.fazendas.collectAsStateWithLifecycle()
    val pastos by viewModel.pastos.collectAsStateWithLifecycle()
    val animais by viewModel.animais.collectAsStateWithLifecycle()

    var showDialog by remember { mutableStateOf(false) }
    var expandedFazendaId by remember { mutableStateOf<Int?>(null) }
    var expandedPastoId by remember { mutableStateOf<Int?>(null) }
    
    var nome by remember { mutableStateOf("") }
    var codigo by remember { mutableStateOf("") }
    var localizacao by remember { mutableStateOf("") }
    var proprietario by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "PROPRIEDADES RURAIS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF8B5E3C),
                    letterSpacing = 0.5.sp
                )
                Text(
                    "Fazendas & Rebanho",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1D1B16)
                )
            }
            Button(
                onClick = { showDialog = true },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Nova Fazenda", fontWeight = FontWeight.Bold)
            }
        }

        if (fazendas.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    "Nenhuma fazenda cadastrada.\nAdicione uma nova no botão acima para começar.",
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(fazendas) { fazenda ->
                    val isFazendaExpanded = expandedFazendaId == fazenda.id
                    val farmPastos = pastos.filter { it.fazendaId == fazenda.id }
                    val farmAnimalsCount = animais.count { it.fazendaId == fazenda.id }

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color(0xFFE8E6DF)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Farm header row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        expandedFazendaId = if (isFazendaExpanded) null else fazenda.id
                                    },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFE8F2E3)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Home,
                                            contentDescription = null,
                                            tint = Color(0xFF2D5A27),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            fazenda.nome,
                                            fontWeight = FontWeight.ExtraBold,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = Color(0xFF1D1B16)
                                        )
                                        Text(
                                            "Cód: ${fazenda.codigo} | Proprietário: ${fazenda.proprietario}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.Gray
                                        )
                                        Text(
                                            "Localização: ${fazenda.localizacao.ifEmpty { "Não informada" }}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.Gray
                                        )
                                    }
                                }
                                
                                Column(horizontalAlignment = Alignment.End) {
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFFF0EBE1), RoundedCornerShape(12.dp))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            "$farmAnimalsCount cab.",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF8B5E3C)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Icon(
                                        if (isFazendaExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Expandir",
                                        tint = Color.Gray
                                    )
                                }
                            }

                            // Expanded Section (Pastures and Animals)
                            if (isFazendaExpanded) {
                                Spacer(modifier = Modifier.height(16.dp))
                                HorizontalDivider(color = Color(0xFFF2EFE9))
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "PASTOS DA FAZENDA (${farmPastos.size})",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF8B5E3C)
                                    )
                                    IconButton(
                                        onClick = { viewModel.deleteFazenda(fazenda) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Excluir Fazenda",
                                            tint = Color(0xFFD32F2F),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                if (farmPastos.isEmpty()) {
                                    Text(
                                        "Nenhum pasto cadastrado nesta fazenda. Vá para a tela de Gestão de Pastos para criar pastos.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray,
                                        fontStyle = FontStyle.Italic,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                } else {
                                    farmPastos.forEach { pasto ->
                                        val isPastoExpanded = expandedPastoId == pasto.id
                                        val pastoAnimals = animais.filter { it.pastoId == pasto.id && it.fazendaId == fazenda.id }

                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFDFCF9)),
                                            border = BorderStroke(1.dp, Color(0xFFEFECE6)),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable {
                                                            expandedPastoId = if (isPastoExpanded) null else pasto.id
                                                        },
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            Icons.Default.Landscape,
                                                            contentDescription = null,
                                                            tint = Color(0xFF5A7B54),
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Column {
                                                            Text(
                                                                pasto.nome,
                                                                fontWeight = FontWeight.Bold,
                                                                style = MaterialTheme.typography.bodyMedium,
                                                                color = Color(0xFF1D1B16)
                                                            )
                                                            Text(
                                                                "Capacidade Máxima: ${pasto.capacidadeEstimada} animais",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = Color.Gray
                                                            )
                                                        }
                                                    }
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Box(
                                                            modifier = Modifier
                                                                .background(Color(0xFFE8F2E3), RoundedCornerShape(8.dp))
                                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                                        ) {
                                                            Text(
                                                                "${pastoAnimals.size} animais",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.Bold,
                                                                color = Color(0xFF2D5A27)
                                                            )
                                                        }
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Icon(
                                                            if (isPastoExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                                            contentDescription = "Expandir Pasto",
                                                            tint = Color.Gray,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }

                                                if (isPastoExpanded) {
                                                    Spacer(modifier = Modifier.height(10.dp))
                                                    HorizontalDivider(color = Color(0xFFEFECE6))
                                                    Spacer(modifier = Modifier.height(8.dp))

                                                    if (pastoAnimals.isEmpty()) {
                                                        Text(
                                                            "Nenhum animal neste pasto.",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = Color.Gray,
                                                            fontStyle = FontStyle.Italic,
                                                            modifier = Modifier.padding(start = 8.dp, top = 4.dp, bottom = 4.dp)
                                                        )
                                                    } else {
                                                        pastoAnimals.forEach { animal ->
                                                            Row(
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .clickable {
                                                                        viewModel.selectAnimal(animal.siglaUsual)
                                                                    }
                                                                    .padding(vertical = 6.dp, horizontal = 8.dp)
                                                                    .background(Color(0xFFF9F7F2), RoundedCornerShape(8.dp))
                                                                    .padding(8.dp),
                                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .size(32.dp)
                                                                            .clip(CircleShape)
                                                                            .background(Color(0xFFD8E7D1)),
                                                                        contentAlignment = Alignment.Center
                                                                    ) {
                                                                        Text(
                                                                            animal.siglaUsual.take(3).uppercase(),
                                                                            fontWeight = FontWeight.Bold,
                                                                            fontSize = 10.sp,
                                                                            color = Color(0xFF2D5A27)
                                                                        )
                                                                    }
                                                                    Spacer(modifier = Modifier.width(8.dp))
                                                                    Column {
                                                                        Text(
                                                                            animal.siglaUsual,
                                                                            fontWeight = FontWeight.ExtraBold,
                                                                            style = MaterialTheme.typography.bodyMedium,
                                                                            color = Color(0xFF1D1B16)
                                                                        )
                                                                        Text(
                                                                            "${animal.nomeCompleto} | ${animal.raca} | ${animal.faseProdutiva}",
                                                                            style = MaterialTheme.typography.bodySmall,
                                                                            color = Color.Gray
                                                                        )
                                                                    }
                                                                }
                                                                
                                                                Box(
                                                                    modifier = Modifier
                                                                        .background(Color(0xFFF5EFEB), RoundedCornerShape(6.dp))
                                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                                ) {
                                                                    Text(
                                                                        "${animal.ultimoPeso} kg",
                                                                        style = MaterialTheme.typography.labelSmall,
                                                                        fontWeight = FontWeight.Bold,
                                                                        color = Color(0xFF8B5E3C)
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
                    }
                }
            }
        }
    }

    if (showDialog) {
        Dialog(onDismissRequest = { showDialog = false }) {
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.padding(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Cadastrar Fazenda", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(value = nome, onValueChange = { nome = it }, label = { Text("Nome da Fazenda") })
                    OutlinedTextField(value = codigo, onValueChange = { codigo = it }, label = { Text("Código") })
                    OutlinedTextField(value = localizacao, onValueChange = { localizacao = it }, label = { Text("Localização") })
                    OutlinedTextField(value = proprietario, onValueChange = { proprietario = it }, label = { Text("Proprietário") })
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showDialog = false }) { Text("Cancelar") }
                        Button(onClick = {
                            if (nome.isNotEmpty() && codigo.isNotEmpty()) {
                                viewModel.addFazenda(Fazenda(nome = nome, codigo = codigo, localizacao = localizacao, proprietario = proprietario))
                                showDialog = false
                                nome = ""
                                codigo = ""
                                localizacao = ""
                                proprietario = ""
                            }
                        }) { Text("Salvar") }
                    }
                }
            }
        }
    }
}

// --- 4. Pastos Screen ---
@Composable
fun PastosScreen(viewModel: GadoProViewModel) {
    val pastos by viewModel.pastos.collectAsStateWithLifecycle()
    val fazendas by viewModel.fazendas.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }
    
    var nome by remember { mutableStateOf("") }
    var selectedFazendaId by remember { mutableStateOf(0) }
    var capacidade by remember { mutableStateOf("100") }

    GenericManagerScreen(
        title = "Pastos",
        items = pastos,
        itemTitle = { it.nome },
        itemSubtitle = { pasto ->
            val fazendaNome = fazendas.find { it.id == pasto.fazendaId }?.nome ?: "Fazenda Desconhecida"
            "Fazenda: $fazendaNome | Capacidade Estimada: ${pasto.capacidadeEstimada} | Situação: ${pasto.situacao}"
        },
        onDelete = { viewModel.deletePasto(it) },
        onAddClick = { showDialog = true }
    ) {
        if (showDialog) {
            Dialog(onDismissRequest = { showDialog = false }) {
                Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Cadastrar Pasto", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(value = nome, onValueChange = { nome = it }, label = { Text("Nome/Código do Pasto") })
                        OutlinedTextField(value = capacidade, onValueChange = { capacidade = it }, label = { Text("Capacidade Estimada") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Selecionar Fazenda:", fontWeight = FontWeight.Medium)
                        fazendas.forEach { fazenda ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = selectedFazendaId == fazenda.id, onClick = { selectedFazendaId = fazenda.id })
                                Text(fazenda.nome, modifier = Modifier.padding(start = 4.dp))
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { showDialog = false }) { Text("Cancelar") }
                            Button(onClick = {
                                if (nome.isNotEmpty()) {
                                    viewModel.addPasto(Pasto(nome = nome, fazendaId = selectedFazendaId, capacidadeEstimada = capacidade.toIntOrNull() ?: 100))
                                    showDialog = false
                                }
                            }) { Text("Salvar") }
                        }
                    }
                }
            }
        }
    }
}

// --- 5. Animais Screen ---
@Composable
fun AnimaisScreen(viewModel: GadoProViewModel, filterPhase: String? = null) {
    val context = LocalContext.current
    val animais by viewModel.animais.collectAsStateWithLifecycle()
    val fazendas by viewModel.fazendas.collectAsStateWithLifecycle()
    val pastos by viewModel.pastos.collectAsStateWithLifecycle()
    val categorias by viewModel.categorias.collectAsStateWithLifecycle()
    val selectedAnimalSigla by viewModel.selectedAnimalSigla.collectAsStateWithLifecycle()
    val selectedAnimalDetail by viewModel.selectedAnimalDetail.collectAsStateWithLifecycle()

    var showFormDialog by remember { mutableStateOf(false) }
    var siglaUsual by remember { mutableStateOf("") }
    var sisbov by remember { mutableStateOf("") }
    var nomeCompleto by remember { mutableStateOf("") }
    var selectedFazendaId by remember { mutableStateOf(0) }
    var selectedPastoId by remember { mutableStateOf(0) }
    var selectedFase by remember { mutableStateOf("Cria") }
    var selectedSexo by remember { mutableStateOf("M") }
    var raca by remember { mutableStateOf("Nelore") }
    var selectedCategoria by remember { mutableStateOf("Bezerro") }

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    val filteredList = animais.filter { animal ->
        val matchesPhase = filterPhase == null || animal.faseProdutiva == filterPhase
        val matchesSearch = animal.siglaUsual.lowercase().contains(searchQuery.lowercase()) ||
                animal.nomeCompleto.lowercase().contains(searchQuery.lowercase()) ||
                animal.sisbov.lowercase().contains(searchQuery.lowercase())
        matchesPhase && matchesSearch
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = filterPhase?.let { "Fase: $it" } ?: "Animais",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Button(onClick = { showFormDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Novo Animal")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search Input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.searchQuery.value = it },
            label = { Text("Buscar por Sigla, Nome ou SISBOV") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredList.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Nenhum animal cadastrado correspondente aos filtros.")
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(filteredList) { animal ->
                    Card(
                        onClick = { viewModel.selectAnimal(animal.siglaUsual) },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color(0xFFE8E6DF)),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFD8E7D1)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    animal.siglaUsual.take(3).uppercase(),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF2D5A27),
                                    fontSize = 12.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    animal.siglaUsual, 
                                    fontWeight = FontWeight.ExtraBold, 
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color(0xFF1D1B16)
                                )
                                Text(
                                    "${animal.nomeCompleto} | ${animal.raca} | ${animal.categoria}", 
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                                Text(
                                    "Fase: ${animal.faseProdutiva} | Peso: ${animal.ultimoPeso}kg", 
                                    style = MaterialTheme.typography.bodySmall, 
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF8B5E3C)
                                )
                            }
                            Icon(
                                Icons.Default.ArrowForwardIos, 
                                contentDescription = null, 
                                modifier = Modifier.size(16.dp),
                                tint = Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }

    // Detail Dialog / Slide Over
    if (selectedAnimalSigla != null && selectedAnimalDetail != null) {
        val animal = selectedAnimalDetail!!
        Dialog(onDismissRequest = { viewModel.selectAnimal(null) }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth()
                    .heightIn(max = 550.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(animal.siglaUsual, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(animal.nomeCompleto, style = MaterialTheme.typography.bodyLarge)
                        }
                        IconButton(onClick = { viewModel.selectAnimal(null) }) { Icon(Icons.Default.Close, contentDescription = "Fechar") }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    Text("Informações Principais", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    val fazendaNome = fazendas.find { it.id == animal.fazendaId }?.nome ?: "Não informada"
                    val pastoNome = pastos.find { it.id == animal.pastoId }?.nome ?: "Não informado"
                    Text("• Fazenda: $fazendaNome")
                    Text("• Pasto: $pastoNome")
                    Text("• Gênero / Sexo: ${if (animal.sexo == "M") "Macho" else "Fêmea"}")
                    Text("• Raça: ${animal.raca} | Pelagem: ${animal.pelagem}")
                    Text("• Categoria: ${animal.categoria}")
                    Text("• Fase Produtiva: ${animal.faseProdutiva}")
                    Text("• SISBOV: ${animal.sisbov.ifEmpty { "Não cadastrado" }}")
                    Text("• Chip Eletrônico: ${animal.chipEletronico.ifEmpty { "Sem Chip" }}")
                    Text("• Último Peso: ${animal.ultimoPeso} kg")
                    Text("• Responsável: ${animal.responsavel.ifEmpty { "Sem responsável" }}")
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Genealogia Básica", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("• Genética Pai: Nelore PO")
                    Text("• Genética Mãe: Matriz Nelore")
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.deleteAnimal(animal) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Excluir Animal")
                    }
                }
            }
        }
    }

    // Add Animal Dialog Form
    if (showFormDialog) {
        Dialog(onDismissRequest = { showFormDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Novo Cadastro de Animal", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(value = siglaUsual, onValueChange = { siglaUsual = it }, label = { Text("Sigla Usual (Obrigatório e Único)") })
                    OutlinedTextField(value = nomeCompleto, onValueChange = { nomeCompleto = it }, label = { Text("Nome Completo") })
                    OutlinedTextField(value = sisbov, onValueChange = { sisbov = it }, label = { Text("SISBOV") })
                    OutlinedTextField(value = raca, onValueChange = { raca = it }, label = { Text("Raça") })

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Sexo:", fontWeight = FontWeight.Medium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = selectedSexo == "M", onClick = { selectedSexo = "M" })
                        Text("Macho")
                        Spacer(modifier = Modifier.width(16.dp))
                        RadioButton(selected = selectedSexo == "F", onClick = { selectedSexo = "F" })
                        Text("Fêmea")
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Selecionar Fazenda:", fontWeight = FontWeight.Bold)
                    fazendas.forEach { fazenda ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = selectedFazendaId == fazenda.id,
                                onClick = { 
                                    selectedFazendaId = fazenda.id
                                    selectedPastoId = 0
                                }
                            )
                            Text(fazenda.nome, modifier = Modifier.padding(start = 4.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Selecionar Pasto:", fontWeight = FontWeight.Bold)
                    val filteredPastos = pastos.filter { it.fazendaId == selectedFazendaId }
                    if (filteredPastos.isEmpty()) {
                        Text("Nenhum pasto cadastrado nesta fazenda.", style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontStyle = FontStyle.Italic)
                    } else {
                        filteredPastos.forEach { pasto ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = selectedPastoId == pasto.id,
                                    onClick = { selectedPastoId = pasto.id }
                                )
                                Text(pasto.nome, modifier = Modifier.padding(start = 4.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Fase Produtiva:", fontWeight = FontWeight.Medium)
                    listOf("Cria", "Recria", "Engorda").forEach { fase ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = selectedFase == fase, onClick = { selectedFase = fase })
                            Text(fase)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showFormDialog = false }) { Text("Cancelar") }
                        Button(onClick = {
                            if (siglaUsual.isNotEmpty()) {
                                val animal = Animal(
                                    siglaUsual = siglaUsual,
                                    nomeCompleto = nomeCompleto,
                                    sexo = selectedSexo,
                                    raca = raca,
                                    faseProdutiva = selectedFase,
                                    categoria = selectedCategoria,
                                    sisbov = sisbov,
                                    fazendaId = selectedFazendaId,
                                    pastoId = selectedPastoId
                                )
                                viewModel.addAnimal(animal) { success ->
                                    if (success) showFormDialog = false
                                }
                            } else {
                                Toast.makeText(context, "A Sigla Usual é obrigatória!", Toast.LENGTH_SHORT).show()
                            }
                        }) { Text("Confirmar") }
                    }
                }
            }
        }
    }
}

// --- 6. Categorias Screen ---
@Composable
fun CategoriasScreen(viewModel: GadoProViewModel) {
    val categorias by viewModel.categorias.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }
    var nome by remember { mutableStateOf("") }

    GenericManagerScreen(
        title = "Categorias de Gado",
        items = categorias,
        itemTitle = { it.nome },
        itemSubtitle = { "Categoria para triagem rápida" },
        onDelete = { viewModel.deleteCategoria(it) },
        onAddClick = { showDialog = true }
    ) {
        if (showDialog) {
            Dialog(onDismissRequest = { showDialog = false }) {
                Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.padding(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Cadastrar Categoria", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(value = nome, onValueChange = { nome = it }, label = { Text("Nome da Categoria") })
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { showDialog = false }) { Text("Cancelar") }
                            Button(onClick = {
                                if (nome.isNotEmpty()) {
                                    viewModel.addCategoria(Categoria(nome = nome))
                                    showDialog = false
                                }
                            }) { Text("Salvar") }
                        }
                    }
                }
            }
        }
    }
}

// --- 7. Pesagens Screen ---
@Composable
fun PesagensScreen(viewModel: GadoProViewModel) {
    val pesagens by viewModel.pesagens.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }
    
    var animalSigla by remember { mutableStateOf("") }
    var peso by remember { mutableStateOf("") }
    var finalidade by remember { mutableStateOf("Rotina") }
    var responsavel by remember { mutableStateOf("") }

    GenericManagerScreen(
        title = "Histórico de Pesagens",
        items = pesagens,
        itemTitle = { "Animal: ${it.animalSiglaUsual} -> ${it.peso} kg" },
        itemSubtitle = { "Finalidade: ${it.finalidadePesagem} | Resp: ${it.responsavel} | Data: ${DateFormatter.format(it.dataPesagem)}" },
        onDelete = { viewModel.deletePesagem(it) },
        onAddClick = { showDialog = true }
    ) {
        if (showDialog) {
            Dialog(onDismissRequest = { showDialog = false }) {
                Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.padding(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Registrar Pesagem", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(value = animalSigla, onValueChange = { animalSigla = it }, label = { Text("Sigla Usual do Animal") })
                        OutlinedTextField(value = peso, onValueChange = { peso = it }, label = { Text("Peso (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        OutlinedTextField(value = finalidade, onValueChange = { finalidade = it }, label = { Text("Finalidade") })
                        OutlinedTextField(value = responsavel, onValueChange = { responsavel = it }, label = { Text("Responsável") })
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { showDialog = false }) { Text("Cancelar") }
                            Button(onClick = {
                                val pesoD = peso.toDoubleOrNull()
                                if (animalSigla.isNotEmpty() && pesoD != null) {
                                    viewModel.addPesagem(PesagemAnimal(animalSiglaUsual = animalSigla, peso = pesoD, finalidadePesagem = finalidade, responsavel = responsavel))
                                    showDialog = false
                                }
                            }) { Text("Confirmar") }
                        }
                    }
                }
            }
        }
    }
}

// --- 8. Movimentações Screen ---
@Composable
fun MovimentacoesScreen(viewModel: GadoProViewModel) {
    val movimentacoes by viewModel.movimentacoes.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }

    var animalSigla by remember { mutableStateOf("") }
    var destinoId by remember { mutableStateOf("1") }
    var responsavel by remember { mutableStateOf("") }
    var motivo by remember { mutableStateOf("Troca de pasto") }

    GenericManagerScreen(
        title = "Movimentações de Pasto",
        items = movimentacoes,
        itemTitle = { "Animal: ${it.animalSiglaUsual} -> Pasto Destino ID: ${it.pastoDestinoId}" },
        itemSubtitle = { "Motivo: ${it.motivo} | Resp: ${it.responsavel} | Data: ${DateFormatter.format(it.dataMovimentacao)}" },
        onDelete = { viewModel.deleteMovimentacao(it) },
        onAddClick = { showDialog = true }
    ) {
        if (showDialog) {
            Dialog(onDismissRequest = { showDialog = false }) {
                Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.padding(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Registrar Transferência", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(value = animalSigla, onValueChange = { animalSigla = it }, label = { Text("Sigla Usual do Animal") })
                        OutlinedTextField(value = destinoId, onValueChange = { destinoId = it }, label = { Text("ID Pasto de Destino") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        OutlinedTextField(value = motivo, onValueChange = { motivo = it }, label = { Text("Motivo da Transferência") })
                        OutlinedTextField(value = responsavel, onValueChange = { responsavel = it }, label = { Text("Responsável") })
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { showDialog = false }) { Text("Cancelar") }
                            Button(onClick = {
                                val dest = destinoId.toIntOrNull() ?: 1
                                if (animalSigla.isNotEmpty()) {
                                    viewModel.addMovimentacao(MovimentacaoAnimal(animalSiglaUsual = animalSigla, pastoDestinoId = dest, motivo = motivo, responsavel = responsavel))
                                    showDialog = false
                                }
                            }) { Text("Confirmar") }
                        }
                    }
                }
            }
        }
    }
}

// --- 9. Nascimentos Screen ---
@Composable
fun NascimentosScreen(viewModel: GadoProViewModel) {
    val nascimentos by viewModel.nascimentos.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }

    var bezerroSigla by remember { mutableStateOf("") }
    var maeSigla by remember { mutableStateOf("") }
    var paiSigla by remember { mutableStateOf("") }
    var pesoNasc by remember { mutableStateOf("35.0") }
    var selectedSexo by remember { mutableStateOf("M") }

    GenericManagerScreen(
        title = "Nascimentos e Cria",
        items = nascimentos,
        itemTitle = { "Bezerro: ${it.bezerroSiglaUsual} (Mãe: ${it.maeSiglaUsual})" },
        itemSubtitle = { "Peso: ${it.pesoAoNascer}kg | Pai: ${it.paiSiglaUsual} | Data: ${DateFormatter.format(it.dataNascimento)}" },
        onDelete = { viewModel.deleteNascimento(it) },
        onAddClick = { showDialog = true }
    ) {
        if (showDialog) {
            Dialog(onDismissRequest = { showDialog = false }) {
                Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Registrar Nascimento", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(value = bezerroSigla, onValueChange = { bezerroSigla = it }, label = { Text("Sigla Usual do Bezerro") })
                        OutlinedTextField(value = maeSigla, onValueChange = { maeSigla = it }, label = { Text("Sigla Usual da Mãe/Matriz") })
                        OutlinedTextField(value = paiSigla, onValueChange = { paiSigla = it }, label = { Text("Sigla do Pai (Touro/Sêmen)") })
                        OutlinedTextField(value = pesoNasc, onValueChange = { pesoNasc = it }, label = { Text("Peso ao Nascer (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Sexo:", fontWeight = FontWeight.Medium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = selectedSexo == "M", onClick = { selectedSexo = "M" })
                            Text("Macho (Bezerro)")
                            Spacer(modifier = Modifier.width(16.dp))
                            RadioButton(selected = selectedSexo == "F", onClick = { selectedSexo = "F" })
                            Text("Fêmea (Bezerra)")
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { showDialog = false }) { Text("Cancelar") }
                            Button(onClick = {
                                val pesoD = pesoNasc.toDoubleOrNull() ?: 35.0
                                if (bezerroSigla.isNotEmpty()) {
                                    viewModel.addNascimento(Nascimento(bezerroSiglaUsual = bezerroSigla, maeSiglaUsual = maeSigla, paiSiglaUsual = paiSigla, pesoAoNascer = pesoD, sexo = selectedSexo))
                                    showDialog = false
                                }
                            }) { Text("Confirmar") }
                        }
                    }
                }
            }
        }
    }
}

// --- 10. Genealogia Screen ---
@Composable
fun GenealogiaScreen(viewModel: GadoProViewModel) {
    val animais by viewModel.animais.collectAsStateWithLifecycle()
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Árvore Genealógica", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(12.dp))
        Text("Relação de parentesco do rebanho cadastrado:", style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(8.dp))
        
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(animais) { animal ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Animal: ${animal.siglaUsual}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Pai: [Nelore PO Genética]", style = MaterialTheme.typography.bodyMedium)
                            Text("Mãe: [Matriz Nelore]", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

// --- 11. Reprodução Screen ---
@Composable
fun ReproducaoScreen(viewModel: GadoProViewModel) {
    val reproducoes by viewModel.reproducoes.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }

    var matrizSigla by remember { mutableStateOf("") }
    var touroUsed by remember { mutableStateOf("") }
    var tipoCobertura by remember { mutableStateOf("Inseminação") }

    GenericManagerScreen(
        title = "Estação de Reprodução",
        items = reproducoes,
        itemTitle = { "Matriz: ${it.matrizSiglaUsual} | Cobertura: ${it.tipoCobertura}" },
        itemSubtitle = { "Touro: ${it.touroUtilizado} | Prenhez: ${it.diagnosticoPrenhez} | Data: ${DateFormatter.format(it.dataCobertura)}" },
        onDelete = { viewModel.deleteReproducao(it) },
        onAddClick = { showDialog = true }
    ) {
        if (showDialog) {
            Dialog(onDismissRequest = { showDialog = false }) {
                Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.padding(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Registrar Cobertura", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(value = matrizSigla, onValueChange = { matrizSigla = it }, label = { Text("Sigla Usual da Matriz") })
                        OutlinedTextField(value = touroUsed, onValueChange = { touroUsed = it }, label = { Text("Touro Utilizado") })
                        OutlinedTextField(value = tipoCobertura, onValueChange = { tipoCobertura = it }, label = { Text("Tipo (Monta/Inseminação)") })
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { showDialog = false }) { Text("Cancelar") }
                            Button(onClick = {
                                if (matrizSigla.isNotEmpty()) {
                                    viewModel.addReproducao(ReproducaoAcasalamento(matrizSiglaUsual = matrizSigla, touroUtilizado = touroUsed, tipoCobertura = tipoCobertura))
                                    showDialog = false
                                }
                            }) { Text("Confirmar") }
                        }
                    }
                }
            }
        }
    }
}

// --- 12. IATF Screen ---
@Composable
fun IatfScreen(viewModel: GadoProViewModel) {
    val iatfs by viewModel.iatfs.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }

    var nomeProto by remember { mutableStateOf("") }
    var medicamentos by remember { mutableStateOf("") }

    GenericManagerScreen(
        title = "Protocolos IATF",
        items = iatfs,
        itemTitle = { it.nomeProtocolo },
        itemSubtitle = { "Medicamentos: ${it.medicamentosUtilizados} | Duração: ${it.diasProtocolo} dias" },
        onDelete = { viewModel.deleteProtocoloIATF(it) },
        onAddClick = { showDialog = true }
    ) {
        if (showDialog) {
            Dialog(onDismissRequest = { showDialog = false }) {
                Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.padding(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Criar Protocolo IATF", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(value = nomeProto, onValueChange = { nomeProto = it }, label = { Text("Nome do Protocolo") })
                        OutlinedTextField(value = medicamentos, onValueChange = { medicamentos = it }, label = { Text("Medicamentos e Hormônios") })
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { showDialog = false }) { Text("Cancelar") }
                            Button(onClick = {
                                if (nomeProto.isNotEmpty()) {
                                    viewModel.addProtocoloIATF(ProtocoloIATF(nomeProtocolo = nomeProto, medicamentosUtilizados = medicamentos))
                                    showDialog = false
                                }
                            }) { Text("Confirmar") }
                        }
                    }
                }
            }
        }
    }
}

// --- 13. SISBOV Screen ---
@Composable
fun SisbovScreen(viewModel: GadoProViewModel) {
    val animais by viewModel.animais.collectAsStateWithLifecycle()
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Livro Registro SISBOV", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(12.dp))
        Text("Animais identificados sob as regras de rastreabilidade oficial:", style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(8.dp))
        
        val sisbovList = animais.filter { it.sisbov.isNotEmpty() }
        if (sisbovList.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Nenhum animal com SISBOV cadastrado no momento.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(sisbovList) { animal ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Sigla: ${animal.siglaUsual}", fontWeight = FontWeight.Bold)
                                Text("SISBOV: ${animal.sisbov}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                            Badge(containerColor = MaterialTheme.colorScheme.primary) { Text("Rastreado") }
                        }
                    }
                }
            }
        }
    }
}

// --- 14. Sanidade Screen ---
@Composable
fun SanidadeScreen(viewModel: GadoProViewModel) {
    val sanidades by viewModel.sanidades.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }

    var animalSigla by remember { mutableStateOf("") }
    var medicamento by remember { mutableStateOf("") }
    var dose by remember { mutableStateOf("2.0") }

    GenericManagerScreen(
        title = "Sanidade e Medicamentos",
        items = sanidades,
        itemTitle = { "Animal: ${it.animalSiglaUsual} -> ${it.nomeMedicamento}" },
        itemSubtitle = { "Dose: ${it.dose} ${it.unidade} | Protocolo: ${it.protocolo} | Data: ${DateFormatter.format(it.dataAplicacao)}" },
        onDelete = { viewModel.deleteSanidade(it) },
        onAddClick = { showDialog = true }
    ) {
        if (showDialog) {
            Dialog(onDismissRequest = { showDialog = false }) {
                Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.padding(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Registrar Vacina/Medicação", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(value = animalSigla, onValueChange = { animalSigla = it }, label = { Text("Sigla Usual do Animal") })
                        OutlinedTextField(value = medicamento, onValueChange = { medicamento = it }, label = { Text("Nome do Medicamento/Vacina") })
                        OutlinedTextField(value = dose, onValueChange = { dose = it }, label = { Text("Dose (ml)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { showDialog = false }) { Text("Cancelar") }
                            Button(onClick = {
                                val doseD = dose.toDoubleOrNull() ?: 2.0
                                if (animalSigla.isNotEmpty() && medicamento.isNotEmpty()) {
                                    viewModel.addSanidade(SanidadeMedicamento(animalSiglaUsual = animalSigla, nomeMedicamento = medicamento, dose = doseD))
                                    showDialog = false
                                }
                            }) { Text("Confirmar") }
                        }
                    }
                }
            }
        }
    }
}

// --- 15. Relatórios Screen ---
@Composable
fun RelatoriosScreen(viewModel: GadoProViewModel) {
    val context = LocalContext.current
    val animais by viewModel.animais.collectAsStateWithLifecycle()
    val pesagens by viewModel.pesagens.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Painel de Relatórios", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Exportar Inventário de Animais", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text("Gera um arquivo de planilha no formato CSV com todos os dados dos animais.", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 8.dp))
                Button(
                    onClick = {
                        val csv = StringBuilder("SiglaUsual,NomeCompleto,FaseProdutiva,Categoria,Sexo,Raça,UltimoPeso\n")
                        animais.forEach {
                            csv.append("${it.siglaUsual},${it.nomeCompleto},${it.faseProdutiva},${it.categoria},${it.sexo},${it.raca},${it.ultimoPeso}\n")
                        }
                        shareCsvData(context, "gado_pro_inventario.csv", csv.toString())
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Exportar Inventário (CSV)")
                }
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Exportar Histórico de Pesagens", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text("Gera um CSV contendo todas as pesagens executadas com o respectivo ganho de peso.", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 8.dp))
                Button(
                    onClick = {
                        val csv = StringBuilder("AnimalSigla,Peso,Finalidade,DataPesagem\n")
                        pesagens.forEach {
                            csv.append("${it.animalSiglaUsual},${it.peso},${it.finalidadePesagem},${DateFormatter.format(it.dataPesagem)}\n")
                        }
                        shareCsvData(context, "gado_pro_pesagens.csv", csv.toString())
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Exportar Pesagens (CSV)")
                }
            }
        }
    }
}

private fun shareCsvData(context: android.content.Context, filename: String, csvText: String) {
    try {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, csvText)
            type = "text/csv"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Exportar Relatório GadoPro")
        context.startActivity(shareIntent)
    } catch (e: Exception) {
        Toast.makeText(context, "Erro ao compartilhar arquivo: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
    }
}

// --- 16. Import Screen ---
@Composable
fun ImportScreen(viewModel: GadoProViewModel) {
    var rawText by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("animais") }
    var statusText by remember { mutableStateOf("") }
    var errorLogs by remember { mutableStateOf<List<String>>(emptyList()) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("Importação de Dados", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Cole as linhas da sua planilha (separadas por tabulação ou vírgula) para carregar no banco de dados com validação imediata contra duplicidade de Sigla Usual.")
        
        Spacer(modifier = Modifier.height(16.dp))
        Text("Selecione o tipo de dado da planilha:", fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("animais", "pesagens", "nascimentos").forEach { type ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = selectedType == type, onClick = { selectedType = type })
                    Text(type.replaceFirstChar { it.uppercase() })
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = {
                if (selectedType == "animais") {
                    rawText = "SIG-101,Vaca Nelore,F,Nelore,Cria\nSIG-102,Boi Gordo,M,Nelore,Engorda\nSIG-101,Vaca Duplicada,F,Nelore,Cria\n"
                    statusText = "Dados de exemplo colados! Pronto para validar e importar."
                } else if (selectedType == "pesagens") {
                    rawText = "SIG-101,450.0,Rotina\nSIG-102,520.0,Controle Mensal\n"
                    statusText = "Exemplo de pesagens colado!"
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Carregar Dados de Teste")
        }

        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = rawText,
            onValueChange = { rawText = it },
            label = { Text("Cole as linhas da planilha aqui") },
            modifier = Modifier.fillMaxWidth().height(150.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                statusText = "Validando e Importando..."
                viewModel.importSpreadsheetData(selectedType, rawText) { count, errors ->
                    statusText = "Importação Concluída! Sucesso: $count registros importados."
                    errorLogs = errors
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Publish, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text("Validar e Importar Planilha")
        }

        if (statusText.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(statusText, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }

        if (errorLogs.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("Relatório de Conflitos / Erros de Validação:", fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
            errorLogs.forEach { err ->
                Text("⚠️ $err", color = Color(0xFFD32F2F), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
            }
        }
    }
}

// --- 17. Config Screen ---
@Composable
fun ConfigScreen(viewModel: GadoProViewModel) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Configurações do GadoPro", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(16.dp))

        Text("Ajustes do Aplicativo", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Instalação do Banco Local (SQLite)", fontWeight = FontWeight.Bold)
                Text("GadoPro armazena todos os registros localmente no seu dispositivo. Você pode exportar backups em CSV na tela de Relatórios a qualquer momento.", style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(12.dp))
                Text("GadoPro Agro - Versão 1.0.0", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
