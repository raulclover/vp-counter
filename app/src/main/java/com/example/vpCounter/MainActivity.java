package com.example.vpCounter;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.vpCounter.ui.ThemeManager;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeManager.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }
}
