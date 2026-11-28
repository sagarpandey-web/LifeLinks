package com.example.data

enum class ThemePreference(val label: String) {
    SYSTEM("System Default"),
    LIGHT("Light Mode"),
    DARK("Dark Mode")
}

enum class OrganDonationType(val label: String) {
    DECEASED_ONLY("Deceased Donation"),
    LIVING_AND_DECEASED("Living & Deceased"),
    TISSUE_CORNEA("Eye & Tissue Donation")
}

data class AwarenessStat(
    val id: String,
    val figure: String,
    val label: String,
    val detail: String,
    val source: String
)

data class OrganInfo(
    val id: String,
    val name: String,
    val subtitle: String,
    val donationType: OrganDonationType,
    val summary: String,
    val whatItDoes: String,
    val howDonationWorks: String,
    val whoBenefits: String,
    val keyFacts: List<String>,
    val sourceCitation: String
)

data class TransplantCenter(
    val id: String,
    val name: String,
    val city: String,
    val region: String,
    val country: String,
    val phoneDisplay: String,
    val phoneDial: String,
    val websiteUrl: String,
    val programs: List<String>,
    val verificationNote: String,
    val overview: String
)

data class OfficialRegistry(
    val id: String,
    val name: String,
    val countryRegion: String,
    val description: String,
    val websiteUrl: String,
    val helplineDisplay: String? = null,
    val helplineDial: String? = null
)

data class MythFact(
    val id: String,
    val category: String,
    val myth: String,
    val fact: String,
    val source: String
)

data class FaqItem(
    val id: String,
    val category: String,
    val question: String,
    val answer: String,
    val source: String
)

data class EducationArticle(
    val id: String,
    val title: String,
    val category: String,
    val readTimeMinutes: Int,
    val summary: String,
    val sections: List<ArticleSection>,
    val source: String
)

data class ArticleSection(
    val heading: String,
    val body: String
)

data class DonationStep(
    val stepNumber: Int,
    val title: String,
    val subtitle: String,
    val description: String
)

data class AwarenessChecklistItem(
    val id: String,
    val title: String,
    val description: String
)

data class UserPreferences(
    val themePreference: ThemePreference = ThemePreference.LIGHT,
    val displayName: String = "",
    val preferredRegion: String = "United States",
    val largeTextEnabled: Boolean = false,
    val bookmarkedArticleIds: Set<String> = emptySet(),
    val bookmarkedCenterIds: Set<String> = emptySet(),
    val bookmarkedNewsIds: Set<String> = emptySet(),
    val completedChecklistIds: Set<String> = emptySet(),
    val feedbackSubmittedCount: Int = 0
)

object AppRoutes {
    const val HOME = "home"
    const val NEWS = "news"
    const val AI_CHAT = "ai_chat"
    const val ORGANS = "organs"
    const val HOSPITALS = "hospitals"
    const val EDUCATION = "education"
    const val PROFILE = "profile"
    const val DONOR_AWARENESS = "donor_awareness"
    const val RECIPIENT_SUPPORT = "recipient_support"
    const val CONTACT_FEEDBACK = "contact_feedback"
}
