package eu.kanade.presentation.manga.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.ArrowDownward
import mihon.icons.materialsymbols.rounded.ArrowUpward
import mihon.icons.materialsymbols.rounded.Close
import mihon.icons.materialsymbols.rounded.FormatListNumbered
import mihon.icons.materialsymbols.rounded.KeyboardArrowDown
import mihon.icons.materialsymbols.rounded.KeyboardArrowUp
import mihon.icons.materialsymbols.rounded.Search
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun ChapterToolsBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    rangeSize: Int,
    onRangeSizeChange: (Int) -> Unit,
    groupDuplicates: Boolean,
    onGroupDuplicatesChange: (Boolean) -> Unit,
    onJumpFirst: () -> Unit,
    onJumpLatest: () -> Unit,
    onJumpNextUnread: () -> Unit,
    onJumpToNumber: (Double) -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    var searchExpanded by remember { mutableStateOf(false) }
    var showJumpMenu by remember { mutableStateOf(false) }
    var showRangeMenu by remember { mutableStateOf(false) }
    var showJumpNumberDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilterChip(
                selected = searchExpanded || searchQuery.isNotEmpty(),
                onClick = {
                    if (searchExpanded && searchQuery.isNotEmpty()) {
                        onSearchQueryChange("")
                    }
                    searchExpanded = !searchExpanded
                },
                label = { Text("Search") },
                leadingIcon = {
                    Icon(
                        imageVector = MaterialSymbols.Rounded.Search,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accentColor.copy(alpha = 0.18f),
                    selectedLabelColor = accentColor,
                    selectedLeadingIconColor = accentColor,
                ),
            )

            Box {
                FilterChip(
                    selected = false,
                    onClick = { showJumpMenu = true },
                    label = { Text("Jump") },
                    leadingIcon = {
                        Icon(
                            imageVector = MaterialSymbols.Rounded.ArrowUpward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                )
                DropdownMenu(
                    expanded = showJumpMenu,
                    onDismissRequest = { showJumpMenu = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("First chapter") },
                        leadingIcon = { Icon(MaterialSymbols.Rounded.ArrowUpward, null) },
                        onClick = {
                            showJumpMenu = false
                            onJumpFirst()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Latest chapter") },
                        leadingIcon = { Icon(MaterialSymbols.Rounded.ArrowDownward, null) },
                        onClick = {
                            showJumpMenu = false
                            onJumpLatest()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Next unread") },
                        onClick = {
                            showJumpMenu = false
                            onJumpNextUnread()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Jump to number…") },
                        onClick = {
                            showJumpMenu = false
                            showJumpNumberDialog = true
                        },
                    )
                }
            }

            Box {
                FilterChip(
                    selected = rangeSize > 0,
                    onClick = { showRangeMenu = true },
                    label = { Text(if (rangeSize > 0) "Group: $rangeSize" else "Ranges") },
                    leadingIcon = {
                        Icon(
                            imageVector = MaterialSymbols.Rounded.FormatListNumbered,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accentColor.copy(alpha = 0.18f),
                        selectedLabelColor = accentColor,
                        selectedLeadingIconColor = accentColor,
                    ),
                )
                DropdownMenu(
                    expanded = showRangeMenu,
                    onDismissRequest = { showRangeMenu = false },
                ) {
                    listOf(0 to "Off", 25 to "25 chapters", 50 to "50 chapters", 100 to "100 chapters").forEach { (size, label) ->
                        DropdownMenuItem(
                            text = { Text(label) },
                            onClick = {
                                showRangeMenu = false
                                onRangeSizeChange(size)
                            },
                        )
                    }
                }
            }

            FilterChip(
                selected = groupDuplicates,
                onClick = { onGroupDuplicatesChange(!groupDuplicates) },
                label = { Text("Dupes") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accentColor.copy(alpha = 0.18f),
                    selectedLabelColor = accentColor,
                ),
            )
        }

        AnimatedVisibility(visible = searchExpanded) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search chapter #, title, or group") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(MaterialSymbols.Rounded.Close, contentDescription = "Clear")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 4.dp),
            )
        }
    }

    if (showJumpNumberDialog) {
        var input by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showJumpNumberDialog = false },
            title = { Text("Jump to Chapter") },
            text = {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("Chapter number (e.g. 1050)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Go,
                    ),
                    keyboardActions = KeyboardActions(
                        onGo = {
                            input.toDoubleOrNull()?.let {
                                onJumpToNumber(it)
                                showJumpNumberDialog = false
                            }
                        },
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        input.toDoubleOrNull()?.let {
                            onJumpToNumber(it)
                            showJumpNumberDialog = false
                        }
                    },
                ) {
                    Text(stringResource(MR.strings.action_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showJumpNumberDialog = false }) {
                    Text(stringResource(MR.strings.action_cancel))
                }
            },
        )
    }
}

@Composable
fun ChapterRangeHeader(
    label: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = accentColor,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = if (expanded) MaterialSymbols.Rounded.KeyboardArrowUp else MaterialSymbols.Rounded.KeyboardArrowDown,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun DuplicateGroupBadgeRow(
    count: Int,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(horizontal = 24.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (expanded) MaterialSymbols.Rounded.KeyboardArrowUp else MaterialSymbols.Rounded.KeyboardArrowDown,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = if (expanded) "Hide $count alternate release(s)" else "Show $count alternate release(s)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}
