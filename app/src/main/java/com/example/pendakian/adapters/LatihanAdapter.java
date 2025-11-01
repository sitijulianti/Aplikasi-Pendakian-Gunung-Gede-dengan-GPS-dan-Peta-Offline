package com.example.pendakian.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pendakian.R;
import com.example.pendakian.activities.LatihanActivity;
import com.example.pendakian.models.LatihanFisik;

import java.util.List;

public class LatihanAdapter extends RecyclerView.Adapter<LatihanAdapter.ViewHolder> {

    private Context context;
    private List<LatihanFisik> listLatihan;

    public LatihanAdapter(LatihanActivity latihanActivity, List<LatihanFisik> listLatihan) {
        this.context = context;
        this.listLatihan = listLatihan;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_latihan, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LatihanFisik latihan = listLatihan.get(position);
        holder.tvNama.setText(latihan.getNama());
        holder.tvIsi.setText(latihan.getIsi());
    }

    @Override
    public int getItemCount() {
        return listLatihan.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNama, tvIsi;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNama = itemView.findViewById(R.id.tvNama);
            tvIsi = itemView.findViewById(R.id.tvIsi);
        }
    }
}