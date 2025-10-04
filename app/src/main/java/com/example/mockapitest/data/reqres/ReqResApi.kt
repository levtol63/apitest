package com.example.mockapitest.data.reqres

import com.example.mockapitest.network.ApiException
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
//Проект
class ReqResApi(private val client: HttpClient) {
    private val base = "https://reqres.in"

    suspend fun createUser(body: CreateUserReq): CreateUserRes {
        val r: HttpResponse = client.post("$base/api/users") {
            contentType(ContentType.Application.Json)
            setBody(body)
        }
        if (!r.status.isSuccess()) throw ApiException(r.status.value, "HTTP ${r.status}")
        return r.body()
    }

    suspend fun getUser(id: Int): GetUserRes {
        val r: HttpResponse = client.get("$base/api/users/$id")
        if (!r.status.isSuccess()) throw ApiException(r.status.value, "HTTP ${r.status}")
        return r.body()
    }

    suspend fun updateUser(id: Int, body: UpdateUserReq): UpdateUserRes {
        val r: HttpResponse = client.put("$base/api/users/$id") {
            contentType(ContentType.Application.Json)
            setBody(body)
        }
        if (!r.status.isSuccess()) throw ApiException(r.status.value, "HTTP ${r.status}")
        return r.body()
    }

    suspend fun deleteUser(id: Int) {
        val r: HttpResponse = client.delete("$base/api/users/$id")
        if (r.status.value != 204) throw ApiException(r.status.value, "HTTP ${r.status}")
    }
}
