package com.example.ui.components

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.DexRepository
import com.example.data.wallet.WalletConnectExplorer
import com.example.data.wallet.WcExplorerWallet
import com.example.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun WalletConnectAllWalletsView(
    projectId: String = DexRepository.WALLETCONNECT_PROJECT_ID,
    onBack: () -> Unit,
    onDismiss: () -> Unit,
    onConnectedAddress: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var searchQuery by remember { mutableStateOf("") }
    var showQrMode by remember { mutableStateOf(false) }
    var wcCertifiedFilter by remember { mutableStateOf(true) }

    var sessionNonce by remember { mutableIntStateOf(0) }
    var wcUri by remember { mutableStateOf<String?>(null) }
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isPairingGenerating by remember { mutableStateOf(true) }
    var pairingError by remember { mutableStateOf<String?>(null) }
    var launchFeedback by remember { mutableStateOf<String?>(null) }
    var copiedUri by remember { mutableStateOf(false) }
    var pendingWalletLaunch by remember { mutableStateOf<WcExplorerWallet?>(null) }

    val curated = remember(projectId) { WalletConnectExplorer.curatedWallets(projectId) }
    var explorerWallets by remember { mutableStateOf<List<WcExplorerWallet>>(emptyList()) }
    var totalAvailableCount by remember { mutableIntStateOf(400) }
    var isLoadingWallets by remember { mutableStateOf(false) }

    fun launchWalletWithUri(wallet: WcExplorerWallet, uri: String) {
        launchFeedback = null
        val urls = WalletConnectExplorer.buildWalletConnectLaunchUrls(wallet, uri)
        for (candidate in urls) {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(candidate)))
                return
            } catch (_: Exception) {
            }
        }
        launchFeedback = "${wallet.name} app not found on device. Scan the QR code or copy wc: URL instead."
    }

    // Fetch live 400+ Web3 wallets from WalletConnect / Reown Explorer API with search support
    LaunchedEffect(projectId, searchQuery) {
        if (searchQuery.isNotBlank()) delay(250)
        isLoadingWallets = true
        val res = WalletConnectExplorer.fetchExplorerWallets(
            projectId = projectId,
            search = searchQuery,
            page = 1,
            entries = 80
        )
        res.onSuccess { (fetched, total) ->
            explorerWallets = fetched
            if (total > 0 && searchQuery.isBlank()) {
                totalAvailableCount = total
            }
        }
        isLoadingWallets = false
    }

    // Encode QR bitmap whenever wcUri updates
    LaunchedEffect(wcUri) {
        val uri = wcUri
        qrBitmap = if (uri.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.Default) {
                encodeQrBitmap(uri, sizePx = 560)
            }
        }
        if (!uri.isNullOrBlank() && pendingWalletLaunch != null) {
            val target = pendingWalletLaunch!!
            pendingWalletLaunch = null
            launchWalletWithUri(target, uri)
        }
    }

    val displayedWallets = remember(curated, explorerWallets, searchQuery, wcCertifiedFilter) {
        val q = searchQuery.trim().lowercase()
        val combined = LinkedHashMap<String, WcExplorerWallet>()
        curated.forEach { w ->
            if (q.isEmpty() || w.name.lowercase().contains(q)) {
                combined[w.name.lowercase()] = w
            }
        }
        explorerWallets.forEach { w ->
            val key = w.name.lowercase()
            if (!combined.containsKey(key)) {
                if (q.isEmpty() || key.contains(q)) {
                    combined[key] = w
                }
            }
        }
        val list = combined.values.toList()
        if (wcCertifiedFilter) list else list
    }

    // Always-alive headless WalletConnect v2 pairing session
    key(sessionNonce, projectId) {
        WalletConnectPairingBridge(
            projectId = projectId,
            onUriGenerated = { uri ->
                wcUri = uri
                isPairingGenerating = false
                pairingError = null
            },
            onConnected = { addr ->
                pendingWalletLaunch = null
                onConnectedAddress(addr)
            },
            onError = { err ->
                isPairingGenerating = false
                pendingWalletLaunch = null
                if (wcUri.isNullOrBlank()) {
                    pairingError = err
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("walletconnect_all_wallets_view"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header row matching "All Wallets" modal
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("all_wallets_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Connect a wallet",
                    tint = TextPrimary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (showQrMode) "WalletConnect QR" else "All Wallets",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                if (!showQrMode) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = DarkSurfaceElevated,
                        border = BorderStroke(1.dp, DarkSurfaceBorder)
                    ) {
                        Text(
                            text = "${totalAvailableCount}+",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF3B99FC),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("all_wallets_close_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close dialog",
                    tint = TextSecondary
                )
            }
        }

        // Search Bar + Certified Pill + QR Mode Button Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Search box
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DarkSurfaceElevated,
                border = BorderStroke(1.dp, DarkSurfaceBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search wallet",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                            if (showQrMode && it.isNotEmpty()) showQrMode = false
                        },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        cursorBrush = SolidColor(Color(0xFF3B99FC)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("all_wallets_search_input"),
                        decorationBox = { innerTextField ->
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Search wallet",
                                    color = TextTertiary,
                                    fontSize = 13.sp
                                )
                            }
                            innerTextField()
                        }
                    )
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search",
                                tint = TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // WalletConnect filter pill toggle (resembling Reown top-right switch)
            Surface(
                onClick = { wcCertifiedFilter = !wcCertifiedFilter },
                shape = RoundedCornerShape(14.dp),
                color = DarkSurfaceElevated,
                border = BorderStroke(
                    1.dp,
                    if (wcCertifiedFilter) Color(0xFF3B99FC).copy(alpha = 0.5f) else DarkSurfaceBorder
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("wc_certified_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    WalletConnectMiniBadge(sizeDp = 18)
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .height(16.dp)
                            .clip(CircleShape)
                            .background(if (wcCertifiedFilter) Color(0xFF3B99FC) else DarkSurfaceBorder)
                            .padding(2.dp),
                        contentAlignment = if (wcCertifiedFilter) Alignment.CenterEnd else Alignment.CenterStart
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                    }
                }
            }

            // QR Code / Grid Mode toggle button
            Surface(
                onClick = { showQrMode = !showQrMode },
                shape = RoundedCornerShape(14.dp),
                color = if (showQrMode) Color(0xFF3B99FC) else Color(0xFF132D4A),
                border = BorderStroke(1.dp, Color(0xFF3B99FC).copy(alpha = 0.65f)),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("all_wallets_qr_toggle_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = if (showQrMode) "Show All Wallets Grid" else "Show QR Code & WC URL",
                        tint = if (showQrMode) Color.White else Color(0xFF54A9FF),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Status / Feedback banner
        val feedback = launchFeedback ?: pairingError
        if (feedback != null) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = WarningAmberBg,
                border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = feedback,
                        style = MaterialTheme.typography.labelSmall,
                        color = WarningAmber,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = {
                            launchFeedback = null
                            showQrMode = true
                        }
                    ) {
                        Text("QR", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NeonCyan)
                    }
                }
            }
        }

        if (showQrMode) {
            // QR Code + Copyable wc:... URI View
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 390.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isPairingGenerating && wcUri.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(DarkSurfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(color = Color(0xFF3B99FC), modifier = Modifier.size(28.dp))
                            Text("Generating live WalletConnect QR & wc: URL...", fontSize = 12.sp, color = TextSecondary)
                        }
                    }
                } else if (!wcUri.isNullOrBlank()) {
                    val uri = wcUri!!
                    val bmp = qrBitmap
                    if (bmp != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "WalletConnect v2 QR Code",
                                    modifier = Modifier
                                        .size(180.dp)
                                        .testTag("walletconnect_qr_image")
                                )
                                Text(
                                    text = "Scan with any Web3 WalletConnect app",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF1E293B),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DarkSurfaceElevated,
                        border = BorderStroke(1.dp, DarkSurfaceBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("WalletConnect URL (wc:...)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                IconButton(
                                    onClick = {
                                        isPairingGenerating = true
                                        pairingError = null
                                        wcUri = null
                                        copiedUri = false
                                        sessionNonce++
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Refresh QR", tint = NeonCyan, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text(
                                text = uri,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, fontSize = 11.sp),
                                color = NeonCyan,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("walletconnect_wc_url_text")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(uri))
                                copiedUri = true
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("copy_wc_url_button")
                        ) {
                            Icon(
                                imageVector = if (copiedUri) Icons.Default.Check else Icons.Default.ContentCopy,
                                contentDescription = "Copy WC URL",
                                tint = if (copiedUri) CryptoGreen else NeonCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (copiedUri) "Copied" else "Copy WC URL",
                                fontSize = 12.sp,
                                color = if (copiedUri) CryptoGreen else NeonCyan
                            )
                        }

                        Button(
                            onClick = {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri)))
                                } catch (_: Exception) {
                                    launchFeedback = "Pick a wallet from All Wallets grid or copy WC URL."
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B99FC), contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("open_wc_url_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open Wallet", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open Wallet", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            isPairingGenerating = true
                            pairingError = null
                            sessionNonce++
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                    ) {
                        Text("Retry WalletConnect Pairing", color = NeonCyan)
                    }
                }
            }
        } else {
            // 3-Column All Wallets Grid matching Screenshot 2
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 280.dp, max = 385.dp)
            ) {
                if (displayedWallets.isEmpty() && !isLoadingWallets) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("No wallets match \"$searchQuery\"", color = TextSecondary, fontSize = 13.sp)
                        TextButton(onClick = { showQrMode = true }) {
                            Text("Connect via QR Code / wc: URL", color = Color(0xFF3B99FC))
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("all_wallets_grid")
                    ) {
                        items(displayedWallets, key = { it.id + "_" + it.name }) { wallet ->
                            val isPending = pendingWalletLaunch?.id == wallet.id
                            AllWalletGridTile(
                                wallet = wallet,
                                isPending = isPending,
                                onClick = {
                                    val uri = wcUri
                                    if (!uri.isNullOrBlank()) {
                                        launchWalletWithUri(wallet, uri)
                                    } else {
                                        pendingWalletLaunch = wallet
                                        if (!isPairingGenerating) {
                                            isPairingGenerating = true
                                            sessionNonce++
                                        }
                                    }
                                }
                            )
                        }
                    }
                }

                if (isLoadingWallets) {
                    LinearProgressIndicator(
                        color = Color(0xFF3B99FC),
                        trackColor = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .align(Alignment.TopCenter)
                    )
                }
            }

            // Bottom quick WC URI bar when active
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (!wcUri.isNullOrBlank()) CryptoGreen else BnbGold)
                    )
                    Text(
                        text = if (!wcUri.isNullOrBlank()) "WC v2 Live • Tap any wallet" else "Preparing WalletConnect v2...",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!wcUri.isNullOrBlank()) {
                    TextButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(wcUri!!))
                            copiedUri = true
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text(
                            text = if (copiedUri) "Copied wc:" else "Copy wc: URL",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (copiedUri) CryptoGreen else NeonCyan
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AllWalletGridTile(
    wallet: WcExplorerWallet,
    isPending: Boolean,
    onClick: () -> Unit
) {
    var iconBitmap by remember(wallet.imageUrl) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(wallet.imageUrl) {
        if (wallet.imageUrl.isNotBlank()) {
            iconBitmap = WalletConnectExplorer.loadWalletIconBitmap(wallet.imageUrl)
        }
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = DarkSurfaceElevated,
        border = BorderStroke(1.dp, if (isPending) Color(0xFF3B99FC) else DarkSurfaceBorder),
        modifier = Modifier
            .fillMaxWidth()
            .height(94.dp)
            .testTag("wc_grid_wallet_${wallet.name.lowercase().replace(" ", "_")}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(wallet.accentColor.copy(alpha = 0.16f))
                    .border(1.dp, wallet.accentColor.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                val bmp = iconBitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = wallet.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp))
                    )
                } else {
                    Text(
                        text = wallet.name.take(2).uppercase(),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = wallet.accentColor
                    )
                }
                if (isPending) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = wallet.name,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(3.dp))
                WalletConnectMiniBadge(sizeDp = 11)
            }
        }
    }
}

@Composable
private fun WalletConnectMiniBadge(sizeDp: Int) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(Color(0xFF1F2937))
            .border(0.75.dp, Color(0xFF3B99FC).copy(alpha = 0.65f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.65f)) {
            val w = size.width
            val h = size.height
            val path = Path().apply {
                moveTo(w * 0.12f, h * 0.45f)
                quadraticTo(w * 0.32f, h * 0.20f, w * 0.50f, h * 0.48f)
                quadraticTo(w * 0.68f, h * 0.20f, w * 0.88f, h * 0.45f)
            }
            drawPath(
                path = path,
                color = Color(0xFF3B99FC),
                style = Stroke(width = w * 0.18f, cap = StrokeCap.Round)
            )
        }
    }
}
