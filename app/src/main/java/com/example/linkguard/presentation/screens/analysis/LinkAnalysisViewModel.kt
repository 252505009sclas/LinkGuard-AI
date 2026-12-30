package com.example.linkguard.presentation.screens.analysis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.linkguard.domain.model.ScanRecord
import com.example.linkguard.domain.model.SupportedAppType
import com.example.linkguard.domain.repository.BlockedDomainRepository
import com.example.linkguard.domain.repository.ScanRepository
import com.example.linkguard.domain.usecase.AnalyzeLinkUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LinkAnalysisUiState(
    val isAnalyzing: Boolean = false,
    val analysisStep: Int = 0, // 0..4 pipeline stage for UI progress
    val inputUrl: String = "",
    val selectedApp: SupportedAppType = SupportedAppType.WHATSAPP,
    val scanRecord: ScanRecord? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class LinkAnalysisViewModel @Inject constructor(
    private val analyzeLinkUseCase: AnalyzeLinkUseCase,
    private val scanRepository: ScanRepository,
    private val blockedDomainRepository: BlockedDomainRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LinkAnalysisUiState())
    val uiState: StateFlow<LinkAnalysisUiState> = _uiState.asStateFlow()

    fun loadScanById(scanId: Long) {
        if (scanId <= 0L) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzing = true, errorMessage = null) }
            val record = scanRepository.getScanById(scanId)
            _uiState.update {
                it.copy(
                    isAnalyzing = false,
                    analysisStep = 4,
                    inputUrl = record?.url.orEmpty(),
                    selectedApp = record?.let { r -> SupportedAppType.fromId(r.sourceAppId) }
                        ?: SupportedAppType.WHATSAPP,
                    scanRecord = record,
                    errorMessage = if (record == null) "Scan record not found." else null
                )
            }
        }
    }

    fun startAnalysis(
        rawUrl: String,
        sourceApp: SupportedAppType = SupportedAppType.WHATSAPP,
        messageContext: String = ""
    ) {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter or paste a link to analyze.") }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAnalyzing = true,
                    analysisStep = 1,
                    inputUrl = trimmed,
                    selectedApp = sourceApp,
                    errorMessage = null
                )
            }
            delay(220)
            _uiState.update { it.copy(analysisStep = 2) }
            delay(220)
            _uiState.update { it.copy(analysisStep = 3) }
            val record = analyzeLinkUseCase(
                rawUrl = trimmed,
                sourceApp = sourceApp,
                messageContext = messageContext,
                persist = true,
                isSimulated = false
            )
            delay(200)
            _uiState.update {
                it.copy(
                    isAnalyzing = false,
                    analysisStep = 4,
                    scanRecord = record
                )
            }
        }
    }

    fun updateInputUrl(url: String) {
        _uiState.update { it.copy(inputUrl = url, errorMessage = null) }
    }

    fun selectApp(app: SupportedAppType) {
        _uiState.update { it.copy(selectedApp = app) }
    }

    fun blockCurrentDomain(onDone: (() -> Unit)? = null) {
        val record = _uiState.value.scanRecord ?: return
        viewModelScope.launch {
            blockedDomainRepository.blockDomain(record.domain, record.threatCategory.displayName)
            scanRepository.updateBlockedState(record.id, true)
            _uiState.update { it.copy(scanRecord = record.copy(isBlocked = true)) }
            onDone?.invoke()
        }
    }

    fun dismissCurrentAlert(onDone: (() -> Unit)? = null) {
        val record = _uiState.value.scanRecord ?: return
        viewModelScope.launch {
            scanRepository.updateDismissedState(record.id, true)
            _uiState.update { it.copy(scanRecord = record.copy(isDismissed = true)) }
            onDone?.invoke()
        }
    }

    fun deleteCurrentScan(onDone: () -> Unit) {
        val record = _uiState.value.scanRecord ?: return
        viewModelScope.launch {
            scanRepository.deleteScan(record.id)
            onDone()
        }
    }
}
