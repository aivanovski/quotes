package com.aivanovski.playground.android.presentation.quoteTable.table

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import androidx.appcompat.widget.AppCompatTextView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.aivanovski.playground.android.presentation.core.theme.AppTheme
import com.aivanovski.playground.android.presentation.quoteTable.model.TableCell
import com.aivanovski.playground.android.presentation.quoteTable.model.TextAlignment
import kotlin.math.roundToInt

@Composable
fun ViewQuoteTableUi(
    table: ViewQuoteTable
) {
    val colors = AppTheme.theme.colors

    AndroidView(
        factory = { context ->
            QuoteTableRecyclerContainer(context).apply {
                bind(
                    table = table,
                    palette = ViewPalette(
                        backgroundColor = colors.background.toArgb(),
                        primaryTextColor = colors.primaryText.toArgb(),
                        borderColor = Color.LTGRAY
                    )
                )
            }
        },
        update = { view ->
            view.bind(
                table = table,
                palette = ViewPalette(
                    backgroundColor = colors.background.toArgb(),
                    primaryTextColor = colors.primaryText.toArgb(),
                    borderColor = Color.LTGRAY
                )
            )
        },
        modifier = Modifier.fillMaxSize()
    )
}

private data class ViewPalette(
    val backgroundColor: Int,
    val primaryTextColor: Int,
    val borderColor: Int
)

private class QuoteTableRecyclerContainer(
    context: Context
) : FrameLayout(context) {

    private val rowAdapter = QuoteTableRowAdapter()

    private val recyclerView = RecyclerView(context).apply {
        layoutManager = LinearLayoutManager(context)
        adapter = rowAdapter
        itemAnimator = null
        overScrollMode = OVER_SCROLL_NEVER
        setHasFixedSize(true)
    }

    private val scrollView = HorizontalScrollView(context).apply {
        isFillViewport = false
        overScrollMode = OVER_SCROLL_NEVER
        isHorizontalScrollBarEnabled = true

        addView(
            recyclerView,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
    }

    private var table: ViewQuoteTable? = null
    private var palette = ViewPalette(
        backgroundColor = Color.WHITE,
        primaryTextColor = Color.BLACK,
        borderColor = Color.LTGRAY
    )

    private val listener = ViewQuoteTable.Listener { changesByRow ->
        rowAdapter.applyRowChanges(changesByRow)
    }

    init {
        addView(
            scrollView,
            LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT
            )
        )
    }

    fun bind(
        table: ViewQuoteTable,
        palette: ViewPalette
    ) {
        if (this.table !== table) {
            this.table?.removeListener(listener)
            this.table = table
            table.addListener(listener)
            rowAdapter.bind(
                table = table,
                palette = palette
            )
        } else if (this.palette != palette) {
            rowAdapter.updatePalette(palette)
        }

        this.palette = palette
        updateRecyclerSize(table.config)
        setBackgroundColor(palette.backgroundColor)
    }

    override fun onDetachedFromWindow() {
        table?.removeListener(listener)
        super.onDetachedFromWindow()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        table?.addListener(listener)
    }

    private fun updateRecyclerSize(config: TableConfig) {
        val params = recyclerView.layoutParams
        params.width = config.columnWidths.sumOf { width ->
            context.dpToPx(width)
        }
        params.height = LayoutParams.MATCH_PARENT
        recyclerView.layoutParams = params
    }
}

private class QuoteTableRowAdapter : RecyclerView.Adapter<QuoteTableRowViewHolder>() {

    private var table: ViewQuoteTable? = null
    private var palette = ViewPalette(
        backgroundColor = Color.WHITE,
        primaryTextColor = Color.BLACK,
        borderColor = Color.LTGRAY
    )

    init {
        setHasStableIds(true)
    }

    fun bind(
        table: ViewQuoteTable,
        palette: ViewPalette
    ) {
        this.table = table
        this.palette = palette
        notifyDataSetChanged()
    }

    fun updatePalette(palette: ViewPalette) {
        this.palette = palette
        notifyDataSetChanged()
    }

    fun applyRowChanges(changesByRow: Map<Int, List<TableCell>>) {
        val table = table ?: return
        if (changesByRow.isEmpty()) return

        changesByRow.forEach { (row, cells) ->
            if (row !in 0 until table.config.rows) return@forEach
            notifyItemChanged(row, RowPayload(cells))
        }
    }

    override fun getItemCount(): Int {
        return table?.config?.rows ?: 0
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): QuoteTableRowViewHolder {
        val table = requireNotNull(table)
        return QuoteTableRowViewHolder(
            QuoteTableRowView(
                context = parent.context,
                config = table.config,
                palette = palette
            )
        )
    }

    override fun onBindViewHolder(
        holder: QuoteTableRowViewHolder,
        position: Int
    ) {
        val table = requireNotNull(table)
        holder.bindRow(
            row = table.getRow(position),
            palette = palette
        )
    }

    override fun onBindViewHolder(
        holder: QuoteTableRowViewHolder,
        position: Int,
        payloads: MutableList<Any>
    ) {
        if (payloads.isEmpty()) {
            onBindViewHolder(holder, position)
            return
        }

        holder.updatePalette(palette)
        payloads
            .filterIsInstance<RowPayload>()
            .flatMap { payload -> payload.cells }
            .forEach { cell ->
                holder.updateCell(cell)
            }
    }
}

private data class RowPayload(
    val cells: List<TableCell>
)

private class QuoteTableRowViewHolder(
    private val rowView: QuoteTableRowView
) : RecyclerView.ViewHolder(rowView) {

    fun bindRow(
        row: List<TableCell>,
        palette: ViewPalette
    ) {
        rowView.bindRow(
            row = row,
            palette = palette
        )
    }

    fun updateCell(cell: TableCell) {
        rowView.updateCell(cell)
    }

    fun updatePalette(palette: ViewPalette) {
        rowView.updatePalette(palette)
    }
}

private class QuoteTableRowView(
    context: Context,
    config: TableConfig,
    palette: ViewPalette
) : LinearLayout(context) {

    private val cellViews = config.columnWidths.mapIndexed { index, width ->
        QuoteTableCellView(context).apply {
            layoutParams = LayoutParams(
                context.dpToPx(width),
                context.dpToPx(config.rowHeight)
            )
        }.also { cellView ->
            addView(cellView)
            cellView.bind(
                TableCell.EmptyCell(
                    row = 0,
                    column = index
                ),
                palette = palette
            )
        }
    }

    init {
        orientation = HORIZONTAL
        layoutParams = RecyclerView.LayoutParams(
            config.columnWidths.sumOf { width -> context.dpToPx(width) },
            context.dpToPx(config.rowHeight)
        )
    }

    fun bindRow(
        row: List<TableCell>,
        palette: ViewPalette
    ) {
        updatePalette(palette)

        row.forEachIndexed { index, cell ->
            cellViews.getOrNull(index)?.bind(
                cell = cell,
                palette = palette
            )
        }
    }

    fun updateCell(cell: TableCell) {
        cellViews.getOrNull(cell.column)?.bind(cell)
    }

    fun updatePalette(palette: ViewPalette) {
        cellViews.forEach { cellView ->
            cellView.updatePalette(palette)
        }
    }
}

private class QuoteTableCellView(
    context: Context
) : FrameLayout(context) {

    private val titleView = AppCompatTextView(context).apply {
        gravity = Gravity.CENTER
        includeFontPadding = false
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
        setSingleLine(true)
        ellipsize = TextUtils.TruncateAt.END
        setTypeface(typeface, Typeface.NORMAL)
        layoutParams = LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.MATCH_PARENT
        )
    }

    private val valuesContainer = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        layoutParams = LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.MATCH_PARENT
        )
    }

    private val topValueView = newValueTextView(context)
    private val bottomValueView = newValueTextView(context)

    private val backgroundDrawable = GradientDrawable()
    private var palette = ViewPalette(
        backgroundColor = Color.WHITE,
        primaryTextColor = Color.BLACK,
        borderColor = Color.LTGRAY
    )

    init {
        backgroundDrawable.shape = GradientDrawable.RECTANGLE
        background = backgroundDrawable

        valuesContainer.addView(topValueView)
        valuesContainer.addView(bottomValueView)

        addView(titleView)
        addView(valuesContainer)

        updatePalette(palette)
        bind(TableCell.EmptyCell(row = 0, column = 0))
    }

    fun bind(
        cell: TableCell,
        palette: ViewPalette
    ) {
        this.palette = palette
        updatePalette(palette)
        bind(cell)
    }

    fun bind(cell: TableCell) {
        when (cell) {
            is TableCell.EmptyCell -> renderEmptyCell()
            is TableCell.TitleCell -> renderTitleCell(cell)
            is TableCell.TwoLineCell -> renderTwoLineCell(cell)
            is TableCell.AggregatedTableCell -> renderEmptyCell()
        }
    }

    fun updatePalette(palette: ViewPalette) {
        this.palette = palette
        backgroundDrawable.setColor(palette.backgroundColor)
        backgroundDrawable.setStroke(
            context.dpToPx(1.dp),
            palette.borderColor
        )

        titleView.setTextColor(palette.primaryTextColor)
    }

    private fun renderEmptyCell() {
        titleView.visibility = VISIBLE
        valuesContainer.visibility = GONE
        titleView.text = ""
        titleView.gravity = Gravity.CENTER
        titleView.setPadding(0, 0, 0, 0)
    }

    private fun renderTitleCell(cell: TableCell.TitleCell) {
        titleView.visibility = VISIBLE
        valuesContainer.visibility = GONE
        titleView.text = cell.title

        if (cell.alignment == TextAlignment.START) {
            titleView.gravity = Gravity.START or Gravity.CENTER_VERTICAL
            titleView.setPadding(
                context.dpToPx(4.dp),
                0,
                0,
                0
            )
        } else {
            titleView.gravity = Gravity.CENTER
            titleView.setPadding(0, 0, 0, 0)
        }
    }

    private fun renderTwoLineCell(cell: TableCell.TwoLineCell) {
        titleView.visibility = GONE
        valuesContainer.visibility = VISIBLE

        topValueView.text = cell.topText
        topValueView.setTextColor(cell.topColor.toArgb())

        bottomValueView.text = cell.bottomText
        bottomValueView.setTextColor(cell.bottomColor.toArgb())
    }
}

private fun newValueTextView(context: Context): AppCompatTextView {
    return AppCompatTextView(context).apply {
        gravity = Gravity.CENTER
        includeFontPadding = false
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
}

private fun Context.dpToPx(dp: Dp): Int {
    return TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        dp.value,
        resources.displayMetrics
    ).roundToInt()
}
