package com.example.mockapitest.data.reqres

import kotlinx.serialization.Serializable
//Проект
@Serializable data class CreateUserReq(val name: String, val job: String)
@Serializable data class CreateUserRes(val id: String, val name: String, val job: String, val createdAt: String)

@Serializable data class UpdateUserReq(val job: String)
@Serializable data class UpdateUserRes(val name: String? = null, val job: String, val updatedAt: String)

@Serializable data class UserData(val id: Int, val email: String)
@Serializable data class GetUserRes(val data: UserData?)
