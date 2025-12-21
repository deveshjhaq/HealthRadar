package com.healthradar.app.util

import org.junit.Before
import org.junit.Test

class InputSanitizerTest {

    private lateinit var inputSanitizer: InputSanitizer

    @Before
    fun setup() {
        inputSanitizer = InputSanitizer()
    }

    @Test
    fun `sanitizeText should remove dangerous characters`() {
        val input = "Hello\u0000World"
        val result = inputSanitizer.sanitizeText(input)
        assert(!result.contains("\u0000"))
    }

    @Test
    fun `sanitizeHtml should escape HTML characters`() {
        val input = "<script>alert('xss')</script>"
        val result = inputSanitizer.sanitizeHtml(input)
        assert(!result.contains("<"))
        assert(!result.contains(">"))
        assert(result.contains("&lt;"))
        assert(result.contains("&gt;"))
    }

    @Test
    fun `sanitizeEmail should lowercase and trim email`() {
        val input = "  TEST@EXAMPLE.COM  "
        val result = inputSanitizer.sanitizeEmail(input)
        assert(result == "test@example.com")
    }

    @Test
    fun `sanitizePhoneNumber should remove spaces and special chars`() {
        val input = "+91 98765 43210"
        val result = inputSanitizer.sanitizePhoneNumber(input)
        assert(result == "+919876543210")
    }

    @Test
    fun `sanitizeName should remove leading and trailing special chars`() {
        val input = "  John Doe  "
        val result = inputSanitizer.sanitizeName(input)
        assert(result == "John Doe")
    }

    @Test
    fun `sanitizeSearchQuery should remove dangerous characters`() {
        val input = "search<script>alert('xss')</script>"
        val result = inputSanitizer.sanitizeSearchQuery(input)
        assert(!result.contains("<"))
        assert(!result.contains(">"))
    }

    @Test
    fun `sanitizeFileName should remove invalid file name characters`() {
        val input = "my<file>name.txt"
        val result = inputSanitizer.sanitizeFileName(input)
        assert(!result.contains("<"))
        assert(!result.contains(">"))
    }

    @Test
    fun `sanitizeNumeric should only keep numeric characters`() {
        val input = "123abc456"
        val result = inputSanitizer.sanitizeNumeric(input, allowDecimal = false, allowNegative = false)
        assert(result == "123456")
    }

    @Test
    fun `containsSuspiciousPatterns should detect SQL injection attempts`() {
        val input = "'; DROP TABLE users; --"
        val result = inputSanitizer.containsSuspiciousPatterns(input)
        assert(result)
    }

    @Test
    fun `containsSuspiciousPatterns should detect XSS attempts`() {
        val input = "<script>alert('xss')</script>"
        val result = inputSanitizer.containsSuspiciousPatterns(input)
        assert(result)
    }

    @Test
    fun `sanitizeUrl should reject dangerous protocols`() {
        val input = "javascript:alert('xss')"
        val result = inputSanitizer.sanitizeUrl(input)
        assert(result.isEmpty())
    }

    @Test
    fun `sanitizeUrl should accept valid HTTP URLs`() {
        val input = "https://example.com"
        val result = inputSanitizer.sanitizeUrl(input)
        assert(result.isNotEmpty())
    }
}