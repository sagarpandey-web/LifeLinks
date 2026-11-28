package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.OrganDonationType
import com.example.data.OrganInfo
import com.example.ui.components.LifeLinkSubScreenTopBar
import com.example.ui.components.MedicalDisclaimerBanner
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CorneaIndigo
import com.example.ui.theme.HeartCoral
import com.example.ui.theme.KidneyAmber
import com.example.ui.theme.LiverEmerald
import com.example.ui.theme.LungsSky
import com.example.ui.theme.TealAccent
import com.example.viewmodel.LifeLinkUiState

private data class OrganVisualSpec(
    val icon: ImageVector,
    val accent: Color
)

private fun organVisualSpec(organId: String): OrganVisualSpec = when (organId) {
    "heart" -> OrganVisualSpec(Icons.Rounded.Favorite, HeartCoral)
    "kidney" -> OrganVisualSpec(Icons.Rounded.WaterDrop, KidneyAmber)
    "liver" -> OrganVisualSpec(Icons.Rounded.Healing, LiverEmerald)
    "lungs" -> OrganVisualSpec(Icons.Rounded.Air, LungsSky)
    "eyes_cornea" -> OrganVisualSpec(Icons.Rounded.RemoveRedEye, CorneaIndigo)
    else -> OrganVisualSpec(Icons.Rounded.Favorite, TealAccent)
}

@Composable
fun OrgansScreen(
    uiState: LifeLinkUiState,
    organs: List<OrganInfo>,
    onSelectFilter: (OrganDonationType?) -> Unit,
    onBack: (() -> Unit)? = null
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }
    var selectedOrgan by remember { mutableStateOf<OrganInfo?>(null) }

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
                    .testTag("organs_screen_list"),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (onBack == null) {
                    item {
                        SectionHeader(
                            title = "Organ & Tissue Information",
                            subtitle = "Tap any card to read clear, simple donation facts"
                        )
                    }
                }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = uiState.selectedOrganFilter == null,
                            onClick = { onSelectFilter(null) },
                            label = { Text("All (5)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TealAccent,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("organ_filter_all")
                        )
                    }
                    items(OrganDonationType.entries) { type ->
                        FilterChip(
                            selected = uiState.selectedOrganFilter == type,
                            onClick = { onSelectFilter(type) },
                            label = { Text(type.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TealAccent,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("organ_filter_${type.name.lowercase()}")
                        )
                    }
                }
            }

            items(organs, key = { it.id }) { organ ->
                OrganInfoCard(
                    organ = organ,
                    onClick = { selectedOrgan = organ }
                )
            }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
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
                    title = "Organ Information",
                    subtitle = "Simple, verified donation facts",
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

    selectedOrgan?.let { organ ->
        OrganDetailBottomSheet(
            organ = organ,
            onDismiss = { selectedOrgan = null }
        )
    }
}

@Composable
private fun OrganInfoCard(
    organ: OrganInfo,
    onClick: () -> Unit
) {
    val visual = remember(organ.id) { organVisualSpec(organ.id) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("organ_card_${organ.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(visual.accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = organ.name,
                        tint = visual.accent,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = organ.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = organ.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                    contentDescription = "Read details about ${organ.name}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = organ.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.86f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = visual.accent.copy(alpha = 0.13f)
                ) {
                    Text(
                        text = organ.donationType.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = visual.accent,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Text(
                    text = "Tap to read guide",
                    style = MaterialTheme.typography.labelMedium,
                    color = TealAccent
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OrganDetailBottomSheet(
    organ: OrganInfo,
    onDismiss: () -> Unit
) {
    val visual = remember(organ.id) { organVisualSpec(organ.id) }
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(visual.accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = organ.name,
                        tint = visual.accent,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Column {
                    Text(
                        text = organ.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = visual.accent.copy(alpha = 0.13f)
                    ) {
                        Text(
                            text = organ.donationType.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = visual.accent,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            OrganDetailSection(title = "What It Does", body = organ.whatItDoes)
            OrganDetailSection(title = "How Donation Works", body = organ.howDonationWorks)
            OrganDetailSection(title = "Who Can Benefit", body = organ.whoBenefits)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Key Awareness Facts",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                organ.keyFacts.forEach { fact ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = TealAccent,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(18.dp)
                        )
                        Text(
                            text = fact,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
            ) {
                Text(
                    text = organ.sourceCitation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }
}

@Composable
private fun OrganDetailSection(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
