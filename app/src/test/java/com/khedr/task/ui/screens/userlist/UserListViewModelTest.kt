package com.khedr.task.ui.screens.userlist

import com.khedr.task.data.local.User
import com.khedr.task.data.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class UserListViewModelTest {

    private lateinit var repository: UserRepository
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mock()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `users flow emits list from repository`() = runTest {
        val users = listOf(
            User(id = 1, name = "Ali", age = 25, jobTitle = "Engineer", gender = "Male"),
            User(id = 2, name = "Sara", age = 30, jobTitle = "Designer", gender = "Female")
        )
        whenever(repository.getAllUsers()).thenReturn(flowOf(users))

        val viewModel = UserListViewModel(repository)
        val result = viewModel.users.first()

        assertEquals(2, result.size)
        assertEquals("Ali", result[0].name)
        assertEquals("Sara", result[1].name)
    }

    @Test
    fun `users flow emits empty list when no users`() = runTest {
        whenever(repository.getAllUsers()).thenReturn(flowOf(emptyList()))

        val viewModel = UserListViewModel(repository)
        val result = viewModel.users.first()

        assertTrue(result.isEmpty())
    }

    @Test
    fun `users contain correct fields`() = runTest {
        val user = User(id = 1, name = "Ali", age = 25, jobTitle = "Engineer", gender = "Male")
        whenever(repository.getAllUsers()).thenReturn(flowOf(listOf(user)))

        val viewModel = UserListViewModel(repository)
        val result = viewModel.users.first().first()

        assertEquals(1, result.id)
        assertEquals("Ali", result.name)
        assertEquals(25, result.age)
        assertEquals("Engineer", result.jobTitle)
        assertEquals("Male", result.gender)
    }
}