package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.EducationArticle
import com.example.data.EducationContentRepository
import com.example.data.FaqItem
import com.example.data.FirestoreUserRepository
import com.example.data.MythFact
import com.example.data.OrganDonationType
import com.example.data.OrganInfo
import com.example.data.ThemePreference
import com.example.data.TransplantCenter
import com.example.data.UserPreferences
import com.example.data.VerifiedContentRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "LifeLinkViewModel"

data class LifeLinkUiState(
    val preferences: UserPreferences = UserPreferences(),
    val syncError: String? = null,
    val homeSearchQuery: String = "",
    val selectedOrganFilter: OrganDonationType? = null,
    val hospitalSearchQuery: String = "",
    val selectedHospitalProgram: String = "All",
    val showBookmarkedCentersOnly: Boolean = false,
    val isHospitalFiltering: Boolean = false,
    val educationSearchQuery: String = "",
    val selectedEducationTab: Int = 0
)

class LifeLinkViewModel(
    private val firestoreRepo: FirestoreUserRepository,
    private val currentUserId: String,
    private val googleDisplayName: String
) : ViewModel() {

    private val _homeSearchQuery = MutableStateFlow("")
    private val _selectedOrganFilter = MutableStateFlow<OrganDonationType?>(null)
    private val _hospitalSearchQuery = MutableStateFlow("")
    private val _selectedHospitalProgram = MutableStateFlow("All")
    private val _showBookmarkedCentersOnly = MutableStateFlow(false)
    private val _isHospitalFiltering = MutableStateFlow(false)
    private val _educationSearchQuery = MutableStateFlow("")
    private val _selectedEducationTab = MutableStateFlow(0)
    private val _syncError = MutableStateFlow<String?>(null)

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 6)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private val _selectedArticle = MutableStateFlow<EducationArticle?>(null)
    val selectedArticle: StateFlow<EducationArticle?> = _selectedArticle.asStateFlow()

    private val _pendingAiPrompt = MutableStateFlow<String?>(null)
    val pendingAiPrompt: StateFlow<String?> = _pendingAiPrompt.asStateFlow()

    private val preferencesFlow: StateFlow<UserPreferences> =
        firestoreRepo.observeUserPreferences(currentUserId)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing synced preferences", rootError)
                _syncError.value = rootError.message ?: "Unable to sync cloud preferences"
                emit(UserPreferences(displayName = googleDisplayName))
            }
            .combine(_syncError) { docPrefs, _ ->
                docPrefs ?: UserPreferences(displayName = googleDisplayName)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = UserPreferences(displayName = googleDisplayName)
            )

    val uiState: StateFlow<LifeLinkUiState> = combine(
        preferencesFlow,
        _syncError,
        _homeSearchQuery,
        _selectedOrganFilter,
        combine(
            _hospitalSearchQuery,
            _selectedHospitalProgram,
            _showBookmarkedCentersOnly,
            _isHospitalFiltering,
            combine(_educationSearchQuery, _selectedEducationTab) { eq, et -> eq to et }
        ) { hq, hp, hb, hf, ed ->
            HospitalEduState(hq, hp, hb, hf, ed.first, ed.second)
        }
    ) { prefs, syncErr, homeQuery, organFilter, he ->
        LifeLinkUiState(
            preferences = prefs,
            syncError = syncErr,
            homeSearchQuery = homeQuery,
            selectedOrganFilter = organFilter,
            hospitalSearchQuery = he.hospitalQuery,
            selectedHospitalProgram = he.hospitalProgram,
            showBookmarkedCentersOnly = he.bookmarkedOnly,
            isHospitalFiltering = he.isFiltering,
            educationSearchQuery = he.eduQuery,
            selectedEducationTab = he.eduTab
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = LifeLinkUiState(preferences = UserPreferences(displayName = googleDisplayName))
    )

    private data class HospitalEduState(
        val hospitalQuery: String,
        val hospitalProgram: String,
        val bookmarkedOnly: Boolean,
        val isFiltering: Boolean,
        val eduQuery: String,
        val eduTab: Int
    )

    init {
        viewModelScope.launch {
            val result = firestoreRepo.ensureUserDocument(currentUserId, googleDisplayName)
            if (result.isFailure) {
                val msg = result.exceptionOrNull()?.localizedMessage ?: "Cloud profile initialization failed"
                _syncError.value = msg
            }
        }
    }

    fun emitToast(message: String) {
        _toastEvents.tryEmit(message)
    }

    fun queueAiPrompt(prompt: String) {
        _pendingAiPrompt.value = prompt
    }

    fun consumePendingAiPrompt() {
        _pendingAiPrompt.value = null
    }

    fun updateHomeSearchQuery(query: String) {
        _homeSearchQuery.value = query
    }

    fun selectOrganFilter(filter: OrganDonationType?) {
        _selectedOrganFilter.value = filter
    }

    fun updateHospitalSearchQuery(query: String) {
        _hospitalSearchQuery.value = query
    }

    fun selectHospitalProgram(program: String) {
        viewModelScope.launch {
            _isHospitalFiltering.value = true
            _selectedHospitalProgram.value = program
            delay(180L)
            _isHospitalFiltering.value = false
        }
    }

    fun toggleBookmarkedCentersOnly() {
        _showBookmarkedCentersOnly.value = !_showBookmarkedCentersOnly.value
    }

    fun updateEducationSearchQuery(query: String) {
        _educationSearchQuery.value = query
    }

    fun selectEducationTab(tabIndex: Int) {
        _selectedEducationTab.value = tabIndex
    }

    fun openArticle(article: EducationArticle) {
        _selectedArticle.value = article
    }

    fun closeArticle() {
        _selectedArticle.value = null
    }

    fun setThemePreference(preference: ThemePreference) {
        updateField(
            fields = mapOf("themePreference" to preference.name),
            successToast = "Theme updated to ${preference.label}"
        )
    }

    fun cycleQuickTheme(isCurrentlyDark: Boolean) {
        val next = if (isCurrentlyDark) ThemePreference.LIGHT else ThemePreference.DARK
        setThemePreference(next)
    }

    fun setDisplayName(name: String) {
        val safeName = name.trim().take(60)
        updateField(
            fields = mapOf("displayName" to safeName),
            successToast = if (safeName.isBlank()) "Display name cleared" else "Display name synced to cloud"
        )
    }

    fun setPreferredRegion(region: String) {
        if (!VerifiedContentRepository.availableRegions.contains(region)) return
        updateField(
            fields = mapOf("preferredRegion" to region),
            successToast = "Preferred registry region set to $region"
        )
    }

    fun setLargeTextEnabled(enabled: Boolean) {
        updateField(
            fields = mapOf("largeTextEnabled" to enabled),
            successToast = if (enabled) "Large comfortable text enabled" else "Standard text size enabled"
        )
    }

    fun toggleArticleBookmark(articleId: String) {
        val current = preferencesFlow.value.bookmarkedArticleIds.toMutableSet()
        val added = if (current.contains(articleId)) {
            current.remove(articleId)
            false
        } else {
            if (current.size < 50) current.add(articleId)
            true
        }
        updateField(
            fields = mapOf("bookmarkedArticleIds" to current.toList()),
            successToast = if (added) "Article saved to your account" else "Removed from saved articles"
        )
    }

    fun toggleCenterBookmark(centerId: String) {
        val current = preferencesFlow.value.bookmarkedCenterIds.toMutableSet()
        val added = if (current.contains(centerId)) {
            current.remove(centerId)
            false
        } else {
            if (current.size < 50) current.add(centerId)
            true
        }
        updateField(
            fields = mapOf("bookmarkedCenterIds" to current.toList()),
            successToast = if (added) "Transplant center saved to your account" else "Removed from saved centers"
        )
    }

    fun toggleNewsBookmark(newsId: String) {
        val current = preferencesFlow.value.bookmarkedNewsIds.toMutableSet()
        val added = if (current.contains(newsId)) {
            current.remove(newsId)
            false
        } else {
            if (current.size < 50) current.add(newsId)
            true
        }
        updateField(
            fields = mapOf("bookmarkedNewsIds" to current.toList()),
            successToast = if (added) "News story saved to your account" else "Removed from saved stories"
        )
    }

    fun toggleChecklistItem(itemId: String) {
        val current = preferencesFlow.value.completedChecklistIds.toMutableSet()
        val completed = if (current.contains(itemId)) {
            current.remove(itemId)
            false
        } else {
            if (current.size < 20) current.add(itemId)
            true
        }
        updateField(
            fields = mapOf("completedChecklistIds" to current.toList()),
            successToast = if (completed) "Awareness step saved" else null
        )
    }

    fun recordFeedbackLocally() {
        val nextCount = (preferencesFlow.value.feedbackSubmittedCount + 1).coerceAtMost(1000).toLong()
        updateField(
            fields = mapOf("feedbackSubmittedCount" to nextCount),
            successToast = "Thank you! Your feedback has been prepared."
        )
    }

    fun resetCloudPreferences() {
        viewModelScope.launch {
            val result = firestoreRepo.resetUserPreferences(currentUserId, googleDisplayName)
            if (result.isSuccess) {
                emitToast("Synced preferences and bookmarks reset")
            } else {
                emitToast(result.exceptionOrNull()?.localizedMessage ?: "Failed to reset preferences")
            }
        }
    }

    private fun updateField(fields: Map<String, Any>, successToast: String?) {
        viewModelScope.launch {
            val result = firestoreRepo.updatePreferencesFields(currentUserId, fields)
            if (result.isSuccess) {
                if (successToast != null) emitToast(successToast)
            } else {
                val msg = result.exceptionOrNull()?.localizedMessage ?: "Cloud sync failed"
                _syncError.value = msg
                emitToast(msg)
            }
        }
    }

    // Filtered content helpers
    fun filteredOrgans(state: LifeLinkUiState): List<OrganInfo> {
        val filter = state.selectedOrganFilter
        return if (filter == null) {
            VerifiedContentRepository.organs
        } else {
            VerifiedContentRepository.organs.filter { it.donationType == filter }
        }
    }

    fun filteredCenters(state: LifeLinkUiState): List<TransplantCenter> {
        val q = state.hospitalSearchQuery.trim().lowercase()
        val program = state.selectedHospitalProgram
        val bookmarkedOnly = state.showBookmarkedCentersOnly
        val savedIds = state.preferences.bookmarkedCenterIds

        return VerifiedContentRepository.verifiedTransplantCenters.filter { center ->
            val matchesSaved = !bookmarkedOnly || savedIds.contains(center.id)
            val matchesProgram = program == "All" || center.programs.any { it.equals(program, ignoreCase = true) }
            val matchesQuery = q.isEmpty() ||
                center.name.lowercase().contains(q) ||
                center.city.lowercase().contains(q) ||
                center.region.lowercase().contains(q) ||
                center.programs.any { it.lowercase().contains(q) }
            matchesSaved && matchesProgram && matchesQuery
        }
    }

    fun filteredMyths(query: String): List<MythFact> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return EducationContentRepository.mythsVsFacts
        return EducationContentRepository.mythsVsFacts.filter {
            it.myth.lowercase().contains(q) ||
                it.fact.lowercase().contains(q) ||
                it.category.lowercase().contains(q)
        }
    }

    fun filteredFaqs(query: String): List<FaqItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return EducationContentRepository.faqs
        return EducationContentRepository.faqs.filter {
            it.question.lowercase().contains(q) ||
                it.answer.lowercase().contains(q) ||
                it.category.lowercase().contains(q)
        }
    }

    fun filteredArticles(query: String): List<EducationArticle> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return EducationContentRepository.articles
        return EducationContentRepository.articles.filter {
            it.title.lowercase().contains(q) ||
                it.summary.lowercase().contains(q) ||
                it.category.lowercase().contains(q)
        }
    }
}
