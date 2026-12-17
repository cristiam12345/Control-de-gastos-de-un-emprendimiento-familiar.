package com.cajitafamiliar.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.cajitafamiliar.app.MainActivity;
import com.cajitafamiliar.app.R;
import com.cajitafamiliar.app.data.DatabaseHelper;
import com.cajitafamiliar.app.data.SessionManager;
import com.cajitafamiliar.app.model.User;
import com.cajitafamiliar.app.util.Animation3DUtils;
import com.cajitafamiliar.app.util.ValidationUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilName;
    private TextInputLayout tilBusiness;
    private TextInputLayout tilEmail;
    private TextInputLayout tilPassword;
    private TextInputLayout tilConfirmPassword;

    private TextInputEditText etName;
    private TextInputEditText etBusiness;
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private TextInputEditText etConfirmPassword;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        Animation3DUtils.animateFloatingLogo3D(findViewById(R.id.ivRegister3d));
        Animation3DUtils.animateEntrance3D(findViewById(R.id.cardRegisterForm), 70);

        tilName = findViewById(R.id.tilRegName);
        tilBusiness = findViewById(R.id.tilRegBusiness);
        tilEmail = findViewById(R.id.tilRegEmail);
        tilPassword = findViewById(R.id.tilRegPassword);
        tilConfirmPassword = findViewById(R.id.tilRegConfirmPassword);

        etName = findViewById(R.id.etRegName);
        etBusiness = findViewById(R.id.etRegBusiness);
        etEmail = findViewById(R.id.etRegEmail);
        etPassword = findViewById(R.id.etRegPassword);
        etConfirmPassword = findViewById(R.id.etRegConfirmPassword);

        ImageButton btnBack = findViewById(R.id.btnBackToLogin);
        MaterialButton btnRegister = findViewById(R.id.btnRegister);
        TextView tvGoToLogin = findViewById(R.id.tvGoToLogin);

        btnBack.setOnClickListener(v -> finish());
        tvGoToLogin.setOnClickListener(v -> finish());
        btnRegister.setOnClickListener(v -> attemptRegister());
    }

    private void attemptRegister() {
        String name = getText(etName);
        String business = getText(etBusiness);
        String email = getText(etEmail);
        String password = getRawText(etPassword);
        String confirmPassword = getRawText(etConfirmPassword);

        boolean vName = ValidationUtils.validateMinLength(tilName, name, 3, "Ingresa tu nombre completo (mín. 3 letras)");
        boolean vBusiness = ValidationUtils.validateMinLength(tilBusiness, business, 3, "Ingresa el nombre de tu emprendimiento");
        boolean vEmail = ValidationUtils.validateEmail(tilEmail, email, true);
        boolean vPassword = ValidationUtils.validateMinLength(tilPassword, password, 6, "La contraseña debe tener al menos 6 caracteres");

        boolean vConfirm = true;
        if (!password.equals(confirmPassword) || confirmPassword.isEmpty()) {
            tilConfirmPassword.setError("Las contraseñas no coinciden");
            vConfirm = false;
        } else {
            tilConfirmPassword.setError(null);
        }

        if (!vName || !vBusiness || !vEmail || !vPassword || !vConfirm) {
            Toast.makeText(this, "Corrige los campos del formulario", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.emailExists(email)) {
            tilEmail.setError("Este correo ya se encuentra registrado");
            Toast.makeText(this, "El correo ya existe. Inicia sesión o usa otro.", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = new User();
        user.setFullName(name);
        user.setBusinessName(business);
        user.setEmail(email);
        user.setPassword(password);

        long newId = dbHelper.registerUser(user);
        if (newId > 0) {
            sessionManager.saveSession(newId, name, email, business, true);
            Toast.makeText(this, "¡Cuenta registrada con éxito!", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "No se pudo registrar el usuario", Toast.LENGTH_SHORT).show();
        }
    }

    private String getText(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    private String getRawText(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString();
    }
}
