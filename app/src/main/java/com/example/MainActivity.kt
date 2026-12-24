package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.NavTab
import com.example.ui.VpnViewModel
import com.example.ui.components.AddPeerDialog
import com.example.ui.components.KaladamBottomBar
import com.example.ui.components.KashmirGridBackdrop
import com.example.ui.components.PeerQrCodeDialog
import com.example.ui.components.QuickMenuDialog
import com.example.ui.components.SecurityAuditDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SecurityScreen
import com.example.ui.screens.ServersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.KaladamKashmirTheme
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextBright

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            KaladamKashmirTheme {
                KaladamApp()
            }
        }
    }
}

@Composable
fun KaladamApp(viewModel: VpnViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Zero-permission SAF exporter for the generated Ubuntu WireGuard Bash script
    val saveScriptLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/x-shellscript")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(state.fullBashScript.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                viewModel.showMessage("Saved setup-wireguard-ubuntu.sh")
            }.onFailure {
                viewModel.showMessage("Could not save script file")
            }
        }
    }

    // Handle back press on secondary tabs to return smoothly to Home
    BackHandler(enabled = state.activeTab != NavTab.HOME) {
        viewModel.selectTab(NavTab.HOME)
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        KashmirGridBackdrop(isArmed = state.isArmed)

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = 86.dp, start = 16.dp, end = 16.dp)
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = EmeraldSurface,
                        contentColor = TextBright,
                        actionColor = EmeraldNeon
                    )
                }
            }
        ) { _ ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                Crossfade(
                    targetState = state.activeTab,
                    animationSpec = tween(220),
                    label = "tab_crossfade"
                ) { tab ->
                    when (tab) {
                        NavTab.HOME -> HomeScreen(
                            state = state,
                            onToggleArmed = viewModel::toggleArmed,
                            onOpenMenu = { viewModel.setQuickMenuVisible(true) },
                            onOpenAudit = { viewModel.setSecurityAuditVisible(true) },
                            onChangeLocation = { viewModel.selectTab(NavTab.SERVERS) },
                            onOpenScript = { viewModel.selectTab(NavTab.SECURITY) }
                        )

                        NavTab.SERVERS -> ServersScreen(
                            state = state,
                            onSelectNode = viewModel::selectNode,
                            onAddPeerClick = { viewModel.setAddPeerDialogVisible(true) },
                            onShowQr = { peer -> viewModel.openPeerQr(peer) },
                            onCopyPeerConfig = { peer ->
                                viewModel.copyToClipboard(
                                    context,
                                    "${peer.name}.conf",
                                    viewModel.clientConfigFor(peer)
                                )
                            },
                            onDeletePeer = viewModel::removePeer
                        )

                        NavTab.SECURITY -> SecurityScreen(
                            state = state,
                            onUpdateConfig = viewModel::updateConfig,
                            onCopyScript = { script ->
                                viewModel.copyToClipboard(context, "setup-wireguard-ubuntu.sh", script)
                            },
                            onShareScript = { script ->
                                viewModel.shareText(context, "setup-wireguard-ubuntu.sh", script)
                            },
                            onSaveScriptFile = {
                                saveScriptLauncher.launch("setup-wireguard-ubuntu.sh")
                            }
                        )

                        NavTab.SETTINGS -> SettingsScreen(
                            state = state,
                            onUpdateConfig = viewModel::updateConfig,
                            onSelectDnsPreset = viewModel::selectDnsPreset,
                            onRegenerateKeys = viewModel::regenerateServerKeys,
                            onCopyPubKey = { pub ->
                                viewModel.copyToClipboard(context, "Server PublicKey", pub)
                            }
                        )
                    }
                }
            }
        }

        // Floating glass bottom navigation bar anchored cleanly above system gesture bar
        KaladamBottomBar(
            activeTab = state.activeTab,
            onSelectTab = viewModel::selectTab,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    // Active Modal Dialogs
    val qrPeer = state.activeQrPeer
    if (qrPeer != null) {
        val conf = remember(qrPeer, state.config) { viewModel.clientConfigFor(qrPeer) }
        PeerQrCodeDialog(
            peer = qrPeer,
            clientConfig = conf,
            subnet = state.config.ipv4Subnet,
            onDismiss = { viewModel.openPeerQr(null) },
            onCopyConfig = {
                viewModel.copyToClipboard(context, "${qrPeer.name}.conf", conf)
            },
            onShareConfig = {
                viewModel.shareText(context, "${qrPeer.name}.conf", conf)
            }
        )
    }

    if (state.showAddPeerDialog) {
        AddPeerDialog(
            onDismiss = { viewModel.setAddPeerDialogVisible(false) },
            onCreate = viewModel::addPeer
        )
    }

    if (state.showQuickMenu) {
        QuickMenuDialog(
            state = state,
            onDismiss = { viewModel.setQuickMenuVisible(false) },
            onCopyScript = {
                viewModel.copyToClipboard(context, "setup-wireguard-ubuntu.sh", state.fullBashScript)
            },
            onSaveScript = { saveScriptLauncher.launch("setup-wireguard-ubuntu.sh") },
            onAddPeer = { viewModel.setAddPeerDialogVisible(true) },
            onOpenSettings = { viewModel.selectTab(NavTab.SETTINGS) }
        )
    }

    if (state.showSecurityAudit) {
        SecurityAuditDialog(
            state = state,
            onDismiss = { viewModel.setSecurityAuditVisible(false) }
        )
    }
}
