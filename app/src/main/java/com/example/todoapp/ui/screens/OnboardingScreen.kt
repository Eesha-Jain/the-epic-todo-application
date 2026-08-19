package com.example.todoapp.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.todoapp.ui.theme.Motion
import com.example.todoapp.ui.viewmodel.OnboardingViewModel

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    vm: OnboardingViewModel = hiltViewModel()
) {
    var step by remember { mutableIntStateOf(0) }
    var selectedUseCase by remember { mutableStateOf("school") }

    // Three questions; pre-selected defaults so the user can just tap Continue.
    val totalSteps = 3

    Scaffold { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    slideInHorizontally(animationSpec = Motion.smooth()) { it } togetherWith
                    slideOutHorizontally(animationSpec = Motion.smooth()) { -it }
                },
                label = "onboarding_step"
            ) { currentStep ->
                when (currentStep) {
                    0 -> UseCaseStep(
                        selected = selectedUseCase,
                        onSelect = { selectedUseCase = it }
                    )
                    1 -> VisibilityStep()
                    2 -> ReadyStep()
                }
            }

            // Continue button pinned to bottom
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(bottom = 48.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Step dots
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(totalSteps) { i ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (i == step)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(if (i == step) 24.dp else 8.dp, 8.dp)
                        ) {}
                    }
                }
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = {
                        if (step < totalSteps - 1) step++
                        else {
                            vm.finish(selectedUseCase)
                            onFinished()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(if (step < totalSteps - 1) "Continue" else "Let's go")
                }
            }
        }
    }
}

@Composable
private fun UseCaseStep(selected: String, onSelect: (String) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Hey! What brings you here?", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("PrioriSees will adapt to you.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(32.dp))

        listOf(
            "school" to "🎓  School",
            "work"   to "💼  Work",
            "personal" to "✨  Personal"
        ).forEach { (key, label) ->
            val isSelected = selected == key
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .selectable(selected = isSelected, onClick = { onSelect(key) }, role = Role.RadioButton),
                shape = MaterialTheme.shapes.large,
                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = if (isSelected) 4.dp else 0.dp
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp)
                )
            }
        }
    }
}

@Composable
private fun VisibilityStep() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("How far ahead should we look?", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("You can change this anytime.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(32.dp))
        // Default is 3 days — step just confirms it.
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
        ) {
            Text(
                "Show tasks 3 days before they're due",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp)
            )
        }
    }
}

@Composable
private fun ReadyStep() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("You're all set 🚀", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "PrioriSees will show you only what you can actually act on today. The rest stays hidden — not gone.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
