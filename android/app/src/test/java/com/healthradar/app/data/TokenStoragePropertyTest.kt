package com.healthradar.app.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.healthradar.app.data.local.TokenStorage
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.string
import io.kotest.property.arbitrary.stringPattern
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Feature: healthradar-android-app, Property 4: Token storage on authentication
 * Validates: Requirements 1.7
 * 
 * Property-based tests for secure token storage functionality.
 * Tests that JWT tokens are properly stored and retrieved from secure storage.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], manifest = Config.NONE)
class TokenStoragePropertyTest {

    private lateinit var tokenStorage: TokenStorage
    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        tokenStorage = TokenStorage(context)
        tokenStorage.clearToken() // Clean state before each test
    }

    @After
    fun tearDown() {
        tokenStorage.clearToken() // Clean up after each test
    }

    @Test
    fun `Property 4 Token storage on authentication - any valid token should be stored and retrieved`() = runBlocking {
        checkAll(100, Arb.stringPattern("[a-zA-Z0-9._-]{20,500}")) { token ->
            // Store token
            tokenStorage.saveToken(token)
            
            // Retrieve token
            val retrievedToken = tokenStorage.getToken()
            
            // Token should be stored and retrieved correctly
            retrievedToken shouldBe token
            tokenStorage.hasToken() shouldBe true
            
            // Clean up for next iteration
            tokenStorage.clearToken()
        }
    }

    @Test
    fun `Property 4 Token storage - storing empty string should still be retrievable`() {
        val emptyToken = ""
        tokenStorage.saveToken(emptyToken)
        
        val retrievedToken = tokenStorage.getToken()
        retrievedToken shouldBe emptyToken
        tokenStorage.hasToken() shouldBe true
    }

    @Test
    fun `Property 4 Token storage - storing new token should overwrite previous token`() = runBlocking {
        checkAll(100, 
            Arb.stringPattern("[a-zA-Z0-9._-]{20,100}"),
            Arb.stringPattern("[a-zA-Z0-9._-]{20,100}")
        ) { token1, token2 ->
            // Store first token
            tokenStorage.saveToken(token1)
            val retrieved1 = tokenStorage.getToken()
            retrieved1 shouldBe token1
            
            // Store second token (should overwrite)
            tokenStorage.saveToken(token2)
            val retrieved2 = tokenStorage.getToken()
            retrieved2 shouldBe token2
            retrieved2 shouldNotBe token1
        }
    }

    @Test
    fun `Property 4 Token storage - JWT format tokens should be stored correctly`() = runBlocking {
        // Generate JWT-like tokens (header.payload.signature)
        checkAll(100,
            Arb.stringPattern("[a-zA-Z0-9_-]{10,50}"),
            Arb.stringPattern("[a-zA-Z0-9_-]{10,100}"),
            Arb.stringPattern("[a-zA-Z0-9_-]{10,50}")
        ) { header, payload, signature ->
            val jwtToken = "$header.$payload.$signature"
            
            tokenStorage.saveToken(jwtToken)
            val retrieved = tokenStorage.getToken()
            
            retrieved shouldBe jwtToken
            // Verify JWT structure is preserved
            val parts = retrieved?.split(".")
            parts?.size shouldBe 3
            parts?.get(0) shouldBe header
            parts?.get(1) shouldBe payload
            parts?.get(2) shouldBe signature
            
            // Clean up for next iteration
            tokenStorage.clearToken()
        }
    }

    @Test
    fun `Property 4 Token storage - hasToken should return true when token exists`() = runBlocking {
        checkAll(100, Arb.string(1..200)) { token ->
            tokenStorage.saveToken(token)
            tokenStorage.hasToken() shouldBe true
            tokenStorage.clearToken()
        }
    }

    @Test
    fun `Property 4 Token storage - hasToken should return false when no token exists`() {
        tokenStorage.clearToken()
        tokenStorage.hasToken() shouldBe false
        tokenStorage.getToken() shouldBe null
    }

    @Test
    fun `Property 5 Token removal on logout - clearing token should remove it completely`() = runBlocking {
        checkAll(100, Arb.stringPattern("[a-zA-Z0-9._-]{20,200}")) { token ->
            // Store token
            tokenStorage.saveToken(token)
            tokenStorage.hasToken() shouldBe true
            
            // Clear token
            tokenStorage.clearToken()
            
            // Token should be removed
            tokenStorage.getToken() shouldBe null
            tokenStorage.hasToken() shouldBe false
        }
    }

    @Test
    fun `Property 5 Token removal - clearing non-existent token should not cause errors`() {
        tokenStorage.clearToken()
        tokenStorage.getToken() shouldBe null
        tokenStorage.hasToken() shouldBe false
        
        // Clearing again should not cause issues
        tokenStorage.clearToken()
        tokenStorage.getToken() shouldBe null
        tokenStorage.hasToken() shouldBe false
    }

    @Test
    fun `Property 5 Token removal - after clearing, new token can be stored`() = runBlocking {
        checkAll(100,
            Arb.stringPattern("[a-zA-Z0-9._-]{20,100}"),
            Arb.stringPattern("[a-zA-Z0-9._-]{20,100}")
        ) { token1, token2 ->
            // Store and clear first token
            tokenStorage.saveToken(token1)
            tokenStorage.clearToken()
            tokenStorage.getToken() shouldBe null
            
            // Store second token
            tokenStorage.saveToken(token2)
            val retrieved = tokenStorage.getToken()
            
            retrieved shouldBe token2
            retrieved shouldNotBe token1
            tokenStorage.hasToken() shouldBe true
            
            // Clean up for next iteration
            tokenStorage.clearToken()
        }
    }

    @Test
    fun `Property 4 and 5 Round-trip property - store and clear cycle`() = runBlocking {
        checkAll(100, Arb.stringPattern("[a-zA-Z0-9._-]{20,200}")) { token ->
            // Store token
            tokenStorage.saveToken(token)
            tokenStorage.getToken() shouldBe token
            tokenStorage.hasToken() shouldBe true
            
            // Clean up for next iteration
            tokenStorage.clearToken()
        }
    }
}
