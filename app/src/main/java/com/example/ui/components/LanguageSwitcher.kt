package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.state.AppLanguage
import com.example.ui.state.LanguageManager
import com.example.ui.state.LocalAppLanguage
import com.example.ui.theme.CleanOutline
import com.example.ui.theme.CleanPrimary
import com.example.ui.theme.CleanPrimaryLight

@Composable
fun LanguageSwitchPill(
    modifier: Modifier = Modifier,
    isDarkHeader: Boolean = false
) {
    val currentLang = LocalAppLanguage.current
    val isEnglish = currentLang == AppLanguage.ENGLISH

    Surface(
        onClick = {
            LanguageManager.toggleLanguage()
        },
        shape = RoundedCornerShape(20.dp),
        color = if (isDarkHeader) Color(0x33000000) else CleanPrimaryLight,
        border = BorderStroke(1.dp, if (isDarkHeader) Color.White.copy(alpha = 0.3f) else CleanOutline.copy(alpha = 0.6f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Translate,
                contentDescription = "Change Language",
                tint = if (isDarkHeader) Color.White else CleanPrimary,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isEnglish) "മലയാളം" else "English",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkHeader) Color.White else CleanPrimary
            )
        }
    }
}

