package com.healthradar.app.util

import android.content.Context
import android.os.Build
import android.view.View
import androidx.core.text.TextUtilsCompat
import androidx.core.view.ViewCompat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RTLHelper @Inject constructor(
    private val languageManager: LanguageManager
) {

    /**
     * Checks if the current language is RTL (Right-to-Left)
     */
    fun isRTL(): Boolean {
        val languageCode = languageManager.getCurrentLanguage()
        return languageManager.isRTLLanguage(languageCode)
    }

    /**
     * Gets the layout direction for the current locale
     */
    fun getLayoutDirection(): Int {
        return if (isRTL()) {
            ViewCompat.LAYOUT_DIRECTION_RTL
        } else {
            ViewCompat.LAYOUT_DIRECTION_LTR
        }
    }

    /**
     * Applies RTL layout direction to a view
     */
    fun applyLayoutDirection(view: View) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            view.layoutDirection = getLayoutDirection()
        }
    }

    /**
     * Gets text direction for the current locale
     */
    fun getTextDirection(): Int {
        return if (isRTL()) {
            View.TEXT_DIRECTION_RTL
        } else {
            View.TEXT_DIRECTION_LTR
        }
    }

    /**
     * Applies text direction to a view
     */
    fun applyTextDirection(view: View) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            view.textDirection = getTextDirection()
        }
    }

    /**
     * Formats text with proper directionality markers for mixed content
     */
    fun formatMixedText(text: String): String {
        return if (isRTL()) {
            // Add RTL mark for proper text rendering
            "\u200F$text\u200F"
        } else {
            // Add LTR mark for proper text rendering
            "\u200E$text\u200E"
        }
    }

    /**
     * Gets the appropriate text alignment for the current locale
     */
    fun getTextAlignment(): Int {
        return if (isRTL()) {
            View.TEXT_ALIGNMENT_VIEW_END
        } else {
            View.TEXT_ALIGNMENT_VIEW_START
        }
    }

    /**
     * Gets the appropriate gravity for the current locale
     */
    fun getGravity(): Int {
        return if (isRTL()) {
            android.view.Gravity.END
        } else {
            android.view.Gravity.START
        }
    }

    /**
     * Mirrors drawable resources for RTL languages
     */
    fun shouldMirrorDrawable(): Boolean {
        return isRTL()
    }

    /**
     * Gets the appropriate padding direction
     */
    fun getPaddingStart(): String {
        return if (isRTL()) "paddingEnd" else "paddingStart"
    }

    fun getPaddingEnd(): String {
        return if (isRTL()) "paddingStart" else "paddingEnd"
    }

    /**
     * Gets the appropriate margin direction
     */
    fun getMarginStart(): String {
        return if (isRTL()) "marginEnd" else "marginStart"
    }

    fun getMarginEnd(): String {
        return if (isRTL()) "marginStart" else "marginEnd"
    }

    /**
     * Formats currency with proper RTL support
     */
    fun formatCurrencyWithDirection(amount: String, symbol: String): String {
        return if (isRTL()) {
            // For RTL languages, currency symbol typically comes after the amount
            "$amount $symbol"
        } else {
            // For LTR languages, currency symbol comes before the amount
            "$symbol$amount"
        }
    }

    /**
     * Formats date/time with proper RTL support
     */
    fun formatDateTimeWithDirection(date: String, time: String): String {
        return if (isRTL()) {
            // RTL format: time - date
            "$time - $date"
        } else {
            // LTR format: date - time
            "$date - $time"
        }
    }

    /**
     * Gets the current locale with proper RTL configuration
     */
    fun getCurrentLocale(): Locale {
        val languageCode = languageManager.getCurrentLanguage()
        return Locale(languageCode)
    }

    /**
     * Checks if text direction is detected as RTL using TextUtils
     */
    fun isTextRTL(text: String): Boolean {
        return TextUtilsCompat.getLayoutDirectionFromLocale(getCurrentLocale()) == 
                ViewCompat.LAYOUT_DIRECTION_RTL
    }

    /**
     * Wraps text with appropriate directional markers
     */
    fun wrapWithDirectionalMarkers(text: String): String {
        return when {
            isRTL() -> "\u202E$text\u202C" // RLE + text + PDF
            else -> "\u202D$text\u202C" // LRE + text + PDF
        }
    }

    /**
     * Gets appropriate animation direction for transitions
     */
    fun getAnimationDirection(): AnimationDirection {
        return if (isRTL()) {
            AnimationDirection.RIGHT_TO_LEFT
        } else {
            AnimationDirection.LEFT_TO_RIGHT
        }
    }

    enum class AnimationDirection {
        LEFT_TO_RIGHT,
        RIGHT_TO_LEFT
    }
}