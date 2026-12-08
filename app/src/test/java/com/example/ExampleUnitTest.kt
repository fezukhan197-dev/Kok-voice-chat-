package com.example

import com.example.data.local.GreedyBetHistoryEntity
import com.example.data.local.RoomEntity
import com.example.data.local.UserEntity
import com.example.data.repository.KokRepository
import com.example.ui.screens.kokGiftCatalog
import com.example.ui.screens.kokGreedyGames
import com.example.ui.screens.kokWalletPackages
import com.example.util.SecurityHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun passwordHashingAndVerificationWorks() {
        val salt = SecurityHelper.generateSalt()
        val hash = SecurityHelper.hashPassword("1234", salt)
        assertTrue(SecurityHelper.verifyPassword("1234", salt, hash))
        assertFalse(SecurityHelper.verifyPassword("wrong", salt, hash))
    }

    @Test
    fun uniqueIdAndRoomIdFormatting() {
        val uid = SecurityHelper.generateUniqueUserId()
        val rid = SecurityHelper.generateRoomId()
        assertEquals(8, uid.length)
        assertTrue(uid.all { it.isDigit() })
        assertTrue(rid.startsWith("RM-"))
    }

    @Test
    fun welcomeCoinsGiftPricesMonkeyFallAndWalletPackagesMatchSpec() {
        assertEquals(5_000_000L, UserEntity.WELCOME_BONUS_COINS)
        assertEquals("5M", KokRepository.formatMillions(UserEntity.WELCOME_BONUS_COINS))
        assertEquals(100_000_000_000L, UserEntity.OWNER_INITIAL_COINS)
        assertEquals("100B", KokRepository.formatMillions(UserEntity.OWNER_INITIAL_COINS))
        assertEquals("500T", KokRepository.formatMillions(500_000_000_000_000L))
        assertEquals("1T", KokRepository.formatMillions(1_000_000_000_000L))
        assertEquals("1.5T", KokRepository.formatMillions(1_500_000_000_000L))
        assertEquals("1Q", KokRepository.formatMillions(1_000_000_000_000_000L))
        assertEquals("1B", KokRepository.formatMillions(1_000_000_000L))
        assertEquals("150K", KokRepository.formatMillions(150_000L))
        assertEquals("5M", KokRepository.formatMillions(5_000_000L))
        assertEquals("30M", KokRepository.formatMillions(30_000_000L))

        assertEquals(
            listOf(30_000_000L, 60_000_000L, 120_000_000L, 250_000_000L, 600_000_000L),
            RoomEntity.ROCKET_MILESTONES
        )
        assertTrue(kokGiftCatalog.size >= 12)

        assertEquals(4, kokGreedyGames.size)
        assertTrue(kokGreedyGames.all { it.options.size == 8 })
        assertEquals(
            listOf("Greedy Pro", "Lucky fruit", "Lucky Pro", "Dragon Chest"),
            kokGreedyGames.map { it.title }
        )
        val greedyPro = kokGreedyGames.first { it.title == "Greedy Pro" }
        assertEquals(listOf(5, 5, 5, 5, 10, 15, 25, 45), greedyPro.options.map { it.multiplier })
        val luckyFruit = kokGreedyGames.first { it.title == "Lucky fruit" }
        assertEquals(listOf(5, 5, 5, 5, 10, 15, 25, 45), luckyFruit.options.map { it.multiplier })
        val luckyPro = kokGreedyGames.first { it.title == "Lucky Pro" }
        assertEquals(listOf(5, 5, 5, 5, 10, 15, 25, 45), luckyPro.options.map { it.multiplier })
        val dragonChest = kokGreedyGames.first { it.title == "Dragon Chest" }
        assertEquals(listOf(5, 35, 25, 5, 15, 5, 5, 10), dragonChest.options.map { it.multiplier })

        assertEquals(10_000L, GreedyBetHistoryEntity.MIN_BET_COINS)
        assertEquals(40_000_000L, GreedyBetHistoryEntity.MAX_BET_COINS)
        assertEquals("40M", KokRepository.formatMillions(GreedyBetHistoryEntity.MAX_BET_COINS))

        assertEquals(100, kokWalletPackages.first().priceInr)
        assertEquals(3_000_000L, kokWalletPackages.first().coins)
        assertEquals(1000, kokWalletPackages.last().priceInr)
        assertEquals(30_000_000L, kokWalletPackages.last().coins)

        // Conversation ID symmetry & Greedy games unique IDs / formatting edge cases
        assertEquals(
            SecurityHelper.conversationIdFor("12345678", "87654321"),
            SecurityHelper.conversationIdFor("87654321", "12345678")
        )
        assertEquals("0", KokRepository.formatMillions(0L))
        assertEquals(kokGreedyGames.size, kokGreedyGames.map { it.id }.toSet().size)
        assertEquals(kokGreedyGames.size, kokGreedyGames.map { it.title }.toSet().size)
        assertEquals("10K", com.example.ui.screens.formatStakeCompact(10_000L))
        assertEquals("150K", com.example.ui.screens.formatStakeCompact(150_000L))
        assertEquals("4 Cr (40M)", com.example.ui.screens.formatStakeCompact(40_000_000L))
        assertEquals("50T", com.example.ui.screens.formatStakeCompact(50_000_000_000_000L))
    }

    @Test
    fun masterAdminGateMatchesOnlyOwnerEmail() {
        val owner = UserEntity(
            userId = "10000001",
            email = "fezukhan197@gmail.com",
            username = "Owner",
            passwordHash = "hash",
            passwordSalt = "salt"
        )
        val ownerUpperCase = owner.copy(email = "  FEZUKHAN197@GMAIL.COM  ")
        val regularUser = UserEntity(
            userId = "10000002",
            email = "someoneelse@gmail.com",
            username = "Guest",
            passwordHash = "hash",
            passwordSalt = "salt"
        )
        val blankEmailUser = UserEntity(
            userId = "10000003",
            email = "",
            username = "Blank",
            passwordHash = "hash",
            passwordSalt = "salt"
        )

        assertTrue(owner.isMasterAdmin())
        assertTrue(ownerUpperCase.isMasterAdmin())
        assertFalse(regularUser.isMasterAdmin())
        assertFalse(blankEmailUser.isMasterAdmin())

        val fbSpoof = owner.copy(authProvider = UserEntity.PROVIDER_FACEBOOK)
        val phoneSpoof = owner.copy(authProvider = UserEntity.PROVIDER_PHONE)
        assertFalse(fbSpoof.isMasterAdmin())
        assertFalse(phoneSpoof.isMasterAdmin())
        assertEquals("Google ID", owner.authProviderLabel())
        assertEquals("Facebook ID", fbSpoof.authProviderLabel())
        assertEquals("Phone ID", phoneSpoof.authProviderLabel())
    }

    @Test
    fun phoneNormalizationAndOtpGenerationWork() {
        assertEquals("+919876543210", SecurityHelper.normalizePhoneNumber("+91", "98765 43210"))
        assertEquals("+14155551234", SecurityHelper.normalizePhoneNumber("1", "415-555-1234"))
        assertEquals(null, SecurityHelper.normalizePhoneNumber("+91", "12345"))
        assertEquals(null, SecurityHelper.normalizePhoneNumber("", "9876543210"))

        val otp = SecurityHelper.generateSixDigitOtp()
        assertEquals(6, otp.length)
        assertTrue(otp.all { it.isDigit() })
        assertTrue(otp.toInt() in 100_000..999_999)
    }
}
