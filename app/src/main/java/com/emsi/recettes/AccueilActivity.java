package com.emsi.recettes;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;

public class AccueilActivity extends AppCompatActivity {

    private DBHelper db;
    private RecetteAdapter adapter;
    private EditText etRecherche;
    private Spinner spCategorie;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_accueil);

        userId = getIntent().getIntExtra("user_id", -1);
        db = new DBHelper(this);

        etRecherche = findViewById(R.id.etRecherche);
        spCategorie = findViewById(R.id.spCategorie);
        RecyclerView rv = findViewById(R.id.rvRecettes);
        FloatingActionButton fab = findViewById(R.id.fabAjouter);

        spCategorie.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Toutes", "Entrée", "Plat", "Dessert"}));

        adapter = new RecetteAdapter(new ArrayList<>(), r -> {
            Intent i = new Intent(this, RecetteDetailActivity.class);
            i.putExtra("recette_id", r.id);
            i.putExtra("user_id", userId);
            startActivity(i);
        });
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        etRecherche.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) { charger(); }
            public void afterTextChanged(Editable s) {}
        });
        spCategorie.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { charger(); }
            public void onNothingSelected(AdapterView<?> p) {}
        });

        fab.setOnClickListener(v -> {
            Intent i = new Intent(this, AjoutRecetteActivity.class);
            i.putExtra("user_id", userId);
            startActivity(i);
        });

        findViewById(R.id.btnFavoris).setOnClickListener(v -> {
            Intent i = new Intent(this, FavorisActivity.class);
            i.putExtra("user_id", userId);
            startActivity(i);
        });

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            finish();
        });
    }

    private void charger() {
        adapter.setData(db.rechercher(etRecherche.getText().toString().trim(),
                spCategorie.getSelectedItem().toString()));
    }

    @Override
    protected void onResume() {
        super.onResume();
        charger();
    }
}
