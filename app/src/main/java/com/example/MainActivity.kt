package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.AppStrings
import com.example.data.model.Commodity
import com.example.data.model.UserRole
import com.example.ui.components.LanguageDialog
import com.example.ui.screens.*
import com.example.ui.theme.AgriGold
import com.example.ui.theme.AgriPriceTheme
import com.example.ui.viewmodel.AgriMarketViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: AgriMarketViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AgriPriceTheme {
                AgriPriceApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgriPriceApp(viewModel: AgriMarketViewModel) {
    val language by viewModel.currentLanguage.collectAsState()
    val role by viewModel.currentRole.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val selectedCommodity by viewModel.selectedCommodity.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()

    var isViewingDetail by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    if (showLanguageDialog) {
        LanguageDialog(
            currentLanguage = language,
            onLanguageSelected = { viewModel.setLanguage(it) },
            onDismiss = { showLanguageDialog = false }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (!isViewingDetail) {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("🇪🇹", fontSize = 18.sp)
                                }
                            }

                            Column {
                                Text(
                                    text = AppStrings.get("app_title", language),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "ETHIOPIA MARKET INTELLIGENCE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    },
                    actions = {
                        // Language Selector Action Button
                        OutlinedButton(
                            onClick = { showLanguageDialog = true },
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("btn_language_picker"),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                Icons.Default.Language,
                                contentDescription = "Language",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = language.localName,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        },
        bottomBar = {
            if (!isViewingDetail) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp
                ) {
                    val tabs = listOf(
                        Triple(0, AppStrings.get("tab_prices", language), Icons.Default.Storefront to Icons.Outlined.Storefront),
                        Triple(1, AppStrings.get("tab_markets", language), Icons.Default.LocationOn to Icons.Outlined.LocationOn),
                        Triple(2, AppStrings.get("tab_marketplace", language), Icons.Default.Handshake to Icons.Outlined.Handshake),
                        Triple(3, AppStrings.get("tab_ai_advisor", language), Icons.Default.AutoAwesome to Icons.Outlined.AutoAwesome),
                        Triple(4, if (role == UserRole.ADMIN) "Admin" else AppStrings.get("tab_alerts", language), (if (role == UserRole.ADMIN) Icons.Default.AdminPanelSettings else Icons.Default.Favorite) to (if (role == UserRole.ADMIN) Icons.Outlined.AdminPanelSettings else Icons.Outlined.FavoriteBorder))
                    )

                    tabs.forEach { (index, title, icons) ->
                        val isSelected = selectedTab == index
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { viewModel.setTab(index) },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) icons.first else icons.second,
                                    contentDescription = title,
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            label = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 10.sp,
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.testTag("nav_tab_$index")
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (isViewingDetail && selectedCommodity != null) {
                CommodityDetailScreen(
                    commodity = selectedCommodity!!,
                    viewModel = viewModel,
                    onBackClick = { isViewingDetail = false },
                    onNavigateToAiAdvisor = {
                        isViewingDetail = false
                        viewModel.setTab(3)
                    },
                    onNavigateToMarketplace = { _ ->
                        isViewingDetail = false
                        viewModel.setTab(2)
                    }
                )
            } else {
                when (selectedTab) {
                    0 -> HomeScreen(
                        viewModel = viewModel,
                        onCommodityClick = { commodity ->
                            viewModel.selectCommodity(commodity)
                            isViewingDetail = true
                        },
                        onOpenAiAdvisor = { viewModel.setTab(3) }
                    )
                    1 -> MarketsScreen(
                        viewModel = viewModel,
                        onCommodityClick = { commodity ->
                            viewModel.selectCommodity(commodity)
                            isViewingDetail = true
                        }
                    )
                    2 -> MarketplaceScreen(
                        viewModel = viewModel
                    )
                    3 -> AiAdvisorScreen(
                        viewModel = viewModel
                    )
                    4 -> {
                        if (role == UserRole.ADMIN) {
                            AdminEnumeratorScreen(viewModel = viewModel)
                        } else {
                            WatchlistAlertsScreen(
                                viewModel = viewModel,
                                onCommodityClick = { commodity ->
                                    viewModel.selectCommodity(commodity)
                                    isViewingDetail = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
