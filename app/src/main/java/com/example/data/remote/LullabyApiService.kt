package com.example.data.remote

import retrofit2.http.GET
import retrofit2.http.Url

interface LullabyApiService {

    @GET("api/v1/lullabies/catalog.json")
    suspend fun fetchCatalog(): RemoteCatalogResponse

    @GET
    suspend fun fetchCatalogFromUrl(@Url endpointUrl: String): RemoteCatalogResponse
}
