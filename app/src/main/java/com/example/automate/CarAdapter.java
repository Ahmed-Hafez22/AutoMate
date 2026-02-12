package com.example.automate;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import java.util.List;

public class CarAdapter extends RecyclerView.Adapter<CarAdapter.CarViewHolder> {

    private Context context;
    private List<DocumentSnapshot> carList;
    private OnCarClickListener listener;

    public interface OnCarClickListener {
        void onCarClick(DocumentSnapshot document);
    }

    public CarAdapter(Context context, List<DocumentSnapshot> carList, OnCarClickListener listener) {
        this.context = context;
        this.carList = carList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CarViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_car_card, parent, false);
        return new CarViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CarViewHolder holder, int position) {
        DocumentSnapshot doc = carList.get(position);

        String brand = doc.getString("brand");
        String model = doc.getString("model");
        String year = doc.getString("year");
        String color = doc.getString("color");

        holder.title.setText((brand != null ? brand : "") + " " + (model != null ? model : ""));
        holder.details.setText((year != null ? year : "") + " | " + (color != null ? color : ""));

        // Image Logic
        String cleanBrand = (brand != null) ? brand.toLowerCase().trim() : "";
        String cleanModel = (model != null) ? model.toLowerCase().trim() : "";
        String cleanColor = (color != null) ? color.toLowerCase().trim() : "white";

        String resourceName = "car_" + cleanBrand + "_" + cleanModel + "_" + cleanColor;
        int resId = context.getResources().getIdentifier(resourceName, "drawable", context.getPackageName());

        if (resId != 0) {
            holder.image.setImageResource(resId);
        } else {
            holder.image.setImageResource(R.drawable.automate_logo);
        }

        holder.itemView.setOnClickListener(v -> listener.onCarClick(doc));
    }

    @Override
    public int getItemCount() {
        return carList.size();
    }

    public static class CarViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView title, details;

        public CarViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.carImage);
            title = itemView.findViewById(R.id.carTitle);
            details = itemView.findViewById(R.id.carDetails);
        }
    }
}