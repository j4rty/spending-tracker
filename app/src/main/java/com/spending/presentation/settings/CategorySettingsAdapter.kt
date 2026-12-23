package com.spending.presentation.settings

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.spending.R
import com.spending.domain.categories.entities.Category

class CategorySettingsAdapter(
    private val onDelete: (Category) -> Unit,
) : ListAdapter<Category, CategorySettingsAdapter.CategoryViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category_setting, parent, false)
        return CategoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CategoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val dot: View = itemView.findViewById(R.id.category_dot)
        private val name: TextView = itemView.findViewById(R.id.category_name)
        private val subtitle: TextView = itemView.findViewById(R.id.category_subtitle)
        private val delete: ImageButton = itemView.findViewById(R.id.category_delete)

        fun bind(category: Category) {
            name.text = category.name
            dot.backgroundTintList = ColorStateList.valueOf(category.color)
            subtitle.visibility = if (category.isBuiltIn) View.VISIBLE else View.GONE
            delete.visibility = if (category.isBuiltIn) View.GONE else View.VISIBLE
            delete.setOnClickListener { onDelete(category) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<Category>() {
        override fun areItemsTheSame(oldItem: Category, newItem: Category): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Category, newItem: Category): Boolean =
            oldItem == newItem
    }
}