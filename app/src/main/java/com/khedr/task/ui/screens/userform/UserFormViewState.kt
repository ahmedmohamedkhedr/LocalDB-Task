package com.khedr.task.ui.screens.userform

import androidx.annotation.StringRes

data class UserFormViewState(
    val name: String = "",
    val age: String = "",
    val jobTitle: String = "",
    val gender: String = "Male",
    val isSaved: Boolean = false,
    @StringRes val errorMessage: Int? = null
)