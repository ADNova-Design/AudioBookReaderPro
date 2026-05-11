package audiobook.reader.pro.ui.components

import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import audiobook.reader.pro.ui.theme.PrimaryPurple
import audiobook.reader.pro.ui.theme.SecondaryCyan
import audiobook.reader.pro.ui.theme.TextSecondary

@Composable
fun CustomSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f
) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        valueRange = valueRange,
        colors = SliderDefaults.colors(
            thumbColor = PrimaryPurple,
            activeTrackColor = SecondaryCyan,
            inactiveTrackColor = TextSecondary.copy(alpha = 0.24f)
        )
    )
}
