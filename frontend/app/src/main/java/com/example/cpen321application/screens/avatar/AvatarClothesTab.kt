package com.example.cpen321application.screens.avatar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.cpen321application.R
import com.example.cpen321application.model.ClothingCategory
import com.example.cpen321application.model.ClothingItem
import com.example.cpen321application.screens.ClothingThumbnail
import com.example.cpen321application.viewmodel.AvatarUiState

private val GarmentTileWidth = 104.dp
private val GarmentSpinnerSize = 32.dp
private val SelectedBorderWidth = 3.dp
private val TileShape = RoundedCornerShape(12.dp)
private const val DISABLED_ALPHA = 0.5f

private val TryOnCategories = listOf(
    ClothingCategory.Top to "Top",
    ClothingCategory.Bottom to "Bottom",
    ClothingCategory.Outerwear to "Outerwear",
)

@Composable
internal fun AvatarClothesTab(
    uiState: AvatarUiState,
    onToggleGarment: (ClothingItem) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.avatar_try_on), style = MaterialTheme.typography.labelLarge)

        if (uiState.notShown.isNotEmpty()) {
            Text(
                stringResource(R.string.avatar_not_shown, uiState.notShown.joinToString { it.name }),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (uiState.wardrobe.isEmpty()) {
            Text(
                stringResource(R.string.avatar_try_on_empty),
                style = MaterialTheme.typography.bodyMedium,
            )
        } else {
            TryOnCategories.forEach { (category, sectionTitle) ->
                val itemsInCategory = uiState.wardrobe.filter { it.category == category }
                if (itemsInCategory.isNotEmpty()) {
                    GarmentSection(sectionTitle, itemsInCategory, uiState, onToggleGarment)
                }
            }
        }

        uiState.tryOnError?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GarmentSection(
    title: String,
    items: List<ClothingItem>,
    uiState: AvatarUiState,
    onToggleGarment: (ClothingItem) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items.forEach { item ->
                GarmentTile(
                    item = item,
                    selected = uiState.isWorn(item),
                    loading = uiState.tryingOnId == item.id,
                    enabled = uiState.tryingOnId == null,
                    onClick = { onToggleGarment(item) },
                )
            }
        }
    }
}

// An item's photo with its name below. Worn items get an outline and a tick.
@Composable
private fun GarmentTile(
    item: ClothingItem,
    selected: Boolean,
    loading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(GarmentTileWidth)
            .clip(TileShape)
            .selectable(selected = selected, enabled = enabled, role = Role.Checkbox, onClick = onClick)
            .alpha(if (enabled || loading) 1f else DISABLED_ALPHA)
            .testTag("avatar_garment_${item.id}"),
    ) {
        Box(contentAlignment = Alignment.Center) {
            ClothingThumbnail(
                item,
                Modifier
                    .fillMaxWidth()
                    .then(
                        if (selected) {
                            Modifier.border(SelectedBorderWidth, MaterialTheme.colorScheme.primary, TileShape)
                        } else {
                            Modifier
                        },
                    ),
            )
            if (selected) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .background(MaterialTheme.colorScheme.surface, CircleShape),
                )
            }
            if (loading) {
                CircularProgressIndicator(Modifier.size(GarmentSpinnerSize), strokeWidth = 3.dp)
            }
        }
        Text(
            if (loading && !item.hasModel) stringResource(R.string.avatar_creating_model) else item.name,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(vertical = 4.dp, horizontal = 2.dp),
        )
    }
}
