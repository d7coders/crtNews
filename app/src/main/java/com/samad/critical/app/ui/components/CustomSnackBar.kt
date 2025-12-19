package com.samad.critical.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.samad.critical.R
import kotlin.let

enum class CustomSnackBarType{
    DEFAULT,
    SUCCESS,
    ERROR
}

@Composable
fun CustomSnackBar(
    type: CustomSnackBarType = CustomSnackBarType.DEFAULT,
    message: String,
) {
    val img  = when(type){
        CustomSnackBarType.DEFAULT -> null
        CustomSnackBarType.SUCCESS -> R.drawable.ic_success
        CustomSnackBarType.ERROR -> R.drawable.ic_warning
    }

    val containerColor  = when(type){
        CustomSnackBarType.ERROR -> MaterialTheme.colorScheme.error
        else -> { MaterialTheme.colorScheme.primary }
    }

    val onColor  = when(type){
        CustomSnackBarType.ERROR -> MaterialTheme.colorScheme.onError
        else -> { MaterialTheme.colorScheme.onPrimary }
    }

    Snackbar(
        modifier = Modifier
            .padding(start = 12.dp, end = 12.dp , bottom = 12.dp)
            .padding(WindowInsets.ime.asPaddingValues())
        , containerColor = containerColor

    ) {
            Row(verticalAlignment = Alignment.CenterVertically) {

                if (type != CustomSnackBarType.DEFAULT)
                    img?.let { painterResource(id = it) }?.let {
                        Image(
                            painter = it,
                            colorFilter = ColorFilter.tint(onColor),
                            contentDescription = null, // decorative
                            modifier = Modifier
                                .requiredSize(24.dp)
                        )
                    }

                Text(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp),
                    text = message,
                    textAlign = TextAlign.Left,
                    color = onColor
                )

            }
    }
}
