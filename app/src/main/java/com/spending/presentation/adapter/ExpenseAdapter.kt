package com.spending.presentation.adapter

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.spending.R
import com.spending.domain.expenses.entities.Expense
import com.spending.domain.settings.Currency
import com.spending.presentation.utils.AmountFormatter

class ExpenseAdapter : RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder>() {

    var data: List<Expense> = emptyList()
        set(newValue) {
            field = newValue
            notifyDataSetChanged()
        }

    var currency: Currency = Currency.BYN
        set(newValue) {
            field = newValue
            notifyDataSetChanged()
        }

    var onItemClick: ((Expense) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.operation_recycler_item, parent, false)
        return ExpenseViewHolder(itemView)
    }

    override fun getItemCount(): Int = data.size

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        data[position].let { expense ->
            val categoryColor = expense.category.color

            holder.operationIcon.backgroundTintList = ColorStateList.valueOf(categoryColor)
            holder.operationIcon.imageTintList = ColorStateList.valueOf(Color.BLACK)
            holder.operationTitle.text = expense.name
            holder.operationCategory.text = expense.category.name
            holder.operationCategory.setTextColor(categoryColor)
            holder.operationSum.text = AmountFormatter.formatWithCurrency(expense.amount, currency)

            holder.itemView.setOnClickListener {
                onItemClick?.invoke(expense)
            }
        }
    }

    class ExpenseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val operationIcon: ImageView = itemView.findViewById(R.id.operation_icon)
        val operationTitle: TextView = itemView.findViewById(R.id.operation_title)
        val operationCategory: TextView = itemView.findViewById(R.id.operation_category)
        val operationSum: TextView = itemView.findViewById(R.id.operation_sum)
    }
}
