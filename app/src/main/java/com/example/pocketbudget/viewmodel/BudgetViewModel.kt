package com.example.pocketbudget.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketbudget.data.Transaction
import com.example.pocketbudget.data.TransactionDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Gunakan AndroidViewModel agar bisa mengakses Context untuk SharedPreferences
class BudgetViewModel(application: Application, private val dao: TransactionDao) : AndroidViewModel(application) {

    // Simpan data di SharedPreferences agar tidak hilang saat aplikasi mati
    private val sharedPrefs = application.getSharedPreferences("pocket_budget_prefs", Context.MODE_PRIVATE)

    // State untuk Saldo Awal yang bisa diamati oleh UI
    private val _initialBalance = mutableStateOf(sharedPrefs.getFloat("initial_balance", 0f).toDouble())
    val initialBalance: State<Double> = _initialBalance

    val transactions: StateFlow<List<Transaction>> = dao.getAllTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Fungsi untuk memperbarui saldo awal secara permanen
    fun updateInitialBalance(amount: Double) {
        _initialBalance.value = amount
        sharedPrefs.edit().putFloat("initial_balance", amount.toFloat()).apply()
    }

    fun addTransaction(title: String, amount: Double, isIncome: Boolean) {
        viewModelScope.launch {
            dao.insert(Transaction(title = title, amount = amount, isIncome = isIncome))
        }
    }

    // Menghitung total saldo: Saldo Awal + (Total Masuk - Total Keluar)
    fun getTotalBalance(): Double {
        val (income, expense) = getStats()
        return _initialBalance.value + (income - expense)
    }

    fun getStats(): Pair<Double, Double> {
        val income = transactions.value.filter { it.isIncome }.sumOf { it.amount }
        val expense = transactions.value.filter { !it.isIncome }.sumOf { it.amount }
        return Pair(income, expense)
    }
}