package com.openlattice.chronicle

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.openlattice.chronicle.apikey.ApiKeyApi
import com.openlattice.chronicle.serialization.ChronicleCallAdapterFactory
import com.openlattice.chronicle.serialization.ChronicleJacksonConverterFactory
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Retrofit
import java.util.UUID

class ApiKeyLookupContractTest {
    @Test
    fun listOmitsTheDefaultFilterAndSendsAnExplicitParticipant() {
        val urls = mutableListOf<HttpUrl>()
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            val request = chain.request()
            urls += request.url
            Response.Builder().request(request).protocol(Protocol.HTTP_1_1).code(200).message("OK")
                .body("[]".toResponseBody("application/json".toMediaType())).build()
        }.build()
        val api = Retrofit.Builder().baseUrl("https://chronicle.example/").client(client)
            .addCallAdapterFactory(ChronicleCallAdapterFactory())
            .addConverterFactory(ChronicleJacksonConverterFactory(jacksonObjectMapper()))
            .build().create(ApiKeyApi::class.java)
        val study = UUID.randomUUID()

        api.listApiKeys(study)
        api.listApiKeys(study, limit = 25, offset = 5, participantId = "participant-7")

        assertEquals(listOf(null, "participant-7"), urls.map { it.queryParameter("participantId") })
        assertEquals(listOf("100", "25"), urls.map { it.queryParameter("limit") })
        assertEquals(listOf("0", "5"), urls.map { it.queryParameter("offset") })
    }
}
