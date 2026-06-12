package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.security.CryptoManager

@Entity(tableName = "incomes")
data class Income(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sourceName: String,
    val amount: Double,
    val category: String, // e.g. "Salary", "Bonus", "Investments", "Freelance"
    val dateInMillis: Long = System.currentTimeMillis(),
    val encryptedAmountBytes: String = "" // For SQLite field encryption
) {
    fun toEncrypted(): Income {
        // Enforce field-level encryption of the sensitive amount
        val encryptedStr = CryptoManager.encrypt(amount.toString())
        return this.copy(encryptedAmountBytes = encryptedStr)
    }

    fun decryptedAmount(): Double {
        if (encryptedAmountBytes.isEmpty()) return amount
        val decryptedStr = CryptoManager.decrypt(encryptedAmountBytes)
        return decryptedStr.toDoubleOrNull() ?: amount
    }
}

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val amount: Double,
    val category: String, // "Food", "Transportation", "Housing", "Utilities", "Internet", "Education", "Healthcare", "Shopping", "Entertainment", "Investments", "Other"
    val dateInMillis: Long = System.currentTimeMillis(),
    val receiptImagePath: String? = null,
    val notes: String = "",
    val encryptedAmountBytes: String = "" // Secure database field encryption
) {
    fun toEncrypted(): Expense {
        val encryptedStr = CryptoManager.encrypt(amount.toString())
        return this.copy(encryptedAmountBytes = encryptedStr)
    }

    fun decryptedAmount(): Double {
        if (encryptedAmountBytes.isEmpty()) return amount
        val decryptedStr = CryptoManager.decrypt(encryptedAmountBytes)
        return decryptedStr.toDoubleOrNull() ?: amount
    }
}

@Entity(tableName = "budgets")
data class Budget(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String,
    val limitAmount: Double,
    val monthYearText: String, // e.g. "06/2026"
    val encryptedLimitBytes: String = ""
) {
    fun toEncrypted(): Budget {
        val encryptedStr = CryptoManager.encrypt(limitAmount.toString())
        return this.copy(encryptedLimitBytes = encryptedStr)
    }

    fun decryptedLimit(): Double {
        if (encryptedLimitBytes.isEmpty()) return limitAmount
        val decryptedStr = CryptoManager.decrypt(encryptedLimitBytes)
        return decryptedStr.toDoubleOrNull() ?: limitAmount
    }
}

@Entity(tableName = "savings_goals")
data class SavingsGoal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val targetAmount: Double,
    val currentSavings: Double,
    val targetDateInMillis: Long,
    val encryptedTargetBytes: String = "",
    val encryptedCurrentBytes: String = ""
) {
    fun toEncrypted(): SavingsGoal {
        return this.copy(
            encryptedTargetBytes = CryptoManager.encrypt(targetAmount.toString()),
            encryptedCurrentBytes = CryptoManager.encrypt(currentSavings.toString())
        )
    }

    fun decryptedTarget(): Double {
        if (encryptedTargetBytes.isEmpty()) return targetAmount
        return CryptoManager.decrypt(encryptedTargetBytes).toDoubleOrNull() ?: targetAmount
    }

    fun decryptedCurrent(): Double {
        if (encryptedCurrentBytes.isEmpty()) return currentSavings
        return CryptoManager.decrypt(encryptedCurrentBytes).toDoubleOrNull() ?: currentSavings
    }
}

@Entity(tableName = "debts")
data class Debt(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val lender: String,
    val totalAmount: Double,
    val remainingBalance: Double,
    val dueDateInMillis: Long,
    val paymentHistoryJson: String = "[]", // Stores past payment records as JSON
    val encryptedTotalBytes: String = "",
    val encryptedRemainingBytes: String = ""
) {
    fun toEncrypted(): Debt {
        return this.copy(
            encryptedTotalBytes = CryptoManager.encrypt(totalAmount.toString()),
            encryptedRemainingBytes = CryptoManager.encrypt(remainingBalance.toString())
        )
    }

    fun decryptedTotal(): Double {
        if (encryptedTotalBytes.isEmpty()) return totalAmount
        return CryptoManager.decrypt(encryptedTotalBytes).toDoubleOrNull() ?: totalAmount
    }

    fun decryptedRemaining(): Double {
        if (encryptedRemainingBytes.isEmpty()) return remainingBalance
        return CryptoManager.decrypt(encryptedRemainingBytes).toDoubleOrNull() ?: remainingBalance
    }
}

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val id: Int = 1, // Only 1 profile allowed locally
    val username: String,
    val passwordHash: String, // Securely hashed password
    val prefersEncryptedDbEnforced: Boolean = true,
    val prefersBiometricEnforced: Boolean = false,
    val preferencesCurrency: String = "USD", // "MRU", "EUR", "USD", "MAD", "SAR", "AED"
    val preferencesLanguage: String = "en", // "en", "ar", "fr"
    val preferencesTheme: String = "Dark", // "Light", "Dark"
    val financialHealthScore: Int = 85
)
