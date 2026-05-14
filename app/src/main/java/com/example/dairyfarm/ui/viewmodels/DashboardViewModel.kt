package com.example.dairyfarm.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dairyfarm.data.AppDatabase
import com.example.dairyfarm.data.entities.Cow
import com.example.dairyfarm.data.entities.ExpenseEntry
import com.example.dairyfarm.data.entities.IncomeEntry
import com.example.dairyfarm.data.entities.User
import com.example.dairyfarm.repository.DairyRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DairyRepository
    private val _currentUsername = MutableStateFlow<String?>(null)
    val currentUser = MutableStateFlow<User?>(null)
    
    val allExpenses: StateFlow<List<ExpenseEntry>>
    val totalIncome: StateFlow<Double>
    val totalExpense: StateFlow<Double>
    val netProfit: StateFlow<Double>
    val allIncome: StateFlow<List<IncomeEntry>>

    init {
        val dairyDao = AppDatabase.getDatabase(application).dairyDao()
        repository = DairyRepository(dairyDao)
        
        allExpenses = _currentUsername.flatMapLatest { username ->
            repository.getAllExpenses(username ?: "")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allIncome = _currentUsername.flatMapLatest { username ->
            repository.getAllIncome(username ?: "")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
        totalIncome = _currentUsername.flatMapLatest { username ->
            repository.getTotalIncome(username ?: "")
        }.map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

        totalExpense = _currentUsername.flatMapLatest { username ->
            repository.getTotalExpense(username ?: "")
        }.map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
        
        netProfit = combine(totalIncome, totalExpense) { income, expense ->
            income - expense
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
    }

    fun setCurrentUser(username: String) {
        _currentUsername.value = username
        viewModelScope.launch {
            currentUser.value = AppDatabase.getDatabase(getApplication()).dairyDao().getUserByUsername(username)
        }
    }

    fun addCow(name: String, tag: String) {
        viewModelScope.launch {
            val username = _currentUsername.value ?: return@launch
            repository.insertCow(Cow(username = username, name = name, tagNumber = tag))
        }
    }

    fun addIncome(cowId: Long?, liters: Double, pricePerLiter: Double, fatPercentage: Double, amount: Double) {
        viewModelScope.launch {
            val username = _currentUsername.value ?: return@launch
            repository.insertIncome(
                IncomeEntry(
                    username = username, 
                    cowId = cowId, 
                    liters = liters, 
                    pricePerLiter = pricePerLiter,
                    fatPercentage = fatPercentage, 
                    totalAmount = amount
                ),
            )
        }
    }

    fun addExpense(category: String, amount: Double, notes: String) {
        viewModelScope.launch {
            val username = _currentUsername.value ?: return@launch
            repository.insertExpense(
                ExpenseEntry(username = username, category = category, amount = amount, notes = notes),
            )
        }
    }
}
