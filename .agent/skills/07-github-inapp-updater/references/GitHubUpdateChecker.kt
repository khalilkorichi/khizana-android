package com.wardrobefit.app.domain.usecase

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GitHubReleaseDto(
    @SerialName("tag_name") val tagName: String,
    @SerialName("name") val releaseTitle: String,
    @SerialName("body") val changelogMarkdown: String,
    @SerialName("published_at") val publishedAt: String,
    @SerialName("assets") val assets: List<GitHubAssetDto>
)

@Serializable
data class GitHubAssetDto(
    @SerialName("name") val fileName: String,
    @SerialName("browser_download_url") val downloadUrl: String,
    @SerialName("size") val sizeBytes: Long
)

data class UpdateCheckResult(
    val isUpdateAvailable: Boolean,
    val latestVersionName: String,
    val changelog: String,
    val apkDownloadUrl: String?,
    val apkSizeMb: Double
)

/**
 * يقارن الإصدار الدلالي (Semantic Versioning مثل v1.2.0) مع الإصدار الحالي للتطبيق.
 */
class CompareSemanticVersionUseCase {

    fun isNewerVersion(currentVersion: String, remoteTag: String): Boolean {
        val currentParts = parseVersionParts(currentVersion)
        val remoteParts = parseVersionParts(remoteTag)
        val maxLen = maxOf(currentParts.size, remoteParts.size)

        for (i in 0 until maxLen) {
            val curr = currentParts.getOrElse(i) { 0 }
            val rem = remoteParts.getOrElse(i) { 0 }
            if (rem > curr) return true
            if (rem < curr) return false
        }
        return false
    }

    private fun parseVersionParts(version: String): List<Int> {
        return version.removePrefix("v")
            .removePrefix("V")
            .substringBefore("-")
            .split(".")
            .mapNotNull { it.toIntOrNull() }
    }
}
