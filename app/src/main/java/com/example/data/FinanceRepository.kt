package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FinanceRepository(private val financeDao: FinanceDao) {

    // --- Incomes ---
    val allIncomes: Flow<List<Income>> = financeDao.getAllIncomesFlow().map { list ->
        list.map { item ->
            // Re-inflate or map if needed; decryptedAmount() handles decoding on-the-fly,
            // but we can map the double for convenience
            item.copy(amount = item.decryptedAmount())
        }
    }

    suspend fun insertIncome(income: Income) {
        val secured = income.toEncrypted()
        financeDao.insertIncome(secured)
    }

    suspend fun deleteIncome(income: Income) {
        financeDao.deleteIncome(income)
    }

    suspend fun deleteIncomeById(id: Int) {
        financeDao.deleteIncomeById(id)
    }

    // --- Expenses ---
    val allExpenses: Flow<List<Expense>> = financeDao.getAllExpensesFlow().map { list ->
        list.map { item ->
            item.copy(amount = item.decryptedAmount())
        }
    }

    suspend fun insertExpense(expense: Expense) {
        val secured = expense.toEncrypted()
        financeDao.insertExpense(secured)
    }

    suspend fun deleteExpense(expense: Expense) {
        financeDao.deleteExpense(expense)
    }

    suspend fun deleteExpenseById(id: Int) {
        financeDao.deleteExpenseById(id)
    }

    // --- Budgets ---
    val allBudgets: Flow<List<Budget>> = financeDao.getAllBudgetsFlow().map { list ->
        list.map { item ->
            item.copy(limitAmount = item.decryptedLimit())
        }
    }

    suspend fun insertBudget(budget: Budget) {
        val secured = budget.toEncrypted()
        financeDao.insertBudget(secured)
    }

    suspend fun deleteBudget(budget: Budget) {
        financeDao.deleteBudget(budget)
    }

    // --- Savings Goals ---
    val allSavingsGoals: Flow<List<SavingsGoal>> = financeDao.getAllSavingsGoalsFlow().map { list ->
        list.map { item ->
            item.copy(
                targetAmount = item.decryptedTarget(),
                currentSavings = item.decryptedCurrent()
            )
        }
    }

    suspend fun insertSavingsGoal(goal: SavingsGoal) {
        val secured = goal.toEncrypted()
        financeDao.insertSavingsGoal(secured)
    }

    suspend fun deleteSavingsGoal(goal: SavingsGoal) {
        financeDao.deleteSavingsGoal(goal)
    }

    // --- Debts ---
    val allDebts: Flow<List<Debt>> = financeDao.getAllDebtsFlow().map { list ->
        list.map { item ->
            item.copy(
                totalAmount = item.decryptedTotal(),
                remainingBalance = item.decryptedRemaining()
            )
        }
    }

    suspend fun insertDebt(debt: Debt) {
        val secured = debt.toEncrypted()
        financeDao.insertDebt(secured)
    }

    suspend fun deleteDebt(debt: Debt) {
        financeDao.deleteDebt(debt)
    }

    // --- User Profile ---
    val userProfile: Flow<UserProfile?> = financeDao.getUserProfileFlow()

    suspend fun getUserProfileDirect(): UserProfile? {
        return financeDao.getUserProfileDirect()
    }

    suspend fun insertUserProfile(profile: UserProfile) {
        financeDao.insertUserProfile(profile)
    }
}
