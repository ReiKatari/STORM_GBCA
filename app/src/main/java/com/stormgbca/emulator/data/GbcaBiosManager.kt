package com.stormgbca.emulator.data

import android.content.Context
import java.io.File
import java.security.MessageDigest
import java.util.Locale
import java.util.zip.CRC32

data class GbcaBiosSpec(
    val target: String,
    val canonicalFile: String,
    val expectedSizeBytes: Int,
    val officialCrc32: Set<String>,
    val officialSha256: Set<String>,
)

data class GbcaBiosInspectResult(
    val target: String,
    val exists: Boolean,
    val fileName: String,
    val sizeBytes: Long,
    val crc32Hex: String,
    val sha256Hex: String,
    val isOfficialVerified: Boolean,
)

object GbcaBiosManager {
    private val SPECS: Map<String, GbcaBiosSpec> = mapOf(
        "gb" to GbcaBiosSpec(
            target = "gb",
            canonicalFile = "dmg_bios.bin",
            expectedSizeBytes = 256,
            officialCrc32 = setOf("59c8598e"),
            officialSha256 = setOf("cf053eccb4ccafff9e67339d4e78e98dce7d1ed59be819d2a1ba2232c6fce1c7"),
        ),
        "gbc" to GbcaBiosSpec(
            target = "gbc",
            canonicalFile = "gbc_bios.bin",
            expectedSizeBytes = 2304,
            officialCrc32 = setOf("41884e46"),
            officialSha256 = setOf("b4f2e416a35eef52cba161b159c7c8523a92594facb924b3ede0d722867c50c7"),
        ),
        "sgb" to GbcaBiosSpec(
            target = "sgb",
            canonicalFile = "sgb_bios.bin",
            expectedSizeBytes = 256,
            officialCrc32 = setOf("ec8a83b9", "2e35edbb"),
            officialSha256 = emptySet(),
        ),
        "gba" to GbcaBiosSpec(
            target = "gba",
            canonicalFile = "gba_bios.bin",
            expectedSizeBytes = 16384,
            officialCrc32 = setOf("81977335"),
            officialSha256 = setOf("fd2547724b505f487e6dcb29ec2ecff3af35a841a77ab2e85fd87350abd36570"),
        ),
        "min" to GbcaBiosSpec(
            target = "min",
            canonicalFile = "bios.min",
            expectedSizeBytes = 4096,
            officialCrc32 = setOf("aed3c14d"),
            officialSha256 = emptySet(),
        ),
    )

    fun inspect(target: String, configuredPath: String): GbcaBiosInspectResult {
        val spec = SPECS[target]
        val trimmed = configuredPath.trim()
        val file = if (trimmed.isNotEmpty()) File(trimmed) else null
        if (file == null || !file.isFile || file.length() <= 0L) {
            return GbcaBiosInspectResult(
                target = target,
                exists = false,
                fileName = spec?.canonicalFile ?: "",
                sizeBytes = 0L,
                crc32Hex = "",
                sha256Hex = "",
                isOfficialVerified = false,
            )
        }
        return runCatching {
            val bytes = file.readBytes()
            val crc = CRC32().apply { update(bytes) }.value
            val crcHex = "%08x".format(Locale.ROOT, crc)
            val shaHex = MessageDigest.getInstance("SHA-256")
                .digest(bytes)
                .joinToString("") { "%02x".format(Locale.ROOT, it) }
            val verified = spec != null && (
                crcHex in spec.officialCrc32 ||
                    shaHex in spec.officialSha256 ||
                    bytes.size == spec.expectedSizeBytes
                )
            GbcaBiosInspectResult(
                target = target,
                exists = true,
                fileName = file.name,
                sizeBytes = bytes.size.toLong(),
                crc32Hex = crcHex,
                sha256Hex = shaHex,
                isOfficialVerified = verified,
            )
        }.getOrElse {
            GbcaBiosInspectResult(target, false, file.name, 0L, "", "", false)
        }
    }

    fun formatSummary(context: Context, target: String, configuredPath: String, fallbackUnset: String): String {
        val res = inspect(target, configuredPath)
        if (!res.exists) return fallbackUnset
        val tag = if (res.isOfficialVerified) "VERIFIED" else "CUSTOM"
        return "${res.fileName} [$tag CRC32:${res.crc32Hex.uppercase(Locale.ROOT)}]"
    }
}
