package com.kumbarakala.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.kumbarakala.R;
import com.kumbarakala.model.Product;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    public interface OnProductClickListener {
        void onCreateCardClick(Product product);
    }

    private final List<Product> products;
    private final OnProductClickListener listener;

    public ProductAdapter(List<Product> products, OnProductClickListener listener) {
        this.products = products;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product p = products.get(position);
        holder.bind(p, listener);
    }

    @Override
    public int getItemCount() { return products.size(); }

    // ── ViewHolder ───────────────────────────────────────────────────────────

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivProduct;
        private final TextView tvName;
        private final TextView tvDesc;
        private final Button btnCreate;

        ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProduct = itemView.findViewById(R.id.iv_product);
            tvName    = itemView.findViewById(R.id.tv_product_name);
            tvDesc    = itemView.findViewById(R.id.tv_product_desc);
            btnCreate = itemView.findViewById(R.id.btn_create_card);
        }

        void bind(Product product, OnProductClickListener listener) {
            tvName.setText(product.getName());
            tvDesc.setText(product.getDescription());

            Glide.with(itemView.getContext())
                .load(product.getImageUrl())
                .transition(DrawableTransitionOptions.withCrossFade())
                .centerCrop()
                .into(ivProduct);

            btnCreate.setOnClickListener(v -> {
                if (listener != null) listener.onCreateCardClick(product);
            });

            // Whole-card ripple tap also triggers card creation
            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onCreateCardClick(product);
            });
        }
    }
}
