package com.tpmo.releaseradar.core.network.api

import com.tpmo.releaseradar.core.network.interceptor.ETagInterceptor
import com.tpmo.releaseradar.core.network.model.GitHubReleaseDto
import com.tpmo.releaseradar.core.network.model.GitHubSearchResponseDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path
import retrofit2.http.Query

interface GitHubApi {
    @GET("search/repositories")
    suspend fun searchRepositories(
        @Query("q") query: String,
        @Query("sort") sort: String = "stars",
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
    ): Response<GitHubSearchResponseDto>

    @Headers(ETagInterceptor.HEADER_ENABLE_ETAG_CACHE_ENTRY)
    @GET("repos/{owner}/{repo}/releases")
    suspend fun getReleases(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
    ): Response<List<GitHubReleaseDto>>
}
