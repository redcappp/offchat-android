package com.research.offchat

import android.content.Context
import android.util.Log
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.*

class OffChatManager(private val context: Context, private val nickname: String) {

    private val client = Nearby.getConnectionsClient(context)
    private val SERVICE_ID = "com.research.offchat.SERVICE_ID"
    private val STRATEGY = Strategy.P2P_CLUSTER // For Mesh capability

    // Keep track of connected peers: EndpointID -> Nickname
    private val connectedPeers = mutableMapOf<String, String>()

    // 1. Discovery Logic
    private val endpointDiscoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            Log.d("OffChat", "Found peer: ${info.endpointName}. Requesting connection...")
            client.requestConnection(nickname, endpointId, connectionLifecycleCallback)
        }

        override fun onEndpointLost(endpointId: String) {
            Log.d("OffChat", "Peer lost: $endpointId")
        }
    }

    // 2. Handshake & Lifecycle Logic
    private val connectionLifecycleCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) {
            Log.d("OffChat", "Connection initiated with ${info.endpointName}")
            // Auto-accepting for seamless product experience.
            // For higher security (research), implement a PIN dialog here.
            client.acceptConnection(endpointId, payloadCallback)
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            if (result.status.isSuccess) {
                Log.d("OffChat", "Successfully connected to $endpointId")
                connectedPeers[endpointId] = "Unknown" // Will update on first message
            }
        }

        override fun onDisconnected(endpointId: String) {
            connectedPeers.remove(endpointId)
            Log.d("OffChat", "Disconnected from $endpointId")
        }
    }

    // 3. Data Transfer Logic
    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            if (payload.type == Payload.Type.BYTES) {
                val receivedData = String(payload.asBytes()!!, Charsets.UTF_8)
                Log.d("OffChat", "Received: $receivedData from $endpointId")
                // TODO: Save to Room Database here
            }
        }

        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) {
            // Track transfer progress (for multimedia files)
        }
    }

    fun startAdvertising() {
        val options = AdvertisingOptions.Builder().setStrategy(STRATEGY).build()
        client.startAdvertising(nickname, SERVICE_ID, connectionLifecycleCallback, options)
            .addOnSuccessListener { Log.d("OffChat", "Advertising started...") }
            .addOnFailureListener { e -> Log.e("OffChat", "Advertising failed", e) }
    }

    fun startDiscovery() {
        val options = DiscoveryOptions.Builder().setStrategy(STRATEGY).build()
        client.startDiscovery(SERVICE_ID, endpointDiscoveryCallback, options)
            .addOnSuccessListener { Log.d("OffChat", "Discovery started...") }
            .addOnFailureListener { e -> Log.e("OffChat", "Discovery failed", e) }
    }

    fun sendMessage(text: String) {
        val payload = Payload.fromBytes(text.toByteArray(Charsets.UTF_8))
        connectedPeers.keys.forEach { endpointId ->
            client.sendPayload(endpointId, payload)
        }
    }
}