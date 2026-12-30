package com.sakeena.launcher.phonelink

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.sakeena.launcher.R

/**
 * Lightweight Android Share Sheet target ("Send to Phone") that forwards shared text or URLs
 * over the active optional Phone Link WebSocket connection.
 */
class SendToPhoneShareActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent?.action == Intent.ACTION_SEND && intent.type?.startsWith("text/") == true) {
            val shared = intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty().trim()
            if (shared.isNotEmpty() && PhoneLinkClient.sendShare(shared)) {
                Toast.makeText(this, getString(R.string.phone_sent_toast), Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, getString(R.string.phone_not_connected_toast), Toast.LENGTH_LONG).show()
            }
        }
        finish()
    }
}
