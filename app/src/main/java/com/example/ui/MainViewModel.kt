package com.example.ui

import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.HandbookMetaData
import com.example.data.HandbookPreferences
import com.example.data.HandbookRepository
import com.example.data.PreferencesStore
import com.example.model.GeneratedPdfInfo
import com.example.model.HandbookChapter
import com.example.model.HandbookTopic
import com.example.model.PdfExportScope
import com.example.model.SubjectGuide
import com.example.model.TeachingMethod
import com.example.model.UserRole
import com.example.pdf.NamiPdfBookGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream

data class PdfGenerationState(
    val isGenerating: Boolean = false,
    val progress: Float = 0f,
    val statusText: String = "",
    val activeScope: PdfExportScope? = null,
    val lastGenerated: GeneratedPdfInfo? = null,
    val errorText: String? = null
)

data class NamiUiState(
    val prefs: HandbookPreferences = HandbookPreferences(),
    val pdfState: PdfGenerationState = PdfGenerationState(),
    val previewPdf: GeneratedPdfInfo? = null,
    val generatedHistory: List<GeneratedPdfInfo> = emptyList()
) {
    val selectedRole: UserRole
        get() = UserRole.entries.firstOrNull { it.id == prefs.selectedUserRoleId } ?: UserRole.PRINCIPAL
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsStore = PreferencesStore(application)

    private val _uiState = MutableStateFlow(NamiUiState())
    val uiState: StateFlow<NamiUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            prefsStore.preferencesFlow.collect { prefs ->
                _uiState.update { it.copy(prefs = prefs) }
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            val cachedFull = NamiPdfBookGenerator.getCachedPdfInfo(getApplication(), PdfExportScope.FullBook)
            if (cachedFull != null) {
                _uiState.update {
                    it.copy(
                        pdfState = it.pdfState.copy(lastGenerated = cachedFull),
                        generatedHistory = listOf(cachedFull)
                    )
                }
            }
        }
    }

    fun toggleBookmark(topicId: String) {
        viewModelScope.launch { prefsStore.toggleBookmark(topicId) }
    }

    fun toggleChecklistItem(itemId: String) {
        viewModelScope.launch { prefsStore.toggleChecklistItem(itemId) }
    }

    fun toggleDarkMode() {
        val next = !_uiState.value.prefs.darkMode
        viewModelScope.launch { prefsStore.setDarkMode(next) }
    }

    fun adjustFontScale(delta: Float) {
        val next = (_uiState.value.prefs.readerFontScale + delta).coerceIn(0.85f, 1.35f)
        viewModelScope.launch { prefsStore.setReaderFontScale(next) }
    }

    fun selectRole(role: UserRole) {
        viewModelScope.launch { prefsStore.setSelectedUserRole(role.id) }
    }

    fun applyCloudPreferences(
        roleId: String,
        darkMode: Boolean,
        readerFontScale: Float,
        bookmarks: Set<String>,
        checklist: Set<String>
    ) {
        viewModelScope.launch {
            prefsStore.applyCloudPreferences(roleId, darkMode, readerFontScale, bookmarks, checklist)
        }
    }

    fun generatePdf(scope: PdfExportScope, openPreviewWhenDone: Boolean = false) {
        if (_uiState.value.pdfState.isGenerating) return
        _uiState.update {
            it.copy(
                pdfState = PdfGenerationState(
                    isGenerating = true,
                    progress = 0.02f,
                    statusText = "دەستپێکردن...",
                    activeScope = scope,
                    lastGenerated = it.pdfState.lastGenerated
                )
            )
        }

        viewModelScope.launch(Dispatchers.IO) {
            val result = runCatching {
                NamiPdfBookGenerator.generate(getApplication(), scope) { p, msg ->
                    _uiState.update { state ->
                        state.copy(
                            pdfState = state.pdfState.copy(progress = p, statusText = msg)
                        )
                    }
                }
            }
            result.onSuccess { info ->
                _uiState.update { state ->
                    val newHistory = (listOf(info) + state.generatedHistory.filterNot { it.scopeKey == info.scopeKey }).take(8)
                    state.copy(
                        pdfState = PdfGenerationState(
                            isGenerating = false,
                            progress = 1f,
                            statusText = "PDF ئامادەیە (${info.pageCount} لاپەڕە)",
                            activeScope = scope,
                            lastGenerated = info
                        ),
                        previewPdf = if (openPreviewWhenDone) info else state.previewPdf,
                        generatedHistory = newHistory
                    )
                }
            }.onFailure { err ->
                _uiState.update { state ->
                    state.copy(
                        pdfState = state.pdfState.copy(
                            isGenerating = false,
                            errorText = err.localizedMessage ?: "هەڵەیەک لە دروستکردنی PDF ڕوویدا"
                        )
                    )
                }
            }
        }
    }

    fun openPreview(info: GeneratedPdfInfo) {
        _uiState.update { it.copy(previewPdf = info) }
    }

    fun closePreview() {
        _uiState.update { it.copy(previewPdf = null) }
    }

    fun clearPdfError() {
        _uiState.update { it.copy(pdfState = it.pdfState.copy(errorText = null)) }
    }

    fun buildShareIntent(info: GeneratedPdfInfo): Intent {
        val ctx = getApplication<Application>()
        val file = File(info.filePath)
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
        return Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, info.titleKu)
            putExtra(Intent.EXTRA_TEXT, "${HandbookMetaData.SCHOOL_NAME_KU}\n${info.titleKu}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun buildTopicShareIntent(chapter: HandbookChapter, topic: HandbookTopic): Intent {
        val sb = StringBuilder()
        sb.appendLine("${HandbookMetaData.SCHOOL_NAME_KU}")
        sb.appendLine("فەسڵی ${chapter.number}: ${chapter.title}")
        sb.appendLine("${topic.code} ${topic.title}")
        sb.appendLine()
        sb.appendLine(topic.summary)
        sb.appendLine()
        topic.blocks.forEach { block ->
            if (!block.title.isNullOrBlank()) sb.appendLine("▪ ${block.title}")
            if (block.body.isNotBlank()) sb.appendLine(block.body)
            block.items.forEach { sb.appendLine("• $it") }
            block.tableRows.forEach { row -> sb.appendLine("- " + row.joinToString(" | ")) }
            sb.appendLine()
        }
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, topic.title)
            putExtra(Intent.EXTRA_TEXT, sb.toString().trim())
        }
    }

    fun buildMethodShareIntent(subject: SubjectGuide, method: TeachingMethod): Intent {
        val text = buildString {
            appendLine(HandbookMetaData.SCHOOL_NAME_KU)
            appendLine("وانەی ${subject.titleKu} (${subject.titleEn})")
            appendLine("ڕێگەی ${method.number}: ${method.title}")
            appendLine()
            appendLine(method.explanation)
            appendLine("نموونەی کرداری: ${method.practicalExample}")
        }
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "${subject.titleKu} – ${method.title}")
            putExtra(Intent.EXTRA_TEXT, text.trim())
        }
    }

    suspend fun copyPdfToUri(info: GeneratedPdfInfo, targetUri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = getApplication<Application>().contentResolver
            FileInputStream(File(info.filePath)).use { input ->
                resolver.openOutputStream(targetUri)?.use { output ->
                    input.copyTo(output)
                } ?: return@withContext false
            }
            true
        }.getOrDefault(false)
    }

    suspend fun loadPdfPreviewPage(filePath: String, pageIndex: Int): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(filePath)
            if (!file.exists()) return@withContext null
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    if (pageIndex !in 0 until renderer.pageCount) return@withContext null
                    renderer.openPage(pageIndex).use { page ->
                        val scale = 2
                        val bmp = Bitmap.createBitmap(page.width * scale, page.height * scale, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(android.graphics.Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bmp
                    }
                }
            }
        }.getOrNull()
    }

    fun formatFileSize(bytes: Long): String {
        val kb = bytes / 1024.0
        return if (kb >= 1024.0) String.format("%.1f MB", kb / 1024.0) else String.format("%.0f KB", kb)
    }
}
