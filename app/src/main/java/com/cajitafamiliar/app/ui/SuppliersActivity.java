package com.cajitafamiliar.app.ui;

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
import com.cajitafamiliar.app.adapter.SupplierAdapter;
import com.cajitafamiliar.app.data.DatabaseHelper;
import com.cajitafamiliar.app.model.Supplier;
import com.cajitafamiliar.app.util.Animation3DUtils;
import com.cajitafamiliar.app.util.ValidationUtils;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

public class SuppliersActivity extends AppCompatActivity implements SupplierAdapter.OnSupplierActionListener {

    private DatabaseHelper dbHelper;
    private SupplierAdapter adapter;

    private TextView tvSummary;
    private LinearLayout emptyState;

    private String currentQuery = "";
    private String currentRubroFilter = "Todos";

    private final String[] rubros = {"Insumos", "Empaques", "Servicios", "Transporte", "Otros"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_suppliers);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);

        Animation3DUtils.animateFloatingLogo3D(findViewById(R.id.ivHeaderSuppliers3d));

        ImageButton btnBack = findViewById(R.id.btnBack);
        tvSummary = findViewById(R.id.tvSuppliersSummary);
        TextInputEditText etSearch = findViewById(R.id.etSearchSuppliers);
        ChipGroup chipGroupFilter = findViewById(R.id.chipGroupSupplierFilter);
        RecyclerView rvSuppliers = findViewById(R.id.rvSuppliers);
        emptyState = findViewById(R.id.emptyStateSuppliers);
        ExtendedFloatingActionButton fabAdd = findViewById(R.id.fabAddSupplier);

        btnBack.setOnClickListener(v -> finish());

        adapter = new SupplierAdapter(this);
        rvSuppliers.setLayoutManager(new LinearLayoutManager(this));
        rvSuppliers.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s == null ? "" : s.toString();
                loadSuppliers();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chipSupInsumos) {
                currentRubroFilter = "Insumos";
            } else if (id == R.id.chipSupEmpaques) {
                currentRubroFilter = "Empaques";
            } else if (id == R.id.chipSupServicios) {
                currentRubroFilter = "Servicios";
            } else if (id == R.id.chipSupTransporte) {
                currentRubroFilter = "Transporte";
            } else if (id == R.id.chipSupOtros) {
                currentRubroFilter = "Otros";
            } else {
                currentRubroFilter = "Todos";
            }
            loadSuppliers();
        });

        fabAdd.setOnClickListener(v -> showSupplierDialog(null));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSuppliers();
    }

    private void loadSuppliers() {
        List<Supplier> list = dbHelper.getSuppliers(currentQuery, currentRubroFilter);
        adapter.setItems(list);
        tvSummary.setText(list.size() + " proveedores registrados" +
                ("Todos".equals(currentRubroFilter) ? "" : " • Rubro: " + currentRubroFilter));
        emptyState.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showSupplierDialog(Supplier existing) {
        View formView = LayoutInflater.from(this).inflate(R.layout.dialog_supplier, null);

        TextInputLayout tilName = formView.findViewById(R.id.tilSupplierName);
        TextInputLayout tilPhone = formView.findViewById(R.id.tilSupplierPhone);
        TextInputLayout tilEmail = formView.findViewById(R.id.tilSupplierEmail);
        TextInputLayout tilRubro = formView.findViewById(R.id.tilSupplierRubro);

        TextInputEditText etName = formView.findViewById(R.id.etSupplierName);
        TextInputEditText etPhone = formView.findViewById(R.id.etSupplierPhone);
        TextInputEditText etEmail = formView.findViewById(R.id.etSupplierEmail);
        AutoCompleteTextView actvRubro = formView.findViewById(R.id.actvSupplierRubro);
        TextInputEditText etAddress = formView.findViewById(R.id.etSupplierAddress);
        TextInputEditText etNotes = formView.findViewById(R.id.etSupplierNotes);

        actvRubro.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, rubros));
        actvRubro.setOnItemClickListener((parent, view, position, id) -> tilRubro.setError(null));

        boolean isEdit = existing != null;
        if (isEdit) {
            etName.setText(existing.getName());
            etPhone.setText(existing.getPhone());
            etEmail.setText(existing.getEmail());
            actvRubro.setText(existing.getCategoryType(), false);
            etAddress.setText(existing.getAddress());
            etNotes.setText(existing.getNotes());
        } else {
            actvRubro.setText(rubros[0], false);
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(isEdit ? "Editar Proveedor" : "Nuevo Proveedor")
                .setView(formView)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(isEdit ? R.string.btn_update : R.string.btn_save, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = etName.getText() == null ? "" : etName.getText().toString().trim();
            String phone = etPhone.getText() == null ? "" : etPhone.getText().toString().trim();
            String email = etEmail.getText() == null ? "" : etEmail.getText().toString().trim();
            String rubro = actvRubro.getText() == null ? "" : actvRubro.getText().toString().trim();
            String address = etAddress.getText() == null ? "" : etAddress.getText().toString().trim();
            String notes = etNotes.getText() == null ? "" : etNotes.getText().toString().trim();

            boolean vName = ValidationUtils.validateMinLength(tilName, name, 2, "Ingresa el nombre del proveedor");
            boolean vPhone = ValidationUtils.validatePhone(tilPhone, phone);
            boolean vEmail = ValidationUtils.validateEmail(tilEmail, email, false);
            boolean vRubro = ValidationUtils.validateRequired(tilRubro, rubro, "Selecciona un rubro");

            if (!vName || !vPhone || !vEmail || !vRubro) {
                Toast.makeText(this, "Verifica los datos del proveedor", Toast.LENGTH_SHORT).show();
                return;
            }

            Supplier supplier = isEdit ? existing : new Supplier();
            supplier.setName(name);
            supplier.setPhone(phone);
            supplier.setEmail(email);
            supplier.setCategoryType(rubro);
            supplier.setAddress(address);
            supplier.setNotes(notes);

            if (isEdit) {
                dbHelper.updateSupplier(supplier);
                Toast.makeText(this, "Proveedor actualizado", Toast.LENGTH_SHORT).show();
            } else {
                dbHelper.insertSupplier(supplier);
                Toast.makeText(this, "Proveedor registrado correctamente", Toast.LENGTH_SHORT).show();
            }
            dialog.dismiss();
            loadSuppliers();
        }));

        dialog.show();
    }

    @Override
    public void onEdit(Supplier supplier) {
        showSupplierDialog(supplier);
    }

    @Override
    public void onDelete(Supplier supplier) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Eliminar proveedor")
                .setMessage("¿Deseas eliminar al proveedor \"" + supplier.getName() + "\"?")
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    dbHelper.deleteSupplier(supplier.getId());
                    Toast.makeText(this, "Proveedor eliminado", Toast.LENGTH_SHORT).show();
                    loadSuppliers();
                })
                .show();
    }
}
