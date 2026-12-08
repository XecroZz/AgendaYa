package com.itq.agendaya;

import com.itq.agendaya.model.Usuario;
import com.itq.agendaya.util.AuthValidator;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AuthValidatorTest {

    @Test
    public void testValidEmailFormats() {
        assertTrue(AuthValidator.isValidEmail("cliente@agendaya.com"));
        assertTrue(AuthValidator.isValidEmail("negocio@agendaya.com"));
        assertTrue(AuthValidator.isValidEmail("test.user+sub@domain.co.uk"));
    }

    @Test
    public void testInvalidEmailFormats() {
        assertFalse(AuthValidator.isValidEmail("invalid-email"));
        assertFalse(AuthValidator.isValidEmail("user@"));
        assertFalse(AuthValidator.isValidEmail("@domain.com"));
        assertFalse(AuthValidator.isValidEmail(""));
        assertFalse(AuthValidator.isValidEmail(null));
    }

    @Test
    public void testPasswordLengthValidation() {
        assertTrue(AuthValidator.isValidPassword("123456"));
        assertTrue(AuthValidator.isValidPassword("AgendaYa123!"));
        assertFalse(AuthValidator.isValidPassword("12345"));
        assertFalse(AuthValidator.isValidPassword(""));
        assertFalse(AuthValidator.isValidPassword(null));
    }

    @Test
    public void testNameValidation() {
        assertTrue(AuthValidator.isValidName("Juan Pérez"));
        assertTrue(AuthValidator.isValidName("   María   "));
        assertFalse(AuthValidator.isValidName(""));
        assertFalse(AuthValidator.isValidName("   "));
        assertFalse(AuthValidator.isValidName(null));
    }

    @Test
    public void testRoleConstants() {
        assertEquals("CLIENTE", Usuario.ROL_CLIENTE);
        assertEquals("NEGOCIO", Usuario.ROL_NEGOCIO);
    }
}
