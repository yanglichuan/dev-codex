package com.devcodex.app.domain.lab

/**
 * Supported binary integer bitwise operations in the Dev Lab calculator.
 */
enum class BitwiseOperator(val symbol: String) {
    AND("&"),
    OR("|"),
    XOR("^"),
    SHL("<<"),
    SHR(">>")
}

/**
 * Immutable 16-bit unsigned value supporting multi-radix formatting and single-bit toggling.
 */
data class BitwiseValue(val raw: Int) {

    val masked: Int get() = raw and MASK_16_BIT

    fun toBinary16(): String = masked.toString(2).padStart(BIT_WIDTH, '0')

    fun toGroupedBinary16(): String = toBinary16().chunked(4).joinToString(" ")

    fun toHex(): String = "0x" + masked.toString(16).uppercase().padStart(4, '0')

    fun toOctal(): String = "0" + masked.toString(8)

    fun isBitSet(bitIndex: Int): Boolean {
        if (bitIndex !in 0 until BIT_WIDTH) return false
        return ((masked ushr bitIndex) and 1) == 1
    }

    fun toggleBit(bitIndex: Int): BitwiseValue {
        if (bitIndex !in 0 until BIT_WIDTH) return this
        return BitwiseValue(masked xor (1 shl bitIndex))
    }

    fun applyOperator(operator: BitwiseOperator, operand: Int): BitwiseValue {
        val safeOperand = operand and MASK_16_BIT
        val next = when (operator) {
            BitwiseOperator.AND -> masked and safeOperand
            BitwiseOperator.OR -> masked or safeOperand
            BitwiseOperator.XOR -> masked xor safeOperand
            BitwiseOperator.SHL -> masked shl (operand.coerceIn(0, 15))
            BitwiseOperator.SHR -> masked ushr (operand.coerceIn(0, 15))
        }
        return BitwiseValue(next and MASK_16_BIT)
    }

    companion object {
        const val BIT_WIDTH = 16
        const val MASK_16_BIT = 0xFFFF

        /** Parses an input string in [radix] (2, 8, 10, 16), returning null if invalid. */
        fun parseOrNull(input: String, radix: Int): BitwiseValue? {
            val cleaned = input.trim().removePrefix("0x").removePrefix("0X").replace(" ", "")
            if (cleaned.isEmpty()) return BitwiseValue(0)
            val parsed = cleaned.toIntOrNull(radix) ?: return null
            return BitwiseValue(parsed and MASK_16_BIT)
        }
    }
}

/**
 * Unix file permission mode (`0000..0777`) converting between octal mask and symbolic `rwxr-xr-x`.
 */
data class ChmodPermissions(val mask: Int = DEFAULT_DIR_MASK) {

    val normalizedMask: Int get() = mask and FULL_MASK

    fun toOctalString(): String = normalizedMask.toString(8).padStart(4, '0')

    fun toSymbolicString(): String {
        val bits = listOf(8, 7, 6, 5, 4, 3, 2, 1, 0)
        val symbols = charArrayOf('r', 'w', 'x')
        return buildString {
            bits.forEachIndexed { index, bitPos ->
                val isEnabled = ((normalizedMask ushr bitPos) and 1) == 1
                append(if (isEnabled) symbols[index % 3] else '-')
            }
        }
    }

    fun isPermissionBitSet(bitPosition: Int): Boolean {
        if (bitPosition !in 0..8) return false
        return ((normalizedMask ushr bitPosition) and 1) == 1
    }

    fun togglePermissionBit(bitPosition: Int): ChmodPermissions {
        if (bitPosition !in 0..8) return this
        return ChmodPermissions(normalizedMask xor (1 shl bitPosition))
    }

    companion object {
        const val DEFAULT_DIR_MASK = 0b111_101_101 // 0755
        const val FULL_MASK = 0b111_111_111
    }
}
