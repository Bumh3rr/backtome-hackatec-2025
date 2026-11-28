package com.prototipo.utils

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.prototipo.R

class MyFontFamily {
    companion object{
        val fonts = FontFamily(
            Font(R.font.plus_jakarta_sans_bold),
            Font(R.font.plus_jakarta_sans_bold_italic),
            Font(R.font.plus_jakarta_sans_extra_bold),
            Font(R.font.plus_jakarta_sans_extra_bold_italic),
            Font(R.font.plus_jakarta_sans_extra_light),
            Font(R.font.plus_jakarta_sans_extra_light_italic),
            Font(R.font.plus_jakarta_sans_italic),
            Font(R.font.plus_jakarta_sans_light),
            Font(R.font.plus_jakarta_sans_light_italic),
            Font(R.font.plus_jakarta_sans_medium),
            Font(R.font.plus_jakarta_sans_medium_italic),
            Font(R.font.plus_jakarta_sans_regular),
            Font(R.font.plus_jakarta_sans_semi_bold),
            Font(R.font.plus_jakarta_sans_semi_bold_italic),
        )
    }
}