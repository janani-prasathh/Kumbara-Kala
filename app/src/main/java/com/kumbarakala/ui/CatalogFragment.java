package com.kumbarakala.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.kumbarakala.BuildConfig;
import com.kumbarakala.adapter.ProductAdapter;
import com.kumbarakala.databinding.FragmentCatalogBinding;
import com.kumbarakala.model.DataRepository;
import com.kumbarakala.model.GeminiRequest;
import com.kumbarakala.model.GeminiResponse;
import com.kumbarakala.model.Product;
import com.kumbarakala.util.CardGenerator;
import com.kumbarakala.util.RetrofitClient;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CatalogFragment extends Fragment {

    private FragmentCatalogBinding binding;
    private ArtisanViewModel artisanViewModel;

    // ── Lifecycle ────────────────────────────────────────────────────────────

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCatalogBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        artisanViewModel = new ViewModelProvider(requireActivity()).get(ArtisanViewModel.class);

        setupRecyclerView();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // ── Setup ────────────────────────────────────────────────────────────────

    private void setupRecyclerView() {
        List<Product> products = DataRepository.getProducts();
        ProductAdapter adapter = new ProductAdapter(products, this::onCreateCardClicked);
        binding.rvProducts.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvProducts.setAdapter(adapter);
    }

    // ── Card Generation Flow ─────────────────────────────────────────────────

    private void onCreateCardClicked(Product product) {
        // Launch CardPreviewActivity in loading state
        Intent intent = new Intent(requireContext(), CardPreviewActivity.class);
        intent.putExtra(CardPreviewActivity.EXTRA_PRODUCT_NAME, product.getName());
        intent.putExtra(CardPreviewActivity.EXTRA_ARTISAN_NAME, artisanViewModel.getName());
        intent.putExtra(CardPreviewActivity.EXTRA_ARTISAN_PHONE, artisanViewModel.getPhone());
        startActivity(intent);

        // Kick off AI benefit generation in parallel
        generateBenefitsWithAI(product);
    }

    private void generateBenefitsWithAI(Product product) {
        String apiKey = BuildConfig.GEMINI_API_KEY;

        if (apiKey == null || apiKey.isEmpty()) {
            // Fallback: use static benefits
            buildCard(product, product.getBenefits());
            return;
        }

        String prompt = "Generate exactly 3 short, catchy marketing points for a "
            + product.getName()
            + " made of traditional clay. "
            + "Focus on health benefits, heritage, and eco-friendliness. "
            + "Keep each point under 15 words. "
            + "Return only plain text, one point per line, no numbers or bullets.";

        GeminiRequest request = new GeminiRequest(prompt);

        RetrofitClient.getInstance().getService()
            .generateContent(apiKey, request)
            .enqueue(new Callback<GeminiResponse>() {
                @Override
                public void onResponse(@NonNull Call<GeminiResponse> call, @NonNull Response<GeminiResponse> response) {
                    List<String> benefits = product.getBenefits(); // fallback
                    if (response.isSuccessful() && response.body() != null) {
                        String raw = response.body().extractText();
                        List<String> parsed = parseAiBenefits(raw);
                        if (!parsed.isEmpty()) benefits = parsed;
                    }
                    buildCard(product, benefits);
                }

                @Override
                public void onFailure(@NonNull Call<GeminiResponse> call, @NonNull Throwable t) {
                    buildCard(product, product.getBenefits());
                }
            });
    }

    private void buildCard(Product product, List<String> benefits) {
        CardGenerator.generate(
            requireContext(),
            product.getName(),
            product.getImageUrl(),
            benefits,
            artisanViewModel.getName(),
            artisanViewModel.getPhone(),
            new CardGenerator.Callback() {
                @Override
                public void onSuccess(File cardFile) {
                    // Deliver file path to the already-open CardPreviewActivity
                    CardPreviewActivity.deliverCardFile(cardFile.getAbsolutePath());
                }

                @Override
                public void onError(String message) {
                    requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(), "Error: " + message, Toast.LENGTH_SHORT).show()
                    );
                }
            }
        );
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private List<String> parseAiBenefits(String rawText) {
        List<String> result = new ArrayList<>();
        if (rawText == null || rawText.isEmpty()) return result;
        String[] lines = rawText.split("\n");
        for (String line : lines) {
            String cleaned = line.trim()
                .replaceAll("^\\d+\\.\\s*", "")
                .replaceAll("^[•\\-\\*]\\s*", "")
                .trim();
            if (!cleaned.isEmpty()) result.add(cleaned);
            if (result.size() == 3) break;
        }
        return result;
    }
}
