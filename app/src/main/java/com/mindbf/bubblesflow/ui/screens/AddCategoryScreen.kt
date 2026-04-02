package com.mindbf.bubblesflow.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mindbf.bubblesflow.ui.components.BubbleTopBar
import com.mindbf.bubblesflow.ui.components.GlassCard
import com.mindbf.bubblesflow.ui.components.GradientBackground
import com.mindbf.bubblesflow.ui.components.SmallBubblePreview
import com.mindbf.bubblesflow.ui.theme.NeonCyan
import com.mindbf.bubblesflow.ui.theme.SurfaceCard
import com.mindbf.bubblesflow.ui.theme.TextSecondary
import com.mindbf.bubblesflow.ui.viewmodel.CategoryViewModel
import org.koin.compose.viewmodel.koinViewModel

private data class PresetColor(val name: String, val hex: Long)

private val presetColors = listOf(
    PresetColor("Cyan", 0xFF00E5FF),
    PresetColor("Magenta", 0xFFFF00E5),
    PresetColor("Green", 0xFF39FF14),
    PresetColor("Orange", 0xFFFF9100),
    PresetColor("Pink", 0xFFFF006E),
    PresetColor("Yellow", 0xFFFFE500),
    PresetColor("Blue", 0xFF2979FF),
    PresetColor("Red", 0xFFFF1744)
)

@Composable
fun AddCategoryScreen(onBack: () -> Unit) {
    val viewModel: CategoryViewModel = koinViewModel()

    var categoryName by remember { mutableStateOf("") }
    var selectedColorHex by remember { mutableLongStateOf(presetColors.first().hex) }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = NeonCyan,
        unfocusedBorderColor = SurfaceCard.copy(alpha = 0.8f),
        cursorColor = NeonCyan,
        focusedLabelColor = NeonCyan,
        unfocusedLabelColor = TextSecondary,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedContainerColor = SurfaceCard.copy(alpha = 0.3f),
        unfocusedContainerColor = SurfaceCard.copy(alpha = 0.3f)
    )

    GradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                BubbleTopBar(title = "New Category", onBackClick = onBack)
            },
            bottomBar = {
                Button(
                    onClick = {
                        if (categoryName.isNotBlank()) {
                            viewModel.createCategory(categoryName, selectedColorHex)
                            onBack()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                        .height(56.dp),
                    enabled = categoryName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan,
                        contentColor = Color.Black,
                        disabledContainerColor = NeonCyan.copy(alpha = 0.3f),
                        disabledContentColor = Color.Black.copy(alpha = 0.4f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Create Category",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                SmallBubblePreview(
                    color = Color(selectedColorHex),
                    size = 120
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = presetColors.find { it.hex == selectedColorHex }?.name ?: "Custom",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(selectedColorHex),
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(24.dp))

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "Category Name",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonCyan,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = categoryName,
                            onValueChange = { categoryName = it },
                            placeholder = { Text("e.g. Work, Home, Shopping...", color = TextSecondary) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = textFieldColors,
                            shape = RoundedCornerShape(14.dp),
                            singleLine = true
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "Color",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonCyan,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(presetColors) { preset ->
                                ColorOption(
                                    color = Color(preset.hex),
                                    isSelected = selectedColorHex == preset.hex,
                                    onClick = { selectedColorHex = preset.hex }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

@Composable
private fun ColorOption(
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else Color.Transparent,
        animationSpec = spring(),
        label = "colorBorder"
    )

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .then(
                if (isSelected) Modifier.border(3.dp, borderColor, CircleShape)
                else Modifier
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        SmallBubblePreview(
            color = color,
            size = 56
        )
    }
}
