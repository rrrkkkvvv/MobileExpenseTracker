package com.example.mobileexpensetracker.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.mobileexpensetracker.R;
import com.example.mobileexpensetracker.presenter.CurrencyConverterPresenter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;


public class CurrencyConverterFragment extends Fragment  {

    protected TextView dataUpdate;
    protected Spinner sourceCurrencySpinner;
    protected Button convertedBtn;
    protected EditText etAmountCurrency;


    public CurrencyConverterFragment() {
        super(R.layout.fragment_currency_converter);
    }



    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
        String formattedDate = sdf.format(new Date());
        CurrencyConverterPresenter presenter = new CurrencyConverterPresenter();

        dataUpdate = view.findViewById(R.id.dataUpdate);
        sourceCurrencySpinner = view.findViewById(R.id.sourceCurrencySpinner);
        convertedBtn = view.findViewById(R.id.convertedBtn);
        etAmountCurrency = view.findViewById(R.id.etAmountCurrency);

        dataUpdate.setText(formattedDate);

        List<String> spinnerCurrencyArray = new ArrayList<String>();
        spinnerCurrencyArray.add("PLN");
        spinnerCurrencyArray.add("USD");
        spinnerCurrencyArray.add("EUR");
        spinnerCurrencyArray.add("CHF");
        spinnerCurrencyArray.add("GBP");
        spinnerCurrencyArray.add("CAD");

        ArrayAdapter<String> adapter = new ArrayAdapter<String>( requireContext(), android.R.layout.simple_spinner_item, spinnerCurrencyArray);

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        // for spiner
        sourceCurrencySpinner.setAdapter(adapter);

        convertedBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String amount = etAmountCurrency.getText().toString().trim();
                String selectedCurrency = sourceCurrencySpinner.getSelectedItem().toString();
//                System.out.println(amount + selectedCurrency);
                presenter.ValidateData(requireContext(), amount, selectedCurrency);
            }
        });
    }
}
