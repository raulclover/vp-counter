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
        int cActive   = ContextCompat.getColor(ctx, R.color.step_active);
        int cInactive  = ContextCompat.getColor(ctx, R.color.step_inactive);
        int cTextActive  = ContextCompat.getColor(ctx, R.color.step_text_active);
        int cTextInactive = ContextCompat.getColor(ctx, R.color.step_text_inactive);
        int cLabelActive  = ContextCompat.getColor(ctx, R.color.step_label_active);
        int cLabelInactive = ContextCompat.getColor(ctx, R.color.step_label_inactive);

        applyStep(root.findViewById(R.id.step1_circle),
                root.findViewById(R.id.step1_label),
                1, currentStep, "1",
                cActive, cInactive, cTextActive, cTextInactive, cLabelActive, cLabelInactive,
                listener);

        applyStep(root.findViewById(R.id.step2_circle),
                root.findViewById(R.id.step2_label),
                2, currentStep, "2",
                cActive, cInactive, cTextActive, cTextInactive, cLabelActive, cLabelInactive,
                listener);

        applyStep(root.findViewById(R.id.step3_circle),
                root.findViewById(R.id.step3_label),
                3, currentStep, "3",
                cActive, cInactive, cTextActive, cTextInactive, cLabelActive, cLabelInactive,
                listener);
    }

    private static void applyStep(TextView circle, TextView label,
                                  int step, int current,
                                  String number,
                                  int cActive, int cInactive,
                                  int cTextActive, int cTextInactive,
                                  int cLabelActive, int cLabelInactive,
                                  OnStepClickListener listener) {
        if (circle == null) return;

        if (step < current) {
            // Done
            circle.getBackground().setTint(cActive);
            circle.setTextColor(cTextActive);
            circle.setText("✓");
        } else if (step == current) {
            // Active
            circle.getBackground().setTint(cActive);
            circle.setTextColor(cTextActive);
            circle.setText(number);
        } else {
            // Pending
            circle.getBackground().setTint(cInactive);
            circle.setTextColor(cTextInactive);
            circle.setText(number);
        }

        if (label != null) {
            label.setTextColor(step <= current ? cLabelActive : cLabelInactive);
        }

        if (listener != null) {
            View.OnClickListener cl = v -> listener.onStep(step);
            circle.setOnClickListener(cl);
            if (label != null) label.setOnClickListener(cl);
        }
    }
}
