package com.tpmo.releaseradar.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GitHubSearchResponseDto(
    @SerialName("total_count")
    val totalCount: Int = 0,
    @SerialName("items")
    val items: List<GitHubRepoDto> = emptyList(),
)

@Serializable
data class GitHubRepoDto(
    @SerialName("id")
    val id: Long,
    @SerialName("full_name")
    val fullName: String,
    @SerialName("name")
    val name: String,
    @SerialName("owner")
    val owner: GitHubOwnerDto,
    @SerialName("description")
    val description: String? = null,
    @SerialName("stargazers_count")
    val stargazersCount: Int = 0,
    @SerialName("html_url")
    val htmlUrl: String,
)

@Serializable
data class GitHubOwnerDto(
    @SerialName("login")
    val login: String,
    @SerialName("avatar_url")
    val avatarUrl: String,
)

@Serializable
data class GitHubReleaseDto(
    @SerialName("id")
    val id: Long,
    @SerialName("tag_name")
    val tagName: String,
    @SerialName("name")
    val name: String? = null,
    @SerialName("body")
    val body: String? = null,
    @SerialName("prerelease")
    val isPrerelease: Boolean = false,
    @SerialName("draft")
    val isDraft: Boolean = false,
    @SerialName("published_at")
    val publishedAt: String? = null,
    @SerialName("html_url")
    val htmlUrl: String,
)
