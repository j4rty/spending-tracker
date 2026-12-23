package com.spending.presentation.settings

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.spending.R
import com.spending.domain.categories.entities.Category
import com.spending.domain.settings.Currency
import com.spending.presentation.utils.applyEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SettingsActivity : AppCompatActivity() {

    private val viewModel by viewModels<SettingsViewModel>()

    private lateinit var categoryAdapter: CategorySettingsAdapter
    private lateinit var currencyViews: Map<Currency, TextView>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        applyEdgeToEdge()

        categoryAdapter = CategorySettingsAdapter { category -> confirmDelete(category) }

        val categoriesRecycler = findViewById<RecyclerView>(R.id.categories_recycler)
        categoriesRecycler.layoutManager = LinearLayoutManager(this)
        categoriesRecycler.adapter = categoryAdapter

        currencyViews = mapOf(
            Currency.BYN to findViewById(R.id.currency_byn),
            Currency.RUB to findViewById(R.id.currency_rub),
            Currency.USD to findViewById(R.id.currency_usd),
        )
        currencyViews.forEach { (currency, view) ->
            view.setOnClickListener { viewModel.setCurrency(currency) }
        }

        findViewById<MaterialButton>(R.id.add_category_button).setOnClickListener {
            showAddCategoryDialog()
        }
        findViewById<MaterialButton>(R.id.back_button).setOnClickListener { finish() }

        observeCurrency()
        observeCategories()
    }

    private fun observeCurrency() {
        lifecycleScope.launch {
            viewModel.currency.collect { currency ->
                highlightCurrency(currency)
            }
        }
    }

    private fun highlightCurrency(selected: Currency) {
        currencyViews.forEach { (currency, view) ->
            val isSelected = currency == selected
            view.setBackgroundResource(
                if (isSelected) R.drawable.bg_pill_yellow else R.drawable.bg_pill_dark
            )
            view.setTextColor(getColor(if (isSelected) R.color.black else R.color.white))
        }
    }

    private fun observeCategories() {
        lifecycleScope.launch {
            viewModel.categories.collect { categories ->
                categoryAdapter.submitList(categories)
            }
        }
    }

    private fun showAddCategoryDialog() {
        val view = layoutInflater.inflate(R.layout.dialog_add_category, null)
        val nameLayout = view.findViewById<TextInputLayout>(R.id.category_name_layout)
        val nameInput = view.findViewById<TextInputEditText>(R.id.category_name_input)

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(R.string.add_category_title)
            .setView(view)
            .setPositiveButton(R.string.add_category_action, null)
            .setNegativeButton(R.string.add_category_cancel, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {
                    nameLayout.error = null
                    val name = nameInput.text?.toString()?.trim().orEmpty()
                    if (name.isEmpty()) {
                        nameLayout.error = getString(R.string.add_category_error)
                        return@setOnClickListener
                    }
                    viewModel.addCategory(name) { added ->
                        if (added) {
                            dialog.dismiss()
                            showMessage(getString(R.string.category_added))
                        } else {
                            nameLayout.error = getString(R.string.add_category_error)
                        }
                    }
                }
        }
        dialog.show()
    }

    private fun confirmDelete(category: Category) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_category_title)
            .setMessage(getString(R.string.delete_category_message, category.name))
            .setPositiveButton(R.string.delete_category_confirm) { _, _ ->
                viewModel.deleteCategory(category) { deleted ->
                    if (deleted) {
                        showMessage(getString(R.string.category_deleted))
                    } else {
                        showMessage(getString(R.string.delete_category_blocked))
                    }
                }
            }
            .setNegativeButton(R.string.delete_category_cancel, null)
            .show()
    }

    private fun showMessage(message: String) {
        Snackbar.make(
            findViewById<View>(android.R.id.content),
            message,
            Snackbar.LENGTH_SHORT,
        ).show()
    }
}