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
import com.example.vpCounter.databinding.FragmentPlayersBinding;
import com.example.vpCounter.ui.GameViewModel;
import com.example.vpCounter.ui.InsetsUtils;
import com.example.vpCounter.ui.adapters.PlayerAdapter;

import java.util.List;

public class PlayersFragment extends Fragment {

    private FragmentPlayersBinding binding;
    private GameViewModel viewModel;
    private PlayerAdapter adapter;
    private final Handler errorHandler = new Handler(Looper.getMainLooper());
    private Runnable dismissErrorRunnable;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPlayersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(GameViewModel.class);

        StepIndicatorHelper.setStep(binding.stepIndicator.getRoot(), 1);

        adapter = new PlayerAdapter(
                index -> viewModel.removePlayer(index),
                index -> showColorPicker(index)
        );
        binding.rvPlayers.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvPlayers.setAdapter(adapter);

        InsetsUtils.applyBottomNavInset(binding.footer);

        binding.etPlayerName.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override
            public void afterTextChanged(Editable s) {
                updateAddButton();
                hideError();
            }
        });

        binding.etPlayerName.setOnEditorActionListener((tv, id, ev) -> {
            if (id == EditorInfo.IME_ACTION_DONE) { addPlayer(); return true; }
            return false;
        });

        binding.btnAddPlayer.setOnClickListener(v -> addPlayer());

        binding.btnNext.setOnClickListener(v -> {
            List<String> p = viewModel.getPlayers().getValue();
            if (p != null && !p.isEmpty()) {
                Navigation.findNavController(v).navigate(R.id.action_players_to_categories);
            }
        });

        viewModel.getPlayers().observe(getViewLifecycleOwner(), players -> {
            List<String> list = players != null ? players : List.of();
            List<Integer> colors = viewModel.getPlayerColors().getValue();
            adapter.updateList(list, colors != null ? colors : List.of());

            int size = list.size();
            binding.toolbar.setAlpha(size > 0 ? 1.0f : 0.35f);
            binding.layoutEmpty.setVisibility(size == 0 ? View.VISIBLE : View.GONE);

            // Index for next add
            String idx = String.valueOf(size + 1);
            binding.tvInputIndex.setText(idx);

            // Next button state
            boolean canGo = size >= 1;
            binding.btnNext.setAlpha(canGo ? 1f : 0.32f);
            binding.btnNext.setClickable(canGo);
            binding.tvMinHint.setVisibility(canGo ? View.GONE : View.VISIBLE);
            if (!canGo) {
                binding.tvMinHint.setText(getString(R.string.players_min_hint, size));
            }

            updateAddButton();
        });

        viewModel.getPlayerColors().observe(getViewLifecycleOwner(), colors -> {
            List<String> list = viewModel.getPlayers().getValue();
            adapter.updateList(
                    list != null ? list : List.of(),
                    colors != null ? colors : List.of());
        });
    }

    private void showColorPicker(int playerIdx) {
        List<String> list = viewModel.getPlayers().getValue();
        if (list == null || playerIdx < 0 || playerIdx >= list.size()) return;
        String name = list.get(playerIdx);
        int currentColor = viewModel.getPlayerColorIndex(playerIdx);
        ColorPickerDialog dialog = ColorPickerDialog.newInstance(playerIdx, name, currentColor);
        dialog.setOnColorSelectedListener((pIdx, cIdx) -> viewModel.setPlayerColorIndex(pIdx, cIdx));
        dialog.show(getChildFragmentManager(), "color_picker");
    }

    private void updateAddButton() {
        String text = getInputText();
        boolean hasText = !text.isEmpty();
        int size = viewModel.getPlayers().getValue() != null
                ? viewModel.getPlayers().getValue().size() : 0;
        boolean canAdd = hasText && size < 10;
        binding.btnAddPlayer.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(requireContext(), canAdd ? R.color.accent : R.color.panel)));
        binding.btnAddPlayer.setClickable(canAdd);
    }

    private void addPlayer() {
        String name = getInputText();
        if (name.isEmpty()) {
            showError(getString(R.string.players_error_empty));
            return;
        }
        List<String> current = viewModel.getPlayers().getValue();
        if (current != null && current.size() >= 10) return;

        // Duplicate check
        if (current != null) {
            for (String p : current) {
                if (p.equalsIgnoreCase(name)) {
                    showError(getString(R.string.players_error_dup));
                    shakeInput();
                    return;
                }
            }
        }

        viewModel.addPlayer(name);
        binding.etPlayerName.setText("");
        binding.etPlayerName.requestFocus();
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
        Editable e = binding.etPlayerName.getText();
        return e != null ? e.toString().trim() : "";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        errorHandler.removeCallbacksAndMessages(null);
        binding = null;
    }
}
