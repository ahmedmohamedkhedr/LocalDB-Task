package com.khedr.task.data.repository

import com.khedr.task.data.local.User
import com.khedr.task.data.local.UserDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class UserRepositoryTest {

    private lateinit var userDao: UserDao
    private lateinit var repository: UserRepository

    @Before
    fun setup() {
        userDao = mock()
        repository = UserRepository(userDao)
    }

    @Test
    fun `getAllUsers delegates to dao and returns flow`() = runTest {
        val users = listOf(
            User(id = 1, name = "Ali", age = 25, jobTitle = "Engineer", gender = "Male"),
            User(id = 2, name = "Sara", age = 30, jobTitle = "Designer", gender = "Female")
        )
        whenever(userDao.getAllUsers()).thenReturn(flowOf(users))

        val result = repository.getAllUsers().first()

        assertEquals(2, result.size)
        assertEquals("Ali", result[0].name)
        assertEquals("Sara", result[1].name)
        verify(userDao).getAllUsers()
    }

    @Test
    fun `getAllUsers returns empty list when no users exist`() = runTest {
        whenever(userDao.getAllUsers()).thenReturn(flowOf(emptyList()))

        val result = repository.getAllUsers().first()

        assertEquals(0, result.size)
    }

    @Test
    fun `insertUser delegates to dao`() = runTest {
        val user = User(name = "Ali", age = 25, jobTitle = "Engineer", gender = "Male")

        repository.insertUser(user)

        verify(userDao).insertUser(user)
    }
}