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
import com.example.data.HandbookRepository
import com.example.data.PreferencesStore
import com.example.model.BookPart
import com.example.model.HandbookChapter
import com.example.model.PdfExportScope
import com.example.model.PdfGenerationState
import com.example.model.SubjectCategory
import com.example.model.SubjectGuide
import com.example.model.TeachingMethod
import com.example.model.UserRole
import com.example.pdf.NamiPdfBookGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class MainTab(val route: String, val label: String) {
    HOME("home", "سەرەتا"),
    BOOK("book", "کتێبەکە"),
    SUBJECTS("subjects", "وانەکان"),
    ROADMAP("roadmap", "نەخشەڕێگا"),
    PDF("pdf", "چاپی PDF")
}

sealed interface AppDestination {
    data object RootTabs : AppDestination
    data class ChapterReader(val chapterId: String, val highlightTopicId: String? = null) : AppDestination
    data class SubjectDetail(val subjectId: String) : AppDestination
    data class PdfPreview(val filePath: String, val title: String) : AppDestination
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    val repository = HandbookRepository()
    private val prefs = PreferencesStore(application)
    private val pdfGenerator = NamiPdfBookGenerator(application, repository)

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _destination = MutableStateFlow<AppDestination>(AppDestination.RootTabs)
    val destination: StateFlow<AppDestination> = _destination.asStateFlow()

    private val _bookPartFilter = MutableStateFlow<BookPart?>(null)
    val bookPartFilter: StateFlow<BookPart?> = _bookPartFilter.asStateFlow()

    private val _bookSearchQuery = MutableStateFlow("")
    val bookSearchQuery: StateFlow<String> = _bookSearchQuery.asStateFlow()

    private val _showBookmarksOnly = MutableStateFlow(false)
    val showBookmarksOnly: StateFlow<Boolean> = _showBookmarksOnly.asStateFlow()

    private val _subjectCategory = MutableStateFlow(SubjectCategory.ALL)
    val subjectCategory: StateFlow<SubjectCategory> = _subjectCategory.asStateFlow()

    private val _subjectSearchQuery = MutableStateFlow("")
    val subjectSearchQuery: StateFlow<String> = _subjectSearchQuery.asStateFlow()

    private val _pdfState = MutableStateFlow(PdfGenerationState())
    val pdfState: StateFlow<PdfGenerationState> = _pdfState.asStateFlow()

    val bookmarkedTopics: StateFlow<Set<String>> = prefs.bookmarkedTopics
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val checkedChecklistIds: StateFlow<Set<String>> = prefs.checkedChecklistIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val darkModeEnabled: StateFlow<Boolean?> = prefs.darkModeEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val readerFontScale: StateFlow<Float> = prefs.readerFontScale
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1.0f)

    val selectedRole: StateFlow<UserRole> = prefs.selectedUserRoleId
        .map { UserRole.fromId(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserRole.PRINCIPAL)

    init {
        loadCachedOrGenerateFullPdf()
    }

    private fun loadCachedOrGenerateFullPdf() {
        viewModelScope.launch {
            val cachedFile = File(getApplication<Application>().cacheDir, "pdfs/Nami_School_Master_Handbook_2026_2027.pdf")
            if (cachedFile.exists() && cachedFile.length() > 50_000L) {
                val count = withContext(Dispatchers.IO) {
                    var pfd: ParcelFileDescriptor? = null
                    var renderer: PdfRenderer? = null
                    try {
                        pfd = ParcelFileDescriptor.open(cachedFile, ParcelFileDescriptor.MODE_READ_ONLY)
                        renderer = PdfRenderer(pfd)
                        renderer.pageCount
                    } catch (_: Exception) {
                        0
                    } finally {
                        try { renderer?.close() } catch (_: Exception) {}
                        try { pfd?.close() } catch (_: Exception) {}
                    }
                }
                if (count > 0) {
                    _pdfState.value = PdfGenerationState(
                        isGenerating = false,
                        progress = 1f,
                        statusText = "فایلی PDF ئامادەیە",
                        lastGeneratedPath = cachedFile.absolutePath,
                        lastGeneratedName = cachedFile.name,
                        lastPageCount = count,
                        lastFileSizeKb = (cachedFile.length() / 1024L).coerceAtLeast(1L)
                    )
                    return@launch
                }
            }
            generatePdf(PdfExportScope.FullBook)
        }
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
        _destination.value = AppDestination.RootTabs
    }

    fun openChapter(chapterId: String, highlightTopicId: String? = null) {
        _destination.value = AppDestination.ChapterReader(chapterId, highlightTopicId)
    }

    fun openSubject(subjectId: String) {
        _destination.value = AppDestination.SubjectDetail(subjectId)
    }

    fun openPdfPreview(filePath: String, title: String) {
        _destination.value = AppDestination.PdfPreview(filePath, title)
    }

    fun navigateBack() {
        _destination.value = AppDestination.RootTabs
    }

    fun setBookPartFilter(part: BookPart?) {
        _bookPartFilter.value = part
        _showBookmarksOnly.value = false
    }

    fun setBookSearchQuery(query: String) {
        _bookSearchQuery.value = query
    }

    fun toggleBookmarksOnly() {
        _showBookmarksOnly.update { !it }
    }

    fun setSubjectCategory(category: SubjectCategory) {
        _subjectCategory.value = category
    }

    fun setSubjectSearchQuery(query: String) {
        _subjectSearchQuery.value = query
    }

    fun toggleBookmark(topicId: String) {
        viewModelScope.launch { prefs.toggleBookmark(topicId) }
    }

    fun toggleChecklistItem(itemId: String) {
        viewModelScope.launch { prefs.toggleChecklistItem(itemId) }
    }

    fun toggleDarkMode(currentDark: Boolean) {
        viewModelScope.launch { prefs.setDarkMode(!currentDark) }
    }

    fun changeFontScale(delta: Float) {
        viewModelScope.launch {
            prefs.setReaderFontScale(readerFontScale.value + delta)
        }
    }

    fun generatePdf(scope: PdfExportScope, openAfterGenerate: Boolean = false) {
        if (_pdfState.value.isGenerating) return
        viewModelScope.launch {
            _pdfState.value = PdfGenerationState(
                isGenerating = true,
                progress = 0.02f,
                statusText = "دەستپێکردنی دروستکردنی PDF..."
            )
            try {
                val result = withContext(Dispatchers.IO) {
                    pdfGenerator.generate(scope) { progress, msg ->
                        _pdfState.update { it.copy(progress = progress, statusText = msg) }
                    }
                }
                _pdfState.value = PdfGenerationState(
                    isGenerating = false,
                    progress = 1f,
                    statusText = "فایلی PDF بە سەرکەوتوویی ئامادە کرا",
                    lastGeneratedPath = result.file.absolutePath,
                    lastGeneratedName = result.file.name,
                    lastPageCount = result.pageCount,
                    lastFileSizeKb = result.fileSizeKb
                )
                if (openAfterGenerate) {
                    openPdfPreview(result.file.absolutePath, result.file.name)
                }
            } catch (e: Exception) {
                _pdfState.value = PdfGenerationState(
                    isGenerating = false,
                    errorMessage = "هەڵە لە دروستکردنی PDF: ${e.localizedMessage ?: "نەناسراو"}"
                )
            }
        }
    }

    fun setUserRole(role: UserRole) {
        viewModelScope.launch { prefs.setUserRoleId(role.id) }
    }

    fun buildTextShareIntent(subject: String, body: String): Intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }

    fun buildMethodShareIntent(subjectTitle: String, method: TeachingMethod): Intent {
        val text = buildString {
            appendLine("قوتابخانەی بنەڕەتیی نامیی ئینگلیزی (٢٠٢٦–٢٠٢٧)")
            appendLine("وانە: $subjectTitle")
            appendLine("میتۆدی ${method.number}: ${method.name} (${method.timeAndAge})")
            appendLine("ئامانج: ${method.purpose}")
            appendLine("شێوازی جێبەجێکردن: ${method.howToUse}")
            appendLine("نموونەی وانە: ${method.lessonExample}")
        }
        return buildTextShareIntent("$subjectTitle — ${method.name}", text)
    }

    fun buildShareIntent(filePath: String): Intent? {
        val file = File(filePath)
        if (!file.exists()) return null
        val app = getApplication<Application>()
        val uri: Uri = FileProvider.getUriForFile(
            app,
            "${app.packageName}.fileprovider",
            file
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "ڕێبەری قوتابخانەی بنەڕەتیی نامیی ئینگلیزی")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    suspend fun copyPdfToUri(sourcePath: String, targetUri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val file = File(sourcePath)
            if (!file.exists()) return@withContext false
            val cr = getApplication<Application>().contentResolver
            cr.openOutputStream(targetUri)?.use { out ->
                file.inputStream().use { input -> input.copyTo(out) }
            } != null
        } catch (_: Exception) {
            false
        }
    }

    suspend fun loadPdfPreviewPage(filePath: String, pageIndex: Int): Pair<Int, Bitmap?> =
        withContext(Dispatchers.IO) {
            val file = File(filePath)
            if (!file.exists()) return@withContext 0 to null
            var pfd: ParcelFileDescriptor? = null
            var renderer: PdfRenderer? = null
            try {
                pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                renderer = PdfRenderer(pfd)
                val count = renderer.pageCount
                if (count == 0) return@withContext 0 to null
                val safeIndex = pageIndex.coerceIn(0, count - 1)
                val page = renderer.openPage(safeIndex)
                val scale = 2
                val bmp = Bitmap.createBitmap(page.width * scale, page.height * scale, Bitmap.Config.ARGB_8888)
                bmp.eraseColor(android.graphics.Color.WHITE)
                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                page.close()
                count to bmp
            } catch (_: Exception) {
                0 to null
            } finally {
                try { renderer?.close() } catch (_: Exception) {}
                try { pfd?.close() } catch (_: Exception) {}
            }
        }

    fun getFilteredChapters(): List<HandbookChapter> {
        val part = _bookPartFilter.value
        return if (part == null) repository.chapters else repository.chaptersByPart(part)
    }

    fun getFilteredSubjects(): List<SubjectGuide> {
        val byCat = repository.subjectsByCategory(_subjectCategory.value)
        val q = _subjectSearchQuery.value.trim().lowercase()
        if (q.isEmpty()) return byCat
        return byCat.filter { s ->
            s.title.lowercase().contains(q) ||
                s.englishSubtitle.lowercase().contains(q) ||
                s.methods.any { it.name.lowercase().contains(q) || it.lessonExample.lowercase().contains(q) }
        }
    }
}
