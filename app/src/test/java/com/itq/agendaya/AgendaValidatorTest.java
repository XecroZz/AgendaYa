package com.itq.agendaya;

import com.itq.agendaya.util.AgendaValidator;

import org.junit.Test;

import java.util.Calendar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AgendaValidatorTest {

    @Test
    public void testBuildSlotKey() {
        String slotKey = AgendaValidator.buildSlotKey("serv_123", "2025-05-10", "10:00");
        assertEquals("serv_123_2025-05-10_10:00", slotKey);
    }

    @Test
    public void testBuildSlotKeyWithNulls() {
        assertEquals("", AgendaValidator.buildSlotKey(null, "2025-05-10", "10:00"));
        assertEquals("", AgendaValidator.buildSlotKey("serv_123", null, "10:00"));
        assertEquals("", AgendaValidator.buildSlotKey("serv_123", "2025-05-10", null));
    }

    @Test
    public void testFormatPrecio() {
        String formatted = AgendaValidator.formatPrecio(250.0);
        assertTrue(formatted.contains("250"));
    }

    @Test
    public void testIsValidFutureDate() {
        long now = System.currentTimeMillis();
        assertTrue(AgendaValidator.isValidFutureDate(now));

        Calendar tomorrow = Calendar.getInstance();
        tomorrow.add(Calendar.DAY_OF_YEAR, 1);
        assertTrue(AgendaValidator.isValidFutureDate(tomorrow.getTimeInMillis()));

        Calendar yesterday = Calendar.getInstance();
        yesterday.add(Calendar.DAY_OF_YEAR, -2);
        assertFalse(AgendaValidator.isValidFutureDate(yesterday.getTimeInMillis()));
    }
}
