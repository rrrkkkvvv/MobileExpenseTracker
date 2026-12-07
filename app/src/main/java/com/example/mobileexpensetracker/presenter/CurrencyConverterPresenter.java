package com.example.mobileexpensetracker.presenter;

import android.app.AlertDialog;
import android.content.Context;

import java.net.HttpRetryException;

public class CurrencyConverterPresenter {
    public void ValidateData(Context context, String amountCurrency, String selectedCurrency){

        if(amountCurrency.isEmpty()){
            showError(context, "amount must be more than 0");
        }

        try {
            double amountCurr = Double.parseDouble(amountCurrency);
            if(amountCurr <= 0) {
                showError(context, "amount must be more than 0");
            }

        }catch (NumberFormatException err) {
            showError(context, "Write a valid number");
        }
    }

    private void showError(Context context, String message) {
        new AlertDialog.Builder(context)
                .setTitle("Error")
                .setMessage(message)
                .setPositiveButton("ОК", null)
                .show();
    }

}
