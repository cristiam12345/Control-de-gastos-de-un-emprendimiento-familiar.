package com.cajitafamiliar.app.ui;

import android.content.Intent;
import android.os.Bundle;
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
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilEmail;
    private TextInputLayout tilPassword;
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private MaterialSwitch switchRemember;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        Animation3DUtils.animateFloatingLogo3D(findViewById(R.id.ivLoginLogo));
        Animation3DUtils.animateEntrance3D(findViewById(R.id.cardLoginForm), 80);

        tilEmail = findViewById(R.id.tilLoginEmail);
        tilPassword = findViewById(R.id.tilLoginPassword);
        etEmail = findViewById(R.id.etLoginEmail);
        etPassword = findViewById(R.id.etLoginPassword);
        switchRemember = findViewById(R.id.switchRememberSession);

        MaterialButton btnLogin = findViewById(R.id.btnLogin);
        MaterialButton btnFillDemo = findViewById(R.id.btnFillDemo);
        TextView tvGoToRegister = findViewById(R.id.tvGoToRegister);

        btnLogin.setOnClickListener(v -> attemptLogin());

        btnFillDemo.setOnClickListener(v -> {
            etEmail.setText("familia@cajitafamiliar.com");
            etPassword.setText("123456");
            tilEmail.setError(null);
            tilPassword.setError(null);
            Toast.makeText(this, "Datos demo cargados. ¡Presiona Iniciar Sesión!", Toast.LENGTH_SHORT).show();
        });

        tvGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void attemptLogin() {
        String email = etEmail.getText() == null ? "" : etEmail.getText().toString().trim();
        String password = etPassword.getText() == null ? "" : etPassword.getText().toString();

        boolean validEmail = ValidationUtils.validateEmail(tilEmail, email, true);
        boolean validPassword = ValidationUtils.validateMinLength(
                tilPassword, password, 6, "La contraseña debe tener al menos 6 caracteres");

        if (!validEmail || !validPassword) {
            Toast.makeText(this, "Revisa los campos marcados antes de continuar", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = dbHelper.loginUser(email, password);
        if (user == null) {
            tilPassword.setError("Correo o contraseña incorrectos");
            Toast.makeText(this, "Credenciales inválidas. Verifica tus datos.", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean remember = switchRemember.isChecked();
        sessionManager.saveSession(user.getId(), user.getFullName(), user.getEmail(), user.getBusinessName(), remember);

        Toast.makeText(this, "¡Bienvenido, " + user.getFullName() + "!", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
