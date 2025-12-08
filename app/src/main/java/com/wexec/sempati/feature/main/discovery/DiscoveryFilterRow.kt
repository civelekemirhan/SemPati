package com.wexec.sempati.feature.main.discovery

// Gerekli Importlar
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wexec.sempati.feature.main.component.data.Post // Veya PostType nerede tanımlıysa

data class FilterOption(
    val label: String,
    val type: Post.PostType? // Senin Post class'ındaki enum
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoveryFilterRow(
    selectedType: Post.PostType?,
    onFilterSelected: (Post.PostType?) -> Unit
) {

    val filters = listOf(
        FilterOption("Tümü", null),
        FilterOption("Normal", Post.PostType.STANDART_POST),
        FilterOption("Kayıp", Post.PostType.LOST_POST),
        FilterOption("Sahiplendirme", Post.PostType.ADOPTION_POST),
        FilterOption("Bakıcı", Post.PostType.CARETAKER_REQUEST)
    )

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(filters) { filter ->
            val isSelected = (selectedType == filter.type)

            FilterChip(
                selected = isSelected,
                onClick = {
                    if (selectedType != filter.type) {
                        onFilterSelected(filter.type)
                    }
                },
                label = { Text(filter.label) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = if (isSelected) Color.Transparent else Color.Gray
                )
            )
        }
    }
}