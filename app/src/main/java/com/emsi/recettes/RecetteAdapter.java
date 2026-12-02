package com.emsi.recettes;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class RecetteAdapter extends RecyclerView.Adapter<RecetteAdapter.VH> {

    public interface OnItemClick { void onClick(Recette r); }

    private List<Recette> data;
    private final OnItemClick listener;

    public RecetteAdapter(List<Recette> data, OnItemClick listener) {
        this.data = data;
        this.listener = listener;
    }

    public void setData(List<Recette> d) { this.data = d; notifyDataSetChanged(); }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_recette, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int i) {
        Recette r = data.get(i);
        h.titre.setText(r.titre);
        h.duree.setText("⏱ " + (r.tempsPrep + r.tempsCuisson) + " min  •  " + r.categorie);
        if (r.photo != null && !r.photo.isEmpty()) {
            try { h.photo.setImageURI(Uri.parse(r.photo)); }
            catch (Exception e) { h.photo.setImageResource(android.R.drawable.ic_menu_gallery); }
        } else {
            h.photo.setImageResource(android.R.drawable.ic_menu_gallery);
        }
        h.itemView.setOnClickListener(v -> listener.onClick(r));
    }

    @Override public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView photo; TextView titre, duree;
        VH(View v) {
            super(v);
            photo = v.findViewById(R.id.imgPhoto);
            titre = v.findViewById(R.id.tvTitre);
            duree = v.findViewById(R.id.tvDuree);
        }
    }
}
