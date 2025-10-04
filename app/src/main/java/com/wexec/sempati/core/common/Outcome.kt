package com.wexec.sempati.core.common

sealed class Outcome {
    object Idle : Outcome()
    object Loading : Outcome()
    data class Success<TYPE>(val data: TYPE?, val message: String?) : Outcome()
    data class Error<TYPE>(val code:Int = -1 ,val message: TYPE?) : Outcome()

}