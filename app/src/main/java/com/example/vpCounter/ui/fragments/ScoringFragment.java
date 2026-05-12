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
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.example.vpCounter.R;
import com.example.vpCounter.databinding.FragmentScoringBinding;
import com.example.vpCounter.ui.GameViewModel;
import com.example.vpCounter.ui.PlayerColorUtil;

import java.util.List;

public class ScoringFragment extends Fragment {

    private static final int CELL_HEIGHT_DP = 52;
    private static final int CELL_WIDTH_DP  = 90;
    private static final int LABEL_WIDTH_DP = 110;

    private FragmentScoringBinding binding;
    private GameViewModel viewModel;

    private boolean suppressWatcher = false;

    private int cHeaderBg, cHeaderText, cRowBg, cRowAlt,
                cCellText, cTotalBg, cTotalText, cLabelText, cOnPlayer;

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

        cHeaderBg   = ContextCompat.getColor(requireContext(), R.color.table_header_bg);
        cHeaderText = ContextCompat.getColor(requireContext(), R.color.table_header_text);
        cRowBg      = ContextCompat.getColor(requireContext(), R.color.table_row_bg);
        cRowAlt     = ContextCompat.getColor(requireContext(), R.color.table_row_alt_bg);
        cCellText   = ContextCompat.getColor(requireContext(), R.color.table_cell_text);
        cTotalBg    = ContextCompat.getColor(requireContext(), R.color.table_total_bg);
        cTotalText  = ContextCompat.getColor(requireContext(), R.color.table_total_text);
        cLabelText  = ContextCompat.getColor(requireContext(), R.color.table_label_text);
        cOnPlayer   = ContextCompat.getColor(requireContext(), R.color.white);

        binding.toolbar.setNavigationOnClickListener(v ->
                Navigation.findNavController(v).popBackStack());

        StepIndicatorHelper.setStep(binding.stepIndicator.getRoot(), 3, step -> {
            if (step == 1) {
                Navigation.findNavController(view).popBackStack(R.id.playersFragment, false);
            } else if (step == 2) {
                Navigation.findNavController(view).popBackStack(R.id.categoriesFragment, false);
            }
        });

        binding.btnCalculate.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_scoring_to_results));

        List<String> players    = safeList(viewModel.getPlayers().getValue());
        List<String> categories = safeList(viewModel.getCategories().getValue());

        buildTable(players, categories);
    }

    private void buildTable(List<String> players, List<String> categories) {
        LinearLayout labelsCol   = binding.labelsColumn;
        LinearLayout playersCols = binding.playerColumns;
        labelsCol.removeAllViews();
        playersCols.removeAllViews();

        float density = getResources().getDisplayMetrics().density;
        int cellH = (int) (CELL_HEIGHT_DP * density);
        int cellW = (int) (CELL_WIDTH_DP  * density);

        labelsCol.addView(makeLabelHeader("Категория", LABEL_WIDTH_DP, CELL_HEIGHT_DP, density));

        for (int p = 0; p < players.size(); p++) {
            LinearLayout col = makePlayerColumn(cellW);
            col.setTag("col_" + p);
            col.addView(makePlayerHeader(players.get(p), CELL_WIDTH_DP, CELL_HEIGHT_DP, density,
                    PlayerColorUtil.getColor(p)));
            playersCols.addView(col);
        }

        for (int c = 0; c < categories.size(); c++) {
            final int catIdx = c;
            boolean shaded = c % 2 == 1;
            int rowBg = shaded ? cRowAlt : cRowBg;

            labelsCol.addView(makeLabelCell(categories.get(c), LABEL_WIDTH_DP, cellH, density, rowBg));

            for (int p = 0; p < players.size(); p++) {
                final int playerIdx = p;
                LinearLayout col = (LinearLayout) playersCols.findViewWithTag("col_" + p);
                if (col == null) continue;

                EditText et = makeScoreCell(cellW, cellH, rowBg);
                suppressWatcher = true;
                et.setText(viewModel.getScore(catIdx, playerIdx));
                suppressWatcher = false;

                et.addTextChangedListener(new TextWatcher() {
                    @Override public void beforeTextChanged(CharSequence s, int st, int c2, int a) {}
                    @Override public void onTextChanged(CharSequence s, int st, int b, int c2) {}
                    @Override
                    public void afterTextChanged(Editable s) {
                        if (suppressWatcher) return;
                        viewModel.setScore(catIdx, playerIdx, s.toString());
                        refreshTotals(players.size());
                    }
                });

                col.addView(et);
            }
        }

        labelsCol.addView(makeTotalLabelCell(LABEL_WIDTH_DP, cellH, density));

        for (int p = 0; p < players.size(); p++) {
            LinearLayout col = (LinearLayout) playersCols.findViewWithTag("col_" + p);
            if (col == null) continue;
            TextView totalTv = makeTotalScoreCell(cellW, cellH,
                    viewModel.getTotalScore(p), PlayerColorUtil.getColor(p));
            totalTv.setTag("total_" + p);
            col.addView(totalTv);
        }
    }

    private void refreshTotals(int playerCount) {
        for (int p = 0; p < playerCount; p++) {
            View tv = binding.playerColumns.findViewWithTag("total_" + p);
            if (tv instanceof TextView) {
                ((TextView) tv).setText(String.valueOf(viewModel.getTotalScore(p)));
            }
        }
    }

    private TextView makeLabelHeader(String text, int widthDp, int heightDp, float density) {
        TextView tv = new TextView(requireContext());
        tv.setLayoutParams(new LinearLayout.LayoutParams(
                (int) (widthDp * density), (int) (heightDp * density)));
        tv.setBackgroundColor(cHeaderBg);
        tv.setTextColor(cHeaderText);
        tv.setTextSize(12);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        return tv;
    }

    private TextView makePlayerHeader(String text, int widthDp, int heightDp, float density, int playerColor) {
        TextView tv = new TextView(requireContext());
        tv.setLayoutParams(new LinearLayout.LayoutParams(
                (int) (widthDp * density), (int) (heightDp * density)));
        tv.setBackgroundColor(playerColor);
        tv.setTextColor(cOnPlayer);
        tv.setTextSize(12);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(8, 0, 8, 0);
        tv.setSingleLine(true);
        tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        return tv;
    }

    private TextView makeLabelCell(String text, int widthDp, int heightPx, float density, int bgColor) {
        TextView tv = new TextView(requireContext());
        tv.setLayoutParams(new LinearLayout.LayoutParams(
                (int) (widthDp * density), heightPx));
        tv.setBackgroundColor(bgColor);
        tv.setTextColor(cLabelText);
        tv.setTextSize(12);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER_VERTICAL);
        tv.setPadding((int) (8 * density), 0, (int) (8 * density), 0);
        tv.setSingleLine(true);
        tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        return tv;
    }

    private EditText makeScoreCell(int widthPx, int heightPx, int bgColor) {
        EditText et = new EditText(requireContext());
        et.setLayoutParams(new LinearLayout.LayoutParams(widthPx, heightPx));
        et.setBackgroundColor(bgColor);
        et.setTextColor(cCellText);
        et.setTextSize(14);
        et.setGravity(Gravity.CENTER);
        et.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
        et.setFilters(new InputFilter[]{ new InputFilter.LengthFilter(6) });
        et.setPadding(4, 0, 4, 0);
        return et;
    }

    private TextView makeTotalLabelCell(int widthDp, int heightPx, float density) {
        TextView tv = new TextView(requireContext());
        tv.setLayoutParams(new LinearLayout.LayoutParams(
                (int) (widthDp * density), heightPx));
        tv.setBackgroundColor(cTotalBg);
        tv.setTextColor(cTotalText);
        tv.setTextSize(13);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setText("Итого");
        tv.setGravity(Gravity.CENTER);
        return tv;
    }

    private TextView makeTotalScoreCell(int widthPx, int heightPx, int score, int playerColor) {
        TextView tv = new TextView(requireContext());
        tv.setLayoutParams(new LinearLayout.LayoutParams(widthPx, heightPx));
        tv.setBackgroundColor(playerColor);
        tv.setTextColor(cOnPlayer);
        tv.setTextSize(15);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setText(String.valueOf(score));
        tv.setGravity(Gravity.CENTER);
        return tv;
    }

    private LinearLayout makePlayerColumn(int widthPx) {
        LinearLayout col = new LinearLayout(requireContext());
        col.setLayoutParams(new LinearLayout.LayoutParams(widthPx,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        col.setOrientation(LinearLayout.VERTICAL);
        return col;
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
