package com.cajitafamiliar.app.data;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "cajita_familiar_prefs";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_REMEMBER_SESSION = "remember_session";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_BUSINESS_NAME = "business_name";
    private static final String KEY_LAST_EXPENSE_FILTER = "last_expense_filter";
    private static final String KEY_CURRENCY_SYMBOL = "currency_symbol";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(long userId, String userName, String email, String businessName, boolean rememberSession) {
        prefs.edit()
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putBoolean(KEY_REMEMBER_SESSION, rememberSession)
                .putLong(KEY_USER_ID, userId)
                .putString(KEY_USER_NAME, userName)
                .putString(KEY_USER_EMAIL, email)
                .putString(KEY_BUSINESS_NAME, businessName)
                .apply();
    }

    public void clearSession() {
        prefs.edit()
                .putBoolean(KEY_IS_LOGGED_IN, false)
                .putBoolean(KEY_REMEMBER_SESSION, false)
                .remove(KEY_USER_ID)
                .remove(KEY_USER_NAME)
                .remove(KEY_USER_EMAIL)
                .remove(KEY_BUSINESS_NAME)
                .apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public boolean shouldRememberSession() {
        return prefs.getBoolean(KEY_REMEMBER_SESSION, false);
    }

    public long getUserId() {
        return prefs.getLong(KEY_USER_ID, -1L);
    }

    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, "Emprendedor");
    }

    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, "");
    }

    public String getBusinessName() {
        return prefs.getString(KEY_BUSINESS_NAME, "Mi Emprendimiento Familiar");
    }

    public void setLastExpenseFilter(String filter) {
        prefs.edit().putString(KEY_LAST_EXPENSE_FILTER, filter).apply();
    }

    public String getLastExpenseFilter() {
        return prefs.getString(KEY_LAST_EXPENSE_FILTER, "Todos");
    }

    public void setCurrencySymbol(String symbol) {
        prefs.edit().putString(KEY_CURRENCY_SYMBOL, symbol).apply();
    }

    public String getCurrencySymbol() {
        return prefs.getString(KEY_CURRENCY_SYMBOL, "$");
    }
}
