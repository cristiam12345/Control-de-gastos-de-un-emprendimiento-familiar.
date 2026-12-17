package com.cajitafamiliar.app.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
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
import com.cajitafamiliar.app.adapter.ExpenseAdapter;
import com.cajitafamiliar.app.data.DatabaseHelper;
import com.cajitafamiliar.app.data.SessionManager;
import com.cajitafamiliar.app.model.Category;
import com.cajitafamiliar.app.model.Expense;
import com.cajitafamiliar.app.model.Supplier;
import com.cajitafamiliar.app.util.Animation3DUtils;
import com.cajitafamiliar.app.util.ValidationUtils;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ExpensesActivity extends AppCompatActivity implements ExpenseAdapter.OnExpenseActionListener {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private ExpenseAdapter adapter;

    private TextView tvSummary;
    private TextInputEditText etSearch;
    private AutoCompleteTextView actvFilterCategory;
    private LinearLayout emptyState;

    private String currentQuery = "";
    private String currentStatusFilter = "Todos";
    private long currentCategoryFilterId = -1L;

    private List<Category> allCategories = new ArrayList<>();
    private List<Supplier> allSuppliers = new ArrayList<>();

    private final String[] paymentMethods = {"Efectivo", "Transferencia", "Tarjeta", "Billetera Digital"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_expenses);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        Animation3DUtils.animateFloatingLogo3D(findViewById(R.id.ivHeaderExpenses3d));

        ImageButton btnBack = findViewById(R.id.btnBack);
        tvSummary = findViewById(R.id.tvExpensesSummary);
        etSearch = findViewById(R.id.etSearchExpenses);
        actvFilterCategory = findViewById(R.id.actvFilterCategory);
        ChipGroup chipGroupStatus = findViewById(R.id.chipGroupStatusFilter);
        RecyclerView rvExpenses = findViewById(R.id.rvExpenses);
        emptyState = findViewById(R.id.emptyStateExpenses);
        ExtendedFloatingActionButton fabAdd = findViewById(R.id.fabAddExpense);

        btnBack.setOnClickListener(v -> finish());

        adapter = new ExpenseAdapter(this);
        rvExpenses.setLayoutManager(new LinearLayoutManager(this));
        rvExpenses.setAdapter(adapter);

        currentStatusFilter = sessionManager.getLastExpenseFilter();
        if ("Pagado".equalsIgnoreCase(currentStatusFilter)) {
            ((Chip) findViewById(R.id.chipFilterPaid)).setChecked(true);
        } else if ("Pendiente".equalsIgnoreCase(currentStatusFilter)) {
            ((Chip) findViewById(R.id.chipFilterPending)).setChecked(true);
        } else {
            currentStatusFilter = "Todos";
            ((Chip) findViewById(R.id.chipFilterAll)).setChecked(true);
        }

        setupCategoryFilterDropdown();

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s == null ? "" : s.toString();
                loadExpenses();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        chipGroupStatus.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chipFilterPaid) {
                currentStatusFilter = "Pagado";
            } else if (id == R.id.chipFilterPending) {
                currentStatusFilter = "Pendiente";
            } else {
                currentStatusFilter = "Todos";
            }
            sessionManager.setLastExpenseFilter(currentStatusFilter);
            loadExpenses();
        });

        fabAdd.setOnClickListener(v -> showExpenseDialog(null));
    }

    @Override
    protected void onResume() {
        super.onResume();
        setupCategoryFilterDropdown();
        loadExpenses();
    }

    private void setupCategoryFilterDropdown() {
        allCategories = dbHelper.getCategories("", "TODAS");
        allSuppliers = dbHelper.getSuppliers("", "Todos");

        List<String> catNames = new ArrayList<>();
        catNames.add("Todas");
        for (Category cat : allCategories) {
            catNames.add(cat.getName());
        }

        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, catNames);
        actvFilterCategory.setAdapter(filterAdapter);
        actvFilterCategory.setText("Todas", false);
        currentCategoryFilterId = -1L;

        actvFilterCategory.setOnItemClickListener((parent, view, position, id) -> {
            if (position == 0) {
                currentCategoryFilterId = -1L;
            } else {
                currentCategoryFilterId = allCategories.get(position - 1).getId();
            }
            loadExpenses();
        });
    }

    private void loadExpenses() {
        List<Expense> expenses = dbHelper.getExpenses(currentQuery, currentStatusFilter, currentCategoryFilterId);
        String symbol = sessionManager.getCurrencySymbol();
        adapter.setItems(expenses, symbol);

        double total = 0;
        for (Expense e : expenses) {
            total += e.getAmount();
        }
        tvSummary.setText(expenses.size() + " registros  •  Total: " + ValidationUtils.formatCurrency(total, symbol));
        emptyState.setVisibility(expenses.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showExpenseDialog(Expense existing) {
        allCategories = dbHelper.getCategories("", "TODAS");
        allSuppliers = dbHelper.getSuppliers("", "Todos");

        if (allCategories.isEmpty()) {
            Toast.makeText(this, "Primero crea al menos una categoría en el módulo de Categorías", Toast.LENGTH_LONG).show();
            return;
        }

        View formView = LayoutInflater.from(this).inflate(R.layout.dialog_expense, null);

        TextInputLayout tilTitle = formView.findViewById(R.id.tilExpenseTitle);
        TextInputLayout tilAmount = formView.findViewById(R.id.tilExpenseAmount);
        TextInputLayout tilDate = formView.findViewById(R.id.tilExpenseDate);
        TextInputLayout tilCategory = formView.findViewById(R.id.tilExpenseCategory);
        TextInputLayout tilMethod = formView.findViewById(R.id.tilExpenseMethod);

        TextInputEditText etTitle = formView.findViewById(R.id.etExpenseTitle);
        TextInputEditText etAmount = formView.findViewById(R.id.etExpenseAmount);
        TextInputEditText etDate = formView.findViewById(R.id.etExpenseDate);
        AutoCompleteTextView actvCategory = formView.findViewById(R.id.actvExpenseCategory);
        AutoCompleteTextView actvSupplier = formView.findViewById(R.id.actvExpenseSupplier);
        AutoCompleteTextView actvMethod = formView.findViewById(R.id.actvExpenseMethod);
        Chip chipPaid = formView.findViewById(R.id.chipStatusPaid);
        Chip chipPending = formView.findViewById(R.id.chipStatusPending);
        TextInputEditText etNotes = formView.findViewById(R.id.etExpenseNotes);

        // Categories dropdown
        List<String> catNames = new ArrayList<>();
        for (Category c : allCategories) {
            catNames.add(c.getName());
        }
        actvCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, catNames));

        // Suppliers dropdown
        List<String> supNames = new ArrayList<>();
        supNames.add("Sin proveedor");
        for (Supplier s : allSuppliers) {
            supNames.add(s.getName());
        }
        actvSupplier.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, supNames));

        // Payment method dropdown
        actvMethod.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, paymentMethods));

        final long[] selectedCatId = {-1L};
        final long[] selectedSupId = {-1L};

        actvCategory.setOnItemClickListener((parent, view, pos, id) -> {
            selectedCatId[0] = allCategories.get(pos).getId();
            tilCategory.setError(null);
        });

        actvSupplier.setOnItemClickListener((parent, view, pos, id) -> {
            selectedSupId[0] = pos == 0 ? -1L : allSuppliers.get(pos - 1).getId();
        });

        actvMethod.setOnItemClickListener((parent, view, pos, id) -> tilMethod.setError(null));

        etDate.setOnClickListener(v -> showDatePicker(etDate));

        boolean isEdit = existing != null;
        if (isEdit) {
            etTitle.setText(existing.getTitle());
            etAmount.setText(String.format(Locale.US, "%.2f", existing.getAmount()));
            etDate.setText(existing.getDate());
            etNotes.setText(existing.getNotes());
            actvMethod.setText(existing.getPaymentMethod(), false);

            selectedCatId[0] = existing.getCategoryId();
            if (existing.getCategoryId() > 0) {
                actvCategory.setText(existing.getCategoryName(), false);
            }
            selectedSupId[0] = existing.getSupplierId();
            actvSupplier.setText(existing.getSupplierId() > 0 ? existing.getSupplierName() : "Sin proveedor", false);

            if ("Pendiente".equalsIgnoreCase(existing.getStatus())) {
                chipPending.setChecked(true);
            } else {
                chipPaid.setChecked(true);
            }
        } else {
            etDate.setText(ValidationUtils.getTodayIsoDate());
            actvSupplier.setText("Sin proveedor", false);
            actvMethod.setText(paymentMethods[0], false);
            if (!allCategories.isEmpty()) {
                selectedCatId[0] = allCategories.get(0).getId();
                actvCategory.setText(allCategories.get(0).getName(), false);
            }
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(isEdit ? "Editar Gasto" : "Registrar Nuevo Gasto")
                .setView(formView)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(isEdit ? R.string.btn_update : R.string.btn_save, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String title = etTitle.getText() == null ? "" : etTitle.getText().toString().trim();
            String amountRaw = etAmount.getText() == null ? "" : etAmount.getText().toString().trim();
            String date = etDate.getText() == null ? "" : etDate.getText().toString().trim();
            String method = actvMethod.getText() == null ? "" : actvMethod.getText().toString().trim();
            String notes = etNotes.getText() == null ? "" : etNotes.getText().toString().trim();
            String status = chipPending.isChecked() ? "Pendiente" : "Pagado";

            boolean vTitle = ValidationUtils.validateMinLength(tilTitle, title, 3, "Ingresa un concepto válido (mín. 3 letras)");
            Double amount = ValidationUtils.validatePositiveAmount(tilAmount, amountRaw, "Ingresa el monto", "El monto debe ser mayor a 0");
            boolean vDate = ValidationUtils.validateRequired(tilDate, date, "Selecciona una fecha");
            boolean vCat = selectedCatId[0] > 0;
            if (!vCat) {
                tilCategory.setError("Selecciona una categoría");
            } else {
                tilCategory.setError(null);
            }
            boolean vMethod = ValidationUtils.validateRequired(tilMethod, method, "Selecciona un método de pago");

            if (!vTitle || amount == null || !vDate || !vCat || !vMethod) {
                Toast.makeText(this, "Por favor completa los campos obligatorios", Toast.LENGTH_SHORT).show();
                return;
            }

            Expense expense = isEdit ? existing : new Expense();
            expense.setTitle(title);
            expense.setAmount(amount);
            expense.setDate(date);
            expense.setCategoryId(selectedCatId[0]);
            expense.setSupplierId(selectedSupId[0]);
            expense.setPaymentMethod(method);
            expense.setStatus(status);
            expense.setNotes(notes);
            expense.setRecordedBy(sessionManager.getUserName());

            if (isEdit) {
                dbHelper.updateExpense(expense);
                Toast.makeText(this, "Gasto actualizado correctamente", Toast.LENGTH_SHORT).show();
            } else {
                dbHelper.insertExpense(expense);
                Toast.makeText(this, "Gasto registrado en Cajita Familiar", Toast.LENGTH_SHORT).show();
            }
            dialog.dismiss();
            loadExpenses();
        }));

        dialog.show();
    }

    private void showDatePicker(TextInputEditText target) {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog picker = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String formatted = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    target.setText(formatted);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        picker.show();
    }

    @Override
    public void onEdit(Expense expense) {
        showExpenseDialog(expense);
    }

    @Override
    public void onDelete(Expense expense) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Eliminar gasto")
                .setMessage("¿Seguro que deseas eliminar \"" + expense.getTitle() + "\"?")
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    dbHelper.deleteExpense(expense.getId());
                    Toast.makeText(this, "Gasto eliminado", Toast.LENGTH_SHORT).show();
                    loadExpenses();
                })
                .show();
    }
}
