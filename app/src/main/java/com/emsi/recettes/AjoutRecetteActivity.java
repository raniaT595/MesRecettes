package com.emsi.recettes;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class AjoutRecetteActivity extends AppCompatActivity {

    private static final String[] CATEGORIES = {"Entrée", "Plat", "Dessert"};

    private DBHelper db;
    private EditText etTitre, etIngredients, etEtapes, etTempsPrep, etTempsCuisson, etPersonnes;
    private Spinner spCategorie;
    private ImageView imgForm;
    private String photoUri = "";
    private int recetteId = -1, userId = -1;

    private final ActivityResultLauncher<String[]> choisirPhoto =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (Exception ignored) {}
                    photoUri = uri.toString();
                    imgForm.setImageURI(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajout_recette);

        db = new DBHelper(this);
        recetteId = getIntent().getIntExtra("recette_id", -1);
        userId = getIntent().getIntExtra("user_id", -1);

        etTitre = findViewById(R.id.etTitre);
        etIngredients = findViewById(R.id.etIngredients);
        etEtapes = findViewById(R.id.etEtapes);
        etTempsPrep = findViewById(R.id.etTempsPrep);
        etTempsCuisson = findViewById(R.id.etTempsCuisson);
        etPersonnes = findViewById(R.id.etPersonnes);
        spCategorie = findViewById(R.id.spCategorieForm);
        imgForm = findViewById(R.id.imgForm);
        Button btnPhoto = findViewById(R.id.btnPhoto);
        Button btnEnregistrer = findViewById(R.id.btnEnregistrer);

        spCategorie.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, CATEGORIES));

        // Mode modification : pré-remplir le formulaire
        if (recetteId != -1) {
            ((TextView) findViewById(R.id.tvTitreForm)).setText("Modifier la recette");
            Recette r = db.getRecette(recetteId);
            if (r != null) {
                etTitre.setText(r.titre);
                etIngredients.setText(r.ingredients);
                etEtapes.setText(r.etapes);
                etTempsPrep.setText(String.valueOf(r.tempsPrep));
                etTempsCuisson.setText(String.valueOf(r.tempsCuisson));
                etPersonnes.setText(String.valueOf(r.personnes));
                for (int i = 0; i < CATEGORIES.length; i++)
                    if (CATEGORIES[i].equals(r.categorie)) spCategorie.setSelection(i);
                photoUri = r.photo == null ? "" : r.photo;
                if (!photoUri.isEmpty()) {
                    try { imgForm.setImageURI(Uri.parse(photoUri)); } catch (Exception ignored) {}
                }
            }
        }

        btnPhoto.setOnClickListener(v -> choisirPhoto.launch(new String[]{"image/*"}));

        btnEnregistrer.setOnClickListener(v -> {
            if (etTitre.getText().toString().trim().isEmpty()) {
                etTitre.setError("Le titre est obligatoire");
                return;
            }
            Recette r = new Recette();
            r.id = recetteId;
            r.titre = etTitre.getText().toString().trim();
            r.categorie = spCategorie.getSelectedItem().toString();
            r.photo = photoUri;
            r.ingredients = etIngredients.getText().toString().trim();
            r.etapes = etEtapes.getText().toString().trim();
            r.tempsPrep = entier(etTempsPrep);
            r.tempsCuisson = entier(etTempsCuisson);
            r.personnes = entier(etPersonnes);

            if (recetteId == -1) db.ajouter(r); else db.modifier(r);
            Toast.makeText(this, "Recette enregistrée", Toast.LENGTH_SHORT).show();

            Intent i = new Intent(this, AccueilActivity.class);
            i.putExtra("user_id", userId);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
            finish();
        });
    }

    private int entier(EditText e) {
        try { return Integer.parseInt(e.getText().toString().trim()); }
        catch (NumberFormatException ex) { return 0; }
    }
}
