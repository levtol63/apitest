package com.example.mockapitest.network
//Проект
class ApiException(
    val code: Int,
    override val message: String
) : Exception(message)
