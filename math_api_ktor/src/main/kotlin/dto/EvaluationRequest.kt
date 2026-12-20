package com.example.dto

import kotlinx.serialization.Serializable
@Serializable
data class EvaluationRequest(val expression: String) {

}
//primary constructor property.
//Here, val expression: String does TWO things:
//1. Declares a constructor parameter.
//2. Declares a property belonging to the class.