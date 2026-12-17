package com.cajitafamiliar.app.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cajitafamiliar.app.R;
import com.cajitafamiliar.app.adapter.CategoryAdapter;
import com.cajitafamiliar.app.data.DatabaseHelper;
import com.cajitafamiliar.app.data.SessionManager;
import com.cajitafamiliar.app.model.Category;
import com.cajitafamiliar.app.util.Animation3DUtils;
import com.cajitafamiliar.app.util.ValidationUtils;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;
import java.util.Locale;

public class CategoriesActivity extends AppCompatActivity implements CategoryAdapter.OnCategoryActionListener {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private CategoryAdapter adapter;

    private TextView tvSummary;
    private LinearLayout emptyState;

    private String currentQuery = "";
    private String currentFilterMode = "TODAS";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_categories);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        Animation3DUtils.animateFloatingLogo3D(findViewById(R.id.ivHeaderCategories3d));

        ImageButton btnBack = findViewById(R.id.btnBack);
        tvSummary = findViewById(R.id.tvCategoriesSummary);
        TextInputEditText etSearch = findViewById(R.id.etSearchCategories);
        ChipGroup chipGroupFilter = findViewById(R.id.chipGroupCategoryFilter);
        RecyclerView rvCategories = findViewById(R.id.rvCategories);
        emptyState = findViewById(R.id.emptyStateCategories);
        ExtendedFloatingActionButton fabAdd = findViewById(R.id.fabAddCategory);

        btnBack.setOnClickListener(v -> finish());

        adapter = new CategoryAdapter(this);
        rvCategories.setLayoutManager(new LinearLayoutManager(this));
        rvCategories.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s == null ? "" : s.toString();
                loadCategories();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chipCatInBudget) {
                currentFilterMode = "DENTRO";
            } else if (id == R.id.chipCatExceeded) {
                currentFilterMode = "EXCEDIDAS";
            } else {
                currentFilterMode = "TODAS";
            }
            loadCategories();
        });

        fabAdd.setOnClickListener(v -> showCategoryDialog(null));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCategories();
    }

    private void loadCategories() {
        List<Category> list = dbHelper.getCategories(currentQuery, currentFilterMode);
        String symbol = sessionManager.getCurrencySymbol();
        adapter.setItems(list, symbol);

        double totalBudget = 0;
        double totalSpent = 0;
        for (Category c : list) {
            totalBudget += c.getMonthlyBudget();
            totalSpent += c.getTotalSpent();
        }
        tvSummary.setText(list.size() + " categorías  •  Presupuesto: " +
                ValidationUtils.formatCurrency(totalBudget, symbol) +
                " (Usado: " + ValidationUtils.formatCurrency(totalSpent, symbol) + ")");

        emptyState.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showCategoryDialog(Category existing) {
        View formView = LayoutInflater.from(this).inflate(R.layout.dialog_category, null);

        TextInputLayout tilName = formView.findViewById(R.id.tilCategoryName);
        TextInputLayout tilBudget = formView.findViewById(R.id.tilCategoryBudget);
        TextInputLayout tilDesc = formView.findViewById(R.id.tilCategoryDesc);

        TextInputEditText etName = formView.findViewById(R.id.etCategoryName);
        TextInputEditText etBudget = formView.findViewById(R.id.etCategoryBudget);
        TextInputEditText etDesc = formView.findViewById(R.id.etCategoryDesc);

        ChipGroup chipGroupColors = formView.findViewById(R.id.chipGroupCategoryColor);
        Chip chipTeal = formView.findViewById(R.id.chipColorTeal);
        Chip chipAmber = formView.findViewById(R.id.chipColorAmber);
        Chip chipIndigo = formView.findViewById(R.id.chipColorIndigo);
        Chip chipGreen = formView.findViewById(R.id.chipColorGreen);
        Chip chipCoral = formView.findViewById(R.id.chipColorCoral);

        boolean isEdit = existing != null;
        if (isEdit) {
            etName.setText(existing.getName());
            etBudget.setText(String.format(Locale.US, "%.2f", existing.getMonthlyBudget()));
            etDesc.setText(existing.getDescription());
            String hex = existing.getColorHex();
            if ("#F59E0B".equalsIgnoreCase(hex)) {
                chipAmber.setChecked(true);
            } else if ("#4F46E5".equalsIgnoreCase(hex)) {
                chipIndigo.setChecked(true);
            } else if ("#059669".equalsIgnoreCase(hex)) {
                chipGreen.setChecked(true);
            } else if ("#E11D48".equalsIgnoreCase(hex)) {
                chipCoral.setChecked(true);
            } else {
                chipTeal.setChecked(true);
            }
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(isEdit ? "Editar Categoría" : "Nueva Categoría")
                .setView(formView)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(isEdit ? R.string.btn_update : R.string.btn_save, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = etName.getText() == null ? "" : etName.getText().toString().trim();
            String budgetRaw = etBudget.getText() == null ? "" : etBudget.getText().toString().trim();
            String desc = etDesc.getText() == null ? "" : etDesc.getText().toString().trim();

            boolean vName = ValidationUtils.validateMinLength(tilName, name, 2, "Ingresa un nombre válido");
            Double budget = ValidationUtils.validatePositiveAmount(tilBudget, budgetRaw, "Ingresa el presupuesto", "El presupuesto debe ser mayor a 0");
            boolean vDesc = ValidationUtils.validateRequired(tilDesc, desc, "Ingresa una breve descripción");

            if (!vName || budget == null || !vDesc) {
                Toast.makeText(this, "Revisa los campos obligatorios", Toast.LENGTH_SHORT).show();
                return;
            }

            String colorHex = "#0F766E";
            int checkedId = chipGroupColors.getCheckedChipId();
            if (checkedId == R.id.chipColorAmber) {
                colorHex = "#F59E0B";
            } else if (checkedId == R.id.chipColorIndigo) {
                colorHex = "#4F46E5";
            } else if (checkedId == R.id.chipColorGreen) {
                colorHex = "#059669";
            } else if (checkedId == R.id.chipColorCoral) {
                colorHex = "#E11D48";
            }

            Category category = isEdit ? existing : new Category();
            category.setName(name);
            category.setMonthlyBudget(budget);
            category.setDescription(desc);
            category.setColorHex(colorHex);

            if (isEdit) {
                dbHelper.updateCategory(category);
                Toast.makeText(this, "Categoría actualizada", Toast.LENGTH_SHORT).show();
            } else {
                dbHelper.insertCategory(category);
                Toast.makeText(this, "Categoría creada con éxito", Toast.LENGTH_SHORT).show();
            }
            dialog.dismiss();
            loadCategories();
        }));

        dialog.show();
    }

    @Override
    public void onEdit(Category category) {
        showCategoryDialog(category);
    }

    @Override
    public void onDelete(Category category) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Eliminar categoría")
                .setMessage("¿Deseas eliminar la categoría \"" + category.getName() + "\"? Los gastos asociados se conservarán sin categoría.")
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    dbHelper.deleteCategory(category.getId());
                    Toast.makeText(this, "Categoría eliminada", Toast.LENGTH_SHORT).show();
                    loadCategories();
                })
                .show();
    }
}
