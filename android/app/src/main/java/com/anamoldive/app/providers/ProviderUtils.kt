package com.anamoldive.app.providers

import com.google.gson.Gson
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/** Shared OkHttp client with sensible timeouts for streaming. */
fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(20, TimeUnit.SECONDS)
    .readTimeout(0, TimeUnit.SECONDS) // streaming
    .writeTimeout(20, TimeUnit.SECONDS)
    .callTimeout(0, TimeUnit.SECONDS)
    .build()

private val gson = Gson()

/** Safe JSON string quoting. */
fun jsonString(value: String): String = gson.toJson(value)
