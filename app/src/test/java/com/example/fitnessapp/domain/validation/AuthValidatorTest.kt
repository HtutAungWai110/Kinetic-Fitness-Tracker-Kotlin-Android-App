package com.example.fitnessapp.domain.validation

import com.example.fitnessapp.domain.model.FieldError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthValidatorTest {

    @Test
    fun `validateName rejects blank name`() {
        assertEquals(FieldError.Required, AuthValidator.validateName("  "))
    }

    @Test
    fun `validateEmail rejects invalid address`() {
        assertEquals(FieldError.InvalidEmail, AuthValidator.validateEmail("not-an-email"))
    }

    @Test
    fun `validateEmail accepts normal address`() {
        assertNull(AuthValidator.validateEmail("maya.lin@kinetic.run"))
    }

    @Test
    fun `validateNewPassword enforces strength rules`() {
        assertEquals(FieldError.Required, AuthValidator.validateNewPassword(""))
        assertEquals(FieldError.PasswordTooShort, AuthValidator.validateNewPassword("Aa1"))
        assertEquals(FieldError.PasswordNeedsMixedCase, AuthValidator.validateNewPassword("lowercase1"))
        assertEquals(FieldError.PasswordNeedsNumber, AuthValidator.validateNewPassword("Password"))
        assertNull(AuthValidator.validateNewPassword("Password123"))
    }

    @Test
    fun `validateExistingPassword only requires a value`() {
        assertEquals(FieldError.Required, AuthValidator.validateExistingPassword(""))
        assertNull(AuthValidator.validateExistingPassword("weak"))
    }

    @Test
    fun `validatePasswordConfirmation requires match`() {
        assertEquals(FieldError.Required, AuthValidator.validatePasswordConfirmation("Password123", ""))
        assertEquals(
            FieldError.PasswordsDoNotMatch,
            AuthValidator.validatePasswordConfirmation("Password123", "Password124"),
        )
        assertNull(AuthValidator.validatePasswordConfirmation("Password123", "Password123"))
    }
}
