package com.khedr.task.ui.screens.userform

import com.khedr.task.R
import com.khedr.task.data.local.User
import com.khedr.task.data.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions

@OptIn(ExperimentalCoroutinesApi::class)
class UserFormViewModelTest {

    private lateinit var repository: UserRepository
    private lateinit var viewModel: UserFormViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mock()
        viewModel = UserFormViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // region Field Updates

    @Test
    fun `onNameChange updates name in state`() {
        viewModel.onNameChange("Ali")
        assertEquals("Ali", viewModel.uiState.value.name)
    }

    @Test
    fun `onAgeChange updates age in state`() {
        viewModel.onAgeChange("25")
        assertEquals("25", viewModel.uiState.value.age)
    }

    @Test
    fun `onJobTitleChange updates jobTitle in state`() {
        viewModel.onJobTitleChange("Engineer")
        assertEquals("Engineer", viewModel.uiState.value.jobTitle)
    }

    @Test
    fun `onGenderChange updates gender in state`() {
        viewModel.onGenderChange("Female")
        assertEquals("Female", viewModel.uiState.value.gender)
    }

    @Test
    fun `initial state has default values`() {
        val state = viewModel.uiState.value
        assertEquals("", state.name)
        assertEquals("", state.age)
        assertEquals("", state.jobTitle)
        assertEquals("Male", state.gender)
        assertFalse(state.isSaved)
        assertNull(state.errorMessage)
    }

    // endregion

    // region Validation

    @Test
    fun `saveUser with blank name shows error`() {
        viewModel.onAgeChange("25")
        viewModel.onJobTitleChange("Engineer")

        viewModel.saveUser()

        assertEquals(R.string.all_fields_are_required, viewModel.uiState.value.errorMessage)
        verifyNoInteractions(repository)
    }

    @Test
    fun `saveUser with blank age shows error`() {
        viewModel.onNameChange("Ali")
        viewModel.onJobTitleChange("Engineer")

        viewModel.saveUser()

        assertEquals(R.string.all_fields_are_required, viewModel.uiState.value.errorMessage)
        verifyNoInteractions(repository)
    }

    @Test
    fun `saveUser with blank jobTitle shows error`() {
        viewModel.onNameChange("Ali")
        viewModel.onAgeChange("25")

        viewModel.saveUser()

        assertEquals(R.string.all_fields_are_required, viewModel.uiState.value.errorMessage)
        verifyNoInteractions(repository)
    }

    @Test
    fun `saveUser with non-numeric age shows error`() {
        viewModel.onNameChange("Ali")
        viewModel.onAgeChange("abc")
        viewModel.onJobTitleChange("Engineer")

        viewModel.saveUser()

        assertEquals(R.string.enter_a_valid_age, viewModel.uiState.value.errorMessage)
        verifyNoInteractions(repository)
    }

    @Test
    fun `saveUser with zero age shows error`() {
        viewModel.onNameChange("Ali")
        viewModel.onAgeChange("0")
        viewModel.onJobTitleChange("Engineer")

        viewModel.saveUser()

        assertEquals(R.string.enter_a_valid_age, viewModel.uiState.value.errorMessage)
        verifyNoInteractions(repository)
    }

    @Test
    fun `saveUser with negative age shows error`() {
        viewModel.onNameChange("Ali")
        viewModel.onAgeChange("-5")
        viewModel.onJobTitleChange("Engineer")

        viewModel.saveUser()

        assertEquals(R.string.enter_a_valid_age, viewModel.uiState.value.errorMessage)
        verifyNoInteractions(repository)
    }

    @Test
    fun `saveUser with age over 150 shows error`() {
        viewModel.onNameChange("Ali")
        viewModel.onAgeChange("200")
        viewModel.onJobTitleChange("Engineer")

        viewModel.saveUser()

        assertEquals(R.string.enter_a_valid_age, viewModel.uiState.value.errorMessage)
        verifyNoInteractions(repository)
    }

    // endregion

    // region Successful Save

    @Test
    fun `saveUser with valid data inserts user and sets isSaved`() = runTest {
        viewModel.onNameChange("Ali")
        viewModel.onAgeChange("25")
        viewModel.onJobTitleChange("Engineer")
        viewModel.onGenderChange("Male")

        viewModel.saveUser()

        val captor = argumentCaptor<User>()
        verify(repository).insertUser(captor.capture())
        val savedUser = captor.firstValue
        assertEquals("Ali", savedUser.name)
        assertEquals(25, savedUser.age)
        assertEquals("Engineer", savedUser.jobTitle)
        assertEquals("Male", savedUser.gender)
        assertTrue(viewModel.uiState.value.isSaved)
    }

    @Test
    fun `saveUser resets form after successful save`() = runTest {
        viewModel.onNameChange("Ali")
        viewModel.onAgeChange("25")
        viewModel.onJobTitleChange("Engineer")

        viewModel.saveUser()

        val state = viewModel.uiState.value
        assertEquals("", state.name)
        assertEquals("", state.age)
        assertEquals("", state.jobTitle)
        assertEquals("Male", state.gender)
    }

    @Test
    fun `saveUser with age boundary 1 succeeds`() = runTest {
        viewModel.onNameChange("Ali")
        viewModel.onAgeChange("1")
        viewModel.onJobTitleChange("Engineer")

        viewModel.saveUser()

        verify(repository).insertUser(
            User(name = "Ali", age = 1, jobTitle = "Engineer", gender = "Male")
        )
    }

    @Test
    fun `saveUser with age boundary 150 succeeds`() = runTest {
        viewModel.onNameChange("Ali")
        viewModel.onAgeChange("150")
        viewModel.onJobTitleChange("Engineer")

        viewModel.saveUser()

        verify(repository).insertUser(
            User(name = "Ali", age = 150, jobTitle = "Engineer", gender = "Male")
        )
    }

    // endregion

    // region Event Consumption

    @Test
    fun `onSavedConsumed resets isSaved to false`() = runTest {
        viewModel.onNameChange("Ali")
        viewModel.onAgeChange("25")
        viewModel.onJobTitleChange("Engineer")
        viewModel.saveUser()
        assertTrue(viewModel.uiState.value.isSaved)

        viewModel.onSavedConsumed()

        assertFalse(viewModel.uiState.value.isSaved)
    }

    @Test
    fun `clearError resets errorMessage to null`() {
        viewModel.saveUser() // triggers error since fields are blank
        assertEquals(R.string.all_fields_are_required, viewModel.uiState.value.errorMessage)

        viewModel.clearError()

        assertNull(viewModel.uiState.value.errorMessage)
    }

    // endregion
}