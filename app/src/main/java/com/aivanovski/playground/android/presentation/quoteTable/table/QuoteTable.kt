package com.aivanovski.playground.android.presentation.quoteTable.table

import androidx.compose.runtime.Stable
import com.aivanovski.playground.android.presentation.quoteTable.model.TableCell

@Stable
interface QuoteTable {
    val config: TableConfig
    fun patchData(newData: List<TableCell>)
    fun getData(): List<TableCell>
    fun getCell(row: Int, column: Int): TableCell?
}