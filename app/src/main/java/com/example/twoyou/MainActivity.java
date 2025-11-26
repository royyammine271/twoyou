package com.example.twoyou;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_login);

        ((TextView)findViewById(R.id.tvGoSignup)).setOnClickListener(v ->
                startActivity(new Intent(this, SignupActivity.class)));

        ((Button)findViewById(R.id.btnLogin)).setOnClickListener(v ->
                startActivity(new Intent(this, ServicesActivity.class)));
    }
}
