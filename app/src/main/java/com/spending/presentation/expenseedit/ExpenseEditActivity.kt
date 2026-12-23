package com.spending.presentation.expenseedit

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.spending.R
import com.spending.domain.categories.entities.Category
import com.spending.domain.expenses.entities.Expense
import com.spending.domain.expenses.utils.DateUtils
import com.spending.presentation.utils.applyEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ExpenseEditActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_EXPENSE_ID = "expense_id"
    }

    private val viewModel by viewModels<ExpenseEditViewModel>()

    private lateinit var titleView: TextView
    private lateinit var nameLayout: TextInputLayout
    private lateinit var nameInput: TextInputEditText
    private lateinit var amountLayout: TextInputLayout
    private lateinit var amountInput: TextInputEditText
    private lateinit var categoryInput: MaterialAutoCompleteTextView
    private lateinit var dateInput: TextInputEditText
    private lateinit var deleteButton: MaterialButton

    private var categories: List<Category> = emptyList()
    private var selectedCategory: Category? = null
    private var selectedDate = DateUtils.today()
    private var loadedExpense: Expense? = null
    private var isFormFilled = false

    private val isEditMode: Boolean by lazy { intent.hasExtra(EXTRA_EXPENSE_ID) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.expense_edit)
        applyEdgeToEdge()

        titleView = findViewById(R.id.edit_title)
        nameLayout = findViewById(R.id.name_layout)
        nameInput = findViewById(R.id.name_input)
        amountLayout = findViewById(R.id.amount_layout)
        amountInput = findViewById(R.id.amount_input)
        categoryInput = findViewById(R.id.category_input)
        dateInput = findViewById(R.id.date_input)
        deleteButton = findViewById(R.id.delete_button)

        titleView.setText(
            if (isEditMode) R.string.expense_edit_title_edit else R.string.expense_edit_title_new
        )
        deleteButton.visibility = if (isEditMode) View.VISIBLE else View.GONE

        observeCategories()
        observeCurrency()
        dateInput.setText(DateUtils.formatDate(selectedDate))
        dateInput.setOnClickListener { showDatePicker() }

        findViewById<MaterialButton>(R.id.save_button).setOnClickListener { saveExpense() }
        deleteButton.setOnClickListener { confirmDelete() }

        if (isEditMode) {
            viewModel.loadExpense(intent.getLongExtra(EXTRA_EXPENSE_ID, 0))
            observeExpense()
        }
    }

    private fun observeCategories() {
        lifecycleScope.launch {
            viewModel.categories.collect { loadedCategories ->
                categories = loadedCategories
                categoryInput.setAdapter(
                    ArrayAdapter(
                        this@ExpenseEditActivity,
                        android.R.layout.simple_list_item_1,
                        loadedCategories.map { it.name },
                    )
                )
                selectedCategory = when {
                    selectedCategory != null ->
                        loadedCategories.find { it.id == selectedCategory?.id } ?: selectedCategory
                    else -> loadedCategories.firstOrNull()
                }
                selectedCategory?.let { categoryInput.setText(it.name, false) }
            }
        }
        categoryInput.setOnItemClickListener { _, _, position, _ ->
            selectedCategory = categories.getOrNull(position)
        }
    }

    private fun observeCurrency() {
        lifecycleScope.launch {
            viewModel.currency.collect { currency ->
                amountLayout.hint = getString(R.string.expense_amount_label, currency.symbol)
            }
        }
    }

    private fun observeExpense() {
        lifecycleScope.launch {
            viewModel.expense.collect { expense ->
                if (expense != null && !isFormFilled) {
                    fillForm(expense)
                }
            }
        }
    }

    private fun fillForm(expense: Expense) {
        loadedExpense = expense
        nameInput.setText(expense.name)
        amountInput.setText(expense.amount.toString())
        selectedCategory = expense.category
        categoryInput.setText(expense.category.name, false)
        selectedDate = expense.date
        dateInput.setText(DateUtils.formatDate(expense.date))
        isFormFilled = true
    }

    private fun showDatePicker() {
        val year = selectedDate / 10000
        val month = (selectedDate / 100) % 100
        val day = selectedDate % 100

        DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                selectedDate = DateUtils.toDate(selectedYear, selectedMonth + 1, selectedDay)
                dateInput.setText(DateUtils.formatDate(selectedDate))
            },
            year,
            month - 1,
            day,
        ).show()
    }

    private fun saveExpense() {
        nameLayout.error = null
        amountLayout.error = null

        val name = nameInput.text?.toString()?.trim().orEmpty()
        val amount = amountInput.text?.toString()?.trim()?.toIntOrNull()
        val category = selectedCategory

        var isValid = true
        if (name.isEmpty()) {
            nameLayout.error = getString(R.string.expense_name_error)
            isValid = false
        }
        if (amount == null || amount <= 0) {
            amountLayout.error = getString(R.string.expense_amount_error)
            isValid = false
        }
        if (!isValid || category == null) return

        val expense = Expense(
            id = loadedExpense?.id ?: 0,
            name = name,
            amount = amount ?: 0,
            category = category,
            date = selectedDate,
        )
        viewModel.saveExpense(expense, isEditMode) { finish() }
    }

    private fun confirmDelete() {
        val expense = loadedExpense ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_dialog_title)
            .setMessage(R.string.delete_dialog_message)
            .setPositiveButton(R.string.delete_dialog_confirm) { _, _ ->
                viewModel.deleteExpense(expense) { finish() }
            }
            .setNegativeButton(R.string.delete_dialog_cancel, null)
            .show()
    }
}