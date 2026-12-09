package com.example.mobileexpensetracker.fragments;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mobileexpensetracker.R;
import com.example.mobileexpensetracker.adapters.TransactionAdapter;
import com.example.mobileexpensetracker.data.repository.TransactionRepository;
import com.example.mobileexpensetracker.model.Transaction;
import com.example.mobileexpensetracker.model.TransactionType;
import com.example.mobileexpensetracker.utils.Categories;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

public class TransactionsFragment extends Fragment {

    private String defaultFilter = "All";
    private String selectedFilter;

    private ChipGroup chipGroupFilters;
    private RecyclerView recyclerViewTransactions;
    private TransactionAdapter transactionAdapter;
    private TransactionRepository transactionRepository;

    private List<Transaction> allTransactions = new ArrayList<>();

    public TransactionsFragment() {
        super(R.layout.fragment_transactions);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        transactionRepository = new TransactionRepository(requireContext());
        selectedFilter = defaultFilter;

        initializeViews(view);
        setupRecyclerView();
        setupFilterChips();
        loadTransactions();
    }

    private void initializeViews(View view) {
        chipGroupFilters = view.findViewById(R.id.chipGroupFilters);
        recyclerViewTransactions = view.findViewById(R.id.recyclerViewTransactions);
    }

    private void setupRecyclerView() {
        transactionAdapter = new TransactionAdapter();
        recyclerViewTransactions.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerViewTransactions.setAdapter(transactionAdapter);
    }

    private void loadTransactions() {
        allTransactions = transactionRepository.getAll();
        applyFilter();
    }

    private void setupFilterChips() {
        chipGroupFilters.removeAllViews();

        List<String> filters = new ArrayList<>();
        filters.add("All");

        for (TransactionType type : TransactionType.values()) {
            filters.add(type.getLabel());
        }

        filters.addAll(Categories.EXPENSE);
        filters.addAll(Categories.INCOME);

        for (String filter : filters) {
            Chip chip = (Chip) getLayoutInflater().inflate(
                    R.layout.item_filter_chip,
                    chipGroupFilters,
                    false
            );
            chip.setText(filter);
            chip.setCheckable(true);
            chip.setChecked(filter.equals(selectedFilter));
            chip.setTag(filter);

            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (!isChecked) return;

                String chosenFilter = (String) buttonView.getTag();
                onFilterSelected(chosenFilter);
            });

            chipGroupFilters.addView(chip);
        }
    }

    private void onFilterSelected(String filter) {
        selectedFilter = filter;
        applyFilter();
    }

    private void applyFilter() {
        if ("All".equalsIgnoreCase(selectedFilter)) {
            transactionAdapter.setTransactions(allTransactions);
        } else {
            List<Transaction> filtered = new ArrayList<>();
            for (Transaction transaction : allTransactions) {
                if (selectedFilter.equalsIgnoreCase(transaction.getType())
                        || selectedFilter.equalsIgnoreCase(transaction.getCategory())) {
                    filtered.add(transaction);
                }
            }
            transactionAdapter.setTransactions(filtered);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadTransactions();
    }
}
