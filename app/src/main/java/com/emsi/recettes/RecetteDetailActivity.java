package com.emsi.recettes;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class RecetteDetailActivity extends AppCompatActivity {

    private DBHelper db;
    private int recetteId, userId;
    private Recette recette;
    private Button btnFavori;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recette_detail);

        db = new DBHelper(this);
        recetteId = getIntent().getIntExtra("recette_id", -1);
        userId = getIntent().getIntExtra("user_id", -1);
        btnFavori = findViewById(R.id.btnFavori);

        btnFavori.setOnClickListener(v -> {
            db.setFavori(recetteId, !recette.favori);
            Toast.makeText(this, recette.favori ? "Retirée des favoris" : "Ajoutée aux favoris",
                    Toast.LENGTH_SHORT).show();
            afficher();
        });

        findViewById(R.id.btnModifier).setOnClickListener(v -> {
            Intent i = new Intent(this, AjoutRecetteActivity.class);
            i.putExtra("recette_id", recetteId);   // mode modification
            i.putExtra("user_id", userId);
            startActivity(i);
        });
    }

    private void afficher() {
        recette = db.getRecette(recetteId);
        if (recette == null) { finish(); return; }

        ((TextView) findViewById(R.id.tvTitreDetail)).setText(recette.titre);
        ((TextView) findViewById(R.id.tvInfos)).setText(recette.categorie
                + "  •  Préparation : " + recette.tempsPrep + " min"
                + "  •  Cuisson : " + recette.tempsCuisson + " min"
                + "  •  " + recette.personnes + " personne(s)");
        ((TextView) findViewById(R.id.tvIngredients)).setText(recette.ingredients);
        ((TextView) findViewById(R.id.tvEtapes)).setText(recette.etapes);

        ImageView img = findViewById(R.id.imgDetail);
        if (recette.photo != null && !recette.photo.isEmpty()) {
            try { img.setImageURI(Uri.parse(recette.photo)); }
            catch (Exception e) { img.setImageResource(android.R.drawable.ic_menu_gallery); }
        } else {
            img.setImageResource(android.R.drawable.ic_menu_gallery);
        }
        btnFavori.setText(recette.favori ? "★ Retirer des favoris" : "☆ Ajouter aux favoris");
    }

    @Override
    protected void onResume() {
        super.onResume();
        afficher();   // recharge après une modification
    }
}
