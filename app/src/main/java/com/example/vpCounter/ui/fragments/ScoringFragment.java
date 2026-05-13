package com.example.vpCounter.ui.fragments;

import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.example.vpCounter.R;
import com.example.vpCounter.databinding.FragmentScoringBinding;
import com.example.vpCounter.ui.GameViewModel;
import com.example.vpCounter.ui.InsetsUtils;
import com.example.vpCounter.ui.PlayerColorUtil;

import java.util.ArrayList;
import java.util.List;

public class ScoringFragment extends Fragment {

    private FragmentScoringBinding binding;
    private GameViewModel viewModel;
    private List<String> players;
    private List<String> categories;
    private List<EditText> scoreFields;
    private int currentCatIdx = 0;
    private boolean suppressWatcher = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentScoringBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(GameViewModel.class);

        players = safeList(viewModel.getPlayers().getValue());
        categories = safeList(viewModel.getCategories().getValue());

        InsetsUtils.applyBottomNavInset(binding.footer);

        // Restore currentCatIdx from ViewModel
        Integer savedIdx = viewModel.getCurrentCatIdx().getValue();
        currentCatIdx = savedIdx != null ? savedIdx : 0;
        if (currentCatIdx >= categories.size()) currentCatIdx = 0;

        StepIndicatorHelper.setStep(binding.stepIndicator.getRoot(), 3, step -> {
            NavController nc = Navigation.findNavController(requireActivity(), R.id.nav_host_fragment);
            if (step == 1) nc.popBackStack(R.id.playersFragment, false);
            else if (step == 2) nc.popBackStack(R.id.categoriesFragment, false);
        });

        binding.btnCatPrev.setOnClickListener(v -> navigateCat(-1));
        binding.btnCatNext.setOnClickListener(v -> navigateCat(1));

        binding.btnCalculate.setOnClickListener(v -> {
            if (currentCatIdx < categories.size() - 1) {
                navigateCat(1);
            } else {
                Navigation.findNavController(requireView()).navigate(R.id.action_scoring_to_results);
            }
        });

        buildPagerDots();
        buildPlayerRows();
        refreshCategory();
    }

    private void navigateCat(int delta) {
        int next = currentCatIdx + delta;
        if (next < 0 || next >= categories.size()) return;
        currentCatIdx = next;
        viewModel.setCurrentCatIdx(currentCatIdx);
        loadScoresForCurrentCat();
        refreshCategory();
    }

    private void refreshCategory() {
        if (categories.isEmpty()) return;

        String eyebrow = getString(R.string.scoring_cat_eyebrow_fmt, currentCatIdx + 1);
        binding.tvCatEyebrow.setText(eyebrow);
        binding.tvCatName.setText(categories.get(currentCatIdx));

        // Toolbar title
        binding.tvToolbarTitle.setText(
                getString(R.string.scoring_toolbar_fmt, currentCatIdx + 1, categories.size()));

        // Arrow states
        binding.btnCatPrev.setAlpha(currentCatIdx > 0 ? 1f : 0.3f);
        binding.btnCatNext.setAlpha(currentCatIdx < categories.size() - 1 ? 1f : 0.3f);

        // Pager dots
        updateDots();

        // Button text
        boolean isLast = currentCatIdx == categories.size() - 1;
        binding.tvBtnCalculateLabel.setText(
                isLast ? getString(R.string.scoring_finish) : getString(R.string.scoring_next));
        binding.tvBtnCalculateHint.setText(
                isLast ? getString(R.string.scoring_finish_hint) :
                        String.format("%d/%d", currentCatIdx + 2, categories.size()));
        if (isLast) {
            binding.btnCalculate.setBackgroundColor(
                    ContextCompat.getColor(requireContext(), R.color.accent));
        } else {
            binding.btnCalculate.setBackgroundColor(
                    ContextCompat.getColor(requireContext(), R.color.ink));
        }

        refreshTotals();
    }

    private void buildPagerDots() {
        binding.layoutPagerDots.removeAllViews();
        float density = getResources().getDisplayMetrics().density;
        int dotSize = (int) (6 * density);
        int dotMargin = (int) (6 * density);

        for (int i = 0; i < categories.size(); i++) {
            View dot = new View(requireContext());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dotSize, dotSize);
            lp.setMargins(dotMargin, 0, dotMargin, 0);
            dot.setLayoutParams(lp);
            dot.setBackgroundResource(R.drawable.bg_circle);
            binding.layoutPagerDots.addView(dot);
        }
        updateDots();
    }

    private void updateDots() {
        int count = binding.layoutPagerDots.getChildCount();
        for (int i = 0; i < count; i++) {
            View dot = binding.layoutPagerDots.getChildAt(i);
            if (dot != null) {
                int color = i == currentCatIdx
                        ? ContextCompat.getColor(requireContext(), R.color.accent)
                        : ContextCompat.getColor(requireContext(), R.color.ink);
                dot.getBackground().setTint(color);
                dot.setAlpha(i == currentCatIdx ? 1f : 0.2f);
            }
        }
    }

    private void buildPlayerRows() {
        binding.layoutPlayerRows.removeAllViews();
        scoreFields = new ArrayList<>();
        float density = getResources().getDisplayMetrics().density;

        for (int p = 0; p < players.size(); p++) {
            final int playerIdx = p;
            View row = buildPlayerRow(p, density);
            binding.layoutPlayerRows.addView(row);

            // Find the EditText in the row
            EditText et = row.findViewWithTag("score_et_" + p);
            if (et != null) {
                scoreFields.add(et);
                et.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int st, int c, int a) {
                    }

                    @Override
                    public void onTextChanged(CharSequence s, int st, int b, int c) {
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                        if (suppressWatcher) return;
                        viewModel.setScore(currentCatIdx, playerIdx, s.toString());
                        refreshTotals();
                    }
                });

                final int fieldIdx = scoreFields.size() - 1;
                et.setOnEditorActionListener((tv, id, ev) -> {
                    focusNext(fieldIdx);
                    return true;
                });
            }
        }

        loadScoresForCurrentCat();
    }

    private View buildPlayerRow(int playerIdx, float density) {
        int cInk = ContextCompat.getColor(requireContext(), R.color.ink);
        int cInkSoft = ContextCompat.getColor(requireContext(), R.color.ink_soft);
        int cAccent = ContextCompat.getColor(requireContext(), R.color.accent);
        int playerColor = PlayerColorUtil.getColor(requireContext(),
                viewModel.getPlayerColorIndex(playerIdx));

        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int padH = (int) (24 * density);
        int padV = (int) (12 * density);
        row.setPadding(padH, padV, padH, padV);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        // Avatar with initial
        FrameLayout avatarContainer = new FrameLayout(requireContext());
        int avatarSize = (int) (32 * density);
        LinearLayout.LayoutParams avatarLp = new LinearLayout.LayoutParams(avatarSize, avatarSize);
        avatarLp.setMarginEnd((int) (12 * density));
        avatarContainer.setLayoutParams(avatarLp);

        TextView avatar = new TextView(requireContext());
        avatar.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackgroundResource(R.drawable.bg_circle);
        avatar.getBackground().setTint(playerColor);
        avatar.setTextColor(PlayerColorUtil.contrastingTextColor(playerColor));
        avatar.setTextSize(12);
        avatar.setTypeface(null, Typeface.BOLD);
        String name = players.get(playerIdx);
        avatar.setText(name.length() > 0 ? String.valueOf(name.charAt(0)).toUpperCase() : "?");
        avatarContainer.addView(avatar);
        row.addView(avatarContainer);

        // Name + Σ total
        LinearLayout nameCol = new LinearLayout(requireContext());
        nameCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams nameColLp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        nameCol.setLayoutParams(nameColLp);

        TextView tvName = new TextView(requireContext());
        tvName.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        tvName.setText(players.get(playerIdx));
        tvName.setTextColor(cInk);
        tvName.setTextSize(18);
        tvName.setSingleLine(true);
        tvName.setEllipsize(android.text.TextUtils.TruncateAt.END);
        nameCol.addView(tvName);

        TextView tvTotal = new TextView(requireContext());
        tvTotal.setTag("total_label_" + playerIdx);
        tvTotal.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        tvTotal.setTextColor(cInkSoft);
        tvTotal.setTextSize(9);
        tvTotal.setTypeface(null, Typeface.BOLD);
        tvTotal.setLetterSpacing(0.1f);
        tvTotal.setText("Σ 0");
        nameCol.addView(tvTotal);

        row.addView(nameCol);

        // Score EditText
        EditText et = new EditText(requireContext());
        et.setTag("score_et_" + playerIdx);
        int etWidth = (int) (78 * density);
        int etHeight = (int) (46 * density);
        LinearLayout.LayoutParams etLp = new LinearLayout.LayoutParams(etWidth, etHeight);
        et.setLayoutParams(etLp);
        et.setBackground(null);
        et.setTextColor(cInk);
        et.setTextSize(32);
        et.setGravity(Gravity.END | Gravity.BOTTOM);
        et.setPadding(0, 0, (int) (4 * density), (int) (2 * density));
        et.setHint("—");
        et.setHintTextColor(ContextCompat.getColor(requireContext(), R.color.hint));
        et.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
        et.setFilters(new InputFilter[]{
                new InputFilter.LengthFilter(6),
                new InputFilter() {
                    @Override
                    public CharSequence filter(CharSequence src, int ss, int se, android.text.Spanned dest, int ds, int de) {
                        String result = dest.toString().substring(0, ds) + src.toString().substring(ss, se) + dest.toString().substring(de);
                        if (result.matches("-?[0-9]{0,5}")) return null;
                        return dest.subSequence(ds, de);
                    }
                }
        });
        et.setImeOptions(EditorInfo.IME_ACTION_NEXT);
        row.addView(et);

        // Bottom divider
        LinearLayout wrapper = new LinearLayout(requireContext());
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        wrapper.addView(row);

        View divider = new View(requireContext());
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (int) (1 * density));
        divLp.setMarginStart(padH);
        divLp.setMarginEnd(padH);
        divider.setLayoutParams(divLp);
        divider.setBackgroundColor(cInk);
        divider.setAlpha(0.1f);
        wrapper.addView(divider);

        return wrapper;
    }

    private void loadScoresForCurrentCat() {
        if (scoreFields == null) return;
        suppressWatcher = true;
        for (int p = 0; p < scoreFields.size() && p < players.size(); p++) {
            scoreFields.get(p).setText(viewModel.getScore(currentCatIdx, p));
        }
        suppressWatcher = false;
    }

    private void focusNext(int currentFieldIdx) {
        if (currentFieldIdx < scoreFields.size() - 1) {
            scoreFields.get(currentFieldIdx + 1).requestFocus();
        } else if (currentCatIdx < categories.size() - 1) {
            navigateCat(1);
            if (!scoreFields.isEmpty()) scoreFields.get(0).requestFocus();
        }
    }

    private void refreshTotals() {
        List<int[]> ranked = viewModel.getRankedPlayerIndices();
        int leaderIdx = ranked.isEmpty() ? -1 : ranked.get(0)[0];
        int leaderTotal = ranked.isEmpty() ? 0 : ranked.get(0)[1];

        for (int p = 0; p < players.size(); p++) {
            int total = viewModel.getTotalScore(p);
            View totalLabel = binding.layoutPlayerRows.findViewWithTag("total_label_" + p);
            if (totalLabel instanceof TextView) {
                ((TextView) totalLabel).setText("Σ " + total);
            }
        }

        // Leader text
        if (leaderTotal > 0 && leaderIdx >= 0 && leaderIdx < players.size()) {
            binding.tvLeader.setText(
                    getString(R.string.scoring_leader_fmt, players.get(leaderIdx)));
            binding.tvLeader.setVisibility(View.VISIBLE);
        } else {
            binding.tvLeader.setVisibility(View.GONE);
        }

        // Total chips
        refreshTotalChips(ranked);
    }

    private void refreshTotalChips(List<int[]> ranked) {
        binding.layoutTotalChips.removeAllViews();
        if (ranked.isEmpty()) return;

        int leaderIdx = ranked.get(0)[0];
        int leaderTotal = ranked.get(0)[1];
        float density = getResources().getDisplayMetrics().density;

        for (int[] item : ranked) {
            int pIdx = item[0];
            int total = item[1];
            if (pIdx >= players.size()) continue;

            boolean isLeader = pIdx == leaderIdx && leaderTotal > 0;

            LinearLayout chip = new LinearLayout(requireContext());
            chip.setOrientation(LinearLayout.HORIZONTAL);
            chip.setGravity(Gravity.CENTER_VERTICAL);
            int cpH = (int) (10 * density);
            int cpV = (int) (5 * density);
            chip.setPadding(cpH, cpV, cpH, cpV);
            LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            chipLp.setMarginEnd((int) (6 * density));
            chipLp.setMarginStart(0);
            chip.setLayoutParams(chipLp);

            int bgColor = isLeader
                    ? ContextCompat.getColor(requireContext(), R.color.accent_soft)
                    : ContextCompat.getColor(requireContext(), R.color.panel);
            chip.setBackgroundColor(bgColor);

            TextView tvChipName = new TextView(requireContext());
            tvChipName.setText(players.get(pIdx));
            tvChipName.setTextSize(11);
            tvChipName.setTypeface(null, Typeface.BOLD);
            tvChipName.setTextColor(ContextCompat.getColor(requireContext(), R.color.ink));
            chip.addView(tvChipName);

            TextView tvChipScore = new TextView(requireContext());
            tvChipScore.setText(" " + total);
            tvChipScore.setTextSize(11);
            tvChipScore.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            tvChipScore.setTextColor(ContextCompat.getColor(requireContext(),
                    isLeader ? R.color.accent : R.color.ink_soft));
            chip.addView(tvChipScore);

            binding.layoutTotalChips.addView(chip);
        }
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
