package com.example.mobileexpensetracker.fragments;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.Calendar;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.mobileexpensetracker.R;
import com.example.mobileexpensetracker.data.repository.TransactionRepository;
import com.example.mobileexpensetracker.model.CategorySlice;
import com.example.mobileexpensetracker.model.Period;
import com.example.mobileexpensetracker.model.Transaction;
import com.example.mobileexpensetracker.model.TransactionType;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class DashboardFragment extends Fragment {

    private static final int[] CATEGORY_COLORS = {
            Color.parseColor("#E57373"),
            Color.parseColor("#64B5F6"),
            Color.parseColor("#81C784"),
            Color.parseColor("#FFB74D"),
            Color.parseColor("#BA68C8"),
            Color.parseColor("#4DD0E1"),
            Color.parseColor("#F06292"),
            Color.parseColor("#AED581"),
            Color.parseColor("#FFD54F"),
            Color.parseColor("#90A4AE")
    };

    private final String currencyCode = "PLN";
    private final Period defaultPeriod = Period.WEEK;
    private Period selectedPeriod;

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final ZoneId appZoneId = ZoneId.systemDefault();

    private TransactionRepository transactionRepository;

    private TextView textViewCurrentDate;
    private TextView textViewPeriodSpending;
    private TextView textViewTotalBalance;
    private TextView textViewTotalIncome;
    private TextView textViewTotalExpenses;

    private Button buttonFilterWeek;
    private Button buttonFilterMonth;
    private Button buttonFilterYear;

    private PieChart pieChartExpenses;

    public DashboardFragment() {
        super(R.layout.fragment_dashboard);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        transactionRepository = new TransactionRepository(requireContext());

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        selectedPeriod = defaultPeriod;

        initializeViews(view);
        setupListeners();
        setupPieChartExpenses();

        refreshAll(defaultPeriod);
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshAll(selectedPeriod);
    }

    private void refreshAll(Period period) {
        List<Transaction> transactions = transactionRepository.getAll();

        updateCurrentDate();
        updateTotals(transactions);

        applyFilters(period);
    }

    //region Init
    private void initializeViews(View view) {

        textViewCurrentDate =
                view.findViewById(R.id.textViewCurrentDate);
        textViewTotalBalance =
                view.findViewById(R.id.textViewTotalBalance);
        textViewTotalIncome =
                view.findViewById(R.id.textViewTotalIncome);
        textViewTotalExpenses =
                view.findViewById(R.id.textViewTotalExpenses);
        textViewPeriodSpending =
                view.findViewById(R.id.textViewPeriodSpending);

        buttonFilterWeek =
                view.findViewById(R.id.buttonFilterWeek);
        buttonFilterMonth =
                view.findViewById(R.id.buttonFilterMonth);
        buttonFilterYear =
                view.findViewById(R.id.buttonFilterYear);

        pieChartExpenses =
                view.findViewById(R.id.pieChartExpenses);
    }
    //endregion

    //region Setup
    private void setupListeners() {
        buttonFilterWeek.setOnClickListener(v -> {
            selectedPeriod = Period.WEEK;
            applyFilters(selectedPeriod);
        });
        buttonFilterMonth.setOnClickListener(v -> {
            selectedPeriod = Period.MONTH;
            applyFilters(selectedPeriod);
        });
        buttonFilterYear.setOnClickListener(v -> {
            selectedPeriod = Period.YEAR;
            applyFilters(selectedPeriod);
        });
    }

    private void setupPieChartExpenses() {
        pieChartExpenses.setDrawEntryLabelsEnabled(false);
        pieChartExpenses.setHoleRadius(65f);
        pieChartExpenses.getDescription().setEnabled(false);

        Legend legend = pieChartExpenses.getLegend();
        legend.setEnabled(true);
        legend.setWordWrapEnabled(true);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
    }
    //endregion

    //region Update
    private void updateCurrentDate() {
        String monthName = Calendar.getInstance().getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.US);
        String year = String.valueOf(Calendar.getInstance().get(Calendar.YEAR));
        String text = String.join(" ", monthName, year);
        textViewCurrentDate.setText(text);
    }

    private void updateTotals(List<Transaction> transactions) {
        long incomeCents = transactions.stream()
                .filter(t -> TransactionType.INCOME.name().equals(t.getType()))
                .mapToLong(Transaction::getAmount)
                .sum();

        long expenseCents = transactions.stream()
                .filter(t -> TransactionType.EXPENSE.name().equals(t.getType()))
                .mapToLong(Transaction::getAmount)
                .sum();

        long balanceCents = incomeCents - expenseCents;

        textViewTotalBalance.setText(formatMoney(balanceCents));
        textViewTotalIncome.setText(formatMoney(incomeCents));
        textViewTotalExpenses.setText(formatMoney(expenseCents));
    }

    private void updatePeriodSpending(Period period) {
       String text;
       switch(period) {
           case YEAR:
               text = getString(R.string.spending_year);
               break;
           case MONTH:
               text = getString(R.string.spending_month);
               break;
           case WEEK:
           default:
               text = getString(R.string.spending_week);
               break;
       }

        textViewPeriodSpending.setText(text);
    }

    private void updatePieChartExpenses(Period period) {

        List<CategorySlice> slices = getExpensesForPeriod(period);
        buildAndApplyChartData(slices);
    }
    //endregion

    //region Other
    private String formatMoney(long amountCents) {
        return String.format(Locale.US, "%s%,.2f", currencyCode, amountCents / 100f);
    }

    private void applyFilters(Period period) {
        updatePeriodSpending(period);
        updatePieChartExpenses(period);
    }

    private List<CategorySlice> getExpensesForPeriod(Period period) {
        List<CategorySlice> slices = new ArrayList<>();

        transactionRepository.getAll().stream()
                .filter(t -> TransactionType.EXPENSE.name().equals(t.getType()))
                .filter(t -> isTransactionInPeriod(t, period, appZoneId))
                .collect(Collectors.groupingBy(Transaction::getCategory))
                .forEach((category, items) -> {

                    long sum = items.stream()
                            .mapToLong(Transaction::getAmount)
                            .sum();

                    if (sum > 0) {
                        float value = sum / 100f;
                        slices.add(new CategorySlice(category, value, getCategoryColor(category)));
                    }
                });
        return slices;
    }

    private int getCategoryColor(String category) {
        if (category == null)
            return -1;
        int index = Math.floorMod(category.hashCode(), CATEGORY_COLORS.length);
        return CATEGORY_COLORS[index];
    }

    private void buildAndApplyChartData(List<CategorySlice> slices) {

        if (slices.isEmpty()) {
            pieChartExpenses.clear();
            pieChartExpenses.invalidate();
            return;
        }

        List<PieEntry<Void>> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        for (CategorySlice slice : slices) {
            entries.add(new PieEntry<>(slice.value, slice.label, null, null));
            colors.add(slice.color);
        }

        PieDataSet<Void> dataSet = new PieDataSet<>(entries, "");
        dataSet.setColors(colors);
        dataSet.setDrawValuesEnabled(false);

        PieData data = new PieData(dataSet);
        pieChartExpenses.setData(data);
        pieChartExpenses.invalidate();
    }

    private boolean isTransactionInPeriod(Transaction t, Period period, ZoneId zone) {
        if (period == null)
            return false;

        LocalDate today = LocalDate.now(zone);

        LocalDate tLocalDate = parseTransactionDate(t);
        if (tLocalDate == null)
            return false;

        switch(period) {
            case WEEK:
                LocalDate startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                return !tLocalDate.isBefore(startOfWeek);
            case MONTH:
                LocalDate startOfMonth = today.withDayOfMonth(1);
                return !tLocalDate.isBefore(startOfMonth);
            case YEAR:
                LocalDate startOfYear = today.withDayOfYear(1);
                return !tLocalDate.isBefore(startOfYear);
            default:
                return false;
        }
    }

    private LocalDate parseTransactionDate(Transaction t) {
        String rawDate = t.getDate();
        if (rawDate == null || rawDate.isBlank()) {
            return null;
        }

        try {
            return LocalDate.parse(rawDate.trim(), DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            android.util.Log.w("TrackerErrors", "Failed to parse date: " + rawDate, e);
            return null;
        }
    }

    //endregion

}
