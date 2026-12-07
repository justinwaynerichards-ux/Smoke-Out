package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SaveSlotProfile
import com.example.engine.SmokeOffScoring
import com.example.ui.components.ComicStarburstBadge
import com.example.ui.theme.BlacklightCyan
import com.example.ui.theme.BlacklightMagenta
import com.example.ui.theme.ComicInkBlack
import com.example.ui.theme.ComicYellow
import com.example.ui.theme.NeonLime
import com.example.ui.theme.UvDeepIndigo
import com.example.ui.theme.UvVelvetSurface
import com.example.ui.theme.UvVioletBorder

@Composable
fun SaveSlotsDialog(
    activeSlotId: String,
    saveSlots: List<SaveSlotProfile>,
    isBusy: Boolean,
    onSwitchSlot: (String) -> Unit,
    onCreateSlot: (String) -> Unit,
    onRenameSlot: (String, String) -> Unit,
    onDeleteSlot: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var newSlotName by remember { mutableStateOf("") }
    var renamingSlotId by remember { mutableStateOf<String?>(null) }
    var renameText by remember { mutableStateOf("") }
    var confirmDeleteSlot by remember { mutableStateOf<SaveSlotProfile?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.Save,
                contentDescription = "Cloud Save Files",
                tint = NeonLime,
                modifier = Modifier.size(30.dp)
            )
        },
        title = {
            Text(
                text = "CLOUD SAVE FILES (${saveSlots.size}/${SaveSlotProfile.MAX_SAVE_SLOTS})",
                color = ComicYellow
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(270.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(saveSlots, key = { it.slotId }) { slot ->
                        val isActive = slot.slotId == activeSlotId
                        val rank = SmokeOffScoring.rankForCred(slot.streetCred)
                        val isEditing = renamingSlotId == slot.slotId

                        Surface(
                            color = if (isActive) UvVelvetSurface else UvDeepIndigo,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isActive) 2.dp else 1.2.dp,
                                    color = if (isActive) NeonLime else UvVioletBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = slot.slotName,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (isActive) NeonLime else MaterialTheme.colorScheme.onSurface
                                            )
                                            if (isActive) {
                                                ComicStarburstBadge(
                                                    text = "ACTIVE",
                                                    containerColor = NeonLime,
                                                    contentColor = ComicInkBlack
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${rank.title} • ${slot.streetCred} Cred • ${slot.terpTokens} Tokens",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BlacklightCyan
                                        )
                                        Text(
                                            text = "${slot.matchesWon}W / ${slot.matchesPlayed}G • ${slot.packsOpened} Packs",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row {
                                        IconButton(
                                            onClick = {
                                                renamingSlotId = if (isEditing) null else slot.slotId
                                                renameText = slot.slotName
                                            },
                                            modifier = Modifier.testTag("rename_slot_${slot.slotId}")
                                        ) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Rename save", tint = ComicYellow)
                                        }
                                        if (saveSlots.size > 1) {
                                            IconButton(
                                                onClick = { confirmDeleteSlot = slot },
                                                modifier = Modifier.testTag("delete_slot_${slot.slotId}")
                                            ) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Delete save", tint = BlacklightMagenta)
                                            }
                                        }
                                    }
                                }

                                if (isEditing) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = renameText,
                                            onValueChange = { renameText = it.take(30) },
                                            singleLine = true,
                                            label = { Text("Save Name") },
                                            modifier = Modifier.weight(1f)
                                        )
                                        Button(
                                            enabled = renameText.trim().isNotEmpty() && !isBusy,
                                            onClick = {
                                                onRenameSlot(slot.slotId, renameText.trim())
                                                renamingSlotId = null
                                            }
                                        ) {
                                            Text("Save")
                                        }
                                    }
                                } else if (!isActive) {
                                    OutlinedButton(
                                        enabled = !isBusy,
                                        onClick = {
                                            onSwitchSlot(slot.slotId)
                                            onDismiss()
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("load_slot_${slot.slotId}")
                                    ) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Load This Save File")
                                    }
                                }
                            }
                        }
                    }
                }

                if (saveSlots.size < SaveSlotProfile.MAX_SAVE_SLOTS) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(UvDeepIndigo)
                            .border(1.dp, BlacklightCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Start New Save File",
                            style = MaterialTheme.typography.labelLarge,
                            color = BlacklightCyan
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newSlotName,
                                onValueChange = { newSlotName = it.take(30) },
                                singleLine = true,
                                placeholder = { Text("e.g. Dab Rush Run") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("new_save_name_input")
                            )
                            Button(
                                enabled = newSlotName.trim().isNotEmpty() && !isBusy,
                                onClick = {
                                    onCreateSlot(newSlotName.trim())
                                    newSlotName = ""
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonLime,
                                    contentColor = ComicInkBlack
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("create_save_slot_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Create Save")
                                Spacer(Modifier.width(4.dp))
                                Text("New", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("close_save_slots_button")) {
                Text("Close")
            }
        }
    )

    confirmDeleteSlot?.let { victim ->
        AlertDialog(
            onDismissRequest = { confirmDeleteSlot = null },
            title = { Text("Delete \"${victim.slotName}\"?") },
            text = {
                Text("This removes ${victim.streetCred} Street Cred, ${victim.terpTokens} Tokens, decks, and binder cards in this save file.")
            },
            confirmButton = {
                Button(
                    enabled = !isBusy,
                    onClick = {
                        onDeleteSlot(victim.slotId)
                        confirmDeleteSlot = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteSlot = null }) { Text("Cancel") }
            }
        )
    }
}
