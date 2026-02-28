package com.example.belajarandroid

sealed class Result<out T> {
    object Loading : Result<Nothing>()    data class Success<out T>(val data: T) : Result<T>()
    // Pastikan ada parameter 'message'
    data class Error(val message: String) : Result<Nothing>()
}