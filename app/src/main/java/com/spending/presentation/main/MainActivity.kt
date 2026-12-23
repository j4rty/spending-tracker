package com.spending.presentation.main

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.spending.R
import com.spending.presentation.adapter.ExpenseAdapter
import com.spending.presentation.expenseedit.ExpenseEditActivity
import com.spending.presentation.help.HelpActivity
import com.spending.presentation.settings.SettingsActivity
import com.spending.presentation.statistics.StatisticsActivity
import com.spending.presentation.utils.AmountFormatter
import com.spending.presentation.utils.applyEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val viewModel by viewModels<MainViewModel>()

    private val expenseAdapter = ExpenseAdapter()

    private lateinit var expensesRecyclerView: RecyclerView
    private lateinit var totalSum: TextView
    private lateinit var emptyState: TextView
    private lateinit var addExpenseButton: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        applyEdgeToEdge()

        expensesRecyclerView = findViewById(R.id.operations_recycler)
        totalSum = findViewById(R.id.sum)
        emptyState = findViewById(R.id.empty_state)
        addExpenseButton = findViewById(R.id.add_expense_button)
        val helpButton: TextView = findViewById(R.id.help_button)
        val statisticsButton: TextView = findViewById(R.id.statistics_button)
        val settingsButton: ImageButton = findViewById(R.id.settings_button)

        settingsButton.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        helpButton.setOnClickListener {
            startActivity(Intent(this, HelpActivity::class.java))
        }
        statisticsButton.setOnClickListener {
            startActivity(Intent(this, StatisticsActivity::class.java))
        }
        addExpenseButton.setOnClickListener {
            openExpenseEditor(null)
        }
        expenseAdapter.onItemClick = { expense ->
            openExpenseEditor(expense.id)
        }

        initExpensesRecycler()
        initSwipeToDelete()

        subscribeToExpenses()
        subscribeToSpentToday()
    }

    private fun subscribeToSpentToday() {
        lifecycleScope.launch {
            viewModel.spentToday
                .combine(viewModel.currency) { spent, currency -> spent to currency }
                .collect { (spent, currency) ->
                    totalSum.text = AmountFormatter.formatWithCurrency(spent, currency)
                    expenseAdapter.currency = currency
                }
        }
    }

    private fun subscribeToExpenses() {
        lifecycleScope.launch {
            viewModel.expenses.collect { expenses ->
                expenseAdapter.data = expenses
                emptyState.visibility = if (expenses.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    private fun initExpensesRecycler() {
        expensesRecyclerView.adapter = expenseAdapter
        expensesRecyclerView.layoutManager = LinearLayoutManager(baseContext)
    }

    private fun openExpenseEditor(expenseId: Long?) {
        val intent = Intent(this, ExpenseEditActivity::class.java)
        expenseId?.let { intent.putExtra(ExpenseEditActivity.EXTRA_EXPENSE_ID, it) }
        startActivity(intent)
    }

    private fun initSwipeToDelete() {
        val swipeCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder,
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val expense = expenseAdapter.data.getOrNull(position) ?: return
                viewModel.deleteExpense(expense)
                Snackbar.make(
                    expensesRecyclerView,
                    R.string.expense_deleted,
                    Snackbar.LENGTH_SHORT,
                ).show()
            }
        }
        ItemTouchHelper(swipeCallback).attachToRecyclerView(expensesRecyclerView)
    }
}