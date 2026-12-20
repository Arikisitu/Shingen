package eu.kanade.presentation.manga.components

import eu.kanade.tachiyomi.ui.manga.ChapterList

sealed interface ChapterDisplayNode {
    val key: String

    data class Single(val item: ChapterList.Item) : ChapterDisplayNode {
        override val key: String = "ch_${item.id}"
    }

    data class DuplicateGroup(
        val chapterNumber: Double,
        val primary: ChapterList.Item,
        val alternatives: List<ChapterList.Item>,
    ) : ChapterDisplayNode {
        override val key: String = "dup_${primary.id}"
    }
}

data class ChapterRangeBucket(
    val id: String,
    val label: String,
    val nodes: List<ChapterDisplayNode>,
)

object ChapterListOptimizer {

    fun filterChapters(
        items: List<ChapterList.Item>,
        query: String,
    ): List<ChapterList.Item> {
        val q = query.trim()
        if (q.isEmpty()) return items
        return items.filter { item ->
            val ch = item.chapter
            ch.name.contains(q, ignoreCase = true) ||
                ch.scanlator?.contains(q, ignoreCase = true) == true ||
                (ch.chapterNumber >= 0 && formatNum(ch.chapterNumber).contains(q))
        }
    }

    fun buildNodes(
        items: List<ChapterList.Item>,
        groupDuplicates: Boolean,
    ): List<ChapterDisplayNode> {
        if (!groupDuplicates || items.size <= 1) {
            return items.map { ChapterDisplayNode.Single(it) }
        }

        val result = ArrayList<ChapterDisplayNode>(items.size)
        val groupedByNum = items.groupBy {
            if (it.chapter.chapterNumber > 0.0) it.chapter.chapterNumber else -it.id.toDouble()
        }
        val visited = HashSet<Double>(groupedByNum.size)

        for (item in items) {
            val key = if (item.chapter.chapterNumber > 0.0) item.chapter.chapterNumber else -item.id.toDouble()
            if (!visited.add(key)) continue
            val group = groupedByNum[key].orEmpty()
            if (group.size <= 1) {
                result.add(ChapterDisplayNode.Single(item))
            } else {
                result.add(
                    ChapterDisplayNode.DuplicateGroup(
                        chapterNumber = item.chapter.chapterNumber,
                        primary = group.first(),
                        alternatives = group.drop(1),
                    ),
                )
            }
        }
        return result
    }

    fun groupByRange(
        nodes: List<ChapterDisplayNode>,
        rangeSize: Int,
    ): List<ChapterRangeBucket> {
        if (rangeSize <= 0 || nodes.isEmpty()) {
            return listOf(ChapterRangeBucket(id = "all", label = "", nodes = nodes))
        }
        val buckets = ArrayList<ChapterRangeBucket>((nodes.size / rangeSize) + 1)
        var index = 0
        var bucketIdx = 0
        while (index < nodes.size) {
            val end = (index + rangeSize).coerceAtMost(nodes.size)
            val slice = nodes.subList(index, end)
            val firstNum = primaryChapterNumber(slice.first())
            val lastNum = primaryChapterNumber(slice.last())
            val label = if (firstNum != null && lastNum != null) {
                val minN = minOf(firstNum, lastNum)
                val maxN = maxOf(firstNum, lastNum)
                "Chapters ${formatNum(minN)}–${formatNum(maxN)} (${slice.size})"
            } else {
                "Chapters ${index + 1}–$end (${slice.size})"
            }
            buckets.add(
                ChapterRangeBucket(
                    id = "range_$bucketIdx",
                    label = label,
                    nodes = slice,
                ),
            )
            index = end
            bucketIdx++
        }
        return buckets
    }

    private fun primaryChapterNumber(node: ChapterDisplayNode): Double? = when (node) {
        is ChapterDisplayNode.Single -> node.item.chapter.chapterNumber.takeIf { it >= 0.0 }
        is ChapterDisplayNode.DuplicateGroup -> node.chapterNumber.takeIf { it >= 0.0 }
    }

    private fun formatNum(n: Double): String {
        val asLong = n.toLong()
        return if (n == asLong.toDouble()) asLong.toString() else n.toString()
    }
}
