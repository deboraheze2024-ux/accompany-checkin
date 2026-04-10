package com.accompany.checkin.ui.screens.phrases

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.accompany.checkin.domain.model.PhraseCategory
import com.accompany.checkin.ui.components.PhraseCard
import com.accompany.checkin.ui.components.PhraseCategoryCard
import com.accompany.checkin.ui.theme.Background
import com.accompany.checkin.ui.theme.OnSurfaceVariant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhrasesScreen(
    onCategoryClick: (String) -> Unit,
    viewModel: PhrasesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("话术速查") },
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Search bar
            item {
                OutlinedTextField(
                    value = uiState.searchKeyword,
                    onValueChange = { viewModel.updateSearchKeyword(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("搜索话术...") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "搜索")
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = OnSurfaceVariant.copy(alpha = 0.3f)
                    )
                )
            }

            if (uiState.isSearching) {
                // Search results
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "搜索结果 (${uiState.searchResults.size})",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                
                items(uiState.searchResults) { phrase ->
                    PhraseCard(
                        phrase = phrase,
                        onCopy = { /* Show snackbar */ }
                    )
                }
            } else {
                // Category grid
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "按场景分类",
                        style = MaterialTheme.typography.titleSmall,
                        color = OnSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                item {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.height(220.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        userScrollEnabled = false
                    ) {
                        items(uiState.categories) { category ->
                            val count = uiState.phrasesByCategory[category]?.size ?: 0
                            PhraseCategoryCard(
                                category = category,
                                phraseCount = count,
                                onClick = { onCategoryClick(category.name) }
                            )
                        }
                    }
                }

                // Tip
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Text(
                            text = "💡 点击分类卡片查看具体话术，点击话术可复制使用",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}
