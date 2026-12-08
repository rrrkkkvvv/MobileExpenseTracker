package com.example.mobileexpensetracker;

import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.mobileexpensetracker.fragments.AddTransactionFragment;
import com.example.mobileexpensetracker.fragments.CurrencyConverterFragment;
import com.example.mobileexpensetracker.fragments.DashboardFragment;
import com.example.mobileexpensetracker.fragments.TransactionsFragment;
import com.example.mobileexpensetracker.network.FrankfurterApiClient;

public class MainActivity extends AppCompatActivity {
    private static final String selected_tab = "";
    private int selectedTabId = R.id.navDashboard;

    private LinearLayout bottomNavigation;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        bottomNavigation = findViewById(R.id.bottomNavigation);
        setupNavigation();
        if(savedInstanceState==null){
            navigateTo(R.id.navDashboard);
        }else{
            selectedTabId = savedInstanceState.getInt(
                    selected_tab,
                    R.id.navDashboard
            );
        }
    }
    private void setupNavigation(){
        findViewById(R.id.navDashboard).setOnClickListener(v ->
                navigateTo(R.id.navDashboard));

        findViewById(R.id.navTransactions).setOnClickListener(v ->
                navigateTo(R.id.navTransactions));

        findViewById(R.id.navAddTransaction).setOnClickListener(v ->
                navigateTo(R.id.navAddTransaction));

        findViewById(R.id.navConverter).setOnClickListener(v ->
                navigateTo(R.id.navConverter));
    }
    public void navigateTo(int tabId){
        if(selectedTabId == tabId &&
                getSupportFragmentManager().findFragmentById(R.id.fragmentContainer) !=null
        ){
            return;
        }
        Fragment fragment;

        if(tabId == R.id.navDashboard){
            fragment = new DashboardFragment();
        } else if(tabId == R.id.navTransactions){
            fragment = new TransactionsFragment();
        } else if(tabId == R.id.navAddTransaction){
            fragment = new AddTransactionFragment();
        }else if(tabId == R.id.navConverter){
            fragment = new CurrencyConverterFragment();
        }else{
            return;
        }

        getSupportFragmentManager().beginTransaction().setReorderingAllowed(true).replace(R.id.fragmentContainer, fragment).commit();
        selectedTabId = tabId;

    }
}