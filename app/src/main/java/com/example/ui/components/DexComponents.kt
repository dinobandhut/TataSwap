package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.BlockchainNetwork
import com.example.data.model.SupportedNetworks
import com.example.data.model.Token
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DexTopAppBar(
    currentNetwork: BlockchainNetwork,
    connectedWallet: String?,
    nativeBalance: Double,
    onNetworkClick: () -> Unit,
    onWalletClick: () -> Unit,
    onMenuClick: () -> Unit
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = DarkBackground,
            titleContentColor = TextPrimary
        ),
        navigationIcon = {
            IconButton(
                onClick = onMenuClick,
                modifier = Modifier.testTag("menu_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Open Navigation Menu",
                    tint = TextPrimary
                )
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(BnbGold, NeonCyan))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "T",
                        color = Color.Black,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                }
                Column {
                    Text(
                        text = "TataSwap",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "DEX v3.0",
                        style = MaterialTheme.typography.labelSmall,
                        color = BnbGold
                    )
                }
            }
        },
        actions = {
            // Network Pill
            Surface(
                onClick = onNetworkClick,
                shape = RoundedCornerShape(20.dp),
                color = DarkSurfaceElevated,
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceBorder),
                modifier = Modifier
                    .padding(end = 6.dp)
                    .testTag("network_selector_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (currentNetwork.isTestnet) BnbGold else CryptoGreen)
                    )
                    Text(
                        text = if (currentNetwork.id.startsWith("bsc")) "BNB" else currentNetwork.symbol,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Select Network",
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Wallet Pill
            Surface(
                onClick = onWalletClick,
                shape = RoundedCornerShape(20.dp),
                color = if (connectedWallet != null) DarkSurfaceElevated else BnbGold,
                border = if (connectedWallet != null) androidx.compose.foundation.BorderStroke(1.dp, BnbGold.copy(alpha = 0.5f)) else null,
                modifier = Modifier
                    .padding(end = 8.dp)
                    .testTag("wallet_connect_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (connectedWallet != null) {
                        Text(
                            text = "${"%.2f".format(nativeBalance)} ${currentNetwork.symbol.take(4)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = BnbGold,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(12.dp)
                                .background(DarkSurfaceBorder)
                        )
                        Text(
                            text = "${connectedWallet.take(4)}...${connectedWallet.takeLast(3)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = "Connect",
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Connect",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    )
}

@Composable
fun NetworkSelectorDialog(
    currentNetwork: BlockchainNetwork,
    onSelectNetwork: (BlockchainNetwork) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Language, contentDescription = null, tint = BnbGold)
                Text("Select Blockchain Network", color = TextPrimary, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(SupportedNetworks) { net ->
                    val isSelected = net.id == currentNetwork.id
                    Surface(
                        onClick = { onSelectNetwork(net) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) DarkSurfaceElevated else DarkSurface,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) BnbGold else DarkSurfaceBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(if (net.isTestnet) BnbGold else CryptoGreen)
                                )
                                Column {
                                    Text(
                                        text = net.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Chain ID: ${net.chainId} • Mainnet",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = BnbGold
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = TextSecondary)
            }
        }
    )
}

@Composable
fun WalletConnectDialog(
    connectedAddress: String?,
    nativeBalance: Double,
    networkSymbol: String,
    onConnectCustom: (String) -> Unit,
    onDisconnect: () -> Unit,
    onDismiss: () -> Unit
) {
    var showAllWalletsScreen by remember { mutableStateOf(false) }
    var forcePicker by remember { mutableStateOf(false) }
    var copiedAddress by remember { mutableStateOf(false) }
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    val targetDexUrl = "https://tataswap.onrender.com/dex.html?autoConnect=1"
    val encodedDexUrl = remember { java.net.URLEncoder.encode(targetDexUrl, "UTF-8") }
    val encodedOrigin = remember { java.net.URLEncoder.encode("https://tataswap.onrender.com", "UTF-8") }

    fun openExternalUrl(url: String, fallbackUrl: String? = null): Boolean {
        return try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            true
        } catch (_: Exception) {
            if (fallbackUrl != null) {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUrl)))
                    true
                } catch (_: Exception) {
                    false
                }
            } else {
                false
            }
        }
    }

    val showConnectedSummary = connectedAddress != null && !forcePicker

    if (showAllWalletsScreen && !showConnectedSummary) {
        Dialog(
            onDismissRequest = { showAllWalletsScreen = false }
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = DarkSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Box(modifier = Modifier.padding(14.dp)) {
                    WalletConnectAllWalletsView(
                        onBack = { showAllWalletsScreen = false },
                        onDismiss = {
                            showAllWalletsScreen = false
                            onDismiss()
                        },
                        onConnectedAddress = { connectedAddr ->
                            forcePicker = false
                            showAllWalletsScreen = false
                            onConnectCustom(connectedAddr)
                        }
                    )
                }
            }
        }
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(ElectricBlue, NeonCyan))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = DarkBackground,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = if (showConnectedSummary) "Connected Wallet" else "Connect a wallet",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("wallet_connect_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close wallet dialog",
                        tint = TextSecondary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (showConnectedSummary && connectedAddress != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Connected Address", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = connectedAddress,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(connectedAddress))
                                        copiedAddress = true
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (copiedAddress) Icons.Default.Check else Icons.Default.ContentCopy,
                                        contentDescription = if (copiedAddress) "Copied" else "Copy",
                                        tint = if (copiedAddress) CryptoGreen else BnbGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Native Balance: ${"%.4f".format(nativeBalance)} $networkSymbol", style = MaterialTheme.typography.bodySmall, color = CryptoGreen)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = { openExternalUrl("https://metamask.app.link/dapp/tataswap.onrender.com/dex.html?autoConnect=1") },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("MetaMask", fontSize = 11.sp, color = BnbGold)
                        }
                        OutlinedButton(
                            onClick = { openExternalUrl("https://link.trustwallet.com/open_url?coin_id=60&url=$encodedDexUrl") },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Trust", fontSize = 11.sp, color = NeonCyan)
                        }
                        OutlinedButton(
                            onClick = { openExternalUrl(targetDexUrl) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Chrome", fontSize = 11.sp, color = CryptoGreen)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { forcePicker = true },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("switch_wallet_button")
                        ) {
                            Text("Switch Wallet", fontSize = 12.sp, color = NeonCyan)
                        }
                        Button(
                            onClick = onDisconnect,
                            colors = ButtonDefaults.buttonColors(containerColor = CryptoRed),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("disconnect_wallet_button")
                        ) {
                            Text("Disconnect", fontSize = 12.sp)
                        }
                    }
                } else {
                    if (connectedAddress != null) {
                        TextButton(
                            onClick = { forcePicker = false },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Back to Connected Wallet", fontSize = 11.sp, color = NeonCyan)
                        }
                    }

                    // Mobile Chrome / Safari notice banner
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = DarkSurfaceElevated,
                        border = androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Smartphone,
                                    contentDescription = null,
                                    tint = CryptoGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Using Mobile Chrome / Safari? Tap your wallet below",
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    fontSize = 12.sp
                                )
                            }
                            Text(
                                text = "Standard mobile browsers do not inject MetaMask automatically. Tap your wallet below to open TataSwap inside its Mobile DApp Browser and auto-connect.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    Text(
                        text = "Choose a Wallet",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                    )

                    WalletOptionRow(
                        walletId = "walletconnect",
                        title = "WalletConnect",
                        subtitle = "All Web3 wallets (400+) & scannable QR code",
                        actionColor = CryptoGreen,
                        actionLabel = "Connect",
                        showExternalIcon = false,
                        modifier = Modifier.testTag("wallet_connect_wc_row"),
                        onClick = { showAllWalletsScreen = true }
                    )

                    WalletOptionRow(
                        walletId = "metamask",
                        title = "MetaMask",
                        subtitle = "Browser extension or MetaMask Mobile DApp Browser",
                        actionColor = CryptoGreen,
                        actionLabel = "Open App",
                        showExternalIcon = true,
                        modifier = Modifier.testTag("wallet_connect_metamask_row"),
                        onClick = {
                            openExternalUrl("https://metamask.app.link/dapp/tataswap.onrender.com/dex.html?autoConnect=1")
                        }
                    )

                    WalletOptionRow(
                        walletId = "trust",
                        title = "Trust Wallet Mobile & Extension",
                        subtitle = "Tap to open in Trust Wallet DApp Browser",
                        actionColor = CryptoGreen,
                        actionLabel = "Open App",
                        showExternalIcon = true,
                        modifier = Modifier.testTag("wallet_connect_trust_row"),
                        onClick = {
                            openExternalUrl("https://link.trustwallet.com/open_url?coin_id=60&url=$encodedDexUrl")
                        }
                    )

                    WalletOptionRow(
                        walletId = "coinbase",
                        title = "Coinbase Wallet",
                        subtitle = "Tap to open in Coinbase Wallet App",
                        actionColor = CryptoGreen,
                        actionLabel = "Open App",
                        showExternalIcon = true,
                        modifier = Modifier.testTag("wallet_connect_coinbase_row"),
                        onClick = {
                            openExternalUrl("https://go.cb-w.com/dapp?cb_url=$encodedDexUrl")
                        }
                    )

                    WalletOptionRow(
                        walletId = "binance",
                        title = "Binance Wallet",
                        subtitle = "Browser extension or WalletConnect pairing",
                        actionColor = CryptoGreen,
                        actionLabel = "Connect",
                        showExternalIcon = false,
                        modifier = Modifier.testTag("wallet_connect_binance_row"),
                        onClick = {
                            val opened = openExternalUrl("bnc://app.binance.com/cedefi/browser?url=$encodedDexUrl")
                            if (!opened) {
                                showAllWalletsScreen = true
                            }
                        }
                    )

                    WalletOptionRow(
                        walletId = "okx",
                        title = "OKX Wallet",
                        subtitle = "Tap to open in OKX Web3 DApp Browser",
                        actionColor = CryptoGreen,
                        actionLabel = "Open App",
                        showExternalIcon = true,
                        modifier = Modifier.testTag("wallet_connect_okx_row"),
                        onClick = {
                            val okxInner = java.net.URLEncoder.encode("okx://wallet/dapp/details?dappUrl=$encodedDexUrl", "UTF-8")
                            openExternalUrl(
                                "okx://wallet/dapp/details?dappUrl=$encodedDexUrl",
                                "https://www.okx.com/download?deeplink=$okxInner"
                            )
                        }
                    )

                    WalletOptionRow(
                        walletId = "bitget",
                        title = "Bitget Wallet",
                        subtitle = "Tap to open in Bitget DApp Browser",
                        actionColor = CryptoGreen,
                        actionLabel = "Open App",
                        showExternalIcon = true,
                        modifier = Modifier.testTag("wallet_connect_bitget_row"),
                        onClick = {
                            openExternalUrl("https://bkcode.vip?action=dapp&url=$encodedDexUrl")
                        }
                    )

                    WalletOptionRow(
                        walletId = "phantom",
                        title = "Phantom",
                        subtitle = "Browser extension or Phantom Mobile Browser",
                        actionColor = CryptoGreen,
                        actionLabel = "Open App",
                        showExternalIcon = true,
                        modifier = Modifier.testTag("wallet_connect_phantom_row"),
                        onClick = {
                            openExternalUrl("https://phantom.app/ul/browse/$encodedDexUrl?ref=$encodedOrigin")
                        }
                    )

                    WalletOptionRow(
                        walletId = "safepal",
                        title = "SafePal Wallet",
                        subtitle = "Tap to open in SafePal App",
                        actionColor = CryptoGreen,
                        actionLabel = "Open App",
                        showExternalIcon = true,
                        modifier = Modifier.testTag("wallet_connect_safepal_row"),
                        onClick = {
                            openExternalUrl("https://link.safepal.io/dapp?url=$encodedDexUrl")
                        }
                    )

                    WalletOptionRow(
                        walletId = "rainbow",
                        title = "Rainbow Wallet",
                        subtitle = "Tap to launch Rainbow Web3 App",
                        actionColor = CryptoGreen,
                        actionLabel = "Open App",
                        showExternalIcon = true,
                        modifier = Modifier.testTag("wallet_connect_rainbow_row"),
                        onClick = {
                            openExternalUrl("https://rnbwapp.com")
                        }
                    )
                }
            }
        },
        confirmButton = {}
    )
}

@Composable
private fun WalletOptionRow(
    walletId: String,
    title: String,
    subtitle: String,
    actionColor: Color,
    actionLabel: String,
    showExternalIcon: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = DarkSurfaceElevated,
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceBorder),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                WalletBrandIcon(walletId = walletId)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = actionColor
                )
                if (showExternalIcon) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = actionColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WalletBrandIcon(walletId: String) {
    val bgColor = when (walletId) {
        "walletconnect" -> Color(0xFF0F2537)
        "metamask" -> Color(0xFF2B1C10)
        "trust" -> Color(0xFF10203B)
        "coinbase" -> Color(0xFF0D1E42)
        "binance" -> Color(0xFF2B230B)
        "okx" -> Color(0xFF181C24)
        "bitget" -> Color(0xFF0C2A2E)
        "phantom" -> Color(0xFF1F1B3A)
        "safepal" -> Color(0xFF1A1B3B)
        "rainbow" -> Color(0xFF101D3D)
        else -> DarkSurface
    }
    val strokeColor = when (walletId) {
        "walletconnect" -> Color(0xFF3B99FC).copy(alpha = 0.45f)
        "metamask" -> Color(0xFFF6851B).copy(alpha = 0.45f)
        "trust" -> Color(0xFF3375BB).copy(alpha = 0.45f)
        "coinbase" -> Color(0xFF0052FF).copy(alpha = 0.45f)
        "binance" -> BnbGold.copy(alpha = 0.45f)
        "okx" -> Color(0xFF4B5563)
        "bitget" -> Color(0xFF00F0FF).copy(alpha = 0.45f)
        "phantom" -> Color(0xFFAB9FF2).copy(alpha = 0.45f)
        "safepal" -> Color(0xFF5B53FF).copy(alpha = 0.45f)
        else -> DarkSurfaceBorder
    }

    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(1.dp, strokeColor, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(22.dp)) {
            val w = size.width
            val h = size.height
            when (walletId) {
                "walletconnect" -> {
                    val path = Path().apply {
                        moveTo(w * 0.16f, h * 0.42f)
                        quadraticTo(w * 0.34f, h * 0.22f, w * 0.50f, h * 0.44f)
                        quadraticTo(w * 0.66f, h * 0.22f, w * 0.84f, h * 0.42f)
                    }
                    drawPath(path, color = Color(0xFF3B99FC), style = Stroke(width = w * 0.14f, cap = StrokeCap.Round))
                    drawCircle(color = Color(0xFF3B99FC), radius = w * 0.08f, center = Offset(w * 0.33f, h * 0.64f))
                    drawCircle(color = Color(0xFF3B99FC), radius = w * 0.08f, center = Offset(w * 0.67f, h * 0.64f))
                }
                "metamask" -> {
                    val leftEar = Path().apply {
                        moveTo(w * 0.18f, h * 0.18f)
                        lineTo(w * 0.44f, h * 0.34f)
                        lineTo(w * 0.26f, h * 0.54f)
                        close()
                    }
                    val rightEar = Path().apply {
                        moveTo(w * 0.82f, h * 0.18f)
                        lineTo(w * 0.56f, h * 0.34f)
                        lineTo(w * 0.74f, h * 0.54f)
                        close()
                    }
                    val face = Path().apply {
                        moveTo(w * 0.26f, h * 0.46f)
                        lineTo(w * 0.74f, h * 0.46f)
                        lineTo(w * 0.50f, h * 0.84f)
                        close()
                    }
                    drawPath(leftEar, color = Color(0xFFE2761B))
                    drawPath(rightEar, color = Color(0xFFE2761B))
                    drawPath(face, color = Color(0xFFF6851B))
                }
                "trust" -> {
                    val shield = Path().apply {
                        moveTo(w * 0.50f, h * 0.12f)
                        lineTo(w * 0.84f, h * 0.26f)
                        lineTo(w * 0.80f, h * 0.60f)
                        quadraticTo(w * 0.74f, h * 0.78f, w * 0.50f, h * 0.88f)
                        quadraticTo(w * 0.26f, h * 0.78f, w * 0.20f, h * 0.60f)
                        lineTo(w * 0.16f, h * 0.26f)
                        close()
                    }
                    drawPath(shield, color = Color(0xFF3375BB), style = Stroke(width = w * 0.12f, cap = StrokeCap.Round))
                }
                "coinbase" -> {
                    drawCircle(color = Color(0xFF0052FF), radius = w * 0.44f)
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.33f, h * 0.33f),
                        size = Size(w * 0.34f, h * 0.34f),
                        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                    )
                }
                "binance" -> {
                    val c = Offset(w * 0.5f, h * 0.5f)
                    val d = w * 0.16f
                    fun diamond(cx: Float, cy: Float, r: Float) {
                        val p = Path().apply {
                            moveTo(cx, cy - r)
                            lineTo(cx + r, cy)
                            lineTo(cx, cy + r)
                            lineTo(cx - r, cy)
                            close()
                        }
                        drawPath(p, color = BnbGold)
                    }
                    diamond(c.x, c.y, d * 0.85f)
                    diamond(c.x, h * 0.20f, d)
                    diamond(c.x, h * 0.80f, d)
                    diamond(w * 0.20f, c.y, d)
                    diamond(w * 0.80f, c.y, d)
                }
                "okx" -> {
                    val cell = w * 0.22f
                    val coords = listOf(
                        Offset(w * 0.16f, h * 0.16f),
                        Offset(w * 0.62f, h * 0.16f),
                        Offset(w * 0.39f, h * 0.39f),
                        Offset(w * 0.16f, h * 0.62f),
                        Offset(w * 0.62f, h * 0.62f)
                    )
                    coords.forEach { pt ->
                        drawRoundRect(
                            color = Color.White,
                            topLeft = pt,
                            size = Size(cell, cell),
                            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                        )
                    }
                }
                "bitget" -> {
                    val arrow = Path().apply {
                        moveTo(w * 0.26f, h * 0.20f)
                        lineTo(w * 0.58f, h * 0.50f)
                        lineTo(w * 0.26f, h * 0.80f)
                    }
                    val arrow2 = Path().apply {
                        moveTo(w * 0.50f, h * 0.28f)
                        lineTo(w * 0.74f, h * 0.50f)
                        lineTo(w * 0.50f, h * 0.72f)
                    }
                    drawPath(arrow, color = Color(0xFF00F0FF), style = Stroke(width = w * 0.13f, cap = StrokeCap.Round))
                    drawPath(arrow2, color = Color(0xFF00F0FF), style = Stroke(width = w * 0.11f, cap = StrokeCap.Round))
                }
                "phantom" -> {
                    drawCircle(color = Color(0xFFAB9FF2), radius = w * 0.38f)
                    drawCircle(color = Color(0xFF1F1B3A), radius = w * 0.07f, center = Offset(w * 0.39f, h * 0.45f))
                    drawCircle(color = Color(0xFF1F1B3A), radius = w * 0.07f, center = Offset(w * 0.61f, h * 0.45f))
                }
                "safepal" -> {
                    val shield = Path().apply {
                        moveTo(w * 0.50f, h * 0.14f)
                        lineTo(w * 0.82f, h * 0.28f)
                        lineTo(w * 0.72f, h * 0.76f)
                        lineTo(w * 0.50f, h * 0.88f)
                        lineTo(w * 0.28f, h * 0.76f)
                        lineTo(w * 0.18f, h * 0.28f)
                        close()
                    }
                    drawPath(shield, color = Color(0xFF6366F1))
                    drawCircle(color = Color.White, radius = w * 0.12f)
                }
                else -> {
                    drawArc(
                        color = Color(0xFFFF4040),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(w * 0.14f, h * 0.28f),
                        size = Size(w * 0.72f, h * 0.72f),
                        style = Stroke(width = w * 0.11f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFFFACC15),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(w * 0.27f, h * 0.41f),
                        size = Size(w * 0.46f, h * 0.46f),
                        style = Stroke(width = w * 0.11f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFF38BDF8),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(w * 0.39f, h * 0.53f),
                        size = Size(w * 0.22f, h * 0.22f),
                        style = Stroke(width = w * 0.10f, cap = StrokeCap.Round)
                    )
                }
            }
        }
    }
}

@Composable
fun TokenSelectorModal(
    tokens: List<Token>,
    onSelectToken: (Token) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(searchQuery, tokens) {
        if (searchQuery.isBlank()) tokens
        else tokens.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
            it.symbol.contains(searchQuery, ignoreCase = true) ||
            it.address.contains(searchQuery, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        title = {
            Text("Select a Token", color = TextPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 450.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search name or paste 0x address") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BnbGold,
                        unfocusedBorderColor = DarkSurfaceBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Quick tokens row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val quickSymbols = listOf("BNB", "USDT", "TATA", "CAKE")
                    tokens.filter { it.symbol in quickSymbols }.forEach { token ->
                        Surface(
                            onClick = { onSelectToken(token) },
                            shape = RoundedCornerShape(16.dp),
                            color = DarkSurfaceElevated,
                            border = androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceBorder)
                        ) {
                            Text(
                                text = token.symbol,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = DividerDark)

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filtered) { token ->
                        Surface(
                            onClick = { onSelectToken(token) },
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when (token.symbol) {
                                                    "BNB" -> BnbGold
                                                    "USDT" -> Color(0xFF26A17B)
                                                    "TATA" -> NeonCyan
                                                    "CAKE" -> Color(0xFFD1884F)
                                                    "BTCB" -> Color(0xFFF7931A)
                                                    "ETH" -> Color(0xFF627EEA)
                                                    else -> DarkSurfaceElevated
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = token.symbol.take(3),
                                            color = Color.Black,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(token.symbol, fontWeight = FontWeight.Bold, color = TextPrimary)
                                            if (token.isVerified) {
                                                Icon(
                                                    imageVector = Icons.Default.Verified,
                                                    contentDescription = "Verified",
                                                    tint = NeonCyan,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            } else {
                                                Surface(
                                                    color = CryptoRedBg,
                                                    shape = RoundedCornerShape(4.dp)
                                                ) {
                                                    Text(
                                                        "Community",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = CryptoRed,
                                                        fontSize = 9.sp,
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(token.name, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${"%.4f".format(token.userBalance)} ${token.symbol}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "$${"%.2f".format(token.priceUsd)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
fun SlippageSettingsDialog(
    currentSlippage: Double,
    onSelectSlippage: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    var customSlippage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Tune, contentDescription = null, tint = BnbGold)
                Text("Transaction Settings", color = TextPrimary, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Slippage Tolerance", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                Text(
                    "Your transaction will revert if the price changes unfavorably by more than this percentage.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val presets = listOf(0.1, 0.5, 1.0)
                    presets.forEach { slip ->
                        val isSelected = currentSlippage == slip
                        Surface(
                            onClick = { onSelectSlippage(slip) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) BnbGold else DarkSurfaceElevated,
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) BnbGold else DarkSurfaceBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = "$slip%",
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.Black else TextPrimary
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = customSlippage,
                    onValueChange = { customSlippage = it },
                    placeholder = { Text("Custom %") },
                    trailingIcon = { Text("%", color = TextSecondary, modifier = Modifier.padding(end = 12.dp)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BnbGold,
                        unfocusedBorderColor = DarkSurfaceBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        val parsed = customSlippage.toDoubleOrNull()
                        if (parsed != null && parsed > 0.0) {
                            onSelectSlippage(parsed)
                        }
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BnbGold, contentColor = Color.Black),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Apply Slippage", fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = TextSecondary)
            }
        }
    )
}

@Composable
fun PriceChartPreview(
    isPositive: Boolean = true,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        val path = Path()
        val fillPath = Path()

        // Generate smooth wave pattern
        val points = listOf(0.7f, 0.65f, 0.68f, 0.55f, 0.58f, 0.42f, 0.48f, 0.35f, 0.28f, 0.20f)
        val stepX = width / (points.size - 1)

        path.moveTo(0f, points[0] * height)
        fillPath.moveTo(0f, height)
        fillPath.lineTo(0f, points[0] * height)

        for (i in 1 until points.size) {
            val x = i * stepX
            val y = (if (isPositive) points[i] else (1.0f - points[i])) * height
            path.lineTo(x, y)
            fillPath.lineTo(x, y)
        }

        fillPath.lineTo(width, height)
        fillPath.close()

        val strokeColor = if (isPositive) CryptoGreen else CryptoRed
        val gradientBrush = Brush.verticalGradient(
            colors = listOf(strokeColor.copy(alpha = 0.35f), Color.Transparent),
            startY = 0f,
            endY = height
        )

        drawPath(fillPath, brush = gradientBrush)
        drawPath(path, color = strokeColor, style = Stroke(width = 3.dp.toPx()))
    }
}
