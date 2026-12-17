package com.cajitafamiliar.app.util;

import android.util.Patterns;

import com.google.android.material.textfield.TextInputLayout;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class ValidationUtils {

    private ValidationUtils() {
    }

    public static boolean validateRequired(TextInputLayout layout, String value, String errorMessage) {
        if (value == null || value.trim().isEmpty()) {
            if (layout != null) {
                layout.setError(errorMessage);
            }
            return false;
        }
        if (layout != null) {
            layout.setError(null);
        }
        return true;
    }

    public static boolean validateMinLength(TextInputLayout layout, String value, int minLength, String errorMessage) {
        if (value == null || value.trim().length() < minLength) {
            if (layout != null) {
                layout.setError(errorMessage);
            }
            return false;
        }
        if (layout != null) {
            layout.setError(null);
        }
        return true;
    }

    public static boolean validateEmail(TextInputLayout layout, String email, boolean required) {
        String trimmed = email == null ? "" : email.trim();
        if (trimmed.isEmpty()) {
            if (required) {
                if (layout != null) {
                    layout.setError("Ingresa tu correo electrónico");
                }
                return false;
            }
            if (layout != null) {
                layout.setError(null);
            }
            return true;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()) {
            if (layout != null) {
                layout.setError("Ingresa un correo electrónico válido");
            }
            return false;
        }
        if (layout != null) {
            layout.setError(null);
        }
        return true;
    }

    public static Double validatePositiveAmount(TextInputLayout layout, String rawValue, String emptyMsg, String invalidMsg) {
        String trimmed = rawValue == null ? "" : rawValue.trim().replace(",", ".");
        if (trimmed.isEmpty()) {
            if (layout != null) {
                layout.setError(emptyMsg);
            }
            return null;
        }
        try {
            double amount = Double.parseDouble(trimmed);
            if (amount <= 0) {
                if (layout != null) {
                    layout.setError(invalidMsg);
                }
                return null;
            }
            if (layout != null) {
                layout.setError(null);
            }
            return amount;
        } catch (NumberFormatException e) {
            if (layout != null) {
                layout.setError("Ingresa un valor numérico válido");
            }
            return null;
        }
    }

    public static boolean validatePhone(TextInputLayout layout, String phone) {
        String trimmed = phone == null ? "" : phone.trim();
        if (trimmed.isEmpty()) {
            if (layout != null) {
                layout.setError("Ingresa un número de teléfono");
            }
            return false;
        }
        String digitsOnly = trimmed.replaceAll("[^0-9]", "");
        if (digitsOnly.length() < 7) {
            if (layout != null) {
                layout.setError("El teléfono debe tener al menos 7 dígitos");
            }
            return false;
        }
        if (layout != null) {
            layout.setError(null);
        }
        return true;
    }

    public static String formatCurrency(double amount, String symbol) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setGroupingSeparator(',');
        symbols.setDecimalSeparator('.');
        DecimalFormat format = new DecimalFormat("#,##0.00", symbols);
        String prefix = (symbol == null || symbol.trim().isEmpty()) ? "$" : symbol;
        return prefix + " " + format.format(amount);
    }

    public static String getTodayIsoDate() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }
}
