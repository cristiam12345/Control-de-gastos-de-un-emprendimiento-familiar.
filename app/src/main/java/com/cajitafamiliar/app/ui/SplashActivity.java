package com.cajitafamiliar.app.ui;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.AlphaAnimation;
import android.view.animation.AnimationSet;
import android.view.animation.ScaleAnimation;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.cajitafamiliar.app.MainActivity;
import com.cajitafamiliar.app.R;
import com.cajitafamiliar.app.data.DatabaseHelper;
import com.cajitafamiliar.app.data.SessionManager;
import com.cajitafamiliar.app.util.Animation3DUtils;

@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1800L;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable navigateRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_splash);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize SQLite database on startup
        new DatabaseHelper(this).getReadableDatabase().close();

        ImageView ivLogo = findViewById(R.id.ivSplashLogo);
        TextView tvName = findViewById(R.id.tvSplashName);
        TextView tvSlogan = findViewById(R.id.tvSplashSlogan);

        Animation3DUtils.apply3DCamera(ivLogo);
        AnimationSet logoAnim = new AnimationSet(true);
        ScaleAnimation scale = new ScaleAnimation(
                0.70f, 1.0f, 0.70f, 1.0f,
                ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
                ScaleAnimation.RELATIVE_TO_SELF, 0.5f
        );
        scale.setDuration(700);
        AlphaAnimation alpha = new AlphaAnimation(0f, 1f);
        alpha.setDuration(700);
        logoAnim.addAnimation(scale);
        logoAnim.addAnimation(alpha);
        ivLogo.startAnimation(logoAnim);
        Animation3DUtils.animateFloatingLogo3D(ivLogo);

        AlphaAnimation textFade = new AlphaAnimation(0f, 1f);
        textFade.setDuration(900);
        textFade.setStartOffset(200);
        tvName.startAnimation(textFade);
        tvSlogan.startAnimation(textFade);

        SessionManager sessionManager = new SessionManager(this);
        navigateRunnable = () -> {
            Intent intent;
            if (sessionManager.isLoggedIn() && sessionManager.shouldRememberSession()) {
                intent = new Intent(SplashActivity.this, MainActivity.class);
            } else {
                intent = new Intent(SplashActivity.this, LoginActivity.class);
            }
            startActivity(intent);
            finish();
        };
        handler.postDelayed(navigateRunnable, SPLASH_DELAY_MS);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (navigateRunnable != null) {
            handler.removeCallbacks(navigateRunnable);
        }
    }
}
