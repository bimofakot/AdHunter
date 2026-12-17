/*
 * Konfigurasi plugin tingkat root.
 * AGP 9.5.3 sudah membawa built-in Kotlin dan menyelaraskan versi Kotlin 2.5.0.
 */
plugins {
    id("com.android.application") version "9.5.3" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.5.0" apply false
}
