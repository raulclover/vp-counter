package com.example.vpCounter.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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
                twc -> confirmDelete(twc)
        );

        binding.rvTemplates.setLayoutManager(new LinearLayoutManager(requireContext()));
        setupRecyclerWithHeader();

        binding.fabNewGame.setOnClickListener(v -> {
            viewModel.resetSession();
            Navigation.findNavController(v).navigate(R.id.action_home_to_players);
        });

        viewModel.getTemplates().observe(getViewLifecycleOwner(), templates -> {
            adapter.updateList(templates != null ? templates : List.of());
        });
    }

    private void setupRecyclerWithHeader() {
        View heroView = LayoutInflater.from(requireContext())
                .inflate(R.layout.view_hero_banner, binding.rvTemplates, false);

        ImageButton btnTheme = heroView.findViewById(R.id.btn_theme);
        if (btnTheme != null) {
            btnTheme.setOnClickListener(this::showThemeMenu);
        }

        HeaderAdapter headerAdapter = new HeaderAdapter(heroView);

        androidx.recyclerview.widget.ConcatAdapter concat =
                new androidx.recyclerview.widget.ConcatAdapter(headerAdapter, adapter);
        binding.rvTemplates.setAdapter(concat);
    }

    private void showThemeMenu(View anchor) {
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        popup.getMenuInflater().inflate(R.menu.menu_theme, popup.getMenu());

        int current = ThemeManager.getSavedMode(requireContext());
        MenuItem checked;
        if (current == AppCompatDelegate.MODE_NIGHT_NO) {
            checked = popup.getMenu().findItem(R.id.theme_light);
        } else if (current == AppCompatDelegate.MODE_NIGHT_YES) {
            checked = popup.getMenu().findItem(R.id.theme_dark);
        } else {
            checked = popup.getMenu().findItem(R.id.theme_system);
        }
        if (checked != null) checked.setChecked(true);

        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            int mode;
            if (id == R.id.theme_light) {
                mode = AppCompatDelegate.MODE_NIGHT_NO;
            } else if (id == R.id.theme_dark) {
                mode = AppCompatDelegate.MODE_NIGHT_YES;
            } else if (id == R.id.theme_system) {
                mode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
            } else {
                return false;
            }
            ThemeManager.setMode(requireContext(), mode);
            return true;
        });

        popup.show();
    }

    private void loadTemplateAndNavigate(TemplateWithCategories twc) {
        viewModel.resetSession();
        viewModel.loadTemplate(twc);
        Navigation.findNavController(requireView()).navigate(R.id.action_home_to_players);
    }

    private void confirmDelete(TemplateWithCategories twc) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Удалить шаблон?")
                .setMessage("«" + twc.template.name + "» будет удалён без возможности восстановления.")
                .setPositiveButton("Удалить", (d, w) -> viewModel.deleteTemplate(twc.template))
                .setNegativeButton("Отмена", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    static class HeaderAdapter extends RecyclerView.Adapter<HeaderAdapter.VH> {
        private final View headerView;
        HeaderAdapter(View v) { headerView = v; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(headerView);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {}

        @Override
        public int getItemCount() { return 1; }

        static class VH extends RecyclerView.ViewHolder {
            VH(View v) { super(v); }
        }
    }
}
