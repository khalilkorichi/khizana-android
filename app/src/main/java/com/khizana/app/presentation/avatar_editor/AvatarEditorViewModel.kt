package com.khizana.app.presentation.avatar_editor

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khizana.app.data.ai.SelfieToAvatarAnalyzer
import com.khizana.app.domain.model.AvatarConfig
import com.khizana.app.domain.model.AvatarMorphWeights
import com.khizana.app.domain.model.BodyBuild
import com.khizana.app.domain.model.Gender
import com.khizana.app.domain.repository.AuthRepository
import com.khizana.app.domain.repository.AuthSessionState
import com.khizana.app.domain.repository.SizingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AvatarEditorUiState(
    val isLoading: Boolean = true,
    val gender: Gender = Gender.MALE,
    val heightCm: Float = 172f,
    val weightKg: Float = 70f,
    val initialConfig: AvatarConfig = AvatarConfig(),
    val currentConfig: AvatarConfig = AvatarConfig(),
    val undoStack: List<AvatarConfig> = emptyList(),
    val redoStack: List<AvatarConfig> = emptyList(),
    val selectedFaceSubTab: FaceSculptSubTab = FaceSculptSubTab.FACE,
    val syncEyebrowWithHairColor: Boolean = true,
    val showFacialHairForFemale: Boolean = false,
    val isAnalyzingSelfie: Boolean = false,
    val selfiePreviewBitmap: Bitmap? = null,
    val feedbackBannerAr: String? = null,
    val isSaving: Boolean = false,
    val savedSuccessfully: Boolean = false,
) {
    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()
    val hasUnsavedChanges: Boolean get() = currentConfig != initialConfig

    val visibleCategories: List<AvatarEditorCategory>
        get() = AvatarEditorCatalog.categoriesForGender(gender, showFacialHairForFemale)
}

@HiltViewModel
class AvatarEditorViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sizingRepository: SizingRepository,
    private val selfieAnalyzer: SelfieToAvatarAnalyzer,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AvatarEditorUiState())
    val uiState: StateFlow<AvatarEditorUiState> = _uiState.asStateFlow()

    /** Captures pre-drag state once per continuous slider drag so Undo pops cleanly in 1 step. */
    private var pendingSliderUndoBase: AvatarConfig? = null

    init {
        loadUserAvatar()
    }

    private fun loadUserAvatar() {
        viewModelScope.launch {
            val session = authRepository.sessionState.first { it !is AuthSessionState.Loading }
            if (session is AuthSessionState.Authenticated) {
                val profile = sizingRepository
                    .observeUserProfile(session.user.uid, session.user.isGuest)
                    .first()
                if (profile != null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            gender = profile.gender,
                            heightCm = profile.heightCm,
                            weightKg = profile.weightKg,
                            initialConfig = profile.avatarConfig,
                            currentConfig = profile.avatarConfig,
                            syncEyebrowWithHairColor = profile.avatarConfig.eyebrowColorHex
                                .equals(profile.avatarConfig.hairColorHex, ignoreCase = true),
                        )
                    }
                    return@launch
                }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun commitEdit(transform: (AvatarConfig) -> AvatarConfig) {
        _uiState.update { state ->
            val updated = transform(state.currentConfig)
            if (updated == state.currentConfig) return@update state
            state.copy(
                currentConfig = updated,
                undoStack = (state.undoStack + state.currentConfig).takeLast(MAX_HISTORY_STEPS),
                redoStack = emptyList(),
                feedbackBannerAr = null,
            )
        }
    }

    fun onSelectSkinTone(hex: String) = commitEdit { it.copy(skinToneHex = hex) }

    fun onSelectHairStyle(styleId: String) = commitEdit { it.copy(hairStyleId = styleId) }

    fun onSelectHairColor(hex: String) {
        val syncBrow = _uiState.value.syncEyebrowWithHairColor
        commitEdit {
            it.copy(
                hairColorHex = hex,
                eyebrowColorHex = if (syncBrow) hex else it.eyebrowColorHex,
            )
        }
    }

    fun onSelectFacialHair(facialHairId: String) = commitEdit { it.copy(facialHairId = facialHairId) }

    fun onSelectFacialHairColor(hex: String) = commitEdit { it.copy(facialHairColorHex = hex) }

    fun onSelectFaceSubTab(subTab: FaceSculptSubTab) {
        _uiState.update { it.copy(selectedFaceSubTab = subTab) }
    }

    fun onSelectFaceShape(id: String) = commitEdit { it.copy(faceShapeId = id) }

    fun onSelectJawShape(id: String) = commitEdit { it.copy(jawShapeId = id) }

    fun onSelectChinShape(id: String) = commitEdit { it.copy(chinShapeId = id) }

    fun onSelectEyeShape(id: String) = commitEdit { it.copy(eyeShapeId = id) }

    fun onSelectEyeColor(hex: String) = commitEdit { it.copy(eyeColorHex = hex) }

    fun onSelectEyebrowShape(id: String) = commitEdit { it.copy(eyebrowShapeId = id) }

    fun onSelectEyebrowColor(hex: String) {
        _uiState.update { it.copy(syncEyebrowWithHairColor = false) }
        commitEdit { it.copy(eyebrowColorHex = hex) }
    }

    fun onToggleSyncEyebrowColor(sync: Boolean) {
        _uiState.update { it.copy(syncEyebrowWithHairColor = sync) }
        if (sync) {
            commitEdit { it.copy(eyebrowColorHex = it.hairColorHex) }
        }
    }

    fun onSelectNoseShape(id: String) = commitEdit { it.copy(noseShapeId = id) }

    fun onSelectMouthShape(id: String) = commitEdit { it.copy(mouthShapeId = id) }

    fun onSelectLipColor(hex: String) = commitEdit { it.copy(lipColorHex = hex) }

    fun onSelectEarShape(id: String) = commitEdit { it.copy(earShapeId = id) }

    fun onSelectGlasses(id: String) = commitEdit { it.copy(glassesId = id) }

    fun onSelectBodyBuild(build: BodyBuild) = commitEdit { it.copy(bodyBuild = build) }

    /** Live preview update while dragging a fine-tuning anatomical slider. */
    fun onMorphSliderChange(transform: (AvatarMorphWeights) -> AvatarMorphWeights) {
        _uiState.update { state ->
            if (pendingSliderUndoBase == null) {
                pendingSliderUndoBase = state.currentConfig
            }
            state.copy(
                currentConfig = state.currentConfig.copy(
                    morphWeights = transform(state.currentConfig.morphWeights),
                ),
            )
        }
    }

    /** Commits a single clean Undo snapshot when the user lifts their finger from a slider. */
    fun onMorphSliderFinished() {
        val base = pendingSliderUndoBase ?: return
        pendingSliderUndoBase = null
        _uiState.update { state ->
            if (base == state.currentConfig) return@update state
            state.copy(
                undoStack = (state.undoStack + base).takeLast(MAX_HISTORY_STEPS),
                redoStack = emptyList(),
            )
        }
    }

    fun onUndo() {
        pendingSliderUndoBase = null
        _uiState.update { state ->
            val previous = state.undoStack.lastOrNull() ?: return@update state
            state.copy(
                currentConfig = previous,
                undoStack = state.undoStack.dropLast(1),
                redoStack = (state.redoStack + state.currentConfig).takeLast(MAX_HISTORY_STEPS),
            )
        }
    }

    fun onRedo() {
        pendingSliderUndoBase = null
        _uiState.update { state ->
            val next = state.redoStack.lastOrNull() ?: return@update state
            state.copy(
                currentConfig = next,
                redoStack = state.redoStack.dropLast(1),
                undoStack = (state.undoStack + state.currentConfig).takeLast(MAX_HISTORY_STEPS),
            )
        }
    }

    fun onSelfieCaptured(bitmap: Bitmap) {
        val currentState = _uiState.value
        if (currentState.isAnalyzingSelfie) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    selfiePreviewBitmap = bitmap,
                    isAnalyzingSelfie = true,
                    feedbackBannerAr = null,
                )
            }
            val outcome = selfieAnalyzer.analyzeSelfie(
                bitmap = bitmap,
                gender = currentState.gender,
                currentConfig = currentState.currentConfig,
            )
            _uiState.update { state ->
                val changed = outcome.updatedConfig != state.currentConfig
                state.copy(
                    isAnalyzingSelfie = false,
                    currentConfig = outcome.updatedConfig,
                    undoStack = if (changed) {
                        (state.undoStack + state.currentConfig).takeLast(MAX_HISTORY_STEPS)
                    } else {
                        state.undoStack
                    },
                    redoStack = if (changed) emptyList() else state.redoStack,
                    feedbackBannerAr = outcome.statusMessageAr,
                )
            }
        }
    }

    fun onDismissFeedback() {
        _uiState.update { it.copy(feedbackBannerAr = null) }
    }

    fun onSave() {
        val state = _uiState.value
        if (state.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, feedbackBannerAr = null) }
            val session = authRepository.sessionState.first { it !is AuthSessionState.Loading }
            if (session !is AuthSessionState.Authenticated) {
                _uiState.update {
                    it.copy(isSaving = false, feedbackBannerAr = "تعذر الحفظ، يرجى تسجيل الدخول مجدداً")
                }
                return@launch
            }
            sizingRepository.updateAvatarConfig(
                uid = session.user.uid,
                avatarConfig = state.currentConfig,
                isGuest = session.user.isGuest,
            ).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            initialConfig = state.currentConfig,
                            savedSuccessfully = true,
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            feedbackBannerAr = "حدث خطأ أثناء حفظ الشخصية، حاول مرة أخرى",
                        )
                    }
                },
            )
        }
    }

    companion object {
        private const val MAX_HISTORY_STEPS = 40
    }
}
