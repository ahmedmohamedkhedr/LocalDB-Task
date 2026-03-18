package com.khedr.task.ui.screens.userform

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khedr.task.R
import com.khedr.task.data.local.User
import com.khedr.task.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserFormViewModel @Inject constructor(
    private val repository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserFormViewState())
    val uiState: StateFlow<UserFormViewState> = _uiState

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value) }
    }

    fun onAgeChange(value: String) {
        _uiState.update { it.copy(age = value) }
    }

    fun onJobTitleChange(value: String) {
        _uiState.update { it.copy(jobTitle = value) }
    }

    fun onGenderChange(value: String) {
        _uiState.update { it.copy(gender = value) }
    }

    fun saveUser() {
        val state = _uiState.value
        if (state.name.isBlank() || state.age.isBlank() || state.jobTitle.isBlank()) {
            _uiState.update { it.copy(errorMessage = R.string.all_fields_are_required) }
            return
        }
        val ageInt = state.age.toIntOrNull()
        if (ageInt == null || ageInt <= 0 || ageInt > 150) {
            _uiState.update { it.copy(errorMessage = R.string.enter_a_valid_age) }
            return
        }
        viewModelScope.launch {
            repository.insertUser(
                User(
                    name = state.name,
                    age = ageInt,
                    jobTitle = state.jobTitle,
                    gender = state.gender
                )
            )
            _uiState.value = UserFormViewState(isSaved = true)
        }
    }

    fun onSavedConsumed() {
        _uiState.update { it.copy(isSaved = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}