import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import ru.yandex.loginapp.LoginScreenState
import ru.yandex.loginapp.LoginViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private lateinit var underTest: LoginViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        underTest = LoginViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun login_withEmptyCredentials_emptyError() {
        underTest.login("", "")
        assertEquals(
            LoginScreenState.EmptyFieldsError,
            underTest.state.value
        )
    }

    @Test
    fun login_withSomeEmptyCredentials_emptyEmail() {
        underTest.login("", "password")
        assertEquals(
            LoginScreenState.EmptyFieldsError,
            underTest.state.value
        )
    }

    @Test
    fun login_withSomeEmptyCredentials_emptyPassword() {
        underTest.login("email", "")
        assertEquals(
            LoginScreenState.EmptyFieldsError,
            underTest.state.value
        )
    }

    @Test
    fun login_withInvalidEmail_noAtSymbol() {
        underTest.login("invalidemail", "password")
        assertEquals(
            LoginScreenState.EmailValidationError,
            underTest.state.value
        )
    }

    @Test
    fun login_withInvalidEmail_hasProhibitedSymbols() {
        underTest.login("invalidemail@some\\\\symbols", "password")
        assertEquals(
            LoginScreenState.EmailValidationError,
            underTest.state.value
        )
    }

    @Test
    fun login_withValidCredentials_loadingAndSuccess() = runTest {
        underTest.login("email@yandex.ru", "password")
        testDispatcher.scheduler.runCurrent()
        assertEquals(
            LoginScreenState.Loading,
            underTest.state.value
        )
        testDispatcher.scheduler.advanceTimeBy(3050)
        assertEquals(
            LoginScreenState.Success,
            underTest.state.value
        )
    }
}
