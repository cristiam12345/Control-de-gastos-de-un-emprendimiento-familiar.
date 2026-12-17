package com.cajitafamiliar.app;

import com.cajitafamiliar.app.util.ValidationUtils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ValidationUtilsTest {

    @Test
    public void validateRequired_rejectsBlankAndAcceptsText() {
        assertFalse(ValidationUtils.validateRequired(null, "", "Required"));
        assertFalse(ValidationUtils.validateRequired(null, "   ", "Required"));
        assertTrue(ValidationUtils.validateRequired(null, "Harina", "Required"));
    }

    @Test
    public void validatePositiveAmount_parsesValidAndRejectsInvalid() {
        assertNull(ValidationUtils.validatePositiveAmount(null, "", "Empty", "Invalid"));
        assertNull(ValidationUtils.validatePositiveAmount(null, "0", "Empty", "Invalid"));
        assertNull(ValidationUtils.validatePositiveAmount(null, "-15.5", "Empty", "Invalid"));
        assertNull(ValidationUtils.validatePositiveAmount(null, "abc", "Empty", "Invalid"));

        Double valid = ValidationUtils.validatePositiveAmount(null, "42,50", "Empty", "Invalid");
        assertNotNull(valid);
        assertEquals(42.50, valid, 0.001);
    }

    @Test
    public void validatePhone_checksMinimumDigits() {
        assertFalse(ValidationUtils.validatePhone(null, ""));
        assertFalse(ValidationUtils.validatePhone(null, "12345"));
        assertTrue(ValidationUtils.validatePhone(null, "987-654-321"));
    }

    @Test
    public void formatCurrency_formatsWithSymbol() {
        assertEquals("$ 1,250.50", ValidationUtils.formatCurrency(1250.5, "$"));
        assertEquals("S/ 85.00", ValidationUtils.formatCurrency(85.0, "S/"));
    }
}
