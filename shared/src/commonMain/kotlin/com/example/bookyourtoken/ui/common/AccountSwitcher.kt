package com.example.bookyourtoken.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.bookyourtoken.AppContainer

val LocalAccountAction = staticCompositionLocalOf<(@Composable () -> Unit)?> { null }

@Composable
fun AccountSwitcher(container: AppContainer, onSwitch: (String) -> Unit, onAdd: () -> Unit) {
    val active = container.credentials.rollNo().orEmpty()
    val accounts = container.credentials.accounts()
    var expanded by remember { mutableStateOf(false) }
    val threshold = with(LocalDensity.current) { 24.dp.toPx() }
    val switch by rememberUpdatedState(onSwitch)
    FilledTonalButton(
        onClick = { expanded = true },
        shape = CircleShape,
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier.padding(start = 4.dp).size(48.dp)
            .semantics { contentDescription = "Account $active. Tap to manage accounts or swipe up or down to switch." }
            .pointerInput(active, accounts) {
                var distance = 0f
                detectVerticalDragGestures(
                    onDragStart = { distance = 0f },
                    onVerticalDrag = { change, amount -> change.consume(); distance += amount },
                    onDragEnd = {
                        if (accounts.size > 1 && kotlin.math.abs(distance) >= threshold) {
                            val offset = if (distance > 0) 1 else -1
                            switch(accounts[(accounts.indexOf(active) + offset + accounts.size) % accounts.size])
                        }
                    },
                    onDragCancel = { distance = 0f }
                )
            }
    ) { Text(active.takeLast(2), style = MaterialTheme.typography.titleMedium) }
    if (expanded) AccountMenu(
        accounts = accounts,
        active = active,
        onDismiss = { expanded = false },
        onSelect = { roll -> expanded = false; if (roll != active) onSwitch(roll) },
        onAdd = { expanded = false; onAdd() }
    )
}

@Composable
private fun AccountMenu(
    accounts: List<String>,
    active: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
    onAdd: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp).widthIn(max = 400.dp).fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface,
            tonalElevation = 6.dp
        ) {
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Accounts", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "Choose an account to continue",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close accounts")
                    }
                }
                Spacer(Modifier.height(20.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(accounts, key = { it }) { roll ->
                        val isActive = roll == active
                        Surface(
                            onClick = { onSelect(roll) },
                            modifier = Modifier.fillMaxWidth().semantics { selected = isActive },
                            shape = RoundedCornerShape(18.dp),
                            color = if (isActive) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerLow,
                            contentColor = if (isActive) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface,
                            border = if (isActive) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer
                                ) {
                                    Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                                        Text(roll.takeLast(2), style = MaterialTheme.typography.titleMedium)
                                    }
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(roll, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        if (isActive) "Active account" else "Tap to switch",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                if (isActive) Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = onAdd,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Add account")
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    "Reminders follow your active account.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}
