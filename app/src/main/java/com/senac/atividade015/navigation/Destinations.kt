package com.senac.atividade015.navigation

import kotlinx.serialization.Serializable

@Serializable
object Login

@Serializable
object Register

@Serializable
object ForgotPassword

@Serializable
data class Menu(val userId: Int)

@Serializable
data class NewTrip(val userId: Int, val tripId: Int? = null)

@Serializable
data class MyTrips(val userId: Int)

@Serializable
object About

@Serializable
data class Photos(val tripId: Int)

@Serializable
data class Itinerary(val userId: Int)
