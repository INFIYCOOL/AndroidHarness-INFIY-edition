package com.androidharness.app.net

import okhttp3.ConnectionPool
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import okhttp3.Protocol
import java.util.concurrent.TimeUnit

/**
 * The process-wide OkHttp core.
 *
 * Every feature used to build its own [OkHttpClient], and each one carries its own
 * dispatcher (its own thread pool) and its own connection pool. Nothing was reused
 * between them, so every request - chat streaming, model lists, GitHub, MCP, audio -
 * paid a fresh TCP+TLS handshake and kept another set of idle threads alive.
 *
 * Features derive their client from [base] with `newBuilder()`, which keeps the
 * dispatcher and connection pool shared while letting each caller keep its own
 * timeouts, proxy and interceptors.
 */
object NetHttp {

    private val dispatcher = Dispatcher().apply {
        maxRequests = 64
        // Tool calls can fan out to the same host; the OkHttp default of 5 serializes them.
        maxRequestsPerHost = 8
    }

    val base: OkHttpClient = OkHttpClient.Builder()
        .dispatcher(dispatcher)
        // Idle sockets stay warm long enough to cover a think-then-answer turn, so the
        // next request in the same session resumes over the existing TLS connection.
        .connectionPool(ConnectionPool(16, 5, TimeUnit.MINUTES))
        .protocols(listOf(Protocol.HTTP_2, Protocol.HTTP_1_1))
        .retryOnConnectionFailure(true)
        .build()
}
