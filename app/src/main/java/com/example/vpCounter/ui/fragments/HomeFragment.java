package com.example.vpCounter.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.vpCounter.R;
import com.example.vpCounter.data.TemplateWithCategories;
import com.example.vpCounter.databinding.FragmentHomeBinding;
import com.example.vpCounter.ui.GameViewModel;
import com.example.vpCounter.ui.ThemeManager;
import com.example.vpCounter.ui.adapters.TemplateAdapter;

import java.util.List;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private GameViewModel viewModel;
    private TemplateAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(GameViewModel.class);

        adapter = new TemplateAdapter(
                twc -> loadTemplateAndNavigate(twc),
                twc -> showDeleteModal(twc)
        );

        binding.rvTemplates.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTemplates.setAdapter(adapter);

        // New game CTA
        binding.btnNewGame.setOnClickListener(v -> {
            viewModel.resetSession();
            Navigation.findNavController(v).navigate(R.id.action_home_to_players);
        });

        // Theme toggle
        binding.btnThemeToggle.setOnClickListener(v -> cycleTheme());
        updateThemeUI();

        // Observe templates
        viewModel.getTemplates().observe(getViewLifecycleOwner(), templates -> {
            List<TemplateWithCategories> list = templates != null ? templates : List.of();
            adapter.updateList(list);

            boolean empty = list.isEmpty();
            binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);

            String countStr = empty ? "" : String.format("%02d", list.size());
            binding.tvTemplateCount.setText(countStr);
        });
    }

    private void cycleTheme() {
        int current = ThemeManager.getSavedMode(requireContext());
        int next = current == AppCompatDelegate.MODE_NIGHT_YES
                ? AppCompatDelegate.MODE_NIGHT_NO
                : AppCompatDelegate.MODE_NIGHT_YES;

        androidx.fragment.app.FragmentActivity activity = getActivity();
        if (activity == null) return;

        ThemeManager.setMode(requireContext(), next);
        activity.recreate();
    }

    private void updateThemeUI() {
        int mode = ThemeManager.getSavedMode(requireContext());
        boolean dark = mode == AppCompatDelegate.MODE_NIGHT_YES;
        binding.btnThemeToggle.setImageResource(dark ? R.drawable.ic_moon : R.drawable.ic_sun);
    }

    private void loadTemplateAndNavigate(TemplateWithCategories twc) {
        viewModel.resetSession();
        viewModel.loadTemplate(twc);
        Navigation.findNavController(requireView()).navigate(R.id.action_home_to_players);
    }

    private void showDeleteModal(TemplateWithCategories twc) {
        BoldDeleteDialog dialog = BoldDeleteDialog.newInstance(twc);
        dialog.setOnConfirmListener(() -> {
            viewModel.deleteTemplate(twc.template);
        });
        dialog.show(getChildFragmentManager(), "delete");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
