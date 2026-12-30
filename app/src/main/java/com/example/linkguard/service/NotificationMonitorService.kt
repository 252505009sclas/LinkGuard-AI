package com.example.linkguard.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import com.example.linkguard.MainActivity
import com.example.linkguard.R
import com.example.linkguard.domain.model.RiskLevel
import com.example.linkguard.domain.model.ScanRecord
import com.example.linkguard.domain.model.SupportedAppType
import com.example.linkguard.domain.repository.PreferencesRepository
import com.example.linkguard.domain.repository.ProtectedAppRepository
import com.example.linkguard.domain.usecase.AnalyzeLinkUseCase
import com.example.linkguard.domain.usecase.UrlExtractor
import com.example.linkguard.utils.NotificationPermissionUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class NotificationMonitorService : NotificationListenerService() {

    @Inject lateinit var urlExtractor: UrlExtractor
    @Inject lateinit var analyzeLinkUseCase: AnalyzeLinkUseCase
    @Inject lateinit var preferencesRepository: PreferencesRepository
    @Inject lateinit var protectedAppRepository: ProtectedAppRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onListenerConnected() {
        super.onListenerConnected()
        createAlertChannel()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        val notification = sbn ?: return
        val pkg = notification.packageName ?: return

        // Never inspect our own alerts to avoid feedback loops
        if (pkg == packageName) return

        val sourceApp = SupportedAppType.fromPackageName(pkg) ?: return
        val extras = notification.notification?.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
        val combined = listOf(title, text, bigText).filter { it.isNotBlank() }.joinToString(" ")

        if (combined.isBlank()) return

        serviceScope.launch {
            val prefs = preferencesRepository.preferencesFlow.first()
            if (!prefs.isMonitoringEnabled) return@launch

            val appEnabled = protectedAppRepository.isAppEnabled(sourceApp)
            if (!appEnabled) return@launch

            val urls = urlExtractor.extractUrls(combined)
            if (urls.isEmpty()) return@launch

            for (url in urls.take(3)) {
                val result = analyzeLinkUseCase(
                    rawUrl = url,
                    sourceApp = sourceApp,
                    messageContext = combined.take(200),
                    persist = true,
                    isSimulated = false
                )
                if (prefs.instantPopupAlerts && result.riskLevel != RiskLevel.SAFE) {
                    postThreatAlert(result)
                }
            }
        }
    }

    private fun postThreatAlert(scan: ScanRecord) {
        if (!NotificationPermissionUtils.hasPostNotificationsPermission(this)) return
        createAlertChannel()

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_WARNING_SCAN_ID, scan.id)
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            scan.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (scan.riskLevel == RiskLevel.DANGEROUS) {
            "Dangerous Link Blocked (${scan.sourceAppName})"
        } else {
            "Suspicious Link Detected (${scan.sourceAppName})"
        }

        val notification = NotificationCompat.Builder(this, THREAT_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText("Risk ${scan.riskScore}/100 • ${scan.defangedUrl}")
            .setStyle(NotificationCompat.BigTextStyle().bigText("${scan.summary}\n${scan.defangedUrl}"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(scan.id.toInt(), notification)
    }

    private fun createAlertChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                THREAT_CHANNEL_ID,
                getString(R.string.threat_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = getString(R.string.threat_channel_description)
                enableVibration(true)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        const val THREAT_CHANNEL_ID = "linkguard_threat_alerts"
        const val EXTRA_WARNING_SCAN_ID = "extra_warning_scan_id"
    }
}
