package com.example.pendakian.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pendakian.R;
import com.example.pendakian.models.Jadwal;

import java.util.List;

public class JadwalAdapter extends RecyclerView.Adapter<JadwalAdapter.MingguViewHolder> {

    private Context context;
    private List<Jadwal> jadwalList;

    public JadwalAdapter(Context context, List<Jadwal> jadwalList) {
        this.context = context;
        this.jadwalList = jadwalList;
    }

    @NonNull
    @Override
    public MingguViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_minggu, parent, false);
        return new MingguViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MingguViewHolder holder, int position) {
        Jadwal minggu = jadwalList.get(position);
        holder.tvMingguKe.setText("Minggu " + minggu.getMingguKe());

        // Set Adapter untuk daftar hari
        HariAdapter hariAdapter = new HariAdapter(context, minggu.getHari());
        holder.rvHari.setLayoutManager(new LinearLayoutManager(context));
        holder.rvHari.setAdapter(hariAdapter);
    }

    @Override
    public int getItemCount() {
        return jadwalList.size();
    }

    public static class MingguViewHolder extends RecyclerView.ViewHolder {
        TextView tvMingguKe;
        RecyclerView rvHari;
        CardView cardView;

        public MingguViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMingguKe = itemView.findViewById(R.id.tvMingguKe);
            rvHari = itemView.findViewById(R.id.rvHari);
            cardView = itemView.findViewById(R.id.cardViewMinggu);
        }
    }
}
