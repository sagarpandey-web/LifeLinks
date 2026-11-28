package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.TransplantCenter
import com.example.data.VerifiedContentRepository
import com.example.ui.components.EmptySearchState
import com.example.ui.components.ExternalActionHelper
import com.example.ui.components.LifeLinkSearchBar
import com.example.ui.components.LifeLinkSubScreenTopBar
import com.example.ui.components.MedicalDisclaimerBanner
import com.example.ui.components.OfficialRegistryCard
import com.example.ui.components.PulsingLoadingPlaceholder
import com.example.ui.components.SectionHeader
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TealDark
import com.example.viewmodel.LifeLinkUiState

private val programFilters = listOf("All", "Heart", "Kidney", "Liver", "Lungs", "Cornea")

@Composable
fun HospitalsScreen(
    uiState: LifeLinkUiState,
    centers: List<TransplantCenter>,
    onSearchQueryChange: (String) -> Unit,
    onSelectProgram: (String) -> Unit,
    onToggleBookmarkedOnly: () -> Unit,
    onToggleCenterBookmark: (String) -> Unit,
    onNotify: (String) -> Unit,
    onBack: (() -> Unit)? = null
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }
    val context = LocalContext.current
    var selectedCenter by remember { mutableStateOf<TransplantCenter?>(null) }

    val content: @Composable (Modifier) -> Unit = { containerModifier ->
        Box(
            modifier = containerModifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .testTag("hospitals_screen_list"),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (onBack == null) {
                    item {
                        SectionHeader(
                            title = "Verified Transplant Centers",
                            subtitle = "Public directory of established transplant programs"
                        )
                    }
                }

            // Verification Transparency Notice
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = TealAccent.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, TealAccent.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = TealDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Only verified public hospital contact details are shown here—no details are invented or estimated. Always confirm current appointment and referral requirements directly on each hospital's official website.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Search Input
            item {
                LifeLinkSearchBar(
                    query = uiState.hospitalSearchQuery,
                    onQueryChange = onSearchQueryChange,
                    placeholder = "Search center name, city, state, or organ...",
                    testTag = "hospital_search_bar"
                )
            }

            // Program & Saved Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = uiState.showBookmarkedCentersOnly,
                            onClick = onToggleBookmarkedOnly,
                            label = { Text("Saved (${uiState.preferences.bookmarkedCenterIds.size})") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Bookmark,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NavyPrimary,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            ),
                            modifier = Modifier.testTag("hospital_filter_saved")
                        )
                    }
                    items(programFilters) { program ->
                        FilterChip(
                            selected = uiState.selectedHospitalProgram == program,
                            onClick = { onSelectProgram(program) },
                            label = { Text(program) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TealAccent,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("hospital_filter_${program.lowercase()}")
                        )
                    }
                }
            }

            // Animated Filter Loading or Center List
            item {
                AnimatedContent(
                    targetState = uiState.isHospitalFiltering,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "hospital_filter_loading"
                ) { loading ->
                    if (loading) {
                        PulsingLoadingPlaceholder()
                    } else if (centers.isEmpty()) {
                        EmptySearchState(
                            title = "No matching verified centers",
                            subtitle = "Adjust your search or filter chips, or browse the official national directories below."
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            centers.forEach { center ->
                                val isSaved = uiState.preferences.bookmarkedCenterIds.contains(center.id)
                                TransplantCenterCard(
                                    center = center,
                                    isBookmarked = isSaved,
                                    onCardClick = { selectedCenter = center },
                                    onToggleBookmark = { onToggleCenterBookmark(center.id) },
                                    onCallClick = {
                                        ExternalActionHelper.dialPhone(context, center.phoneDial, onNotify)
                                    },
                                    onWebsiteClick = {
                                        ExternalActionHelper.openWebsite(context, center.websiteUrl, onNotify)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // National Official Lookup Portals
            item {
                Spacer(modifier = Modifier.height(6.dp))
                SectionHeader(
                    title = "Official National Directories",
                    subtitle = "Find all authorized transplant centers worldwide"
                )
            }

            items(VerifiedContentRepository.officialRegistries, key = { it.id }) { reg ->
                OfficialRegistryCard(
                    name = reg.name,
                    region = reg.countryRegion,
                    description = reg.description,
                    helplineDisplay = reg.helplineDisplay,
                    onOpenWebsite = {
                        ExternalActionHelper.openWebsite(context, reg.websiteUrl, onNotify)
                    },
                    onCallHelpline = reg.helplineDial?.let { digits ->
                        { ExternalActionHelper.dialPhone(context, digits, onNotify) }
                    }
                )
            }

                item {
                    MedicalDisclaimerBanner()
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }

    if (onBack != null) {
        Scaffold(
            topBar = {
                LifeLinkSubScreenTopBar(
                    title = "Verified Centers",
                    subtitle = "Public transplant hospital directory",
                    onBackClick = onBack
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            content(Modifier.padding(innerPadding))
        }
    } else {
        content(Modifier)
    }

    selectedCenter?.let { center ->
        CenterDetailSheet(
            center = center,
            isBookmarked = uiState.preferences.bookmarkedCenterIds.contains(center.id),
            onToggleBookmark = { onToggleCenterBookmark(center.id) },
            onCallClick = { ExternalActionHelper.dialPhone(context, center.phoneDial, onNotify) },
            onWebsiteClick = { ExternalActionHelper.openWebsite(context, center.websiteUrl, onNotify) },
            onDismiss = { selectedCenter = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TransplantCenterCard(
    center: TransplantCenter,
    isBookmarked: Boolean,
    onCardClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    onCallClick: () -> Unit,
    onWebsiteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onCardClick)
            .testTag("hospital_card_${center.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                VerifiedBadge(label = "Verified Public Directory")
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("bookmark_center_${center.id}")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_bookmark),
                        tint = if (isBookmarked) TealAccent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = center.name,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = TealAccent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = center.city,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                center.programs.forEach { program ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = program,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCallClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("call_center_${center.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = stringResource(R.string.cd_call_center),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call")
                }

                Button(
                    onClick = onWebsiteClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TealAccent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("website_center_${center.id}")
                ) {
                    Text("Website")
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = stringResource(R.string.cd_open_external),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CenterDetailSheet(
    center: TransplantCenter,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onCallClick: () -> Unit,
    onWebsiteClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                VerifiedBadge(label = center.country)
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_bookmark),
                        tint = if (isBookmarked) TealAccent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = center.name,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = center.overview,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            DetailInfoRow(label = "Location", value = center.city)
            DetailInfoRow(label = "Official Contact Numbers", value = center.phoneDisplay)
            DetailInfoRow(label = "Official Website", value = center.websiteUrl)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Transplant Programs",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    center.programs.forEach { prog ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = TealAccent.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = prog,
                                style = MaterialTheme.typography.labelMedium,
                                color = TealDark,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = TealAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = center.verificationNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCallClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call Center")
                }
                Button(
                    onClick = onWebsiteClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavyPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Official Site")
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun DetailInfoRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TealAccent
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
