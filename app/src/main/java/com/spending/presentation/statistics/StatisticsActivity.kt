package com.spending.presentation.statistics

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.spending.R
import com.spending.domain.expenses.entities.CategoryTotal
import com.spending.domain.settings.Currency
import com.spending.presentation.utils.AmountFormatter
import com.spending.presentation.utils.applyEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@AndroidEntryPoint
class StatisticsActivity : AppCompatActivity() {

    private val viewModel by viewModels<StatisticsViewModel>()

    private lateinit var periodViews: Map<StatisticsPeriod, TextView>
    private lateinit var pieChart: PieChartView
    private lateinit var legendContainer: LinearLayout
    private lateinit var noData: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_statistics)
        applyEdgeToEdge()

        pieChart = findViewById(R.id.pie_chart)
        legendContainer = findViewById(R.id.legend_container)
        noData = findViewById(R.id.statistics_no_data)

        periodViews = mapOf(
            StatisticsPeriod.DAY to findViewById(R.id.period_day),
            StatisticsPeriod.WEEK to findViewById(R.id.period_week),
            StatisticsPeriod.MONTH to findViewById(R.id.period_month),
            StatisticsPeriod.YEAR to findViewById(R.id.period_year),
        )
        periodViews.forEach { (period, view) ->
            view.setOnClickListener { viewModel.selectPeriod(period) }
        }

        findViewById<MaterialButton>(R.id.back_button).setOnClickListener { finish() }

        observeStatistics()
    }

    private fun observeStatistics() {
        lifecycleScope.launch {
            combine(
                viewModel.period,
                viewModel.totals,
                viewModel.currency,
            ) { period, totals, currency -> Triple(period, totals, currency) }
                .collect { (period, totals, currency) ->
                    render(period, totals, currency)
                }
        }
    }

    private fun render(
        period: StatisticsPeriod,
        totals: List<CategoryTotal>,
        currency: Currency,
    ) {
        highlightPeriod(period)

        val total = totals.sumOf { it.total }
        pieChart.centerTitle = AmountFormatter.formatWithCurrency(total, currency)
        pieChart.centerSubtitle = getString(period.rangeLabelRes)
        pieChart.slices = totals.map { PieChartView.Slice(it.categoryColor, it.total) }

        val hasData = totals.isNotEmpty() && total > 0
        noData.visibility = if (hasData) View.GONE else View.VISIBLE
        legendContainer.visibility = if (hasData) View.VISIBLE else View.GONE
        legendContainer.removeAllViews()
        if (!hasData) return

        totals.forEach { item ->
            val itemView = layoutInflater.inflate(R.layout.item_stat_legend, legendContainer, false)
            itemView.findViewById<View>(R.id.legend_dot).backgroundTintList =
                ColorStateList.valueOf(item.categoryColor)
            itemView.findViewById<TextView>(R.id.legend_name).text = item.categoryName
            itemView.findViewById<TextView>(R.id.legend_percent).text = getString(
                R.string.statistics_percent,
                (item.total * 100f / total).roundToInt(),
            )
            itemView.findViewById<TextView>(R.id.legend_amount).text =
                AmountFormatter.formatWithCurrency(item.total, currency)
            legendContainer.addView(itemView)
        }
    }

    private fun highlightPeriod(selected: StatisticsPeriod) {
        periodViews.forEach { (period, view) ->
            val isSelected = period == selected
            view.setBackgroundResource(
                if (isSelected) R.drawable.bg_pill_yellow else R.drawable.bg_pill_dark
            )
            view.setTextColor(getColor(if (isSelected) R.color.black else R.color.white))
        }
    }
}