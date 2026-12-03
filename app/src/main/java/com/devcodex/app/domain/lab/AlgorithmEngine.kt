package com.devcodex.app.domain.lab

import kotlin.random.Random

/**
 * Supported algorithms in the interactive step-by-step Dev Lab visualizer.
 */
enum class AlgorithmType(
    val displayName: String,
    val timeComplexity: String,
    val spaceComplexity: String,
    val pseudocode: List<String>
) {
    BUBBLE_SORT(
        displayName = "冒泡排序",
        timeComplexity = "O(n²)",
        spaceComplexity = "O(1)",
        pseudocode = listOf(
            "for i in 0 until n - 1:",
            "  for j in 0 until n - i - 1:",
            "    if arr[j] > arr[j + 1]:",
            "      swap(arr[j], arr[j + 1])"
        )
    ),
    SELECTION_SORT(
        displayName = "选择排序",
        timeComplexity = "O(n²)",
        spaceComplexity = "O(1)",
        pseudocode = listOf(
            "for i in 0 until n - 1:",
            "  minIdx = i",
            "  for j in i + 1 until n: update minIdx",
            "  swap(arr[i], arr[minIdx])"
        )
    ),
    INSERTION_SORT(
        displayName = "插入排序",
        timeComplexity = "O(n²)",
        spaceComplexity = "O(1)",
        pseudocode = listOf(
            "for i in 1 until n:",
            "  key = arr[i]; j = i - 1",
            "  while j >= 0 && arr[j] > key: shift",
            "  arr[j + 1] = key"
        )
    ),
    QUICK_SORT(
        displayName = "快速排序",
        timeComplexity = "O(n log n)",
        spaceComplexity = "O(log n)",
        pseudocode = listOf(
            "pivot = arr[high]",
            "partition elements <= pivot left",
            "place pivot at split index",
            "recurse(low..p-1) & recurse(p+1..high)"
        )
    ),
    MERGE_SORT(
        displayName = "归并排序",
        timeComplexity = "O(n log n)",
        spaceComplexity = "O(n)",
        pseudocode = listOf(
            "if left >= right: return",
            "mid = left + (right - left) / 2",
            "mergeSort(left..mid); mergeSort(mid+1..right)",
            "merge two sorted halves"
        )
    ),
    BINARY_SEARCH(
        displayName = "二分查找",
        timeComplexity = "O(log n)",
        spaceComplexity = "O(1)",
        pseudocode = listOf(
            "low = 0; high = n - 1",
            "mid = low + (high - low) / 2",
            "if arr[mid] == target: return mid",
            "narrow window to left or right half"
        )
    )
}

/**
 * Immutable frame representing one discrete step of algorithm execution.
 */
data class AlgorithmStep(
    val values: List<Int>,
    val activeIndices: Set<Int> = emptySet(),
    val sortedIndices: Set<Int> = emptySet(),
    val pivotIndex: Int? = null,
    val pseudocodeLine: Int = 0,
    val statusText: String = "",
    val comparisons: Int = 0,
    val swaps: Int = 0,
    val foundIndex: Int? = null
)

/**
 * Pure deterministic engine producing step-by-step snapshots for sorting and searching animations.
 */
object AlgorithmEngine {

    private const val MIN_BAR_VALUE = 12
    private const val MAX_BAR_VALUE = 96

    /** Generates a deterministic or random sample integer list sized [count]. */
    fun generateSampleArray(count: Int = 10, sorted: Boolean = false, seed: Long = System.nanoTime()): List<Int> {
        val safeCount = count.coerceIn(5, 16)
        val rng = Random(seed)
        val values = List(safeCount) { rng.nextInt(MIN_BAR_VALUE, MAX_BAR_VALUE) }
        return if (sorted) values.sorted().distinct().ifEmpty { listOf(15, 28, 42, 56, 71, 88) } else values
    }

    /** Generates the complete immutable timeline of [AlgorithmStep]s for [type]. */
    fun buildSteps(
        type: AlgorithmType,
        initialValues: List<Int>,
        searchTarget: Int? = null
    ): List<AlgorithmStep> {
        if (initialValues.isEmpty()) return emptyList()
        return when (type) {
            AlgorithmType.BUBBLE_SORT -> buildBubbleSortSteps(initialValues)
            AlgorithmType.SELECTION_SORT -> buildSelectionSortSteps(initialValues)
            AlgorithmType.INSERTION_SORT -> buildInsertionSortSteps(initialValues)
            AlgorithmType.QUICK_SORT -> buildQuickSortSteps(initialValues)
            AlgorithmType.MERGE_SORT -> buildMergeSortSteps(initialValues)
            AlgorithmType.BINARY_SEARCH -> buildBinarySearchSteps(
                initialValues.sorted(),
                searchTarget ?: initialValues.sorted()[initialValues.size / 2]
            )
        }
    }

    private fun buildBubbleSortSteps(input: List<Int>): List<AlgorithmStep> {
        val arr = input.toMutableList()
        val steps = mutableListOf(AlgorithmStep(arr.toList(), statusText = "准备开始冒泡排序"))
        val sorted = mutableSetOf<Int>()
        var comparisons = 0
        var swaps = 0
        for (i in 0 until arr.lastIndex) {
            for (j in 0 until arr.lastIndex - i) {
                comparisons++
                steps += AlgorithmStep(arr.toList(), setOf(j, j + 1), sorted.toSet(), null, 2, "比较 [${j}]=${arr[j]} 与 [${j + 1}]=${arr[j + 1]}", comparisons, swaps)
                if (arr[j] > arr[j + 1]) {
                    arr.swapAt(j, j + 1)
                    swaps++
                    steps += AlgorithmStep(arr.toList(), setOf(j, j + 1), sorted.toSet(), null, 3, "交换 ${arr[j + 1]} ↔ ${arr[j]}", comparisons, swaps)
                }
            }
            sorted += (arr.lastIndex - i)
        }
        sorted += 0
        steps += AlgorithmStep(arr.toList(), emptySet(), sorted.toSet(), null, 0, "排序完成！比较 $comparisons 次，交换 $swaps 次", comparisons, swaps)
        return steps
    }

    private fun buildSelectionSortSteps(input: List<Int>): List<AlgorithmStep> {
        val arr = input.toMutableList()
        val steps = mutableListOf(AlgorithmStep(arr.toList(), statusText = "准备开始选择排序"))
        val sorted = mutableSetOf<Int>()
        var comparisons = 0
        var swaps = 0
        for (i in 0 until arr.lastIndex) {
            var minIdx = i
            steps += AlgorithmStep(arr.toList(), setOf(i), sorted.toSet(), minIdx, 1, "假定最小值索引 minIdx=$i (${arr[i]})", comparisons, swaps)
            for (j in i + 1 until arr.size) {
                comparisons++
                if (arr[j] < arr[minIdx]) minIdx = j
                steps += AlgorithmStep(arr.toList(), setOf(j), sorted.toSet(), minIdx, 2, "扫描索引 $j (${arr[j]})，当前最小 [${minIdx}]=${arr[minIdx]}", comparisons, swaps)
            }
            if (minIdx != i) {
                arr.swapAt(i, minIdx)
                swaps++
            }
            sorted += i
            steps += AlgorithmStep(arr.toList(), setOf(i, minIdx), sorted.toSet(), null, 3, "将最小值放到位置 $i", comparisons, swaps)
        }
        sorted += arr.lastIndex
        steps += AlgorithmStep(arr.toList(), emptySet(), sorted.toSet(), null, 0, "选择排序完成！比较 $comparisons 次，交换 $swaps 次", comparisons, swaps)
        return steps
    }

    private fun buildInsertionSortSteps(input: List<Int>): List<AlgorithmStep> {
        val arr = input.toMutableList()
        val steps = mutableListOf(AlgorithmStep(arr.toList(), sortedIndices = setOf(0), statusText = "位置 0 视为已排序区间"))
        var comparisons = 0
        var swaps = 0
        for (i in 1 until arr.size) {
            val key = arr[i]
            var j = i - 1
            steps += AlgorithmStep(arr.toList(), setOf(i), (0 until i).toSet(), i, 1, "提取待插入元素 key=$key", comparisons, swaps)
            while (j >= 0) {
                comparisons++
                if (arr[j] <= key) break
                arr[j + 1] = arr[j]
                swaps++
                steps += AlgorithmStep(arr.toList(), setOf(j, j + 1), (0 until i).toSet(), null, 2, "${arr[j]} > $key，右移一位", comparisons, swaps)
                j--
            }
            arr[j + 1] = key
            steps += AlgorithmStep(arr.toList(), setOf(j + 1), (0..i).toSet(), null, 3, "将 $key 插入索引 ${j + 1}", comparisons, swaps)
        }
        steps += AlgorithmStep(arr.toList(), emptySet(), arr.indices.toSet(), null, 0, "插入排序完成！", comparisons, swaps)
        return steps
    }

    private fun buildQuickSortSteps(input: List<Int>): List<AlgorithmStep> {
        val arr = input.toMutableList()
        val steps = mutableListOf(AlgorithmStep(arr.toList(), statusText = "准备开始快速排序"))
        val sorted = mutableSetOf<Int>()
        val counters = IntArray(2) // [comparisons, swaps]
        quickSortRange(arr, 0, arr.lastIndex, steps, sorted, counters)
        steps += AlgorithmStep(arr.toList(), emptySet(), arr.indices.toSet(), null, 0, "快排完成！比较 ${counters[0]} 次，交换 ${counters[1]} 次", counters[0], counters[1])
        return steps
    }

    private fun quickSortRange(
        arr: MutableList<Int>,
        low: Int,
        high: Int,
        steps: MutableList<AlgorithmStep>,
        sorted: MutableSet<Int>,
        counters: IntArray
    ) {
        if (low > high) return
        if (low == high) {
            sorted += low
            return
        }
        val pivot = arr[high]
        steps += AlgorithmStep(arr.toList(), (low..high).toSet(), sorted.toSet(), high, 0, "选定基准值 pivot=${pivot} (索引 $high)", counters[0], counters[1])
        var storeIdx = low
        for (j in low until high) {
            counters[0]++
            if (arr[j] <= pivot) {
                arr.swapAt(storeIdx, j)
                if (storeIdx != j) counters[1]++
                steps += AlgorithmStep(arr.toList(), setOf(storeIdx, j), sorted.toSet(), high, 1, "${arr[storeIdx]} <= $pivot，交换到左区", counters[0], counters[1])
                storeIdx++
            }
        }
        arr.swapAt(storeIdx, high)
        if (storeIdx != high) counters[1]++
        sorted += storeIdx
        steps += AlgorithmStep(arr.toList(), setOf(storeIdx), sorted.toSet(), storeIdx, 2, "基准值 $pivot 归位到索引 $storeIdx", counters[0], counters[1])
        quickSortRange(arr, low, storeIdx - 1, steps, sorted, counters)
        quickSortRange(arr, storeIdx + 1, high, steps, sorted, counters)
    }

    private fun buildMergeSortSteps(input: List<Int>): List<AlgorithmStep> {
        val arr = input.toMutableList()
        val steps = mutableListOf(AlgorithmStep(arr.toList(), statusText = "准备开始归并排序"))
        val counters = IntArray(2)
        mergeSortRange(arr, 0, arr.lastIndex, steps, counters)
        steps += AlgorithmStep(arr.toList(), emptySet(), arr.indices.toSet(), null, 0, "归并排序完成！比较 ${counters[0]} 次", counters[0], counters[1])
        return steps
    }

    private fun mergeSortRange(
        arr: MutableList<Int>,
        left: Int,
        right: Int,
        steps: MutableList<AlgorithmStep>,
        counters: IntArray
    ) {
        if (left >= right) return
        val mid = left + (right - left) / 2
        mergeSortRange(arr, left, mid, steps, counters)
        mergeSortRange(arr, mid + 1, right, steps, counters)
        val merged = mutableListOf<Int>()
        var i = left
        var j = mid + 1
        while (i <= mid && j <= right) {
            counters[0]++
            if (arr[i] <= arr[j]) merged += arr[i++] else merged += arr[j++]
        }
        while (i <= mid) merged += arr[i++]
        while (j <= right) merged += arr[j++]
        for (offset in merged.indices) {
            arr[left + offset] = merged[offset]
            counters[1]++
        }
        val isFullRange = left == 0 && right == arr.lastIndex
        steps += AlgorithmStep(
            values = arr.toList(),
            activeIndices = (left..right).toSet(),
            sortedIndices = if (isFullRange) arr.indices.toSet() else emptySet(),
            pseudocodeLine = 3,
            statusText = "归并有序区间 [$left..$right]",
            comparisons = counters[0],
            swaps = counters[1]
        )
    }

    private fun buildBinarySearchSteps(sortedArr: List<Int>, target: Int): List<AlgorithmStep> {
        val steps = mutableListOf(AlgorithmStep(sortedArr, (sortedArr.indices).toSet(), pseudocodeLine = 0, statusText = "有序数组查找目标 target = $target"))
        var low = 0
        var high = sortedArr.lastIndex
        var comparisons = 0
        while (low <= high) {
            val mid = low + (high - low) / 2
            comparisons++
            steps += AlgorithmStep(sortedArr, (low..high).toSet(), emptySet(), mid, 1, "区间 [$low..$high] 中点 mid=$mid (${sortedArr[mid]})", comparisons)
            when {
                sortedArr[mid] == target -> {
                    steps += AlgorithmStep(sortedArr, setOf(mid), setOf(mid), mid, 2, "命中目标！索引 $mid 值为 $target", comparisons, foundIndex = mid)
                    return steps
                }
                sortedArr[mid] < target -> {
                    low = mid + 1
                    steps += AlgorithmStep(sortedArr, if (low <= high) (low..high).toSet() else emptySet(), emptySet(), null, 3, "${sortedArr[mid]} < $target，收缩左边界到 $low", comparisons)
                }
                else -> {
                    high = mid - 1
                    steps += AlgorithmStep(sortedArr, if (low <= high) (low..high).toSet() else emptySet(), emptySet(), null, 3, "${sortedArr[mid]} > $target，收缩右边界到 $high", comparisons)
                }
            }
        }
        steps += AlgorithmStep(sortedArr, emptySet(), emptySet(), null, 3, "未在数组中找到目标 $target", comparisons)
        return steps
    }

    private fun MutableList<Int>.swapAt(first: Int, second: Int) {
        val held = this[first]
        this[first] = this[second]
        this[second] = held
    }
}
