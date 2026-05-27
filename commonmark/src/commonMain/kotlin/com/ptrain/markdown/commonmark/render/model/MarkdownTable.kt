package com.ptrain.markdown.commonmark.render.model

import com.ptrain.markdown.commonmark.descendants
import com.ptrain.markdown.commonmark.raw
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.flavours.gfm.GFMElementTypes
import org.intellij.markdown.flavours.gfm.GFMTokenTypes

internal data class MarkdownTableRow(val cells: List<String>)

internal data class MarkdownTable(val rows: List<MarkdownTableRow>) {
    val columnCount: Int = rows.maxOfOrNull { it.cells.size } ?: 0
}

internal fun tableFromAst(source: String, node: ASTNode): MarkdownTable {
    val rows = node.descendants()
        .filter { it.type == GFMElementTypes.HEADER || it.type == GFMElementTypes.ROW }
        .map { row ->
            MarkdownTableRow(
                cells = row.children
                    .filter { it.type == GFMTokenTypes.CELL }
                    .map { cell -> cell.raw(source).trim().trim('|').trim() },
            )
        }
        .filter { it.cells.isNotEmpty() }
        .toList()
    return MarkdownTable(rows)
}
