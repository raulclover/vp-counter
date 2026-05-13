package com.example.vpCounter.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.vpCounter.R;
import com.example.vpCounter.data.TemplateWithCategories;
import com.example.vpCounter.databinding.FragmentResultsBinding;
import com.example.vpCounter.ui.GameViewModel;
import com.example.vpCounter.ui.InsetsUtils;
import com.example.vpCounter.ui.adapters.ResultAdapter;

import java.util.List;

public class ResultsFragment extends Fragment {

    private FragmentResultsBinding binding;
    private GameViewModel viewModel;
    private ResultAdapter adapter;
    private boolean templateSaved = false;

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

        InsetsUtils.applyBottomNavInset(binding.footer);

        List<String> players   = safeList(viewModel.getPlayers().getValue());
        List<String> categories = safeList(viewModel.getCategories().getValue());
        List<int[]> ranked = viewModel.getRankedPlayerIndices();

        adapter.update(ranked, players, categories, viewModel);
        bindWinnerSpread(ranked, players);

        binding.btnSaveIcon.setOnClickListener(v -> showSaveDialog());
        binding.btnSaveTemplate.setOnClickListener(v -> showSaveDialog());

        binding.btnNewGame.setOnClickListener(v -> {
            if (templateSaved) {
                doNewGame();
            } else {
                showNewGameDialog();
            }
        });
    }

    private void showSaveDialog() {
        List<String> cats = safeList(viewModel.getCategories().getValue());
        String catsHint = String.join(", ", cats);

        BoldSaveDialog dialog = BoldSaveDialog.newInstance(catsHint);
        dialog.setOnSaveListener(name -> {
            TemplateWithCategories existing = viewModel.findTemplateByName(name);
            if (existing != null) {
                showOverwriteDialog(name, existing);
            } else {
                performSave(name);
            }
        });
        dialog.show(getChildFragmentManager(), "save");
    }

    private void showOverwriteDialog(String name, TemplateWithCategories existing) {
        BoldConfirmDialog dialog = BoldConfirmDialog.newInstance(
                getString(R.string.results_save_eyebrow),
                "«" + name + "» уже существует",
                "Заменить существующий шаблон?",
                getString(R.string.action_save),
                true
        );
        dialog.setOnConfirmListener(() -> {
            viewModel.overwriteTemplate(existing, name);
            markSaved();
        });
        dialog.show(getChildFragmentManager(), "overwrite");
    }

    private void performSave(String name) {
        viewModel.saveTemplate(name);
        markSaved();
    }

    private void markSaved() {
        templateSaved = true;
        TextView tvSaveLabel = binding.btnSaveTemplate.findViewById(R.id.tv_save_label);
        if (tvSaveLabel != null) {
            tvSaveLabel.setText(R.string.results_saved);
            tvSaveLabel.setTextColor(ContextCompat.getColor(requireContext(), R.color.accent));
        }
        binding.btnSaveIcon.setImageResource(R.drawable.ic_check);
        binding.btnSaveIcon.setColorFilter(
                ContextCompat.getColor(requireContext(), R.color.accent));
    }

    private void showNewGameDialog() {
        BoldNewGameDialog dialog = new BoldNewGameDialog();
        dialog.setOnConfirmListener(this::doNewGame);
        dialog.show(getChildFragmentManager(), "new_game");
    }

    private void doNewGame() {
        viewModel.resetSession();
        Navigation.findNavController(requireActivity(), R.id.nav_host_fragment)
                .navigate(R.id.action_results_to_home);
    }

    private void bindWinnerSpread(List<int[]> ranked, List<String> players) {
        if (ranked.isEmpty() || players.isEmpty()) return;

        int winnerIdx = ranked.get(0)[0];
        int winnerTotal = ranked.get(0)[1];
        String winnerName = winnerIdx < players.size() ? players.get(winnerIdx) : "—";

        boolean isTie = ranked.size() > 1 && ranked.get(0)[1] == ranked.get(1)[1];

        binding.tvWinnerLabel.setText(isTie
                ? getString(R.string.results_tie)
                : getString(R.string.results_winner));

        if (isTie) {
            binding.tvWinnerMargin.setText("=");
        } else if (ranked.size() > 1) {
            int margin = winnerTotal - ranked.get(1)[1];
            binding.tvWinnerMargin.setText(getString(R.string.results_winner_margin_fmt, margin));
        } else {
            binding.tvWinnerMargin.setText("");
        }

        binding.tvWinnerName.setText(winnerName);
        binding.tvWinnerScore.setText(String.valueOf(winnerTotal));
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
