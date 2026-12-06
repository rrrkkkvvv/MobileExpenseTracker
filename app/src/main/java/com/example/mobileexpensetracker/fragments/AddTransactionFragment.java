package com.example.mobileexpensetracker.fragments;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.mobileexpensetracker.R;
import com.example.mobileexpensetracker.data.repository.TransactionRepository;
import com.example.mobileexpensetracker.model.Transaction;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class AddTransactionFragment extends Fragment {
    private RadioGroup transactionTypeGroup;
    private EditText inputTitle;
    private EditText inputAmount;
    private Spinner categorySpinner;
    private DatePicker datePicker;
    private EditText inputDescription;
    private Button buttonSaveTransaction;
    private TransactionRepository transactionRepository;
    private final List<String> expenseCategories = Arrays.asList(
            "Food",
            "Transport",
            "Shopping",
            "Entertainment",
            "Health",
            "Housing",
            "Other"
    );

    private final List<String> incomeCategories = Arrays.asList(
            "Salary",
            "Freelance",
            "Investments",
            "Gift",
            "Other"
    );

    public AddTransactionFragment() {
        super(R.layout.fragment_add_transaction);
    }
    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        transactionRepository = new TransactionRepository(requireContext());
        setupCategorySpinner(expenseCategories);
        setupTransactionTypeListener();

        buttonSaveTransaction.setOnClickListener(v -> saveTransaction());
    }
    private void initializeViews(View view) {
        transactionTypeGroup =
                view.findViewById(R.id.transactionTypeGroup);

        inputTitle = view.findViewById(R.id.inputTitle);
        inputAmount = view.findViewById(R.id.inputAmount);

        categorySpinner =
                view.findViewById(R.id.categorySpinner);

        datePicker = view.findViewById(R.id.datePicker);

        inputDescription =
                view.findViewById(R.id.inputDescription);

        buttonSaveTransaction =
                view.findViewById(R.id.buttonSaveTransaction);
    }

    private void setupCategorySpinner(List<String> categories) {

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                categories
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        categorySpinner.setAdapter(adapter);
    }

    private void setupTransactionTypeListener() {

        transactionTypeGroup.setOnCheckedChangeListener(
                (group, checkedId) -> {

                    if (checkedId == R.id.radioIncome) {
                        setupCategorySpinner(incomeCategories);
                    } else {
                        setupCategorySpinner(expenseCategories);
                    }
                }
        );
    }


    private void saveTransaction() {
        String title = inputTitle.getText().toString().trim();
        String amountText = inputAmount.getText().toString().trim();
        String description = inputDescription.getText().toString().trim();

        boolean isIncome =
                transactionTypeGroup.getCheckedRadioButtonId()
                        == R.id.radioIncome;

        if (title.isEmpty()) {
            inputTitle.setError("Title is required");
            inputTitle.requestFocus();
            return;
        }

        if (amountText.isEmpty()) {
            inputAmount.setError("Amount is required");
            inputAmount.requestFocus();
            return;
        }

        BigDecimal amount;

        try {
            amount = new BigDecimal(amountText);

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                inputAmount.setError("Amount must be greater than zero");
                inputAmount.requestFocus();
                return;
            }

            // zlote to groszy
            amount = amount.setScale(2, RoundingMode.UNNECESSARY);

        } catch (NumberFormatException | ArithmeticException exception) {
            inputAmount.setError("Invalid amount. Use up to 2 decimal places.");
            inputAmount.requestFocus();
            return;
        }

        long amountInGrosz = amount.movePointRight(2).longValueExact();

        String category = categorySpinner.getSelectedItem().toString();

        int day = datePicker.getDayOfMonth();
        int month = datePicker.getMonth() + 1;
        int year = datePicker.getYear();

        String date = String.format(
                Locale.US,
                "%04d-%02d-%02d",
                year,
                month,
                day
        );

        String type = isIncome ? "INCOME" : "EXPENSE";

        Transaction transaction = new Transaction(
                title,
                amountInGrosz,
                type,
                category,
                date,
                description
        );

        long insertedId = transactionRepository.insert(transaction);

        if (insertedId == -1) {
            Toast.makeText(
                    requireContext(),
                    "Failed to save transaction",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Toast.makeText(
                requireContext(),
                "Transaction saved!",
                Toast.LENGTH_SHORT
        ).show();

        android.util.Log.d(
                "AddTransaction",
                "Saved transaction with ID: " + insertedId
        );
    }


}
