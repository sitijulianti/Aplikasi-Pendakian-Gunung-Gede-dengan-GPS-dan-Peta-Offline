package com.example.pendakian.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pendakian.R;
import com.example.pendakian.models.Ketentuan;

import java.util.List;
import java.util.Map;

public class KetentuanAdapter extends RecyclerView.Adapter<KetentuanAdapter.ViewHolder> {

    private Context context;
    private List<Ketentuan> ketentuanList;

    public KetentuanAdapter(Context context, List<Ketentuan> ketentuanList) {
        this.context = context;
        this.ketentuanList = ketentuanList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_ketentuan, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Ketentuan item = ketentuanList.get(position);

        holder.textKetentuan.setText(item.getId() + ". " + item.getTeks());

        // tampilkan detail kalau ada
        if (item.getDetail() != null && !item.getDetail().isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, String> entry : item.getDetail().entrySet()) {
                sb.append(entry.getKey()).append(". ").append(entry.getValue()).append("\n");
            }
            holder.textDetail.setText(sb.toString().trim());
            holder.textDetail.setVisibility(View.VISIBLE);
        } else {
            holder.textDetail.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return ketentuanList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textKetentuan, textDetail;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textKetentuan = itemView.findViewById(R.id.textKetentuan);
            textDetail = itemView.findViewById(R.id.textDetail);
        }
    }
}
