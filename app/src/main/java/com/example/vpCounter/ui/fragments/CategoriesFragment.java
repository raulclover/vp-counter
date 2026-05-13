package com.example.vpCounter.ui.fragments;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.view.inputmethod.EditorInfo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.vpCounter.R;
import com.example.vpCounter.databinding.FragmentCategoriesBinding;
import com.example.vpCounter.ui.GameViewModel;
import com.example.vpCounter.ui.InsetsUtils;
import com.example.vpCounter.ui.adapters.CategoryAdapter;

import java.util.List;

public class CategoriesFragment extends Fragment {

    private FragmentCategoriesBinding binding;
    private GameViewModel viewModel;
    private CategoryAdapter adapter;
    private final Handler errorHandler = new Handler(Looper.getMainLooper());
    private Runnable dismissErrorRunnable;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCategoriesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(GameViewModel.class);

        StepIndicatorHelper.setStep(binding.stepIndicator.getRoot(), 2, step -> {
            if (step == 1) {
                Navigation.findNavController(requireActivity(), R.id.nav_host_fragment)
                        .popBackStack(R.id.playersFragment, false);
            }
        });

        adapter = new CategoryAdapter(index -> viewModel.removeCategory(index));
        binding.rvCategories.setLayoutManager(new LinearLayoutManager(requireContext()));

        InsetsUtils.applyBottomNavInset(binding.footer);
        binding.rvCategories.setAdapter(adapter);

        binding.etCategory.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override
            public void afterTextChanged(Editable s) {
                updateAddButton();
                hideError();
            }
        });

        binding.etCategory.setOnEditorActionListener((tv, id, ev) -> {
            if (id == EditorInfo.IME_ACTION_DONE) { addCategory(); return true; }
            return false;
        });

        binding.btnAddCategory.setOnClickListener(v -> addCategory());

        // Suggestion chips
        binding.chipRound1.setOnClickListener(v -> quickAdd("Раунд 1"));
        binding.chipRound2.setOnClickListener(v -> quickAdd("Раунд 2"));
        binding.chipRound3.setOnClickListener(v -> quickAdd("Раунд 3"));
        binding.chipBonus.setOnClickListener(v -> quickAdd("Бонус"));
        binding.chipPenalty.setOnClickListener(v -> quickAdd("Штраф"));

        binding.btnNext.setOnClickListener(v -> {
            List<String> cats = viewModel.getCategories().getValue();
            if (cats != null && !cats.isEmpty()) {
                Navigation.findNavController(v).navigate(R.id.action_categories_to_scoring);
            }
        });

        viewModel.getCategories().observe(getViewLifecycleOwner(), cats -> {
            List<String> list = cats != null ? cats : List.of();
            adapter.updateList(list);

            int size = list.size();
            binding.toolbar.setAlpha(size > 0 ? 1.0f : 0.35f);
            boolean empty = size == 0;
            binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);

            String idx = String.valueOf(size + 1);
            binding.tvInputIndex.setText(idx);

            boolean canGo = size >= 1;
            binding.btnNext.setAlpha(canGo ? 1f : 0.32f);
            binding.btnNext.setClickable(canGo);
            binding.tvMinHint.setVisibility(canGo ? View.GONE : View.VISIBLE);

            updateAddButton();
        });
    }

    private void quickAdd(String name) {
        List<String> current = viewModel.getCategories().getValue();
        if (current != null && current.size() >= 20) return;
        if (current != null) {
            for (String c : current) {
                if (c.equalsIgnoreCase(name)) return;
            }
        }
        viewModel.addCategory(name);
    }

    private void updateAddButton() {
        String text = getInputText();
        boolean hasText = !text.isEmpty();
        int size = viewModel.getCategories().getValue() != null
                ? viewModel.getCategories().getValue().size() : 0;
        boolean canAdd = hasText && size < 20;
        binding.btnAddCategory.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(requireContext(), canAdd ? R.color.accent : R.color.panel)));
        binding.btnAddCategory.setClickable(canAdd);
    }

    private void addCategory() {
        String name = getInputText();
        if (name.isEmpty()) return;
        List<String> current = viewModel.getCategories().getValue();
        if (current != null && current.size() >= 20) return;

        if (current != null) {
            for (String c : current) {
                if (c.equalsIgnoreCase(name)) {
                    showError(getString(R.string.categories_error_dup));
                    shakeInput();
                    return;
                }
            }
        }

        viewModel.addCategory(name);
        binding.etCategory.setText("");
        binding.etCategory.requestFocus();
    }

    private void showError(String msg) {
        binding.tvError.setText(msg);
        binding.tvError.setVisibility(View.VISIBLE);
        binding.viewInputUnderline.setBackgroundColor(
                ContextCompat.getColor(requireContext(), R.color.accent));

        if (dismissErrorRunnable != null) errorHandler.removeCallbacks(dismissErrorRunnable);
        dismissErrorRunnable = this::hideError;
        errorHandler.postDelayed(dismissErrorRunnable, 2200);
    }

    private void hideError() {
        if (binding == null) return;
        binding.tvError.setVisibility(View.GONE);
        binding.viewInputUnderline.setBackgroundColor(
                ContextCompat.getColor(requireContext(), R.color.ink));
    }

    private void shakeInput() {
        binding.layoutInputRow.startAnimation(
                AnimationUtils.loadAnimation(requireContext(), R.anim.shake));
    }

    private String getInputText() {
        Editable e = binding.etCategory.getText();
        return e != null ? e.toString().trim() : "";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        errorHandler.removeCallbacksAndMessages(null);
        binding = null;
    }
}
