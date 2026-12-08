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
import com.example.mobileexpensetracker.network.FrankfurterApiClient;
import com.example.mobileexpensetracker.presenter.CurrencyConverterPresenter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;


public class CurrencyConverterFragment extends Fragment {

    protected TextView dataUpdate;
    protected Spinner sourceCurrencySpinner;
    protected Button convertedBtn;
    protected EditText etAmountCurrency;

    protected TextView tvLabelPLN;
    protected TextView tvLabelUSD;
    protected TextView tvLabelEUR;
    protected TextView tvLabelCHF;
    protected TextView tvLabelGBP;
    protected TextView tvLabelCAD;

    protected TextView tvAmountPLN;
    protected TextView tvAmountUSD;
    protected TextView tvAmountEUR;
    protected TextView tvAmountCHF;
    protected TextView tvAmountGBP;
    protected TextView tvAmountCAD;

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

        tvLabelPLN = view.findViewById(R.id.tvLabelPLN);
        tvLabelUSD = view.findViewById(R.id.tvLabelUSD);
        tvLabelEUR = view.findViewById(R.id.tvLabelEUR);
        tvLabelCHF = view.findViewById(R.id.tvLabelCHF);
        tvLabelGBP = view.findViewById(R.id.tvLabelGBP);
        tvLabelCAD = view.findViewById(R.id.tvLabelCAD);

        tvAmountPLN = view.findViewById(R.id.tvAmountPLN);
        tvAmountUSD = view.findViewById(R.id.tvAmountUSD);
        tvAmountEUR = view.findViewById(R.id.tvAmountEUR);
        tvAmountCHF = view.findViewById(R.id.tvAmountCHF);
        tvAmountGBP = view.findViewById(R.id.tvAmountGBP);
        tvAmountCAD = view.findViewById(R.id.tvAmountCAD);

        dataUpdate.setText(formattedDate);

        List<String> spinnerCurrencyArray = new ArrayList<String>();
        spinnerCurrencyArray.add("PLN");
        spinnerCurrencyArray.add("USD");
        spinnerCurrencyArray.add("EUR");
        spinnerCurrencyArray.add("CHF");
        spinnerCurrencyArray.add("GBP");
        spinnerCurrencyArray.add("CAD");

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(requireContext(), android.R.layout.simple_spinner_item, spinnerCurrencyArray);

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sourceCurrencySpinner.setAdapter(adapter);

        convertedBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String amount = etAmountCurrency.getText().toString().trim();
                String selectedCurrency = sourceCurrencySpinner.getSelectedItem().toString();

                if(!presenter.ValidateData(requireContext(), amount, selectedCurrency)){
                   return;
                }

                double validAmount = Double.parseDouble(amount);

                new Thread(() -> {
                    try {
                        FrankfurterApiClient api = new FrankfurterApiClient();
                        Map<String, Double> rates = api.getExchangeRate(selectedCurrency);

                        requireActivity().runOnUiThread(() -> {
                            dataUpdate.setText(api.date);
                            tvAmountPLN.setText(String.format("%.2f", validAmount * rates.get("PLN")));
                            tvAmountUSD.setText(String.format("%.2f", validAmount * rates.get("USD")));
                            tvAmountEUR.setText(String.format("%.2f", validAmount * rates.get("EUR")));
                            tvAmountCHF.setText(String.format("%.2f", validAmount * rates.get("CHF")));
                            tvAmountGBP.setText(String.format("%.2f", validAmount * rates.get("GBP")));
                            tvAmountCAD.setText(String.format("%.2f", validAmount * rates.get("CAD")));

                        });
                    } catch (Exception ex) {
                        requireActivity().runOnUiThread(() -> {
                            new AlertDialog.Builder(requireContext())
                                    .setTitle("Error")
                                    .setMessage(ex.getMessage())
                                    .setPositiveButton("OK", null)
                                    .show();
                            convertedBtn.setEnabled(true);
                        });
                    }
                }).start();
            }
        });
    }
}