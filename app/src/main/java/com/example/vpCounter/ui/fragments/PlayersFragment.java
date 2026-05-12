package com.example.vpCounter.ui.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.vpCounter.R;
import com.example.vpCounter.databinding.FragmentPlayersBinding;
import com.example.vpCounter.ui.GameViewModel;
import com.example.vpCounter.ui.adapters.PlayerAdapter;

import java.util.List;

public class PlayersFragment extends Fragment {

    private FragmentPlayersBinding binding;
    private GameViewModel viewModel;
    private PlayerAdapter adapter;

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

        // Back navigation
        binding.toolbar.setNavigationOnClickListener(v ->
                Navigation.findNavController(v).popBackStack());

        // Step indicator (no navigation: we're on step 1)
        StepIndicatorHelper.setStep(binding.stepIndicator.getRoot(), 1, step -> {});

        // RecyclerView
        adapter = new PlayerAdapter(index -> viewModel.removePlayer(index));
        binding.rvPlayers.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvPlayers.setAdapter(adapter);

        // Input: char counter + button state
        binding.etPlayerName.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override
            public void afterTextChanged(Editable s) {
                binding.tvCharCount.setText(s.length() + "/30");
                updateAddButton();
            }
        });

        // Done action = add player
        binding.etPlayerName.setOnEditorActionListener((tv, id, ev) -> {
            if (id == EditorInfo.IME_ACTION_DONE) { addPlayer(); return true; }
            return false;
        });

        binding.btnAddPlayer.setOnClickListener(v -> addPlayer());

        // Next button
        binding.btnNext.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_players_to_categories));

        // Initial disabled state
        binding.btnAddPlayer.setEnabled(false);

        // Observe players
        viewModel.getPlayers().observe(getViewLifecycleOwner(), players -> {
            adapter.updateList(players != null ? players : List.of());
            int size = players != null ? players.size() : 0;
            binding.btnNext.setEnabled(size > 0);
            binding.tvPlayersLabel.setVisibility(size > 0 ? View.VISIBLE : View.GONE);
            binding.tvPlayersLabel.setText("Игроки · " + size);
            updateAddButton();
        });
    }

    private void updateAddButton() {
        int size = viewModel.getPlayers().getValue() != null
                ? viewModel.getPlayers().getValue().size() : 0;
        binding.btnAddPlayer.setEnabled(!getInputText().isEmpty() && size < 10);
    }

    private void addPlayer() {
        String name = getInputText();
        if (name.isEmpty()) return;
        List<String> current = viewModel.getPlayers().getValue();
        if (current != null && current.size() >= 10) return;
        viewModel.addPlayer(name);
        binding.etPlayerName.setText("");
    }

    private String getInputText() {
        Editable e = binding.etPlayerName.getText();
        return e != null ? e.toString().trim() : "";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
