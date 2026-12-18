package com.junkfood.seal.ui.page.downloadv2.configure

import android.os.StatFs
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.junkfood.seal.App
import com.junkfood.seal.R
import com.junkfood.seal.util.QualityOption
import com.junkfood.seal.util.QualityOptions
import com.junkfood.seal.util.SizeEstimator

/**
 * Bottom sheet content for bulk downloads: shows where the files will be saved, how much free
 * space is left and the estimated total size of the selection for every audio/video quality.
 */
@Composable
fun BulkQualityContent(
    modifier: Modifier = Modifier,
    selectedCount: Int,
    totalSeconds: Double,
    selectedId: String,
    onSelect: (String) -> Unit,
    onDownload: () -> Unit,
    onMoreOptions: () -> Unit,
) {
    val selectedOption = remember(selectedId) { QualityOptions.find(selectedId) }
    val saveDir = if (selectedOption.isAudio) App.audioDownloadDir else App.videoDownloadDir
    val freeSpaceText =
        remember(saveDir) {
            runCatching { StatFs(saveDir).availableBytes.toDouble() }
                .getOrNull()
                ?.let { SizeEstimator.format(it) }
                .orEmpty()
        }
    val totalText =
        SizeEstimator.format(SizeEstimator.bytes(totalSeconds, selectedOption.kbps))

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp)
    ) {
        Text(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 12.dp),
            text = stringResource(R.string.playlist_items_selected, selectedCount),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )

        Text(
            text = stringResource(R.string.save_location),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = saveDir,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (freeSpaceText.isNotEmpty()) {
            Text(
                text = stringResource(R.string.free_space, freeSpaceText),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        QualityGroup(
            title = stringResource(R.string.audio),
            icon = Icons.Outlined.MusicNote,
            options = QualityOptions.audio,
            selectedId = selectedId,
            totalSeconds = totalSeconds,
            onSelect = onSelect,
        )
        QualityGroup(
            title = stringResource(R.string.video),
            icon = Icons.Outlined.Videocam,
            options = QualityOptions.video,
            selectedId = selectedId,
            totalSeconds = totalSeconds,
            onSelect = onSelect,
        )

        Text(
            modifier = Modifier.padding(top = 12.dp),
            text = stringResource(R.string.size_estimate_hint),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Button(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), onClick = onDownload) {
            Icon(
                imageVector = Icons.Outlined.FileDownload,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text =
                    if (totalText.isEmpty()) stringResource(R.string.start_download)
                    else stringResource(R.string.download_with_size, totalText)
            )
        }
        TextButton(modifier = Modifier.align(Alignment.CenterHorizontally), onClick = onMoreOptions) {
            Text(text = stringResource(R.string.more_options))
        }
    }
}

@Composable
private fun QualityGroup(
    title: String,
    icon: ImageVector,
    options: List<QualityOption>,
    selectedId: String,
    totalSeconds: Double,
    onSelect: (String) -> Unit,
) {
    Row(
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(text = title, style = MaterialTheme.typography.titleSmall)
    }
    options.chunked(2).forEach { pair ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pair.forEach { option ->
                QualityOptionItem(
                    modifier = Modifier.weight(1f),
                    option = option,
                    selected = option.id == selectedId,
                    sizeText = SizeEstimator.format(SizeEstimator.bytes(totalSeconds, option.kbps)),
                    onClick = { onSelect(option.id) },
                )
            }
            if (pair.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun QualityOptionItem(
    modifier: Modifier = Modifier,
    option: QualityOption,
    selected: Boolean,
    sizeText: String,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            modifier
                .clip(MaterialTheme.shapes.medium)
                .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
                .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null, modifier = Modifier.padding(end = 8.dp))
        Column {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    modifier = Modifier.padding(start = 4.dp),
                    text = "(${option.container})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (sizeText.isNotEmpty()) {
                Text(
                    text = "≈ $sizeText",
                    style = MaterialTheme.typography.bodySmall,
                    color =
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
