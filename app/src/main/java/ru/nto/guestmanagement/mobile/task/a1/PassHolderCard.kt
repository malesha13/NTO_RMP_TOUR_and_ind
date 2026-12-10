package ru.nto.guestmanagement.mobile.task.a1

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.model.PassDetails
import ru.nto.guestmanagement.mobile.ui.TestIds
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.ROOT)
private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)
private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", Locale.ROOT)

private fun entryWord(count: Int): String {
    val lastTwo = count % 100
    val last = count % 10
    return when {
        lastTwo in 11..14 -> "проходов"
        last == 1 -> "проход"
        last in 2..4 -> "прохода"
        else -> "проходов"
    }
}

@Composable
fun PassHolderCard(pass: PassDetails, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(16.dp)) {
        Text(
            text = pass.visitor.fullName,
            modifier = Modifier.testTag(TestIds.PASS_HOLDER)
        )

        pass.visitor.organization?.takeUnless { it.isBlank() }?.let { organization ->
            Text(
                text = organization,
                modifier = Modifier.testTag(TestIds.PASS_ORGANIZATION)
            )
        }

        val validPeriod = if (pass.validFrom.toLocalDate() == pass.validTo.toLocalDate()) {
            stringResource(
                R.string.pass_valid_same_day,
                pass.validFrom.format(dateFormatter),
                pass.validFrom.format(timeFormatter),
                pass.validTo.format(timeFormatter)
            )
        } else {
            stringResource(
                R.string.pass_valid_range,
                pass.validFrom.format(dateTimeFormatter),
                pass.validTo.format(dateTimeFormatter)
            )
        }

        Text(
            text = validPeriod,
            modifier = Modifier.testTag(TestIds.PASS_VALID_PERIOD)
        )

        val entriesText = if (pass.maxEntries == 1) {
            stringResource(R.string.pass_single_entry)
        } else {
            "Лимит: ${pass.maxEntries} ${entryWord(pass.maxEntries)}"
        }

        Text(
            text = entriesText,
            modifier = Modifier.testTag(TestIds.PASS_ENTRIES_LIMIT)
        )
    }
}
