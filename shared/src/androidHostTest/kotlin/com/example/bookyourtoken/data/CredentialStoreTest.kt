package com.example.bookyourtoken.data

import com.russhwolf.settings.Settings
import java.lang.reflect.Proxy
import kotlin.test.*

class CredentialStoreTest {
    private fun settings(): Settings {
        val values = mutableMapOf<String, Any>()
        return Proxy.newProxyInstance(Settings::class.java.classLoader, arrayOf(Settings::class.java)) { _, method, args ->
            when (method.name) {
                "putString" -> { values[args!![0] as String] = args[1]; null }
                "getStringOrNull" -> values[args!![0]]
                "clear" -> { values.clear(); null }
                else -> error("Unexpected Settings call: ${method.name}")
            }
        } as Settings
    }

    @Test fun legacyAccountSurvivesAddingAndSwitching() {
        val backend = settings()
        backend.putString("roll_no", "OLD")
        backend.putString("password", "old-password")
        val store = CredentialStore(backend)
        assertEquals(listOf("OLD"), store.accounts())
        store.save("new", "new-password")
        assertEquals(listOf("OLD", "NEW"), store.accounts())
        assertTrue(store.switchTo("OLD"))
        assertEquals("old-password", store.password())
        assertTrue(store.switchTo("NEW"))
        assertEquals("new-password", store.password())
        assertEquals("NEW", CredentialStore(backend).rollNo())
    }

    @Test fun updateDoesNotDuplicateAndUnknownSwitchDoesNotChangeAccount() {
        val store = CredentialStore(settings())
        store.save("one", "first")
        store.save("ONE", "updated")
        assertEquals(listOf("ONE"), store.accounts())
        assertFalse(store.switchTo("unknown"))
        assertEquals("updated", store.password())
        store.clear()
        assertFalse(store.hasCredentials())
        assertTrue(store.accounts().isEmpty())
        assertFalse(store.switchTo("ONE"))
    }
}
