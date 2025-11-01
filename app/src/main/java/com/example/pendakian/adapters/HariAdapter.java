package com.example.pendakian.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pendakian.R;
import com.example.pendakian.models.Jadwal;

import java.util.List;

public class HariAdapter extends RecyclerView.Adapter<HariAdapter.HariViewHolder> {

    private Context context;
    private List<Jadwal.Hari> hariList;

    public HariAdapter(Context context, List<Jadwal.Hari> hariList) {
        this.context = context;
        this.hariList = hariList;
    }

    @NonNull
    @Override
    public HariViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_hari, parent, false);
        return new HariViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HariViewHolder holder, int position) {
        Jadwal.Hari hari = hariList.get(position);
        holder.tvNamaHari.setText(hari.getNama());

        // Gabungkan kegiatan jadi satu string
        StringBuilder kegiatanBuilder = new StringBuilder();
        for (Jadwal.Kegiatan k : hari.getKegiatan()) {
            kegiatanBuilder.append("- ").append(k.getNama());
            if (k.getDurasi() != null && !k.getDurasi().isEmpty()) {
                kegiatanBuilder.append(" (").append(k.getDurasi()).append(")");
            }
            kegiatanBuilder.append("\n");
        }
        holder.tvKegiatan.setText(kegiatanBuilder.toString().trim());
    }

    @Override
    public int getItemCount() {
        return hariList.size();
    }

    public static class HariViewHolder extends RecyclerView.ViewHolder {
        TextView tvNamaHari, tvKegiatan;

        public HariViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNamaHari = itemView.findViewById(R.id.tvNamaHari);
            tvKegiatan = itemView.findViewById(R.id.tvKegiatan);
        }
    }
}