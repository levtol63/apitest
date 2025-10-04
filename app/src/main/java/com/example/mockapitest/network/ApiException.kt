package com.example.mockapitest.network

class ApiException(
    val code: Int,
    override val message: String
) : Exception(message)
