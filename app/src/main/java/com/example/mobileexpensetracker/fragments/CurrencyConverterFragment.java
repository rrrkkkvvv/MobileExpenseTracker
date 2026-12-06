package com.example.mobileexpensetracker.fragments;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.mobileexpensetracker.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;


public class CurrencyConverterFragment extends Fragment {

    protected TextView dataUpdate;
    protected Spinner sourceCurrencySpinner;


    public CurrencyConverterFragment() {
        super(R.layout.fragment_currency_converter);
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
        String formattedDate = sdf.format(new Date());

        dataUpdate = view.findViewById(R.id.dataUpdate);
        sourceCurrencySpinner = view.findViewById(R.id.sourceCurrencySpinner);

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
        sourceCurrencySpinner.setAdapter(adapter);


    }
}
