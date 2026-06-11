package com.example.ui.utils

import java.util.Calendar

object SubscriptionUtils {
    /**
     * Calculates the expiry timestamp in milliseconds for a number of months from now.
     */
    fun calculateExpiryTimestamp(months: Int): Long {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.MONTH, months)
        return calendar.timeInMillis
    }

    /**
     * Checks if the subscription is still active based on the expiry timestamp.
     */
    fun isSubscriptionActive(expiryTimestamp: Long): Boolean {
        return System.currentTimeMillis() < expiryTimestamp
    }
}
