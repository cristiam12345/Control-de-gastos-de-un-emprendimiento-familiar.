package com.cajitafamiliar.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.cajitafamiliar.app.data.DatabaseHelper;
import com.cajitafamiliar.app.data.SessionManager;
import com.cajitafamiliar.app.ui.CategoriesActivity;
import com.cajitafamiliar.app.ui.ExpensesActivity;
import com.cajitafamiliar.app.ui.LoginActivity;
import com.cajitafamiliar.app.ui.SuppliersActivity;
import com.cajitafamiliar.app.util.Animation3DUtils;
import com.cajitafamiliar.app.util.ValidationUtils;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    private TextView tvHeaderBusiness;
    private TextView tvHeaderGreeting;
    private TextView tvTotalSpent;
    private TextView tvTotalPending;
    private TextView tvBudgetProgressLabel;
    private TextView tvBudgetPercent;
    private LinearProgressIndicator progressBudget;
    private TextView tvCountExpenses;
    private TextView tvCountCategories;
    private TextView tvCountSuppliers;
    private Chip chipCurrency;

    private final String[] currencies = {"$", "S/", "COP", "MX$", "€"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        tvHeaderBusiness = findViewById(R.id.tvHeaderBusiness);
        tvHeaderGreeting = findViewById(R.id.tvHeaderGreeting);
        tvTotalSpent = findViewById(R.id.tvTotalSpent);
        tvTotalPending = findViewById(R.id.tvTotalPending);
        tvBudgetProgressLabel = findViewById(R.id.tvBudgetProgressLabel);
        tvBudgetPercent = findViewById(R.id.tvBudgetPercent);
        progressBudget = findViewById(R.id.progressBudget);
        tvCountExpenses = findViewById(R.id.tvCountExpenses);
        tvCountCategories = findViewById(R.id.tvCountCategories);
        tvCountSuppliers = findViewById(R.id.tvCountSuppliers);
        chipCurrency = findViewById(R.id.chipCurrency);

        ImageButton btnLogout = findViewById(R.id.btnLogout);
        MaterialCardView cardKpi = findViewById(R.id.cardKpiSummary);
        MaterialCardView cardExpenses = findViewById(R.id.cardModuleExpenses);
        MaterialCardView cardCategories = findViewById(R.id.cardModuleCategories);
        MaterialCardView cardSuppliers = findViewById(R.id.cardModuleSuppliers);

        Animation3DUtils.animateFloatingLogo3D(findViewById(R.id.ivMainLogo));
        Animation3DUtils.animateEntrance3D(cardKpi, 40);
        Animation3DUtils.animateEntrance3D(cardExpenses, 110);
        Animation3DUtils.animateEntrance3D(cardCategories, 180);
        Animation3DUtils.animateEntrance3D(cardSuppliers, 250);

        tvHeaderBusiness.setText(sessionManager.getBusinessName());
        tvHeaderGreeting.setText(getString(R.string.dashboard_greeting, sessionManager.getUserName()));

        chipCurrency.setOnClickListener(v -> showCurrencyPicker());
        btnLogout.setOnClickListener(v -> confirmLogout());

        cardExpenses.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ExpensesActivity.class)));

        cardCategories.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CategoriesActivity.class)));

        cardSuppliers.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, SuppliersActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboard();
    }

    private void refreshDashboard() {
        String symbol = sessionManager.getCurrencySymbol();
        chipCurrency.setText(symbol);

        double totalSpent = dbHelper.getTotalExpenses();
        double totalPending = dbHelper.getTotalPendingExpenses();
        double totalBudget = dbHelper.getTotalMonthlyBudget();

        tvTotalSpent.setText(ValidationUtils.formatCurrency(totalSpent, symbol));
        tvTotalPending.setText(ValidationUtils.formatCurrency(totalPending, symbol));

        int percent = 0;
        if (totalBudget > 0) {
            percent = (int) Math.round((totalSpent / totalBudget) * 100.0);
        }
        tvBudgetProgressLabel.setText(
                "Presupuesto mensual: " + ValidationUtils.formatCurrency(totalBudget, symbol));
        tvBudgetPercent.setText(percent + "% usado");

        progressBudget.setMax(100);
        progressBudget.setProgress(Math.min(percent, 100));

        if (totalBudget > 0 && totalSpent > totalBudget) {
            int coral = ContextCompat.getColor(this, R.color.brand_coral);
            progressBudget.setIndicatorColor(coral);
            tvBudgetPercent.setTextColor(coral);
        } else {
            int primary = ContextCompat.getColor(this, R.color.brand_primary);
            progressBudget.setIndicatorColor(primary);
            tvBudgetPercent.setTextColor(ContextCompat.getColor(this, R.color.brand_primary_dark));
        }

        tvCountExpenses.setText(String.valueOf(dbHelper.getExpensesCount()));
        tvCountCategories.setText(String.valueOf(dbHelper.getCategoriesCount()));
        tvCountSuppliers.setText(String.valueOf(dbHelper.getSuppliersCount()));
    }

    private void showCurrencyPicker() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Moneda del emprendimiento")
                .setItems(currencies, (dialog, which) -> {
                    String selected = currencies[which];
                    sessionManager.setCurrencySymbol(selected);
                    refreshDashboard();
                    Toast.makeText(this, "Moneda actualizada a " + selected, Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.logout_title)
                .setMessage(R.string.logout_confirm_msg)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_yes, (dialog, which) -> {
                    sessionManager.clearSession();
                    Toast.makeText(this, "Sesión cerrada correctamente", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .show();
    }
}
