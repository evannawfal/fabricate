package com.example.cpen321application.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cpen321application.data.Friend
import com.example.cpen321application.data.Room
import com.example.cpen321application.data.RoomsRepository
import com.example.cpen321application.model.ClothingItem
import com.example.cpen321application.viewmodel.RoomViewModel
import com.example.cpen321application.viewmodel.RoomsUiState
import com.example.cpen321application.viewmodel.RoomsViewModel
import java.time.Duration
import java.time.Instant

const val ROOM_ITEM_TAG = "room_item"
const val CREATE_ROOM_TAG = "create_room"
const val ROOM_NAME_FIELD_TAG = "room_name_field"
const val FRIEND_CHECKBOX_TAG = "friend_checkbox"
const val ROOMS_LIST_TAG = "rooms_list"
const val SHARE_WHOLE_CLOSET_TAG = "share_whole_closet"
const val SHARE_SOME_ITEMS_TAG = "share_some_items"
const val SHARED_ITEM_CHECKBOX_TAG = "shared_item_checkbox"

/** The Rooms tab: the user's rooms, or the open room. [closetItems] are what the user can share in a new room. */
@Composable
fun RoomsRoute(
    roomsRepository: RoomsRepository,
    closetItems: List<ClothingItem>,
    modifier: Modifier = Modifier,
) {
    val viewModel: RoomsViewModel = viewModel { RoomsViewModel(roomsRepository) }
    val state by viewModel.uiState.collectAsState()
    val openRoomId = state.openRoomId
    if (openRoomId == null) {
        RoomsScreen(state, viewModel, closetItems, modifier)
        return
    }
    // Not a stored ViewModel: the room's socket must close as soon as the room does.
    val roomViewModel = remember(openRoomId) { RoomViewModel(openRoomId, roomsRepository) }
    DisposableEffect(roomViewModel) { onDispose(roomViewModel::leave) }
    BackHandler(onBack = viewModel::closeRoom)
    RoomScreen(roomViewModel, onBack = viewModel::closeRoom, modifier = modifier)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RoomsScreen(
    state: RoomsUiState,
    viewModel: RoomsViewModel,
    closetItems: List<ClothingItem>,
    modifier: Modifier,
) {
    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            if (state.isLoading) {
                CircularProgressIndicator(Modifier.padding(top = 24.dp).align(Alignment.CenterHorizontally))
            } else {
                PullToRefreshBox(isRefreshing = state.isRefreshing, onRefresh = viewModel::refresh) {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize().testTag(ROOMS_LIST_TAG),
                    ) {
                        if (state.rooms.isEmpty()) {
                            item { Text("No rooms yet. Create one to style outfits with your friends.") }
                        }
                        items(state.rooms, key = Room::id) { room ->
                            RoomCard(room, onClick = { viewModel.openRoom(room.id) })
                        }
                    }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = viewModel::startCreating,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp).testTag(CREATE_ROOM_TAG),
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Text("Create room", modifier = Modifier.padding(start = 12.dp))
        }
    }

    if (state.isCreating) {
        CreateRoomDialog(
            friends = state.friends,
            closetItems = closetItems,
            isBusy = state.isBusy,
            error = state.error,
            onCreate = viewModel::createRoom,
            onDismiss = viewModel::cancelCreating,
        )
    } else if (state.error != null) {
        AlertDialog(
            onDismissRequest = viewModel::dismissError,
            text = { Text(state.error) },
            confirmButton = { TextButton(onClick = viewModel::load) { Text("Try again") } },
            dismissButton = { TextButton(onClick = viewModel::dismissError) { Text("OK") } },
        )
    }
}

@Composable
private fun RoomCard(room: Room, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick).testTag(ROOM_ITEM_TAG)) {
        Column(Modifier.padding(16.dp)) {
            Text(room.name, style = MaterialTheme.typography.titleMedium)
            Text(room.members.joinToString { it.name }, style = MaterialTheme.typography.bodyMedium)
            Text(
                expiryLabel(room.expiresAt),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

fun expiryLabel(expiresAt: Instant, now: Instant = Instant.now()): String {
    val left = Duration.between(now, expiresAt)
    return when {
        left.toMinutes() < 1 -> "Expiring now"
        left.toDays() >= 1 -> "Expires in ${left.toDays()} ${if (left.toDays() == 1L) "day" else "days"} ${left.toHours() % 24} h"
        left.toHours() >= 1 -> "Expires in ${left.toHours()} h"
        else -> "Expires in ${left.toMinutes()} min"
    }
}

@Composable
private fun CreateRoomDialog(
    friends: List<Friend>,
    closetItems: List<ClothingItem>,
    isBusy: Boolean,
    error: String?,
    onCreate: (String, List<String>, List<String>?) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var selected by rememberSaveable { mutableStateOf(setOf<String>()) }
    // Null while the whole closet is shared.
    var sharedItems by rememberSaveable { mutableStateOf<Set<String>?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create room") },
        text = {
            // Scrolls so the closet items stay reachable while the keyboard is open.
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (friends.isEmpty()) {
                    Text(
                        "Rooms are for styling with friends. Send someone a friend request from your " +
                            "Profile, and you can invite them once they accept.",
                    )
                } else {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Room name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag(ROOM_NAME_FIELD_TAG),
                    )
                    Text("Invite friends", style = MaterialTheme.typography.labelLarge)
                    LazyColumn(Modifier.heightIn(max = 160.dp)) {
                        items(friends, key = Friend::id) { friend ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = friend.id in selected,
                                    onCheckedChange = { selected = if (it) selected + friend.id else selected - friend.id },
                                    modifier = Modifier.testTag(FRIEND_CHECKBOX_TAG),
                                )
                                Text(friend.name)
                            }
                        }
                    }
                    SharedItemsPicker(closetItems, sharedItems, onChange = { sharedItems = it })
                }
                if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onCreate(name, selected.toList(), sharedItems?.toList()) },
                enabled = name.isNotBlank() && selected.isNotEmpty() && sharedItems?.isEmpty() != true && !isBusy,
            ) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun SharedItemsPicker(closetItems: List<ClothingItem>, shared: Set<String>?, onChange: (Set<String>?) -> Unit) {
    Text("Share from your closet", style = MaterialTheme.typography.labelLarge)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = shared == null,
            onClick = { onChange(null) },
            label = { Text("Whole closet") },
            modifier = Modifier.testTag(SHARE_WHOLE_CLOSET_TAG),
        )
        FilterChip(
            selected = shared != null,
            onClick = { if (shared == null) onChange(emptySet()) },
            label = { Text("Choose items") },
            modifier = Modifier.testTag(SHARE_SOME_ITEMS_TAG),
        )
    }
    if (shared == null) return
    if (closetItems.isEmpty()) {
        Text("Your closet is empty.")
        return
    }
    LazyColumn(Modifier.heightIn(max = 200.dp)) {
        items(closetItems, key = ClothingItem::id) { item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = item.id in shared,
                    onCheckedChange = { onChange(if (it) shared + item.id else shared - item.id) },
                    modifier = Modifier.testTag(SHARED_ITEM_CHECKBOX_TAG),
                )
                ClothingThumbnail(item, Modifier.size(40.dp))
                Text(item.name, modifier = Modifier.padding(start = 12.dp))
            }
        }
    }
}
