package com.wexec.sempati.core.common.api

import android.util.Log
import com.wexec.sempati.BuildConfig
import io.reactivex.BackpressureStrategy
import io.reactivex.Flowable
import io.reactivex.subjects.BehaviorSubject
import ua.naiksoftware.stomp.Stomp
import ua.naiksoftware.stomp.StompClient
import ua.naiksoftware.stomp.dto.LifecycleEvent
import ua.naiksoftware.stomp.dto.StompHeader
import ua.naiksoftware.stomp.dto.StompMessage
import javax.inject.Inject

class ChatSocketDataSource @Inject constructor() {
    private val url = BuildConfig.WEB_SOCKET_URL

    private var stompClient: StompClient? = null
    private val lifecycleSubject = BehaviorSubject.create<LifecycleEvent>()

    fun connect(jwtToken: String?) {
        if (stompClient != null && stompClient!!.isConnected) return

        stompClient?.disconnect()
        stompClient = null

        Log.d("Socket", "Bağlanılıyor: $url")

        stompClient = Stomp.over(Stomp.ConnectionProvider.OKHTTP, url)
            .withClientHeartbeat(10000)
            .withServerHeartbeat(10000)


        val lifecycleDisposable = stompClient!!.lifecycle()
            .subscribe { event ->
                lifecycleSubject.onNext(event)
            }

        val headers = arrayListOf<StompHeader>()
        if (!jwtToken.isNullOrEmpty()) {
            val finalHeaderValue =
                if (jwtToken.startsWith("Bearer ")) jwtToken else "Bearer $jwtToken"
            headers.add(StompHeader("Authorization", finalHeaderValue))
            Log.d("Socket", "Authorization Header eklendi.")
        }

        stompClient?.connect(headers)
    }

    fun disconnect() {
        stompClient?.disconnect()
        stompClient = null
    }

    fun sendMessage(destination: String, jsonBody: String) =
        stompClient?.send(destination, jsonBody)

    fun observeLifecycle(): Flowable<LifecycleEvent> {
        return lifecycleSubject.toFlowable(BackpressureStrategy.BUFFER)
    }

    fun observeTopic(destination: String): Flowable<StompMessage>? = stompClient?.topic(destination)

}