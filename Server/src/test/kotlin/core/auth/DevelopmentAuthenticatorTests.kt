package core.storage.auth

import core.auth.AuthResponse
import core.auth.DevelopmentAuthenticator
import core.auth.UserAccountInfo
import core.storage.InMemoryStorageProvider
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test

class DevelopmentAuthenticatorTests {
    private val authProvider = DevelopmentAuthenticator()
    private val storageProvider = InMemoryStorageProvider()

    init {
        authProvider.configureFor(storageProvider)
    }

    @Test fun shouldAllowCheckingIfAccountExists() {
        val info = UserAccountInfo.createDefault()
        info.username = "Billy"
        Assertions.assertEquals(true, authProvider.canCreateAccountWith(info))
        authProvider.createAccountWith(info)
        Assertions.assertEquals(false, authProvider.canCreateAccountWith(info))
    }

    @Test fun loginWithValidAccountInfoReturnsSuccess() {
        val info = UserAccountInfo.createDefault()
        info.username = "Billy"
        authProvider.createAccountWith(info)
        Assertions.assertEquals(AuthResponse.Success, authProvider.checkLogin("Billy", "").first)
    }

    // Development authenticator should work regardless if account exists or not.
    @Test fun loginWithInvalidAccountInfoReturnsSuccess() {
        val info = UserAccountInfo.createDefault()
        info.username = "Billy"
        authProvider.createAccountWith(info)
        Assertions.assertEquals(AuthResponse.Success, authProvider.checkLogin("Bilbo", "ebbeb").first)
    }

    @Test fun loginUsernameIsNotCaseSensitive() {
        val info = UserAccountInfo.createDefault()
        info.username = "Billy"
        authProvider.createAccountWith(info)
        val (mixedCaseResponse, mixedCaseInfo) = authProvider.checkLogin("Billy", "")
        val (lowerCaseResponse, lowerCaseInfo) = authProvider.checkLogin("billy", "")
        Assertions.assertEquals(AuthResponse.Success, mixedCaseResponse)
        Assertions.assertEquals(AuthResponse.Success, lowerCaseResponse)
        Assertions.assertEquals("billy", mixedCaseInfo?.username)
        Assertions.assertEquals(info.uid, mixedCaseInfo?.uid)
        Assertions.assertEquals(info.rights, mixedCaseInfo?.rights)
        Assertions.assertSame(mixedCaseInfo, lowerCaseInfo)
    }

    @Test fun persistedRightsDoNotClearOtherPendingChanges() {
        val info = UserAccountInfo.createDefault()
        info.credits = 100
        info.setPersistedRights(2)
        Assertions.assertEquals(2, info.rights)
        Assertions.assertEquals(listOf(4), info.getChangedFields().first)
    }

    // Development authenticator should basically bypass needing/creating an account entirely. useful for SP too.
    @Test fun loginToUnregisteredAccountCreatesIt() {
        authProvider.checkLogin("masterbaggins", "whatever")
        val info = storageProvider.getAccountInfo("masterbaggins")
        Assertions.assertEquals(2, info.rights)
    }
}
