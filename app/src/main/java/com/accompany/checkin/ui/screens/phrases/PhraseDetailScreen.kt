package com.accompany.checkin.ui.screens.phrases

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.accompany.checkin.domain.model.PhraseCategory
import com.accompany.checkin.ui.components.PhraseCard
import com.accompany.checkin.ui.theme.Background
import com.accompany.checkin.ui.theme.OnSurfaceVariant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhraseDetailScreen(
    category: String,
    onBack: () -> Unit,
    viewModel: PhrasesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val categoryEnum = PhraseCategory.fromString(category)
    val phrases = uiState.phrasesByCategory[categoryEnum] ?: emptyList()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(categoryEnum.displayName) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        },
        containerColor = Background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = categoryEnum.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariant
                )
            }

            items(phrases) { phrase ->
                PhraseCard(
                    phrase = phrase,
                    onCopy = { /* Show snackbar */ }
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
