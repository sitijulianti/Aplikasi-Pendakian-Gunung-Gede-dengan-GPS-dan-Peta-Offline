package com.example.pendakian.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pendakian.PerlengkapanItem;
import com.example.pendakian.R;
import com.example.pendakian.utils.DatabaseHelper;

import java.util.List;

public class PerlengkapanAdapter extends RecyclerView.Adapter<PerlengkapanAdapter.ViewHolder> {

    private final List<PerlengkapanItem> itemList;
    private final DatabaseHelper dbHelper;

    public PerlengkapanAdapter(List<PerlengkapanItem> itemList, DatabaseHelper dbHelper) {
        this.itemList = itemList;
        this.dbHelper = dbHelper;

    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_checkbox, parent, false); // Layout harus punya checkbox dengan ID: checkbox
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PerlengkapanItem item = itemList.get(position);

        holder.checkBoxText.setText(item.getNama());
        holder.checkBox.setChecked(item.isChecked());

        // Pastikan listener tidak terpicu berulang
        holder.checkBox.setOnCheckedChangeListener(null);

        if(item.isOpsional()){
            holder.checkBox.setVisibility(View.GONE);
            holder.textOpsional.setVisibility(View.VISIBLE);
        }

        // Pasang listener baru
        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Update state di model
            item.setChecked(isChecked);

            // Simpan ke database
            dbHelper.updatePerlengkapanCheck(item.getId(), isChecked);
        });
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkBox;
        TextView checkBoxText, textOpsional;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.checkbox); // Pastikan ID sesuai di item_checkbox.xml
            checkBoxText = itemView.findViewById(R.id.checkbox_text); // Pastikan ID sesuai di item_checkbox.xml
            textOpsional = itemView.findViewById(R.id.textOptional); // Pastikan ID sesuai di item_checkbox.xml
        }
    }
}
