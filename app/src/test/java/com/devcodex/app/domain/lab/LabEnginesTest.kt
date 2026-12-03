package com.devcodex.app.domain.lab

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LabEnginesTest {

    @Test
    fun `all sorting algorithms produce sorted final step`() {
        val unsorted = listOf(64, 25, 12, 22, 11, 90, 42)
        val expectedSorted = unsorted.sorted()
        val sortTypes = listOf(
            AlgorithmType.BUBBLE_SORT,
            AlgorithmType.SELECTION_SORT,
            AlgorithmType.INSERTION_SORT,
            AlgorithmType.QUICK_SORT,
            AlgorithmType.MERGE_SORT
        )

        sortTypes.forEach { algo ->
            val steps = AlgorithmEngine.buildSteps(algo, unsorted)
            assertTrue("${algo.name} should emit steps", steps.size > 1)
            assertEquals("${algo.name} final array should be sorted", expectedSorted, steps.last().values)
        }
    }

    @Test
    fun `binary search finds present target and reports missing target`() {
        val sorted = listOf(10, 20, 30, 40, 50)
        val hitSteps = AlgorithmEngine.buildSteps(AlgorithmType.BINARY_SEARCH, sorted, searchTarget = 40)
        val missSteps = AlgorithmEngine.buildSteps(AlgorithmType.BINARY_SEARCH, sorted, searchTarget = 99)

        assertEquals(3, hitSteps.last().foundIndex)
        assertNull(missSteps.last().foundIndex)
        assertTrue(AlgorithmEngine.buildSteps(AlgorithmType.QUICK_SORT, emptyList()).isEmpty())
    }

    @Test
    fun `regex engine extracts captures and handles invalid syntax safely`() {
        val valid = RegexTesterEngine.evaluate("([a-z]+)@([a-z]+)", "dev@codex", isCaseInsensitive = true)
        assertTrue(valid.isValid)
        assertEquals(1, valid.matches.size)
        assertEquals(listOf("dev", "codex"), valid.matches.first().groups)

        val invalid = RegexTesterEngine.evaluate("[unclosed(", "abc")
        assertFalse(invalid.isValid)
        assertNotNull(invalid.errorMessage)
    }

    @Test
    fun `bitwise calculator and chmod permissions compute accurately`() {
        val value = BitwiseValue(0b1010)
        assertEquals("0x000A", value.toHex())
        assertTrue(value.isBitSet(1))
        assertFalse(value.toggleBit(1).isBitSet(1))
        assertEquals(0b1100, value.applyOperator(BitwiseOperator.XOR, 0b0110).masked)
        assertNull(BitwiseValue.parseOrNull("XYZ", 10))

        val chmod = ChmodPermissions()
        assertEquals("0755", chmod.toOctalString())
        assertEquals("rwxr-xr-x", chmod.toSymbolicString())
        val updated = chmod.togglePermissionBit(4) // group write bit
        assertEquals("0775", updated.toOctalString())
        assertEquals("rwxrwxr-x", updated.toSymbolicString())
    }
}
