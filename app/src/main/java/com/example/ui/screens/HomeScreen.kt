package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AwarenessNewsItem
import com.example.data.AwarenessNewsRepository
import com.example.data.AwarenessStat
import com.example.data.EducationArticle
import com.example.data.EducationContentRepository
import com.example.data.VerifiedContentRepository
import com.example.ui.components.EmptySearchState
import com.example.ui.components.LifeLinkSearchBar
import com.example.ui.components.MedicalDisclaimerBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.CorneaIndigo
import com.example.ui.theme.HeartCoral
import com.example.ui.theme.LiverEmerald
import com.example.ui.theme.LungsSky
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TealDark
import com.example.ui.theme.TealLuminous
import com.example.viewmodel.LifeLinkUiState

private data class QuickFeatureItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val tag: String,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    uiState: LifeLinkUiState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenNews: () -> Unit,
    onOpenAiChat: () -> Unit,
    onOpenDonorAwareness: () -> Unit,
    onOpenRecipientSupport: () -> Unit,
    onOpenOrgans: () -> Unit,
    onOpenHospitals: () -> Unit,
    onOpenEducation: (Int) -> Unit,
    onOpenContactFeedback: () -> Unit,
    onOpenArticle: (EducationArticle) -> Unit,
    onToggleArticleBookmark: (String) -> Unit
) {
    val greetingName = uiState.preferences.displayName.takeIf { it.isNotBlank() }
    val searchQuery = uiState.homeSearchQuery.trim()

    val quickFeatures = remember(
        onOpenNews,
        onOpenAiChat,
        onOpenDonorAwareness,
        onOpenRecipientSupport,
        onOpenOrgans,
        onOpenHospitals,
        onOpenEducation,
        onOpenContactFeedback
    ) {
        listOf(
            QuickFeatureItem(
                title = "Life-Saving News",
                subtitle = "Real stories & milestones",
                icon = Icons.Rounded.Newspaper,
                accent = HeartCoral,
                tag = "quick_news",
                onClick = onOpenNews
            ),
            QuickFeatureItem(
                title = "Ask AI Guide",
                subtitle = "Gemini awareness chat",
                icon = Icons.Rounded.AutoAwesome,
                accent = TealAccent,
                tag = "quick_ai_guide",
                onClick = onOpenAiChat
            ),
            QuickFeatureItem(
                title = "Donor Awareness",
                subtitle = "How donation saves lives",
                icon = Icons.Rounded.VolunteerActivism,
                accent = TealDark,
                tag = "quick_donor_awareness",
                onClick = onOpenDonorAwareness
            ),
            QuickFeatureItem(
                title = "Recipient Support",
                subtitle = "Transplant center guidance",
                icon = Icons.Rounded.SupportAgent,
                accent = LungsSky,
                tag = "quick_recipient_support",
                onClick = onOpenRecipientSupport
            ),
            QuickFeatureItem(
                title = "Organ Library",
                subtitle = "Heart, kidney, liver & more",
                icon = Icons.Rounded.Favorite,
                accent = HeartCoral,
                tag = "quick_organ_library",
                onClick = onOpenOrgans
            ),
            QuickFeatureItem(
                title = "Verified Centers",
                subtitle = "Public hospital directory",
                icon = Icons.Rounded.LocalHospital,
                accent = LiverEmerald,
                tag = "quick_verified_centers",
                onClick = onOpenHospitals
            ),
            QuickFeatureItem(
                title = "Myths vs. Facts",
                subtitle = "Evidence-based answers",
                icon = Icons.Rounded.FactCheck,
                accent = CorneaIndigo,
                tag = "quick_myths_facts",
                onClick = { onOpenEducation(0) }
            ),
            QuickFeatureItem(
                title = "Contact & Help",
                subtitle = "Feedback & support",
                icon = Icons.Rounded.Forum,
                accent = NavyPrimary,
                tag = "quick_contact_feedback",
                onClick = onOpenContactFeedback
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .testTag("home_screen_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Welcome Top Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_lifelink_launcher),
                            contentDescription = stringResource(R.string.cd_app_logo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                        )
                        Column {
                            Text(
                                text = if (greetingName != null) "Welcome, $greetingName" else "Welcome to LifeLink",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Organ Donation Awareness",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("home_theme_toggle")
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = stringResource(R.string.cd_theme_toggle),
                                tint = TealAccent
                            )
                        }
                    }
                }
            }

            // Global Quick Search
            item {
                LifeLinkSearchBar(
                    query = uiState.homeSearchQuery,
                    onQueryChange = onSearchQueryChange,
                    placeholder = "Search news, organs, centers, myths...",
                    testTag = "home_search_bar"
                )
            }

            if (searchQuery.isNotEmpty()) {
                item {
                    HomeSearchResultsSection(
                        query = searchQuery,
                        onOpenNews = onOpenNews,
                        onOpenOrgans = onOpenOrgans,
                        onOpenHospitals = onOpenHospitals,
                        onOpenEducation = onOpenEducation,
                        onOpenArticle = onOpenArticle
                    )
                }
            } else {
                // Hero Banner Card
                item {
                    HeroBannerCard(
                        onExploreDonorGuide = onOpenDonorAwareness,
                        onAskAiGuide = onOpenAiChat
                    )
                }

                // Latest Life-Saving Awareness News Carousel
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(
                            title = "How Donation Saves Lives",
                            subtitle = "Verified awareness news & impact stories",
                            actionLabel = "All News",
                            onActionClick = onOpenNews
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(end = 4.dp)
                        ) {
                            items(AwarenessNewsRepository.newsItems.take(4), key = { it.id }) { story ->
                                HomeNewsSpotlightCard(story = story, onClick = onOpenNews)
                            }
                        }
                    }
                }

                // Verified Awareness Statistics
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(
                            title = "Why Awareness Matters",
                            subtitle = "Verified public figures from HRSA / OrganDonor.gov"
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(end = 4.dp)
                        ) {
                            items(VerifiedContentRepository.awarenessStats, key = { it.id }) { stat ->
                                AwarenessStatCard(stat = stat)
                            }
                        }
                    }
                }

                // Quick-Access Feature Cards
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(
                            title = "Explore LifeLink",
                            subtitle = "Trusted resources for donors, families, and recipients"
                        )
                        quickFeatures.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowItems.forEach { feature ->
                                    QuickAccessFeatureCard(
                                        item = feature,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowItems.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Featured Educational Articles
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(
                            title = "Featured Reading",
                            subtitle = "Clear, accessible guides written in plain language",
                            actionLabel = "View All",
                            onActionClick = { onOpenEducation(2) }
                        )
                        EducationContentRepository.articles.take(3).forEach { article ->
                            val isSaved = uiState.preferences.bookmarkedArticleIds.contains(article.id)
                            FeaturedArticleCard(
                                article = article,
                                isBookmarked = isSaved,
                                onClick = { onOpenArticle(article) },
                                onToggleBookmark = { onToggleArticleBookmark(article.id) }
                            )
                        }
                    }
                }
            }

            // Medical Disclaimer Footer
            item {
                MedicalDisclaimerBanner()
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    onExploreDonorGuide: () -> Unit,
    onAskAiGuide: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_hero_banner"),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = NavyPrimary)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_banner),
                contentDescription = stringResource(R.string.cd_hero_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                NavyPrimary.copy(alpha = 0.94f),
                                NavyPrimary.copy(alpha = 0.78f),
                                NavyPrimary.copy(alpha = 0.35f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = TealAccent.copy(alpha = 0.22f)
                ) {
                    Text(
                        text = "VERIFIED HEALTHCARE AWARENESS",
                        style = MaterialTheme.typography.labelSmall,
                        color = TealLuminous,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Read inspiring stories of lives saved, ask our Gemini Awareness Guide, and discover verified public transplant centers.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.86f)
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onExploreDonorGuide,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TealAccent,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("hero_donor_cta")
                    ) {
                        Text(text = "Donor Guide")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    OutlinedButton(
                        onClick = onAskAiGuide,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        modifier = Modifier.testTag("hero_ai_cta")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Ask AI Guide")
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeNewsSpotlightCard(
    story: AwarenessNewsItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(268.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("home_news_${story.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = HeartCoral.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = story.impactBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = HeartCoral,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = story.region,
                    style = MaterialTheme.typography.labelSmall,
                    color = TealAccent
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = story.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = story.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Source: ${story.sourceName}",
                style = MaterialTheme.typography.labelSmall,
                color = TealDark,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun AwarenessStatCard(stat: AwarenessStat) {
    Card(
        modifier = Modifier.width(216.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stat.figure,
                style = MaterialTheme.typography.displaySmall,
                color = TealAccent,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stat.label,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stat.detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Source: ${stat.source}",
                style = MaterialTheme.typography.labelSmall,
                color = TealDark,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun QuickAccessFeatureCard(
    item: QuickFeatureItem,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .testTag(item.tag)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = item.onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(item.accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = item.accent,
                    modifier = Modifier.size(23.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FeaturedArticleCard(
    article: EducationArticle,
    isBookmarked: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("featured_article_${article.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(TealAccent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MenuBook,
                    contentDescription = null,
                    tint = TealAccent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${article.category} • ${article.readTimeMinutes} min read",
                    style = MaterialTheme.typography.labelSmall,
                    color = TealAccent,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = article.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier.testTag("bookmark_article_${article.id}")
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = stringResource(R.string.cd_bookmark),
                    tint = if (isBookmarked) TealAccent else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun HomeSearchResultsSection(
    query: String,
    onOpenNews: () -> Unit,
    onOpenOrgans: () -> Unit,
    onOpenHospitals: () -> Unit,
    onOpenEducation: (Int) -> Unit,
    onOpenArticle: (EducationArticle) -> Unit
) {
    val q = query.lowercase()
    val matchedNews = remember(q) {
        AwarenessNewsRepository.newsItems.filter {
            it.title.lowercase().contains(q) || it.summary.lowercase().contains(q) || it.region.lowercase().contains(q)
        }
    }
    val matchedOrgans = remember(q) {
        VerifiedContentRepository.organs.filter {
            it.name.lowercase().contains(q) || it.summary.lowercase().contains(q)
        }
    }
    val matchedCenters = remember(q) {
        VerifiedContentRepository.verifiedTransplantCenters.filter {
            it.name.lowercase().contains(q) || it.city.lowercase().contains(q) ||
                it.programs.any { p -> p.lowercase().contains(q) }
        }
    }
    val matchedArticles = remember(q) {
        EducationContentRepository.articles.filter {
            it.title.lowercase().contains(q) || it.summary.lowercase().contains(q)
        }
    }
    val matchedMyths = remember(q) {
        EducationContentRepository.mythsVsFacts.filter {
            it.myth.lowercase().contains(q) || it.fact.lowercase().contains(q)
        }
    }

    val total = matchedNews.size + matchedOrgans.size + matchedCenters.size + matchedArticles.size + matchedMyths.size
    if (total == 0) {
        EmptySearchState(
            title = "No matching topics found",
            subtitle = "Try searching for \"UNOS\", \"NHS\", \"kidney\", \"Mayo Clinic\", or \"myths\"."
        )
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "$total verified results for \"$query\"",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        matchedNews.forEach { story ->
            SearchResultRowCard(
                badge = "Awareness News",
                title = story.title,
                subtitle = story.summary,
                onClick = onOpenNews
            )
        }
        matchedOrgans.forEach { organ ->
            SearchResultRowCard(
                badge = "Organ Guide",
                title = organ.name,
                subtitle = organ.summary,
                onClick = onOpenOrgans
            )
        }
        matchedCenters.forEach { center ->
            SearchResultRowCard(
                badge = "Verified Center",
                title = center.name,
                subtitle = center.city,
                onClick = onOpenHospitals
            )
        }
        matchedArticles.forEach { article ->
            SearchResultRowCard(
                badge = "Article",
                title = article.title,
                subtitle = article.summary,
                onClick = { onOpenArticle(article) }
            )
        }
        matchedMyths.forEach { mf ->
            SearchResultRowCard(
                badge = "Myth vs. Fact",
                title = mf.myth,
                subtitle = mf.fact,
                onClick = { onOpenEducation(0) }
            )
        }
    }
}

@Composable
private fun SearchResultRowCard(
    badge: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            VerifiedBadge(label = badge)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
