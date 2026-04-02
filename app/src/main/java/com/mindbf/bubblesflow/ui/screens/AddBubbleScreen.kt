package com.mindbf.bubblesflow.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindbf.bubblesflow.ui.components.BubbleTopBar
import com.mindbf.bubblesflow.ui.components.GlassCard
import com.mindbf.bubblesflow.ui.components.GradientBackground
import com.mindbf.bubblesflow.ui.components.SmallBubblePreview
import com.mindbf.bubblesflow.ui.theme.NeonCyan
import com.mindbf.bubblesflow.ui.theme.NeonGreen
import com.mindbf.bubblesflow.ui.theme.NeonMagenta
import com.mindbf.bubblesflow.ui.theme.SurfaceCard
import com.mindbf.bubblesflow.ui.theme.TextSecondary
import com.mindbf.bubblesflow.ui.theme.getCategoryColor
import com.mindbf.bubblesflow.ui.viewmodel.ProjectViewModel
import com.mindbf.bubblesflow.ui.viewmodel.TaskViewModel
import org.koin.compose.viewmodel.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBubbleScreen(onBack: () -> Unit) {
    val taskViewModel: TaskViewModel = koinViewModel()
    val projectViewModel: ProjectViewModel = koinViewModel()

    val categories by taskViewModel.categories.collectAsStateWithLifecycle()
    val projects by projectViewModel.projects.collectAsStateWithLifecycle()

    var taskName by remember { mutableStateOf("") }
    var priority by remember { mutableIntStateOf(2) }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var selectedProjectId by remember { mutableStateOf<Long?>(null) }
    var notes by remember { mutableStateOf("") }
    var deadline by remember { mutableStateOf<Long?>(null) }

    var categoryExpanded by remember { mutableStateOf(false) }
    var projectExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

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

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = deadline)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    deadline = datePickerState.selectedDateMillis
                    showDatePicker = false
                }) {
                    Text("OK", color = NeonCyan)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    GradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                BubbleTopBar(title = "New Bubble", onBackClick = onBack)
            },
            bottomBar = {
                Button(
                    onClick = {
                        if (taskName.isNotBlank()) {
                            taskViewModel.createTask(
                                name = taskName,
                                priority = priority,
                                categoryId = selectedCategoryId,
                                projectId = selectedProjectId,
                                notes = notes,
                                deadline = deadline
                            )
                            onBack()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                        .height(56.dp),
                    enabled = taskName.isNotBlank(),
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
                        "Create Bubble",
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
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "Task Name",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonCyan,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = taskName,
                            onValueChange = { taskName = it },
                            placeholder = { Text("What needs to be done?", color = TextSecondary) },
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
                            "Priority",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonCyan,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            PriorityBubbleOption(
                                label = "Low",
                                bubbleSize = 36,
                                color = NeonGreen,
                                isSelected = priority == 1,
                                onClick = { priority = 1 }
                            )
                            PriorityBubbleOption(
                                label = "Normal",
                                bubbleSize = 52,
                                color = NeonCyan,
                                isSelected = priority == 2,
                                onClick = { priority = 2 }
                            )
                            PriorityBubbleOption(
                                label = "High",
                                bubbleSize = 68,
                                color = NeonMagenta,
                                isSelected = priority == 3,
                                onClick = { priority = 3 }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "Category",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonCyan,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        ExposedDropdownMenuBox(
                            expanded = categoryExpanded,
                            onExpandedChange = { categoryExpanded = it }
                        ) {
                            val selectedCategory = categories.find { it.id == selectedCategoryId }
                            OutlinedTextField(
                                value = selectedCategory?.name ?: "",
                                onValueChange = {},
                                readOnly = true,
                                placeholder = { Text("Select category", color = TextSecondary) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                                colors = textFieldColors,
                                shape = RoundedCornerShape(14.dp)
                            )
                            ExposedDropdownMenu(
                                expanded = categoryExpanded,
                                onDismissRequest = { categoryExpanded = false },
                                containerColor = SurfaceCard
                            ) {
                                DropdownMenuItem(
                                    text = { Text("None", color = TextSecondary) },
                                    onClick = {
                                        selectedCategoryId = null
                                        categoryExpanded = false
                                    }
                                )
                                categories.forEach { category ->
                                    DropdownMenuItem(
                                        text = {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                SmallBubblePreview(
                                                    color = getCategoryColor(category.colorHex),
                                                    size = 20
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Text(category.name, color = Color.White)
                                            }
                                        },
                                        onClick = {
                                            selectedCategoryId = category.id
                                            categoryExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "Project",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonCyan,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        ExposedDropdownMenuBox(
                            expanded = projectExpanded,
                            onExpandedChange = { projectExpanded = it }
                        ) {
                            val selectedProject = projects.find { it.id == selectedProjectId }
                            OutlinedTextField(
                                value = selectedProject?.name ?: "",
                                onValueChange = {},
                                readOnly = true,
                                placeholder = { Text("Select project", color = TextSecondary) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = projectExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                                colors = textFieldColors,
                                shape = RoundedCornerShape(14.dp)
                            )
                            ExposedDropdownMenu(
                                expanded = projectExpanded,
                                onDismissRequest = { projectExpanded = false },
                                containerColor = SurfaceCard
                            ) {
                                DropdownMenuItem(
                                    text = { Text("None", color = TextSecondary) },
                                    onClick = {
                                        selectedProjectId = null
                                        projectExpanded = false
                                    }
                                )
                                projects.forEach { project ->
                                    DropdownMenuItem(
                                        text = { Text(project.name, color = Color.White) },
                                        onClick = {
                                            selectedProjectId = project.id
                                            projectExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "Deadline",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonCyan,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = deadline?.let {
                                SimpleDateFormat("MMM dd, yyyy", Locale.ENGLISH).format(Date(it))
                            } ?: "",
                            onValueChange = {},
                            readOnly = true,
                            placeholder = { Text("Set deadline", color = TextSecondary) },
                            trailingIcon = {
                                IconButton(onClick = { showDatePicker = true }) {
                                    Icon(
                                        Icons.Default.CalendarMonth,
                                        contentDescription = "Pick date",
                                        tint = NeonCyan
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showDatePicker = true },
                            colors = textFieldColors,
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "Notes",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonCyan,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            placeholder = { Text("Additional details...", color = TextSecondary) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            colors = textFieldColors,
                            shape = RoundedCornerShape(14.dp),
                            maxLines = 5
                        )
                    }
                }

                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

@Composable
private fun PriorityBubbleOption(
    label: String,
    bubbleSize: Int,
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val animatedSize by animateDpAsState(
        targetValue = if (isSelected) (bubbleSize + 8).dp else bubbleSize.dp,
        animationSpec = spring(),
        label = "prioritySize"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) color else Color.Transparent,
        label = "priorityBorder"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .then(
                if (isSelected) Modifier
                    .border(1.dp, borderColor.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .background(color.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                else Modifier
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        SmallBubblePreview(
            color = color,
            size = animatedSize.value.toInt(),
            modifier = Modifier.size(animatedSize)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) color else TextSecondary,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
