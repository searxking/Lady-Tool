package com.example

import com.example.core.crypto.DiaryCryptoManager
import com.example.core.crypto.InMemoryTestKeyProvider
import com.example.core.i18n.StringsEn
import com.example.core.i18n.StringsUr
import com.example.ui.screens.calculateHabitStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate

class ExampleUnitTest {

    @Test
    fun `aes gcm diary encryption roundtrip and randomized iv`() {
        val crypto = DiaryCryptoManager(InMemoryTestKeyProvider())
        val plaintext = "Today I organized my morning routine and saved for my goals."
        val enc1 = crypto.encrypt(plaintext)
        val enc2 = crypto.encrypt(plaintext)

        assertNotEquals(plaintext, enc1)
        assertNotEquals("Randomized IV must produce distinct ciphertexts", enc1, enc2)
        assertEquals(plaintext, crypto.decrypt(enc1))
        assertEquals(plaintext, crypto.decrypt(enc2))
    }

    @Test
    fun `pbkdf2 pin hashing never stores plaintext and verifies accurately`() {
        val crypto = DiaryCryptoManager(InMemoryTestKeyProvider())
        val pin = "4829"
        val salt = crypto.generateSalt()
        val hash = crypto.hashPin(pin, salt)

        assertFalse(hash.contains(pin))
        assertTrue(crypto.verifyPin(pin, salt, hash))
        assertFalse(crypto.verifyPin("0000", salt, hash))
    }

    @Test
    fun `bilingual english and urdu translations are complete`() {
        assertEquals("PINKORA", StringsEn.appName)
        assertEquals("پنکورا", StringsUr.appName)
        assertEquals(7, StringsEn.dayNamesShort.size)
        assertEquals(7, StringsUr.dayNamesShort.size)
        assertTrue(StringsUr.featBudget.isNotBlank())
        assertTrue(StringsUr.featShopping.isNotBlank())
        assertTrue(StringsUr.featSkincare.isNotBlank())
        assertTrue(StringsUr.featHabits.isNotBlank())
        assertTrue(StringsUr.featRecipes.isNotBlank())
        assertTrue(StringsUr.featDiary.isNotBlank())
        assertTrue(StringsUr.featFashion.isNotBlank())
        assertTrue(StringsUr.featWellness.isNotBlank())
        assertTrue(StringsUr.privacyGuaranteeBody.isNotBlank())
    }

    @Test
    fun `habit streak and weekly monthly progress math`() {
        val today = LocalDate.of(2026, 12, 15)
        val completed = setOf(
            today,
            today.minusDays(1),
            today.minusDays(2),
            today.minusDays(5),
            today.minusDays(6)
        )
        val stats = calculateHabitStats(completed, today)
        assertEquals(3, stats.currentStreak)
        assertEquals(3, stats.bestStreak)
        assertEquals(71, stats.weeklyPercent)
        assertEquals(17, stats.monthlyPercent)
    }

    @Test
    fun `source manifest declares zero android permissions`() {
        val manifestFile = File("src/main/AndroidManifest.xml").let {
            if (it.exists()) it else File("app/src/main/AndroidManifest.xml")
        }
        assertTrue("Manifest file must exist", manifestFile.exists())
        val xml = manifestFile.readText()
        assertFalse("Manifest must not declare uses-permission", xml.contains("<uses-permission"))
        assertTrue("Manifest must disable cloud backup", xml.contains("android:allowBackup=\"false\""))
        assertTrue("Manifest must enable RTL", xml.contains("android:supportsRtl=\"true\""))
    }
}
