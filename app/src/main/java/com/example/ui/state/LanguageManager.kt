package com.example.ui.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppLanguage(val code: String, val displayName: String, val nativeName: String) {
    ENGLISH("en", "English", "English"),
    MALAYALAM("ml", "Malayalam", "മലയാളം")
}

object LanguageManager {
    private val _currentLanguage = MutableStateFlow(AppLanguage.ENGLISH)
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    fun setLanguage(lang: AppLanguage) {
        _currentLanguage.value = lang
    }

    fun toggleLanguage() {
        _currentLanguage.value = if (_currentLanguage.value == AppLanguage.ENGLISH) AppLanguage.MALAYALAM else AppLanguage.ENGLISH
    }

    fun getString(en: String, ml: String, lang: AppLanguage = _currentLanguage.value): String {
        return if (lang == AppLanguage.MALAYALAM) ml else en
    }
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ENGLISH }

@Composable
fun tr(en: String, ml: String): String {
    val current = LocalAppLanguage.current
    return if (current == AppLanguage.MALAYALAM) ml else en
}
