package com.emsi.recettes;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {

    public DBHelper(Context c) { super(c, "recettes.db", null, 1); }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users(id INTEGER PRIMARY KEY AUTOINCREMENT, login TEXT UNIQUE, mdp TEXT)");
        db.execSQL("CREATE TABLE recettes(id INTEGER PRIMARY KEY AUTOINCREMENT, titre TEXT, categorie TEXT, photo TEXT, "
                + "ingredients TEXT, etapes TEXT, tempsPrep INTEGER, tempsCuisson INTEGER, personnes INTEGER, favori INTEGER DEFAULT 0)");
        db.execSQL("INSERT INTO users(login, mdp) VALUES('admin','1234')");
        db.execSQL("INSERT INTO recettes(titre,categorie,photo,ingredients,etapes,tempsPrep,tempsCuisson,personnes) VALUES("
                + "'Salade marocaine','Entrée','','Tomates 4\nConcombre 1\nOignon 1\nHuile d''olive 3 c.à.s',"
                + "'1. Couper les légumes\n2. Assaisonner\n3. Servir frais',15,0,4)");
        db.execSQL("INSERT INTO recettes(titre,categorie,photo,ingredients,etapes,tempsPrep,tempsCuisson,personnes) VALUES("
                + "'Tajine de poulet','Plat','','Poulet 1 kg\nOignons 3\nOlives 100 g\nCitron confit 1',"
                + "'1. Faire revenir le poulet\n2. Ajouter les épices\n3. Laisser mijoter',20,60,5)");
        db.execSQL("INSERT INTO recettes(titre,categorie,photo,ingredients,etapes,tempsPrep,tempsCuisson,personnes) VALUES("
                + "'Crêpes','Dessert','','Farine 250 g\nLait 50 cl\nOeufs 3',"
                + "'1. Mélanger\n2. Laisser reposer\n3. Cuire à la poêle',10,15,4)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int o, int n) {
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS recettes");
        onCreate(db);
    }

    // ---- Authentification : retourne l'id utilisateur ou -1 ----
    public int verifierUser(String login, String mdp) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id FROM users WHERE login=? AND mdp=?", new String[]{login, mdp});
        int id = c.moveToFirst() ? c.getInt(0) : -1;
        c.close();
        return id;
    }

    private Recette lire(Cursor c) {
        Recette r = new Recette();
        r.id = c.getInt(c.getColumnIndexOrThrow("id"));
        r.titre = c.getString(c.getColumnIndexOrThrow("titre"));
        r.categorie = c.getString(c.getColumnIndexOrThrow("categorie"));
        r.photo = c.getString(c.getColumnIndexOrThrow("photo"));
        r.ingredients = c.getString(c.getColumnIndexOrThrow("ingredients"));
        r.etapes = c.getString(c.getColumnIndexOrThrow("etapes"));
        r.tempsPrep = c.getInt(c.getColumnIndexOrThrow("tempsPrep"));
        r.tempsCuisson = c.getInt(c.getColumnIndexOrThrow("tempsCuisson"));
        r.personnes = c.getInt(c.getColumnIndexOrThrow("personnes"));
        r.favori = c.getInt(c.getColumnIndexOrThrow("favori")) == 1;
        return r;
    }

    // ---- Recherche par titre/ingrédient + filtre catégorie ("Toutes" = pas de filtre) ----
    public List<Recette> rechercher(String texte, String categorie) {
        List<Recette> liste = new ArrayList<>();
        String sql = "SELECT * FROM recettes WHERE (titre LIKE ? OR ingredients LIKE ?)";
        List<String> args = new ArrayList<>();
        args.add("%" + texte + "%");
        args.add("%" + texte + "%");
        if (categorie != null && !categorie.equals("Toutes")) {
            sql += " AND categorie=?";
            args.add(categorie);
        }
        sql += " ORDER BY titre";
        Cursor c = getReadableDatabase().rawQuery(sql, args.toArray(new String[0]));
        while (c.moveToNext()) liste.add(lire(c));
        c.close();
        return liste;
    }

    public List<Recette> getFavoris() {
        List<Recette> liste = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM recettes WHERE favori=1 ORDER BY titre", null);
        while (c.moveToNext()) liste.add(lire(c));
        c.close();
        return liste;
    }

    public Recette getRecette(int id) {
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM recettes WHERE id=?", new String[]{String.valueOf(id)});
        Recette r = c.moveToFirst() ? lire(c) : null;
        c.close();
        return r;
    }

    private ContentValues valeurs(Recette r) {
        ContentValues v = new ContentValues();
        v.put("titre", r.titre);
        v.put("categorie", r.categorie);
        v.put("photo", r.photo);
        v.put("ingredients", r.ingredients);
        v.put("etapes", r.etapes);
        v.put("tempsPrep", r.tempsPrep);
        v.put("tempsCuisson", r.tempsCuisson);
        v.put("personnes", r.personnes);
        return v;
    }

    public void ajouter(Recette r) { getWritableDatabase().insert("recettes", null, valeurs(r)); }

    public void modifier(Recette r) {
        getWritableDatabase().update("recettes", valeurs(r), "id=?", new String[]{String.valueOf(r.id)});
    }

    public void setFavori(int id, boolean fav) {
        ContentValues v = new ContentValues();
        v.put("favori", fav ? 1 : 0);
        getWritableDatabase().update("recettes", v, "id=?", new String[]{String.valueOf(id)});
    }
}
