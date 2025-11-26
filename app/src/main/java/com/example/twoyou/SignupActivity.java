package com.example.twoyou;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

public class SignupActivity extends AppCompatActivity {

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        EditText etName = findViewById(R.id.etName);
        EditText etEmailPhone = findViewById(R.id.etEmailPhone);
        EditText etPassword2 = findViewById(R.id.etPassword2);
        Button btnSignup = findViewById(R.id.btnSignup);

        btnSignup.setOnClickListener(v -> {
            // pretend we created an account; go to Services
            startActivity(new Intent(this, ServicesActivity.class));
            finish();
        });
    }
}
