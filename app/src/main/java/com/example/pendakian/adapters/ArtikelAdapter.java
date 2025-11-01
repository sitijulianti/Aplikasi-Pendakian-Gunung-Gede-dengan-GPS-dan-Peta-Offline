package com.example.pendakian.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.pendakian.R;
import com.example.pendakian.activities.DetailArtikelActivity;
import com.example.pendakian.models.Artikel;

import java.util.List;

public class ArtikelAdapter extends RecyclerView.Adapter<ArtikelAdapter.ViewHolder> {

    private Context context;
    private List<Artikel> ArtikelList;

    public ArtikelAdapter(Context context, List<Artikel> ArtikelList) {
        this.context = context;
        this.ArtikelList = ArtikelList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textJudul;
        ImageView imageBackground;

        public ViewHolder(View view) {
            super(view);
            textJudul = view.findViewById(R.id.textJudul);
            imageBackground = view.findViewById(R.id.imageBackground);
        }
    }

    @Override
    public ArtikelAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_artikel, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ArtikelAdapter.ViewHolder holder, int position) {
        Artikel Artikel = ArtikelList.get(position);
        holder.textJudul.setText(Artikel.getJudul());

        int imageResId = context.getResources().getIdentifier(Artikel.getImage(), "drawable", context.getPackageName());
        holder.imageBackground.setImageResource(imageResId);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, DetailArtikelActivity.class);
            intent.putExtra("judul", Artikel.getJudul());
            intent.putExtra("isi", Artikel.getIsi());
            intent.putExtra("sumber", Artikel.getSumber());
            intent.putExtra("image", Artikel.getImage());
            intent.putExtra("id", Artikel.getId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return ArtikelList.size();
    }
}
