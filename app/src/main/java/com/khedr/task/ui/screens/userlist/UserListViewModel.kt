package com.khedr.task.ui.screens.userlist

import com.khedr.task.data.local.User
import com.khedr.task.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class UserListViewModel @Inject constructor(
    repository: UserRepository
) : ViewModel() {
    val users: Flow<List<User>> = repository.getAllUsers()
}