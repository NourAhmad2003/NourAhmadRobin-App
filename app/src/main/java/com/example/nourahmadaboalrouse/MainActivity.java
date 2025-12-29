package com.example.nourahmadaboalrouse;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPassword, etConfirm;
    private Button btnSignUp;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // ربط العناصر
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirmPassword);
        btnSignUp = findViewById(R.id.btnSignUp);

        // إعداد نظام الحواف (تأكدي أن الـ ID في XML هو main)
        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        // إعداد الذاكرة
        sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);

        btnSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etName.getText().toString().trim();
                String email = etEmail.getText().toString().trim();
                String pass = etPassword.getText().toString().trim();
                String confirmPass = etConfirm.getText().toString().trim();

                // 1. التأكد من إدخال البيانات
                if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                    Toast.makeText(MainActivity.this, "الرجاء ملء جميع الحقول", Toast.LENGTH_SHORT).show();
                    return;
                }

                // 2. فحص إذا كان المستخدم مسجل مسبقاً (حسب الإيميل مثلاً)
                boolean isAlreadyRegistered = sharedPreferences.getBoolean("isRegistered", false);
                String savedEmail = sharedPreferences.getString("userEmail", "");

                if (isAlreadyRegistered && email.equals(savedEmail)) {
                    // إذا كان مسجل بنفس الإيميل
                    Toast.makeText(MainActivity.this, "أنت مسجل بالفعل!", Toast.LENGTH_LONG).show();
                    lockFields(); // اختياري: قفل الحقول بعد التنبيه
                } else {
                    // 3. تسجيل جديد
                    if (pass.equals(confirmPass)) {
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString("userName", name);
                        editor.putString("userEmail", email);
                        editor.putBoolean("isRegistered", true);
                        editor.apply();

                        Toast.makeText(MainActivity.this, "تم التسجيل بنجاح!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(MainActivity.this, "كلمات المرور غير متطابقة", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    // دالة مساعدة لقفل الحقول (اختياري)
    private void lockFields() {
        etName.setEnabled(false);
        etEmail.setEnabled(false);
        etPassword.setEnabled(false);
        etConfirm.setEnabled(false);
        btnSignUp.setText("مسجل مسبقاً");
    }
}