package com.khizana.app.presentation.wardrobe

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khizana.app.data.ai.CareLabelParser
import com.khizana.app.data.worker.LaundryAutomationWorker
import com.khizana.app.domain.model.Garment
import com.khizana.app.domain.repository.AuthRepository
import com.khizana.app.domain.repository.AuthSessionState
import com.khizana.app.domain.repository.WardrobeRepository
import com.khizana.app.domain.usecase.GarmentCareEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GarmentDetailUiState(
    val isLoading: Boolean = true,
    val garment: Garment? = null,
    val isScanningLabel: Boolean = false,
    val feedbackAr: String? = null,
    val deletedSuccessfully: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class GarmentDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    @ApplicationContext private val appContext: Context,
    private val authRepository: AuthRepository,
    private val wardrobeRepository: WardrobeRepository,
    private val careEngine: GarmentCareEngine,
    private val careLabelParser: CareLabelParser,
) : ViewModel() {

    private val garmentId: String = checkNotNull(savedStateHandle["garmentId"])

    private val _uiState = MutableStateFlow(GarmentDetailUiState())
    val uiState: StateFlow<GarmentDetailUiState> = _uiState.asStateFlow()

    init {
        observeGarment()
    }

    private fun observeGarment() {
        viewModelScope.launch {
            authRepository.sessionState
                .flatMapLatest { session ->
                    if (session !is AuthSessionState.Authenticated) {
                        flowOf(null)
                    } else {
                        wardrobeRepository.observeWardrobe(session.user.uid, session.user.isGuest)
                            .map { list -> list.firstOrNull { it.id == garmentId } }
                    }
                }
                .collect { found ->
                    _uiState.update { it.copy(isLoading = false, garment = found) }
                }
        }
    }

    fun onRecordWearToday() {
        mutateGarment("تم تسجيل لبسة اليوم وتحديث حالة العناية") { garment ->
            careEngine.recordWear(garment)
        }
        runCatching { LaundryAutomationWorker.triggerImmediateCheck(appContext) }
    }

    fun onMarkInLaundry() {
        mutateGarment("تم نقل القطعة إلى سلة الغسيل") { garment ->
            careEngine.markInLaundry(garment)
        }
    }

    fun onMarkWashedClean() {
        mutateGarment("تم تحديث حالة القطعة إلى «نظيفة وجاهزة للارتداء»") { garment ->
            careEngine.markWashedClean(garment)
        }
    }

    fun onAddDamageNote(note: String) {
        if (note.isBlank()) return
        mutateGarment("تم تسجيل ملاحظة الحالة وتحديث العمر الافتراضي") { garment ->
            careEngine.addDamageNote(garment, note)
        }
    }

    fun onRemoveDamageNote(note: String) {
        mutateGarment("تمت إزالة الملاحظة") { garment ->
            careEngine.removeDamageNote(garment, note)
        }
    }

    fun onRescanCareLabel(bitmap: Bitmap) {
        val current = _uiState.value.garment ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isScanningLabel = true, feedbackAr = null) }
            val parsed = careLabelParser.parseCareLabel(bitmap, current.category, current.subCategory)
            val updated = current.copy(careProfile = parsed.careProfile)
            val session = authRepository.sessionState.first { it !is AuthSessionState.Loading }
            if (session is AuthSessionState.Authenticated) {
                wardrobeRepository.saveGarment(session.user.uid, updated, session.user.isGuest)
            }
            _uiState.update {
                it.copy(isScanningLabel = false, feedbackAr = parsed.summaryMessageAr)
            }
        }
    }

    fun onDeleteGarment() {
        viewModelScope.launch {
            val session = authRepository.sessionState.first { it !is AuthSessionState.Loading }
            if (session is AuthSessionState.Authenticated) {
                wardrobeRepository.deleteGarment(session.user.uid, garmentId, session.user.isGuest)
                    .onSuccess {
                        _uiState.update { it.copy(deletedSuccessfully = true) }
                    }
            }
        }
    }

    fun onDismissFeedback() {
        _uiState.update { it.copy(feedbackAr = null) }
    }

    private fun mutateGarment(successMessageAr: String, transform: (Garment) -> Garment) {
        val current = _uiState.value.garment ?: return
        viewModelScope.launch {
            val session = authRepository.sessionState.first { it !is AuthSessionState.Loading }
            if (session is AuthSessionState.Authenticated) {
                val updated = transform(current)
                wardrobeRepository.saveGarment(session.user.uid, updated, session.user.isGuest)
                    .onSuccess {
                        _uiState.update { it.copy(feedbackAr = successMessageAr) }
                    }
            }
        }
    }
}
