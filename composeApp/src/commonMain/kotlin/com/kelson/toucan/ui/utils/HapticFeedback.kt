package com.kelson.toucan.ui.utils

/**
 * Cross-platform haptic feedback
 */
expect fun performHapticFeedback(type: HapticFeedbackType)

enum class HapticFeedbackType {
    SUCCESS,    // Successful action (like a purchase)
    WARNING,    // Warning or important action
    ERROR,      // Error occurred
    LIGHT,      // Light tap
    MEDIUM,     // Medium impact
    HEAVY       // Heavy impact
}
