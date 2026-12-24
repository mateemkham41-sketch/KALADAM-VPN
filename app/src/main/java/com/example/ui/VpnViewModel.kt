package com.example.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import com.example.wireguard.ClientPeer
import com.example.wireguard.DefaultNodes
import com.example.wireguard.DnsPreset
import com.example.wireguard.ScriptStepInfo
import com.example.wireguard.ServerNode
import com.example.wireguard.VpnPreferencesStore
import com.example.wireguard.WireGuardCrypto
import com.example.wireguard.WireGuardScriptGenerator
import com.example.wireguard.WireGuardServerConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.io.File
import java.util.UUID

enum class NavTab(val label: String) {
    HOME("Home"),
    SERVERS("Servers"),
    SECURITY("Security"),
    SETTINGS("Settings")
}

data class VpnUiState(
    val activeTab: NavTab = NavTab.HOME,
    val isArmed: Boolean = true,
    val nodes: List<ServerNode> = DefaultNodes.presetNodes,
    val selectedNodeId: String = "mumbai_relay",
    val config: WireGuardServerConfig = WireGuardServerConfig(),
    val peers: List<ClientPeer> = emptyList(),
    val activeQrPeer: ClientPeer? = null,
    val showQuickMenu: Boolean = false,
    val showSecurityAudit: Boolean = false,
    val showAddPeerDialog: Boolean = false,
    val snackbarMessage: String? = null,
    val actualApkSizeMb: Double = 0.0
) {
    val selectedNode: ServerNode
        get() = nodes.firstOrNull { it.id == selectedNodeId } ?: nodes.first()

    val securitySteps: List<ScriptStepInfo>
        get() = WireGuardScriptGenerator.generateStepBreakdown(config, peers)

    val fullBashScript: String
        get() = WireGuardScriptGenerator.generateFullBashScript(config, peers)

    val hardeningScore: Int
        get() {
            var score = 40 // Base WireGuard ChaCha20-Poly1305 + Curve25519
            if (config.enablePsk) score += 15
            if (config.enableUfwFirewall) score += 15
            if (config.enableKillSwitch) score += 10
            if (config.enableFail2ban) score += 8
            if (config.enableUnattendedUpgrades) score += 7
            if (config.enableBbr) score += 5
            return score.coerceAtMost(100)
        }
}

class VpnViewModel(application: Application) : AndroidViewModel(application) {
    private val store = VpnPreferencesStore(application)
    private val _uiState = MutableStateFlow(VpnUiState())
    val uiState: StateFlow<VpnUiState> = _uiState.asStateFlow()

    init {
        val loadedConfig = store.loadConfig()
        val loadedPeers = store.loadPeers()
        val selectedId = store.loadSelectedNodeId()
        val apkBytes = runCatching {
            File(application.applicationInfo.sourceDir).length()
        }.getOrDefault(0L)
        val apkMb = apkBytes / (1024.0 * 1024.0)

        _uiState.value = VpnUiState(
            config = loadedConfig,
            peers = loadedPeers,
            selectedNodeId = selectedId,
            actualApkSizeMb = apkMb
        )
    }

    fun selectTab(tab: NavTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun toggleArmed() {
        _uiState.update {
            val next = !it.isArmed
            it.copy(
                isArmed = next,
                snackbarMessage = if (next) {
                    "Hardened WireGuard profile armed"
                } else {
                    "Profile placed in standby"
                }
            )
        }
    }

    fun selectNode(node: ServerNode) {
        store.saveSelectedNodeId(node.id)
        updateConfig { it.copy(endpointHost = node.hostIp) }
        _uiState.update {
            it.copy(
                selectedNodeId = node.id,
                snackbarMessage = "Endpoint switched to ${node.regionLabel}"
            )
        }
    }

    fun updateConfig(transform: (WireGuardServerConfig) -> WireGuardServerConfig) {
        _uiState.update { state ->
            val updated = transform(state.config)
            store.saveConfig(updated)
            state.copy(config = updated)
        }
    }

    fun selectDnsPreset(preset: DnsPreset) {
        updateConfig { it.copy(dnsPreset = preset) }
    }

    fun regenerateServerKeys() {
        val pair = WireGuardCrypto.generateKeyPair()
        updateConfig {
            it.copy(serverPrivateKey = pair.privateKey, serverPublicKey = pair.publicKey)
        }
        showMessage("New Curve25519 server keypair generated")
    }

    fun addPeer(rawName: String, deviceType: String) {
        val cleanName = rawName.trim()
            .replace(Regex("[^a-zA-Z0-9 _-]"), "")
            .ifBlank { "Device-${_uiState.value.peers.size + 1}" }

        _uiState.update { state ->
            val usedSuffixes = state.peers.map { it.ipSuffix }.toSet()
            val nextSuffix = (2..254).firstOrNull { it !in usedSuffixes } ?: return@update state.copy(
                snackbarMessage = "Subnet exhausted (max 253 peers)"
            )
            val pair = WireGuardCrypto.generateKeyPair()
            val peer = ClientPeer(
                id = UUID.randomUUID().toString(),
                name = cleanName,
                deviceType = deviceType,
                ipSuffix = nextSuffix,
                privateKey = pair.privateKey,
                publicKey = pair.publicKey,
                presharedKey = WireGuardCrypto.generatePresharedKey(),
                createdLabel = "Ready"
            )
            val updated = state.peers + peer
            store.savePeers(updated)
            state.copy(
                peers = updated,
                showAddPeerDialog = false,
                activeQrPeer = peer,
                snackbarMessage = "Added $cleanName (${peer.ipv4(state.config.ipv4Subnet)})"
            )
        }
    }

    fun removePeer(peerId: String) {
        _uiState.update { state ->
            val updated = state.peers.filterNot { it.id == peerId }
            store.savePeers(updated)
            state.copy(
                peers = updated,
                activeQrPeer = if (state.activeQrPeer?.id == peerId) null else state.activeQrPeer,
                snackbarMessage = "Peer removed from script"
            )
        }
    }

    fun openPeerQr(peer: ClientPeer?) {
        _uiState.update { it.copy(activeQrPeer = peer) }
    }

    fun setQuickMenuVisible(visible: Boolean) {
        _uiState.update { it.copy(showQuickMenu = visible) }
    }

    fun setSecurityAuditVisible(visible: Boolean) {
        _uiState.update { it.copy(showSecurityAudit = visible) }
    }

    fun setAddPeerDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showAddPeerDialog = visible) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    fun clientConfigFor(peer: ClientPeer): String {
        val state = _uiState.value
        return WireGuardScriptGenerator.generateClientConfig(state.config, peer)
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
        showMessage("$label copied to clipboard")
    }

    fun shareText(context: Context, subject: String, content: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, content)
        }
        val chooser = Intent.createChooser(intent, subject).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
