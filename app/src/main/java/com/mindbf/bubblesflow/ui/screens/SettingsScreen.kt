package com.mindbf.bubblesflow.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindbf.bubblesflow.ui.components.GlassCard
import com.mindbf.bubblesflow.ui.components.GradientBackground
import com.mindbf.bubblesflow.ui.components.SectionHeader
import com.mindbf.bubblesflow.ui.theme.NeonCyan
import com.mindbf.bubblesflow.ui.theme.NeonMagenta
import com.mindbf.bubblesflow.ui.theme.SurfaceCard
import com.mindbf.bubblesflow.ui.theme.TextSecondary
import com.mindbf.bubblesflow.ui.viewmodel.SettingsViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsScreen(
    onNavigateToMotion: () -> Unit,
    onNavigateToInteraction: () -> Unit,
    onNavigateToPriority: () -> Unit,
    onNavigateToCategories: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToCompleted: () -> Unit
) {
    val viewModel: SettingsViewModel = koinViewModel()
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val bubbleSizeScale by viewModel.bubbleSizeScale.collectAsStateWithLifecycle()
    val context = LocalContext.current

    GradientBackground {
        Scaffold(containerColor = Color.Transparent) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
            ) {
                SectionHeader(title = "Settings")

                Spacer(modifier = Modifier.height(8.dp))

                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Hello, $userName",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Customize your bubble experience",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                SectionHeader(title = "Bubble Size")

                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Scale",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White
                            )
                            Text(
                                text = "%.1fx".format(bubbleSizeScale),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = NeonCyan
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Slider(
                            value = bubbleSizeScale,
                            onValueChange = { viewModel.setBubbleSizeScale(it) },
                            valueRange = 0.5f..2.0f,
                            steps = 5,
                            colors = SliderDefaults.colors(
                                thumbColor = NeonCyan,
                                activeTrackColor = NeonCyan,
                                inactiveTrackColor = SurfaceCard
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                SectionHeader(title = "Configuration")

                SettingsNavItem(
                    icon = Icons.Default.Speed,
                    title = "Motion Settings",
                    subtitle = "Bubble physics & speed",
                    color = NeonCyan,
                    onClick = onNavigateToMotion
                )
                SettingsNavItem(
                    icon = Icons.Default.TouchApp,
                    title = "Interaction Settings",
                    subtitle = "Gestures & controls",
                    color = NeonMagenta,
                    onClick = onNavigateToInteraction
                )
                SettingsNavItem(
                    icon = Icons.Default.Tune,
                    title = "Priority System",
                    subtitle = "Priority levels & sizes",
                    color = NeonCyan,
                    onClick = onNavigateToPriority
                )
                SettingsNavItem(
                    icon = Icons.Default.Category,
                    title = "Categories",
                    subtitle = "Organize your bubbles",
                    color = NeonMagenta,
                    onClick = onNavigateToCategories
                )

                Spacer(modifier = Modifier.height(20.dp))

                SectionHeader(title = "Account & Data")

                SettingsNavItem(
                    icon = Icons.Default.Person,
                    title = "Profile",
                    subtitle = "Your name & avatar",
                    color = NeonCyan,
                    onClick = onNavigateToProfile
                )
                SettingsNavItem(
                    icon = Icons.Default.History,
                    title = "Activity History",
                    subtitle = "View your activity log",
                    color = NeonMagenta,
                    onClick = onNavigateToHistory
                )
                SettingsNavItem(
                    icon = Icons.Default.CheckCircle,
                    title = "Completed Tasks",
                    subtitle = "Your popped bubbles",
                    color = NeonCyan,
                    onClick = onNavigateToCompleted
                )

                Spacer(modifier = Modifier.height(20.dp))

                SectionHeader(title = "About")

                SettingsNavItem(
                    icon = Icons.Default.Policy,
                    title = "Privacy Policy",
                    subtitle = "Tap to read.",
                    color = NeonCyan,
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://mindbubblefllow.com/privacy-policy.html"))
                        context.startActivity(intent)
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Mind Bubble Flow v1.0",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SettingsNavItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Icon(
                Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
