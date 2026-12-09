package com.example.mobileexpensetracker.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mobileexpensetracker.R;
import com.example.mobileexpensetracker.model.Transaction;
import com.example.mobileexpensetracker.model.TransactionType;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private List<Transaction> transactions = new ArrayList<>();

    public TransactionAdapter() {
    }

    public TransactionAdapter(List<Transaction> transactions) {
        this.transactions = transactions != null ? transactions : new ArrayList<>();
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions != null ? transactions : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        Transaction transaction = transactions.get(position);
        holder.bind(transaction);
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    static class TransactionViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvTitle;
        private final TextView tvSubtitle;
        private final TextView tvAmount;

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvSubtitle = itemView.findViewById(R.id.tvSubtitle);
            tvAmount = itemView.findViewById(R.id.tvAmount);
        }

        public void bind(Transaction transaction) {
            tvTitle.setText(transaction.getTitle());

            String subtitle = transaction.getDate() + " • " + transaction.getCategory();
            tvSubtitle.setText(subtitle);

            boolean isIncome = TransactionType.INCOME.name().equalsIgnoreCase(transaction.getType());
            double amountValue = transaction.getAmount() / 100.0;
            String prefix = isIncome ? "+" : "-";
            String amountText = String.format(Locale.US, "%s$%.2f", prefix, amountValue);

            tvAmount.setText(amountText);

            if (isIncome) {
                tvAmount.setTextColor(Color.parseColor("#34C759"));
            } else {
                tvAmount.setTextColor(Color.parseColor("#FF2D55"));
            }
        }
    }
}
