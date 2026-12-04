/*
 * SPDX-FileCopyrightText: 2023 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.nothing.thirdparty

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import android.util.Log

class IGlyphServiceImpl(private val context: Context) : IGlyphService.Stub() {
    // Nothing Phone (4a) "frogger": 6 white Glyph Bar squares + 1 red recording LED.
    private companion object {
        const val LED_COUNT = 7
    }

    private var glyphService: IGlyphService? = null

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            glyphService = IGlyphService.Stub.asInterface(service)
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            glyphService = null
        }
    }

    init {
        bindglyphService()
    }

    private fun bindglyphService() {
        if (context != null) {
            val intent = Intent("com.nothing.thirdparty.IGlyphService").apply {
                component = ComponentName("co.aospa.glyph", "co.aospa.glyph.Services.ThirdPartyService")
            }
            context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
        } else {
            Log.e("IGlyphServiceImpl", "Context is null, cannot bind service")
        }
    }

    //Normalize third-party frames to the Glyph Bar except the red led.
    private fun normalizeFrame(input: IntArray): IntArray {
        val frame = IntArray(LED_COUNT)
        if (input.size == LED_COUNT) {
            System.arraycopy(input, 0, frame, 0, LED_COUNT)
        } else {
            val count = minOf(input.size, LED_COUNT - 1)
            for (i in 0 until count) {
                frame[i] = input[i]
            }
        }
        return frame
    }

    override fun setFrameColors(iArray: IntArray?) {
        Log.i("IGlyphServiceImpl", "updateLedFrame - ${iArray?.contentToString()}")
        if (iArray != null) {
            glyphService?.setFrameColors(normalizeFrame(iArray))
        }
    }

    override fun openSession() {
        Log.i("IGlyphServiceImpl", "openSession")
        glyphService?.setFrameColors(IntArray(LED_COUNT))
    }

    override fun closeSession() {
        Log.i("IGlyphServiceImpl", "closeSession")
        glyphService?.setFrameColors(IntArray(LED_COUNT))
    }


    override fun register(str: String) = true
    override fun registerSDK(str1: String, str2: String) = true
}
