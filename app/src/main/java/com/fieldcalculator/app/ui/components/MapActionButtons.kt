package com.fieldcalculator.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fieldcalculator.app.R
import com.fieldcalculator.app.data.model.MapState

@Composable
fun MapActionButtons(
    state: MapState,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onClear: () -> Unit,
    onMyLocation: () -> Unit,
    onMapType: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(12.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // My Location
        SmallFloatingActionButton(
            onClick = onMyLocation,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            shape = CircleShape
        ) {
            Icon(Icons.Default.MyLocation, contentDescription = stringResource(R.string.my_location))
        }

        // Map type toggle
        SmallFloatingActionButton(
            onClick = onMapType,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            shape = CircleShape
        ) {
            Icon(Icons.Default.Layers, contentDescription = stringResource(R.string.change_map_type))
        }

        Spacer(Modifier.height(16.dp))

        // Undo
        SmallFloatingActionButton(
            onClick = onUndo,
            containerColor = if (state.canUndo) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (state.canUndo) MaterialTheme.colorScheme.onSecondary
                          else MaterialTheme.colorScheme.onSurfaceVariant,
            shape = CircleShape
        ) {
            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = stringResource(R.string.undo))
        }

        // Redo
        SmallFloatingActionButton(
            onClick = onRedo,
            containerColor = if (state.canRedo) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (state.canRedo) MaterialTheme.colorScheme.onSecondary
                          else MaterialTheme.colorScheme.onSurfaceVariant,
            shape = CircleShape
        ) {
            Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = stringResource(R.string.redo))
        }

        // Clear
        if (state.points.isNotEmpty()) {
            SmallFloatingActionButton(
                onClick = onClear,
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.clear_all))
            }
        }
    }
}
