package com.example.viewmodel

import android.content.Context
import android.net.Uri
import com.example.data.gguf.GgufManagerState
import com.example.data.local.MasterDataEntity
import com.example.data.master.CraftingAiService
import com.example.data.media.NotebookImageHelper
import com.example.model.CraftingAiEngine
import com.example.model.CraftingTab
import com.example.model.CraftingUiState
import com.example.model.InferenceMode
import com.example.model.LlamaInferenceConfig
import com.example.model.WbbseSubject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Self-contained controller for the "ক্রাফটিং (Crafting)" feature launched from the Floating "D" Hub.
 * Supports independent Online (Multi-Provider Direct REST AI: Gemini / ChatGPT / Claude) and Offline (Local C++ Llama GGUF)
 * engine switching across both Answer Crafting + Photo Check and All-in-One Master Answer Merger tabs.
 */
class CraftingController(
    private val appContext: Context,
    private val scope: CoroutineScope,
    private val craftingAiService: CraftingAiService,
    private val getMasterNotes: () -> List<MasterDataEntity>,
    private val getGgufState: () -> GgufManagerState,
    private val getLlamaConfig: () -> LlamaInferenceConfig,
    private val getAppInferenceMode: () -> InferenceMode
) {
    private val _state = MutableStateFlow(CraftingUiState())
    val state: StateFlow<CraftingUiState> = _state.asStateFlow()

    private var formulaJob: Job? = null
    private var photoJob: Job? = null
    private var mergerJob: Job? = null

    fun open() {
        val preferredEngine = if (getAppInferenceMode() == InferenceMode.OFFLINE) {
            CraftingAiEngine.OFFLINE
        } else {
            CraftingAiEngine.ONLINE
        }
        _state.update {
            it.copy(
                isOpen = true,
                selectedEngine = preferredEngine,
                errorMessage = null
            )
        }
    }

    fun close() {
        formulaJob?.cancel()
        photoJob?.cancel()
        mergerJob?.cancel()
        _state.update {
            it.copy(
                isOpen = false,
                isGeneratingFormula = false,
                isCheckingPhoto = false,
                isGeneratingMasterAnswer = false,
                errorMessage = null
            )
        }
    }

    fun selectEngine(engine: CraftingAiEngine) {
        _state.update { it.copy(selectedEngine = engine, errorMessage = null) }
    }

    fun selectTab(tab: CraftingTab) {
        _state.update { it.copy(selectedTab = tab, errorMessage = null) }
    }

    // ==================== Tab 1: Answer Crafting & Handwritten Photo Check ====================

    fun selectCraftSubject(subject: WbbseSubject) {
        _state.update { it.copy(craftSubject = subject, errorMessage = null) }
    }

    fun updateCraftQuestion(text: String) {
        _state.update { it.copy(craftQuestion = text, errorMessage = null) }
    }

    fun generateCraftingFormula() {
        val current = _state.value
        if (current.isGeneratingFormula) return
        if (current.craftQuestion.isBlank()) {
            _state.update {
                it.copy(errorMessage = "প্রথমে উপরের বক্সে তোমার মাধ্যমিক প্রশ্নটি লেখো।")
            }
            return
        }

        formulaJob?.cancel()
        formulaJob = scope.launch {
            _state.update {
                it.copy(
                    isGeneratingFormula = true,
                    errorMessage = null
                )
            }
            try {
                val res = craftingAiService.generateAnswerFormula(
                    engine = current.selectedEngine,
                    subject = current.craftSubject,
                    question = current.craftQuestion,
                    masterNotes = getMasterNotes(),
                    ggufState = getGgufState(),
                    llamaConfig = getLlamaConfig()
                )
                res.onSuccess { formula ->
                    _state.update {
                        it.copy(
                            isGeneratingFormula = false,
                            formulaResult = formula,
                            errorMessage = null
                        )
                    }
                }.onFailure { err ->
                    _state.update {
                        it.copy(
                            isGeneratingFormula = false,
                            errorMessage = err.message ?: "বানিয়ে লেখার কৌশল তৈরি করা যায়নি।"
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isGeneratingFormula = false,
                        errorMessage = e.localizedMessage ?: "বানিয়ে লেখার কৌশল তৈরি করতে সমস্যা হয়েছে।"
                    )
                }
            }
        }
    }

    fun attachHandwrittenPhoto(uri: Uri) {
        scope.launch {
            val bmp = NotebookImageHelper.loadScaledBitmap(appContext, uri)
            if (bmp != null) {
                _state.update {
                    it.copy(
                        photoPreviewBitmap = bmp,
                        photoCheckResult = null,
                        errorMessage = null
                    )
                }
            } else {
                _state.update {
                    it.copy(errorMessage = "ছবি লোড করা যায়নি। আরেকটি পরিষ্কার ছবি নির্বাচন করো।")
                }
            }
        }
    }

    fun clearHandwrittenPhoto() {
        _state.update {
            it.copy(
                photoPreviewBitmap = null,
                photoCheckResult = null,
                errorMessage = null
            )
        }
    }

    fun evaluateHandwrittenPhoto() {
        val current = _state.value
        if (current.isCheckingPhoto) return
        val bmp = current.photoPreviewBitmap
        if (bmp == null) {
            _state.update {
                it.copy(errorMessage = "প্রথমে ক্যামেরা বা গ্যালারি থেকে হাতে লেখা উত্তরের ছবি আপলোড করো।")
            }
            return
        }

        photoJob?.cancel()
        photoJob = scope.launch {
            _state.update {
                it.copy(
                    isCheckingPhoto = true,
                    errorMessage = null
                )
            }
            try {
                val res = craftingAiService.evaluateHandwrittenAnswerPhoto(
                    engine = current.selectedEngine,
                    subject = current.craftSubject,
                    question = current.craftQuestion,
                    bitmap = bmp,
                    ggufState = getGgufState(),
                    llamaConfig = getLlamaConfig()
                )
                res.onSuccess { report ->
                    _state.update {
                        it.copy(
                            isCheckingPhoto = false,
                            photoCheckResult = report,
                            errorMessage = null
                        )
                    }
                }.onFailure { err ->
                    _state.update {
                        it.copy(
                            isCheckingPhoto = false,
                            errorMessage = err.message ?: "হাতে লেখা উত্তর যাচাই করা যায়নি।"
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isCheckingPhoto = false,
                        errorMessage = e.localizedMessage ?: "ছবি যাচাই করতে সমস্যা হয়েছে।"
                    )
                }
            }
        }
    }

    // ==================== Tab 2: All-in-One Multi-Question Merger ====================

    fun selectMergeSubject(subject: WbbseSubject) {
        _state.update {
            it.copy(
                mergeSubject = subject,
                mergeChapter = "",
                errorMessage = null
            )
        }
    }

    fun updateMergeChapter(chapter: String) {
        _state.update { it.copy(mergeChapter = chapter, errorMessage = null) }
    }

    fun updateMergeQuestion(index: Int, text: String) {
        _state.update { st ->
            when (index) {
                1 -> st.copy(mergeQuestion1 = text, errorMessage = null)
                2 -> st.copy(mergeQuestion2 = text, errorMessage = null)
                3 -> st.copy(mergeQuestion3 = text, errorMessage = null)
                4 -> st.copy(mergeQuestion4 = text, errorMessage = null)
                else -> st
            }
        }
    }

    fun generateAllInOneMasterAnswer() {
        val current = _state.value
        if (current.isGeneratingMasterAnswer) return
        val questions = current.enteredMergeQuestions
        if (questions.size < 2) {
            _state.update {
                it.copy(errorMessage = "কমপক্ষে ২টি সম্পর্কিত প্রশ্ন (প্রশ্ন ১ ও প্রশ্ন ২) লেখো, সর্বোচ্চ ৪টি দিতে পারবে।")
            }
            return
        }

        mergerJob?.cancel()
        mergerJob = scope.launch {
            _state.update {
                it.copy(
                    isGeneratingMasterAnswer = true,
                    errorMessage = null
                )
            }
            try {
                val res = craftingAiService.generateAllInOneMasterAnswer(
                    engine = current.selectedEngine,
                    subject = current.mergeSubject,
                    chapterName = current.mergeChapter,
                    questions = questions,
                    masterNotes = getMasterNotes(),
                    ggufState = getGgufState(),
                    llamaConfig = getLlamaConfig()
                )
                res.onSuccess { master ->
                    _state.update {
                        it.copy(
                            isGeneratingMasterAnswer = false,
                            masterAnswerResult = master,
                            errorMessage = null
                        )
                    }
                }.onFailure { err ->
                    _state.update {
                        it.copy(
                            isGeneratingMasterAnswer = false,
                            errorMessage = err.message ?: "মাস্টার উত্তর তৈরি করা যায়নি।"
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isGeneratingMasterAnswer = false,
                        errorMessage = e.localizedMessage ?: "মাস্টার উত্তর তৈরি করতে সমস্যা হয়েছে।"
                    )
                }
            }
        }
    }

    fun dismissError() {
        _state.update { it.copy(errorMessage = null) }
    }
}
