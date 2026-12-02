package com.emsi.recettes;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class FavorisActivity extends AppCompatActivity {

    private DBHelper db;
    private RecetteAdapter adapter;
    private TextView tvVide;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favoris);

        db = new DBHelper(this);
        userId = getIntent().getIntExtra("user_id", -1);
        tvVide = findViewById(R.id.tvVide);

        RecyclerView rv = findViewById(R.id.rvFavoris);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecetteAdapter(new ArrayList<>(), r -> {
            Intent i = new Intent(this, RecetteDetailActivity.class);
            i.putExtra("recette_id", r.id);
            i.putExtra("user_id", userId);
            startActivity(i);   // le retrait d'un favori se fait depuis le détail
        });
        rv.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        List<Recette> favoris = db.getFavoris();
        adapter.setData(favoris);
        tvVide.setVisibility(favoris.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
