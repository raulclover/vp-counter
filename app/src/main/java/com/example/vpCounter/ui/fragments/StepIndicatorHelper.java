package com.example.vpCounter.ui.fragments;

import android.content.Context;
import android.view.View;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.vpCounter.R;

public class StepIndicatorHelper {

    public interface OnStepClickListener {
        void onStep(int step);
    }

    public static void setStep(View root, int currentStep) {
        setStep(root, currentStep, null);
    }

    public static void setStep(View root, int currentStep, OnStepClickListener listener) {
        Context ctx = root.getContext();
        int active        = ContextCompat.getColor(ctx, R.color.step_active);
        int inactive      = ContextCompat.getColor(ctx, R.color.step_inactive);
        int textActive    = ContextCompat.getColor(ctx, R.color.step_text_active);
        int textInactive  = ContextCompat.getColor(ctx, R.color.step_text_inactive);
        int labelActive   = ContextCompat.getColor(ctx, R.color.step_label_active);
        int labelInactive = ContextCompat.getColor(ctx, R.color.step_label_inactive);

        applyCircle(root.findViewById(R.id.step1_circle), 1, currentStep, active, inactive, textActive, textInactive);
        applyCircle(root.findViewById(R.id.step2_circle), 2, currentStep, active, inactive, textActive, textInactive);
        applyCircle(root.findViewById(R.id.step3_circle), 3, currentStep, active, inactive, textActive, textInactive);

        applyLabel(root.findViewById(R.id.step1_label), 1, currentStep, labelActive, labelInactive);
        applyLabel(root.findViewById(R.id.step2_label), 2, currentStep, labelActive, labelInactive);
        applyLabel(root.findViewById(R.id.step3_label), 3, currentStep, labelActive, labelInactive);

        View line12 = root.findViewById(R.id.line_1_2);
        View line23 = root.findViewById(R.id.line_2_3);
        if (line12 != null) line12.setBackgroundColor(currentStep > 1 ? active : inactive);
        if (line23 != null) line23.setBackgroundColor(currentStep > 2 ? active : inactive);

        wireClick(root.findViewById(R.id.step1_circle), root.findViewById(R.id.step1_label), 1, listener);
        wireClick(root.findViewById(R.id.step2_circle), root.findViewById(R.id.step2_label), 2, listener);
        wireClick(root.findViewById(R.id.step3_circle), root.findViewById(R.id.step3_label), 3, listener);
    }

    private static void wireClick(View circle, View label, int step, OnStepClickListener listener) {
        View.OnClickListener l = listener == null ? null : v -> listener.onStep(step);
        if (circle != null) {
            circle.setOnClickListener(l);
            circle.setClickable(listener != null);
        }
        if (label != null) {
            label.setOnClickListener(l);
            label.setClickable(listener != null);
        }
    }

    private static void applyCircle(TextView tv, int step, int current,
                                    int active, int inactive, int textActive, int textInactive) {
        if (tv == null) return;
        boolean isActive = step <= current;
        tv.getBackground().setTint(isActive ? active : inactive);
        tv.setTextColor(isActive ? textActive : textInactive);
        tv.setText(String.valueOf(step));
    }

    private static void applyLabel(TextView tv, int step, int current, int active, int inactive) {
        if (tv == null) return;
        tv.setTextColor(step <= current ? active : inactive);
    }
}
