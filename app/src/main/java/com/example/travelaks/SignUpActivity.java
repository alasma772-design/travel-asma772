package com.example.travelaks;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class SignUpActivity extends AppCompatActivity {

    private EditText etUsername, etEmail, etPassword, etConfirmPassword;
    private ImageView ivPasswordToggle, ivConfirmToggle;
    private MaterialButton btnContinue;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Session check
        if (mAuth.getCurrentUser() != null) {
            startActivity(new Intent(SignUpActivity.this, Cites.class));
            finishAffinity();
            return;
        }

        // Initialize Views
        etUsername = findViewById(R.id.et_username);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);

        ivPasswordToggle = findViewById(R.id.iv_password_toggle);
        ivConfirmToggle = findViewById(R.id.iv_confirm_toggle);
        btnContinue = findViewById(R.id.btn_continue);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // Password Visibility Toggle
        setupPasswordToggle(ivPasswordToggle, etPassword);
        setupPasswordToggle(ivConfirmToggle, etConfirmPassword);

        btnContinue.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String confirmPassword = etConfirmPassword.getText().toString().trim();

            // Validation
            if (TextUtils.isEmpty(username)) {
                etUsername.setError("Please enter a username");
                return;
            }
            if (TextUtils.isEmpty(email)) {
                etEmail.setError("Please enter your email");
                return;
            }
            if (TextUtils.isEmpty(password)) {
                etPassword.setError("Please enter your password");
                return;
            }
            if (password.length() < 6) {
                etPassword.setError("Password must be at least 6 characters");
                return;
            }
            if (TextUtils.isEmpty(confirmPassword)) {
                etConfirmPassword.setError("Please confirm your password");
                return;
            }
            if (!password.equals(confirmPassword)) {
                etConfirmPassword.setError("Passwords do not match");
                return;
            }

            btnContinue.setEnabled(false);

            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnSuccessListener(authResult -> {
                        String uid = authResult.getUser().getUid();
                        Map<String, Object> userDoc = new HashMap<>();
                        userDoc.put("username", username);
                        userDoc.put("email", email);
                        userDoc.put("createdAt", Timestamp.now());
                        userDoc.put("lastLoginAt", Timestamp.now());
                        userDoc.put("role", "user");

                        db.collection("users").document(uid).set(userDoc)
                                .addOnSuccessListener(unused -> {
                                    Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show();
                                    startActivity(new Intent(SignUpActivity.this, Cites.class));
                                    finishAffinity();
                                })
                                .addOnFailureListener(e -> {
                                    btnContinue.setEnabled(true);
                                    Toast.makeText(this, "Error saving profile: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                });
                    })
                    .addOnFailureListener(e -> {
                        btnContinue.setEnabled(true);
                        Toast.makeText(this, "Sign up failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });
    }

    // Helper method to toggle password visibility
    private void setupPasswordToggle(ImageView toggle, EditText editText) {
        toggle.setOnClickListener(v -> {
            if (editText.getTransformationMethod().equals(PasswordTransformationMethod.getInstance())) {
                // Show password
                editText.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                toggle.setImageResource(R.drawable.ic_eye);  // غير الصورة للعين المفتوحة
            } else {
                // Hide password
                editText.setTransformationMethod(PasswordTransformationMethod.getInstance());
                toggle.setImageResource(R.drawable.ic_eye);  // عين مغلقة
            }
            // Move cursor to end
            editText.setSelection(editText.getText().length());
        });
    }
}