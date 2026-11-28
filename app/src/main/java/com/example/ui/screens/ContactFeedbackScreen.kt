package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.Support
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.VerifiedContentRepository
import com.example.ui.components.ExternalActionHelper
import com.example.ui.components.LifeLinkSubScreenTopBar
import com.example.ui.components.MedicalDisclaimerBanner
import com.example.ui.components.OfficialRegistryCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.HeartCoral
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TealDark

private val feedbackTopics = listOf(
    "App Feedback",
    "Content Suggestion",
    "Accessibility",
    "Report Broken Link"
)

@Composable
fun ContactFeedbackScreen(
    feedbackCount: Int,
    onBack: () -> Unit,
    onRecordFeedback: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var selectedTopic by remember { mutableStateOf(feedbackTopics.first()) }
    var senderName by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }
    var submittedSuccessfully by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            LifeLinkSubScreenTopBar(
                title = "Contact & Feedback",
                subtitle = "Help, support & app suggestions",
                onBackClick = onBack
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .testTag("contact_feedback_screen"),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Emergency Clarification Banner
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = HeartCoral.copy(alpha = 0.09f)),
                        border = BorderStroke(1.dp, HeartCoral.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Emergency,
                                contentDescription = null,
                                tint = HeartCoral
                            )
                            Column {
                                Text(
                                    text = "Not an Emergency or Medical Service",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "LifeLink cannot provide urgent medical help, emergency dispatch, or transplant matching. In any medical emergency, call your local emergency number immediately (e.g., 911 in the U.S., 112 in the EU/India, or 999 in the UK).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Interactive Feedback Form
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Email, contentDescription = null, tint = TealAccent)
                                Text(
                                    text = "Send App Feedback",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Text(
                                text = "Help us improve LifeLink's educational clarity and accessibility. Please do not include sensitive personal or medical information.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(feedbackTopics) { topic ->
                                    FilterChip(
                                        selected = selectedTopic == topic,
                                        onClick = { selectedTopic = topic },
                                        label = { Text(topic) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = TealAccent,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier.testTag("feedback_topic_${topic.lowercase().replace(" ", "_")}")
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = senderName,
                                onValueChange = { senderName = it.take(50) },
                                label = { Text("Your Name (Optional)") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("feedback_name_input")
                            )

                            OutlinedTextField(
                                value = message,
                                onValueChange = {
                                    message = it.take(500)
                                    validationError = null
                                },
                                label = { Text("Feedback or Suggestion") },
                                placeholder = { Text("Share how we can make this awareness resource clearer...") },
                                minLines = 4,
                                maxLines = 6,
                                isError = validationError != null,
                                supportingText = {
                                    Text(validationError ?: "${message.length}/500 characters")
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("feedback_message_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (message.trim().length < 10) {
                                            validationError = "Please enter at least 10 characters."
                                        } else {
                                            validationError = null
                                            submittedSuccessfully = true
                                            onRecordFeedback()
                                            ExternalActionHelper.sendFeedbackEmail(
                                                context = context,
                                                category = selectedTopic,
                                                senderName = senderName.trim(),
                                                message = message.trim(),
                                                onNotify = onNotify
                                            )
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = TealAccent,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("feedback_submit_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Send via Email")
                                }
                            }

                            AnimatedVisibility(visible = submittedSuccessfully) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = TealAccent.copy(alpha = 0.14f)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = TealDark
                                        )
                                        Text(
                                            text = "Feedback ready! Your device email app was opened with your note pre-filled (no health data was stored).",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            if (feedbackCount > 0) {
                                Text(
                                    text = "Feedback notes prepared on this device: $feedbackCount",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Help & Support Section
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Support, contentDescription = null, tint = TealAccent)
                                Text(
                                    text = "Help & Support Guide",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            SupportBullet(
                                title = "Looking to register as an official donor?",
                                body = "Visit your country's authorized government portal below (such as OrganDonor.gov, NOTTO, or NHSBT)."
                            )
                            SupportBullet(
                                title = "Need clinical transplant advice?",
                                body = "Speak directly with your primary physician or an accredited hospital transplant team."
                            )
                            SupportBullet(
                                title = "Want to adjust readability or dark theme?",
                                body = "Open the Profile tab to switch Light/Dark mode or turn on Comfortable Large Text."
                            )
                        }
                    }
                }

                // Verified Official Support Portals
                item {
                    SectionHeader(
                        title = "Official Support & Helplines",
                        subtitle = "Direct access to verified national health organizations"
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
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun SupportBullet(title: String, body: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
