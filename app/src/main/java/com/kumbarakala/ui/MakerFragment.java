package com.kumbarakala.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.kumbarakala.databinding.FragmentMakerBinding;
import com.kumbarakala.model.Artisan;

public class MakerFragment extends Fragment {

    private FragmentMakerBinding binding;
    private ArtisanViewModel artisanViewModel;
    private boolean isPopulating = false; // guard to avoid watcher loops

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentMakerBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        artisanViewModel = new ViewModelProvider(requireActivity()).get(ArtisanViewModel.class);

        observeArtisan();
        setupTextWatchers();
        loadArtisanBgImage();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // ── Observe ───────────────────────────────────────────────────────────────

    private void observeArtisan() {
        artisanViewModel.getArtisan().observe(getViewLifecycleOwner(), this::populateUi);
    }

    private void populateUi(Artisan artisan) {
        if (artisan == null) return;
        isPopulating = true;

        String currentName  = binding.etArtisanName.getText().toString();
        String currentPhone = binding.etArtisanPhone.getText().toString();

        // Only overwrite if field is still default/empty (avoid overwriting user edits)
        if (currentName.isEmpty()) binding.etArtisanName.setText(artisan.getName());
        if (currentPhone.isEmpty()) binding.etArtisanPhone.setText(artisan.getPhone());

        binding.tvArtisanStory.setText(artisan.getStory());

        // Load artisan avatar
        Glide.with(this)
            .load(artisan.getAvatarUrl())
            .transition(DrawableTransitionOptions.withCrossFade())
            .circleCrop()
            .into(binding.ivArtisan);

        isPopulating = false;
    }

    // ── Text watchers ─────────────────────────────────────────────────────────

    private void setupTextWatchers() {
        binding.etArtisanName.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                if (!isPopulating) artisanViewModel.updateName(s.toString().trim());
            }
        });

        binding.etArtisanPhone.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                if (!isPopulating) artisanViewModel.updatePhone(s.toString().trim());
            }
        });
    }

    // ── Misc ──────────────────────────────────────────────────────────────────

    private void loadArtisanBgImage() {
        // Use a clay/pottery background image for the header
        Glide.with(this)
            .load("https://images.unsplash.com/photo-1590616010534-399557b7fcc3?auto=format&fit=crop&q=80&w=1000")
            .transition(DrawableTransitionOptions.withCrossFade())
            .centerCrop()
            .into(binding.ivArtisanBg);
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private abstract static class SimpleTextWatcher implements TextWatcher {
        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
    }
}
