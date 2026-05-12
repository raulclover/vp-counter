package com.example.vpCounter.ui.fragments;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.vpCounter.R;
import com.example.vpCounter.databinding.FragmentResultsBinding;
import com.example.vpCounter.ui.GameViewModel;
import com.example.vpCounter.ui.adapters.ResultAdapter;

import java.util.List;

public class ResultsFragment extends Fragment {

    private FragmentResultsBinding binding;
    private GameViewModel viewModel;
    private ResultAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentResultsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(GameViewModel.class);

        adapter = new ResultAdapter();
        binding.rvResults.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvResults.setAdapter(adapter);

        // Populate results
        List<int[]> ranked     = viewModel.getRankedPlayerIndices();
        List<String> players   = safeList(viewModel.getPlayers().getValue());
        List<String> categories = safeList(viewModel.getCategories().getValue());
        adapter.update(ranked, players, categories, viewModel);

        // Save template
        binding.btnSaveTemplate.setOnClickListener(v -> showSaveDialog());

        // New game
        binding.btnNewGame.setOnClickListener(v -> {
            viewModel.resetSession();
            Navigation.findNavController(v).navigate(R.id.action_results_to_home);
        });
    }

    private void showSaveDialog() {
        EditText input = new EditText(requireContext());
        input.setHint("Название шаблона");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setSingleLine(true);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        input.setPadding(pad, pad, pad, pad);

        new AlertDialog.Builder(requireContext())
                .setTitle("Сохранить шаблон")
                .setMessage("Введите название, под которым сохранятся категории этой игры.")
                .setView(input)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (!name.isEmpty()) {
                        viewModel.saveTemplate(name);
                        binding.btnSaveTemplate.setEnabled(false);
                        binding.btnSaveTemplate.setText("✓  Шаблон сохранён");
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private List<String> safeList(List<String> list) {
        return list != null ? list : List.of();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
