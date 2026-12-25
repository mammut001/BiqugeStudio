package app.maoyankanshu.novel.selfuse.ui.reader

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.maoyankanshu.novel.selfuse.R
import app.maoyankanshu.novel.selfuse.ui.theme.appFilterChipColors
import java.util.Locale
import kotlin.math.abs

private const val MULTI_VOICE_VISIBLE_CAST = 12
private const val MULTI_VOICE_MAX_NAME = 24

private val multiVoiceChineseLanguages = setOf("zh", "zho", "chi", "chn", "cmn", "yue")

private val multiVoicePitchPresets = listOf(
    0.75f to R.string.reader_multi_voice_pitch_very_low,
    0.82f to R.string.reader_multi_voice_pitch_low,
    1.0f to R.string.reader_multi_voice_pitch_original,
    1.08f to R.string.reader_multi_voice_pitch_slightly_high,
    1.2f to R.string.reader_multi_voice_pitch_high,
    1.35f to R.string.reader_multi_voice_pitch_very_high,
)

/**
 * Multi-voice read-aloud settings. Lives inside the voice manager's scrolling column,
 * so it lays out eagerly and only its dialogs scroll on their own.
 */
@Composable
internal fun MultiVoiceSection(
    plan: TtsVoicePlan,
    voices: List<TtsVoiceOption>,
    cast: List<TtsCastMember>,
    detected: List<TtsCharacter>,
    scanning: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    onRoleVoiceChange: (TtsVoiceRole, TtsRoleVoice) -> Unit,
    onCastChange: (TtsCastMember) -> Unit,
    onCastRemove: (String) -> Unit,
    onPreview: (TtsRoleVoice) -> Unit,
) {
    // Only the key of what is being edited is kept; dialogs read the latest values from parameters.
    var editingRole by rememberSaveable { mutableStateOf<TtsVoiceRole?>(null) }
    var editingName by rememberSaveable { mutableStateOf<String?>(null) }
    var addingCharacter by rememberSaveable { mutableStateOf(false) }
    var castExpanded by rememberSaveable { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .toggleable(
                    value = plan.enabled,
                    role = Role.Switch,
                    onValueChange = onEnabledChange,
                )
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.reader_multi_voice_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(R.string.reader_multi_voice_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Switch(checked = plan.enabled, onCheckedChange = null)
        }

        // No early return out of the Column lambda: keep the composition groups simple.
        if (plan.enabled) {
            if (voices.count(::isMultiVoiceChinese) < 2) {
                MultiVoiceNote(stringResource(R.string.reader_multi_voice_few_voices))
            }

            TtsVoiceRole.values().forEach { role ->
                val title = multiVoiceRoleTitle(role)
                val voice = plan.roleVoice(role)
                val previewCd = stringResource(R.string.reader_multi_voice_preview_cd, title)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MultiVoiceEntry(
                        title = title,
                        summary = multiVoiceSummary(voice, voices),
                        clickLabel = stringResource(R.string.reader_multi_voice_pick_voice_cd),
                        onClick = { editingRole = role },
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        onClick = { onPreview(voice) },
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .semantics { contentDescription = previewCd },
                    ) {
                        Text(stringResource(R.string.reader_multi_voice_preview))
                    }
                }
            }

            Text(
                text = stringResource(R.string.reader_multi_voice_cast_title),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier
                    .padding(top = 12.dp)
                    .semantics { heading() },
            )
            if (scanning) {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Text(
                        text = stringResource(R.string.reader_multi_voice_scanning),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Speakers of this chapter by line count, then saved characters who are not in it.
            val found = detected.distinctBy { it.name }.sortedByDescending { it.lines }
            val foundNames = found.mapTo(HashSet()) { it.name }
            val names = found.map { it.name } + cast.map { it.name }.filter { it !in foundNames }.distinct()
            if (names.isEmpty() && !scanning) {
                MultiVoiceNote(stringResource(R.string.reader_multi_voice_cast_empty))
            }
            val shown = if (castExpanded) names else names.take(MULTI_VOICE_VISIBLE_CAST)
            shown.forEach { name ->
                val character = found.firstOrNull { it.name == name }
                val description = multiVoiceCharacterVoice(
                    plan = plan,
                    voices = voices,
                    name = name,
                    saved = cast.firstOrNull { it.name == name },
                    detectedGender = character?.gender ?: TtsGender.UNKNOWN,
                )
                MultiVoiceEntry(
                    title = name,
                    summary = if (character != null) {
                        stringResource(
                            R.string.reader_multi_voice_lines_summary,
                            character.lines,
                            description,
                        )
                    } else {
                        stringResource(R.string.reader_multi_voice_absent_summary, description)
                    },
                    clickLabel = stringResource(R.string.reader_multi_voice_edit_cd),
                    onClick = { editingName = name },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!castExpanded && names.size > MULTI_VOICE_VISIBLE_CAST) {
                    TextButton(
                        onClick = { castExpanded = true },
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    ) {
                        Text(stringResource(R.string.reader_multi_voice_expand, names.size))
                    }
                }
                TextButton(
                    onClick = { addingCharacter = true },
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                ) {
                    Text(stringResource(R.string.reader_multi_voice_add))
                }
            }
        }
    }

    if (!plan.enabled) return

    editingRole?.let { role ->
        MultiVoiceRoleDialog(
            title = multiVoiceRoleTitle(role),
            current = plan.roleVoice(role),
            defaultPitch = TtsVoicePlan().roleVoice(role).pitch,
            voices = voices,
            onChange = { onRoleVoiceChange(role, it) },
            onPreview = onPreview,
            onDismiss = { editingRole = null },
        )
    }

    editingName?.let { name ->
        val saved = cast.firstOrNull { it.name == name }
        val detectedGender = detected.firstOrNull { it.name == name }?.gender ?: TtsGender.UNKNOWN
        MultiVoiceCharacterDialog(
            member = saved ?: TtsCastMember(name),
            isSaved = saved != null,
            effective = multiVoiceFor(plan, name, saved, detectedGender),
            description = multiVoiceCharacterVoice(plan, voices, name, saved, detectedGender),
            voices = voices,
            onChange = onCastChange,
            onReset = {
                onCastRemove(name)
                editingName = null
            },
            onPreview = onPreview,
            onDismiss = { editingName = null },
        )
    }

    if (addingCharacter) {
        MultiVoiceAddDialog(
            onAdd = { name ->
                addingCharacter = false
                // A known name is only opened, so earlier choices for it are not overwritten.
                if (cast.none { it.name == name } && detected.none { it.name == name }) {
                    onCastChange(TtsCastMember(name))
                }
                editingName = name
            },
            onDismiss = { addingCharacter = false },
        )
    }
}

@Composable
private fun MultiVoiceNote(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 8.dp),
    )
}

/** A tappable two-line row: what it is, and the voice it has. */
@Composable
private fun MultiVoiceEntry(
    title: String,
    summary: String,
    clickLabel: String,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clickable(onClickLabel = clickLabel, role = Role.Button, onClick = onClick)
            .padding(vertical = 8.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = summary,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun MultiVoiceRoleDialog(
    title: String,
    current: TtsRoleVoice,
    defaultPitch: Float,
    voices: List<TtsVoiceOption>,
    onChange: (TtsRoleVoice) -> Unit,
    onPreview: (TtsRoleVoice) -> Unit,
    onDismiss: () -> Unit,
) {
    var showAll by rememberSaveable { mutableStateOf(false) }
    val followNarrator = stringResource(R.string.reader_multi_voice_follow_narrator)
    val listed = multiVoiceListed(voices, current.voiceName, showAll)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
            ) {
                item {
                    MultiVoiceLabel(stringResource(R.string.reader_multi_voice_pitch_title))
                    MultiVoicePitchChips(
                        selected = current.pitch,
                        followLabel = null,
                        onSelect = { pitch -> onChange(current.copy(pitch = pitch ?: 1f)) },
                    )
                }
                item {
                    MultiVoiceLabel(stringResource(R.string.reader_multi_voice_voice_title))
                    MultiVoiceOptionRow(
                        label = followNarrator,
                        selected = current.voiceName.isBlank(),
                        // Back on the narrator's voice, pitch is what tells the role apart.
                        onClick = {
                            if (current.voiceName.isNotBlank()) {
                                onChange(TtsRoleVoice(voiceName = "", pitch = defaultPitch))
                            }
                        },
                    )
                }
                items(listed, key = { it.name }) { voice ->
                    MultiVoiceOptionRow(
                        label = voice.label,
                        selected = voice.name == current.voiceName,
                        onClick = {
                            if (voice.name != current.voiceName) {
                                onChange(TtsRoleVoice(voiceName = voice.name, pitch = 1f))
                            }
                        },
                    )
                }
                item {
                    MultiVoiceShowAllButton(voices, showAll) { showAll = !showAll }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Text(stringResource(R.string.reader_multi_voice_done))
            }
        },
        dismissButton = {
            TextButton(
                onClick = { onPreview(current) },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Text(stringResource(R.string.reader_multi_voice_preview))
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun MultiVoiceCharacterDialog(
    member: TtsCastMember,
    isSaved: Boolean,
    effective: TtsRoleVoice,
    description: String,
    voices: List<TtsVoiceOption>,
    onChange: (TtsCastMember) -> Unit,
    onReset: () -> Unit,
    onPreview: (TtsRoleVoice) -> Unit,
    onDismiss: () -> Unit,
) {
    var showAll by rememberSaveable { mutableStateOf(false) }
    val followGender = stringResource(R.string.reader_multi_voice_follow_gender)
    val listed = multiVoiceListed(voices, member.voiceName, showAll)
    val ownVoice = member.voiceName.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(member.name, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
            ) {
                item {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    MultiVoiceLabel(stringResource(R.string.reader_multi_voice_gender_title))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TtsGender.values().forEach { gender ->
                            FilterChip(
                                selected = member.gender == gender,
                                onClick = { onChange(member.copy(gender = gender)) },
                                label = { Text(multiVoiceGenderName(gender)) },
                                colors = appFilterChipColors(),
                                border = null,
                                shape = CircleShape,
                            )
                        }
                    }
                }
                item {
                    MultiVoiceLabel(stringResource(R.string.reader_multi_voice_pitch_title))
                    // A voice of one's own has no gender pitch to follow: unset means original.
                    MultiVoicePitchChips(
                        selected = if (ownVoice) member.pitch ?: 1f else member.pitch,
                        followLabel = if (ownVoice) null else followGender,
                        onSelect = { pitch -> onChange(member.copy(pitch = pitch)) },
                    )
                }
                item {
                    MultiVoiceLabel(stringResource(R.string.reader_multi_voice_voice_title))
                    MultiVoiceOptionRow(
                        label = followGender,
                        selected = !ownVoice,
                        onClick = {
                            if (ownVoice) onChange(member.copy(voiceName = "", pitch = null))
                        },
                    )
                }
                items(listed, key = { it.name }) { voice ->
                    MultiVoiceOptionRow(
                        label = voice.label,
                        selected = voice.name == member.voiceName,
                        onClick = {
                            if (voice.name != member.voiceName) {
                                onChange(member.copy(voiceName = voice.name, pitch = 1f))
                            }
                        },
                    )
                }
                item {
                    MultiVoiceShowAllButton(voices, showAll) { showAll = !showAll }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Text(stringResource(R.string.reader_multi_voice_done))
            }
        },
        dismissButton = {
            TextButton(
                onClick = { onPreview(effective) },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Text(stringResource(R.string.reader_multi_voice_preview))
            }
            TextButton(
                onClick = onReset,
                enabled = isSaved,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Text(stringResource(R.string.reader_multi_voice_reset))
            }
        },
    )
}

@Composable
private fun MultiVoiceAddDialog(
    onAdd: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var input by rememberSaveable { mutableStateOf("") }
    val submit: () -> Unit = {
        val name = input.trim()
        if (name.isNotEmpty()) onAdd(name)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.reader_multi_voice_add)) },
        text = {
            OutlinedTextField(
                value = input,
                onValueChange = { input = multiVoiceCutName(it) },
                singleLine = true,
                label = { Text(stringResource(R.string.reader_multi_voice_add_hint)) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(
                onClick = { submit() },
                enabled = input.isNotBlank(),
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Text(stringResource(R.string.reader_multi_voice_add_confirm))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Text(stringResource(R.string.reader_multi_voice_cancel))
            }
        },
    )
}

@Composable
private fun MultiVoiceLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        modifier = Modifier
            .padding(top = 8.dp, bottom = 4.dp)
            .semantics { heading() },
    )
}

/** [followLabel] adds a leading chip for "no pitch of its own", reported as null. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun MultiVoicePitchChips(
    selected: Float?,
    followLabel: String?,
    onSelect: (Float?) -> Unit,
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (followLabel != null) {
            FilterChip(
                selected = selected == null,
                onClick = { onSelect(null) },
                label = { Text(followLabel) },
                colors = appFilterChipColors(),
                border = null,
                shape = CircleShape,
            )
        }
        multiVoicePitchPresets.forEach { (pitch, labelRes) ->
            FilterChip(
                selected = selected != null && isSameMultiVoicePitch(selected, pitch),
                onClick = { onSelect(pitch) },
                label = { Text(stringResource(labelRes)) },
                colors = appFilterChipColors(),
                border = null,
                shape = CircleShape,
            )
        }
    }
}

@Composable
private fun MultiVoiceOptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

/** Offered only when there is something to hide: both Chinese and other voices exist. */
@Composable
private fun MultiVoiceShowAllButton(
    voices: List<TtsVoiceOption>,
    showAll: Boolean,
    onToggle: () -> Unit,
) {
    val chinese = voices.count(::isMultiVoiceChinese)
    if (chinese == 0 || chinese == voices.size) return
    TextButton(
        onClick = onToggle,
        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
    ) {
        Text(
            stringResource(
                if (showAll) {
                    R.string.reader_multi_voice_show_chinese
                } else {
                    R.string.reader_multi_voice_show_all
                },
            ),
        )
    }
}

/** Chinese voices unless [showAll] (or there are none); the chosen voice always stays listed. */
private fun multiVoiceListed(
    voices: List<TtsVoiceOption>,
    selectedName: String,
    showAll: Boolean,
): List<TtsVoiceOption> {
    if (showAll || voices.none(::isMultiVoiceChinese)) return voices
    return voices.filter { isMultiVoiceChinese(it) || it.name == selectedName }
}

private fun isMultiVoiceChinese(voice: TtsVoiceOption): Boolean {
    val language = voice.localeTag.substringBefore('-').substringBefore('_')
    return language.lowercase(Locale.ROOT) in multiVoiceChineseLanguages
}

private fun isSameMultiVoicePitch(first: Float, second: Float): Boolean = abs(first - second) < 0.005f

/** At most [MULTI_VOICE_MAX_NAME] chars, never cutting a surrogate pair in half. */
private fun multiVoiceCutName(name: String): String {
    if (name.length <= MULTI_VOICE_MAX_NAME) return name
    val splitsPair = name[MULTI_VOICE_MAX_NAME - 1].isHighSurrogate()
    return name.substring(0, if (splitsPair) MULTI_VOICE_MAX_NAME - 1 else MULTI_VOICE_MAX_NAME)
}

/** The voice the plan gives this character's dialogue. */
private fun multiVoiceFor(
    plan: TtsVoicePlan,
    name: String,
    saved: TtsCastMember?,
    detectedGender: TtsGender,
): TtsRoleVoice {
    val members = if (saved == null) emptyMap() else mapOf(name to saved)
    return plan.copy(enabled = true, cast = members).voiceFor(
        TtsRoleSpan(
            start = 0,
            endExclusive = 0,
            kind = TtsSpeechKind.DIALOGUE,
            speaker = name,
            gender = detectedGender,
        ),
    )
}

@Composable
private fun multiVoiceCharacterVoice(
    plan: TtsVoicePlan,
    voices: List<TtsVoiceOption>,
    name: String,
    saved: TtsCastMember?,
    detectedGender: TtsGender,
): String {
    val summary = multiVoiceSummary(multiVoiceFor(plan, name, saved, detectedGender), voices)
    if (saved != null && saved.voiceName.isNotBlank()) return summary
    val gender = saved?.gender?.takeIf { it != TtsGender.UNKNOWN } ?: detectedGender
    val role = when (gender) {
        TtsGender.MALE -> TtsVoiceRole.MALE
        TtsGender.FEMALE -> TtsVoiceRole.FEMALE
        TtsGender.UNKNOWN -> TtsVoiceRole.DIALOGUE
    }
    return stringResource(R.string.reader_multi_voice_via_role, multiVoiceRoleTitle(role), summary)
}

@Composable
private fun multiVoiceSummary(voice: TtsRoleVoice, voices: List<TtsVoiceOption>): String {
    val voiceLabel = if (voice.voiceName.isBlank()) {
        stringResource(R.string.reader_multi_voice_follow_narrator)
    } else {
        voices.firstOrNull { it.name == voice.voiceName }?.label ?: voice.voiceName
    }
    val preset = multiVoicePitchPresets.firstOrNull { isSameMultiVoicePitch(it.first, voice.pitch) }
    val pitchLabel = if (preset != null) {
        stringResource(preset.second)
    } else {
        String.format(Locale.ROOT, "%.2f", voice.pitch)
    }
    return stringResource(R.string.reader_multi_voice_voice_summary, voiceLabel, pitchLabel)
}

@Composable
private fun multiVoiceRoleTitle(role: TtsVoiceRole): String = stringResource(
    when (role) {
        TtsVoiceRole.MALE -> R.string.reader_multi_voice_role_male
        TtsVoiceRole.FEMALE -> R.string.reader_multi_voice_role_female
        TtsVoiceRole.DIALOGUE -> R.string.reader_multi_voice_role_other
    },
)

@Composable
private fun multiVoiceGenderName(gender: TtsGender): String = stringResource(
    when (gender) {
        TtsGender.UNKNOWN -> R.string.reader_multi_voice_gender_auto
        TtsGender.MALE -> R.string.reader_multi_voice_gender_male
        TtsGender.FEMALE -> R.string.reader_multi_voice_gender_female
    },
)
