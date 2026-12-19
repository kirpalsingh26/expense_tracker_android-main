package com.example.expensetracker;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.expensetracker.databinding.ActivityMainBinding;
import com.example.expensetracker.ui.analytics.AnalyticsFragment;
import com.example.expensetracker.ui.budget.BudgetFragment;
import com.example.expensetracker.ui.home.HomeFragment;
import com.example.expensetracker.ui.settings.SettingsFragment;
import com.example.expensetracker.ui.transaction.AddTransactionActivity;
import com.example.expensetracker.utils.ThemeManager;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private Fragment homeFragment = new HomeFragment();
    private Fragment analyticsFragment = new AnalyticsFragment();
    private Fragment budgetFragment = new BudgetFragment();
    private Fragment settingsFragment = new SettingsFragment();
    private Fragment activeFragment = homeFragment;
    private int currentTabId = R.id.nav_home;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeManager.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupFragments(savedInstanceState);
        setupNavigation();
        setupBackNavigation();

        if (savedInstanceState != null) {
            currentTabId = savedInstanceState.getInt("current_tab_id", R.id.nav_home);
            selectTab(currentTabId, false);
        } else {
            selectTab(R.id.nav_home, false);
        }
    }

    private void setupFragments(Bundle savedInstanceState) {
        FragmentManager fm = getSupportFragmentManager();
        if (savedInstanceState == null) {
            fm.beginTransaction()
                    .add(R.id.fragment_container, settingsFragment, "settings").hide(settingsFragment)
                    .add(R.id.fragment_container, budgetFragment, "budget").hide(budgetFragment)
                    .add(R.id.fragment_container, analyticsFragment, "analytics").hide(analyticsFragment)
                    .add(R.id.fragment_container, homeFragment, "home")
                    .commit();
            activeFragment = homeFragment;
        } else {
            homeFragment = fm.findFragmentByTag("home");
            analyticsFragment = fm.findFragmentByTag("analytics");
            budgetFragment = fm.findFragmentByTag("budget");
            settingsFragment = fm.findFragmentByTag("settings");
            if (homeFragment == null) homeFragment = new HomeFragment();
            if (analyticsFragment == null) analyticsFragment = new AnalyticsFragment();
            if (budgetFragment == null) budgetFragment = new BudgetFragment();
            if (settingsFragment == null) settingsFragment = new SettingsFragment();
        }
    }

    private void setupNavigation() {
        binding.tabHome.setOnClickListener(v -> selectTab(R.id.nav_home, true));
        binding.tabAnalytics.setOnClickListener(v -> selectTab(R.id.nav_analytics, true));
        binding.tabBudget.setOnClickListener(v -> selectTab(R.id.nav_budget, true));
        binding.tabSettings.setOnClickListener(v -> selectTab(R.id.nav_settings, true));

        // Prominent Floating Add Transaction Action
        binding.btnCenterAdd.setOnClickListener(v -> {
            v.animate()
                    .scaleX(0.85f)
                    .scaleY(0.85f)
                    .setDuration(90)
                    .withEndAction(() -> {
                        v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120).start();
                        startActivity(new Intent(MainActivity.this, AddTransactionActivity.class));
                    }).start();
        });
    }

    private void setupBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (currentTabId != R.id.nav_home) {
                    selectTab(R.id.nav_home, true);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void selectTab(int tabId, boolean shouldSwitchFragment) {
        currentTabId = tabId;
        updateTabUI(binding.pillHome, binding.iconHome, binding.textHome, tabId == R.id.nav_home);
        updateTabUI(binding.pillAnalytics, binding.iconAnalytics, binding.textAnalytics, tabId == R.id.nav_analytics);
        updateTabUI(binding.pillBudget, binding.iconBudget, binding.textBudget, tabId == R.id.nav_budget);
        updateTabUI(binding.pillSettings, binding.iconSettings, binding.textSettings, tabId == R.id.nav_settings);

        if (shouldSwitchFragment) {
            if (tabId == R.id.nav_home) {
                switchFragment(homeFragment);
            } else if (tabId == R.id.nav_analytics) {
                switchFragment(analyticsFragment);
            } else if (tabId == R.id.nav_budget) {
                switchFragment(budgetFragment);
            } else if (tabId == R.id.nav_settings) {
                switchFragment(settingsFragment);
            }
        }
    }

    private void updateTabUI(LinearLayout pill, ImageView icon, TextView text, boolean isActive) {
        int padH = (int) (14 * getResources().getDisplayMetrics().density);
        int padV = (int) (5 * getResources().getDisplayMetrics().density);
        if (isActive) {
            pill.setBackgroundResource(R.drawable.bg_nav_pill_active);
            pill.setPadding(padH, padV, padH, padV);
            int primaryColor = ContextCompat.getColor(this, R.color.spendly_primary);
            icon.setImageTintList(ColorStateList.valueOf(primaryColor));
            text.setTextColor(primaryColor);
            text.setTypeface(null, Typeface.BOLD);
            pill.setScaleX(0.92f);
            pill.setScaleY(0.92f);
            pill.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .setDuration(160)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        } else {
            pill.setBackground(null);
            pill.setPadding(padH, padV, padH, padV);
            int inactiveColor = ContextCompat.getColor(this, R.color.spendly_nav_inactive);
            icon.setImageTintList(ColorStateList.valueOf(inactiveColor));
            text.setTextColor(inactiveColor);
            text.setTypeface(null, Typeface.NORMAL);
            pill.setScaleX(1.0f);
            pill.setScaleY(1.0f);
        }
    }

    private void switchFragment(Fragment target) {
        if (target != null && target != activeFragment) {
            getSupportFragmentManager().beginTransaction()
                    .hide(activeFragment)
                    .show(target)
                    .commit();
            activeFragment = target;
        }
    }

    public void navigateToTab(int navItemId) {
        selectTab(navItemId, true);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("current_tab_id", currentTabId);
    }
}
