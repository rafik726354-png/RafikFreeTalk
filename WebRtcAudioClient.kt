package com.rafikfreetalk.webrtc

/**
 * WebRTC integration entry point.
 *
 * The UI/signaling scaffold is included, but this class deliberately does not report a call
 * as connected. A full peer connection requires exchanging SDP offers/answers and ICE candidates
 * with the other device, plus a configured STUN/TURN service.
 *
 * Complete WebRTC peer-connection wiring is the next implementation milestone and must be
 * verified on two physical devices before this app is described as a working voice-calling app.
 */
class WebRtcAudioClient {
    enum class State { NEW, CONNECTING, CONNECTED, FAILED, CLOSED }
    var state: State = State.NEW
        private set

    fun markConnecting() { state = State.CONNECTING }
    fun markConnectedAfterPeerConnectionCallback() { state = State.CONNECTED }
    fun markFailed() { state = State.FAILED }
    fun close() { state = State.CLOSED }
}
