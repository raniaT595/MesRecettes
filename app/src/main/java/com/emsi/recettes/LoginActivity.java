package com.emsi.recettes;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        EditText etLogin = findViewById(R.id.etLogin);
        EditText etMdp = findViewById(R.id.etMdp);
        Button btn = findViewById(R.id.btnLogin);
        DBHelper db = new DBHelper(this);

        btn.setOnClickListener(v -> {
            String login = etLogin.getText().toString().trim();
            String mdp = etMdp.getText().toString();
            if (login.isEmpty() || mdp.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }
            int userId = db.verifierUser(login, mdp);
            if (userId > 0) {
                Intent i = new Intent(this, AccueilActivity.class);
                i.putExtra("user_id", userId);
                startActivity(i);
                finish();
            } else {
                Toast.makeText(this, "Identifiant ou mot de passe incorrect", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
