package com.example.vpCounter.ui.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.vpCounter.R;
import com.example.vpCounter.data.TemplateWithCategories;
import com.example.vpCounter.databinding.FragmentCategoriesBinding;
import com.example.vpCounter.ui.GameViewModel;
import com.example.vpCounter.ui.adapters.CategoryAdapter;

import java.util.List;

public class CategoriesFragment extends Fragment {

    private FragmentCategoriesBinding binding;
    private GameViewModel viewModel;
    private CategoryAdapter adapter;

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

        // Back navigation
        binding.toolbar.setNavigationOnClickListener(v ->
                Navigation.findNavController(v).popBackStack());

        // Step indicator: tap step 1 to go back to players
        StepIndicatorHelper.setStep(binding.stepIndicator.getRoot(), 2, step -> {
            if (step == 1) {
                Navigation.findNavController(view).popBackStack(R.id.playersFragment, false);
            }
        });

        // Toolbar menu: load template
        binding.toolbar.addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
                inflater.inflate(R.menu.menu_categories, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == R.id.action_load_template) {
                    showTemplatePickerDialog();
                    return true;
                }
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);

        // RecyclerView
        adapter = new CategoryAdapter(index -> viewModel.removeCategory(index));
        binding.rvCategories.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCategories.setAdapter(adapter);

        // Input: char counter + button state
        binding.etCategory.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override
            public void afterTextChanged(Editable s) {
                binding.tvCharCount.setText(s.length() + "/30");
                updateAddButton();
            }
        });

        // Done action = add category
        binding.etCategory.setOnEditorActionListener((tv, id, ev) -> {
            if (id == EditorInfo.IME_ACTION_DONE) { addCategory(); return true; }
            return false;
        });

        binding.btnAddCategory.setOnClickListener(v -> addCategory());

        // Next button
        binding.btnNext.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_categories_to_scoring));

        // Initial disabled state
        binding.btnAddCategory.setEnabled(false);

        // Observe categories
        viewModel.getCategories().observe(getViewLifecycleOwner(), cats -> {
            adapter.updateList(cats != null ? cats : List.of());
            int size = cats != null ? cats.size() : 0;
            binding.btnNext.setEnabled(size > 0);
            binding.tvCategoriesLabel.setVisibility(size > 0 ? View.VISIBLE : View.GONE);
            binding.tvCategoriesLabel.setText("Категории · " + size);
            updateAddButton();
        });
    }

    private void updateAddButton() {
        int size = viewModel.getCategories().getValue() != null
                ? viewModel.getCategories().getValue().size() : 0;
        binding.btnAddCategory.setEnabled(!getInputText().isEmpty() && size < 20);
    }

    private void addCategory() {
        String name = getInputText();
        if (name.isEmpty()) return;
        List<String> current = viewModel.getCategories().getValue();
        if (current != null && current.size() >= 20) return;
        viewModel.addCategory(name);
        binding.etCategory.setText("");
    }

    private void showTemplatePickerDialog() {
        List<TemplateWithCategories> templates = viewModel.getTemplates().getValue();
        if (templates == null || templates.isEmpty()) {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Нет шаблонов")
                    .setMessage("Сохранённых шаблонов пока нет. Завершите игру и сохраните категории как шаблон.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        String[] names = templates.stream()
                .map(t -> t.template.name + " (" + t.categories.size() + " кат.)")
                .toArray(String[]::new);

        new AlertDialog.Builder(requireContext())
                .setTitle("Загрузить шаблон")
                .setItems(names, (dialog, which) -> {
                    viewModel.loadTemplate(templates.get(which));
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private String getInputText() {
        Editable e = binding.etCategory.getText();
        return e != null ? e.toString().trim() : "";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
