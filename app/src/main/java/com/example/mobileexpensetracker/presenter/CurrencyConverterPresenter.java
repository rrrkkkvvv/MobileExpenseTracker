package com.example.mobileexpensetracker.presenter;

import android.app.AlertDialog;
import android.content.Context;

import com.example.mobileexpensetracker.network.FrankfurterApiClient;

import org.json.JSONException;

import java.io.IOException;
import java.net.HttpRetryException;

public class CurrencyConverterPresenter {

    public boolean ValidateData(Context context, String amountCurrency, String selectedCurrency){

        if(amountCurrency.isEmpty()){
            showError(context, "amount must be more than 0");
            return false;
        }

        try {
            double amountCurr = Double.parseDouble(amountCurrency);
            if(amountCurr <= 0) {
                showError(context, "amount must be more than 0");
                return false;
            }
        }catch (NumberFormatException err) {
            showError(context, "Write a valid number");
            return false;
        }
        return true;
    }

    private void showError(Context context, String message) {
        new AlertDialog.Builder(context)
                .setTitle("Error")
                .setMessage(message)
                .setPositiveButton("ОК", null)
                .show();
    }
}
