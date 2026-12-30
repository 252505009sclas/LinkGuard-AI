package com.example.linkguard

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.linkguard.presentation.navigation.LinkGuardNavGraph
import com.example.linkguard.presentation.theme.LinkGuardTheme
import com.example.linkguard.service.NotificationMonitorService
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private var pendingWarningScanId by mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingWarningScanId = extractScanId(intent)

        setContent {
            LinkGuardTheme {
                LinkGuardNavGraph(
                    pendingWarningScanId = pendingWarningScanId,
                    onWarningScanHandled = { pendingWarningScanId = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val scanId = extractScanId(intent)
        if (scanId != null) {
            pendingWarningScanId = scanId
        }
    }

    private fun extractScanId(intent: Intent?): Long? {
        val id = intent?.getLongExtra(NotificationMonitorService.EXTRA_WARNING_SCAN_ID, -1L) ?: -1L
        return if (id > 0L) id else null
    }
}
