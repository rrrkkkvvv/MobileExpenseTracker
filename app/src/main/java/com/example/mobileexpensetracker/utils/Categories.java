package com.example.mobileexpensetracker.utils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class Categories {

    public static final List<String> EXPENSE =
            Collections.unmodifiableList(Arrays.asList(
                    "Food",
                    "Transport",
                    "Shopping",
                    "Entertainment",
                    "Health",
                    "Housing",
                    "Other"
            ));

    public static final List<String> INCOME =
            Collections.unmodifiableList(Arrays.asList(
                    "Salary",
                    "Freelance",
                    "Investments",
                    "Gift",
                    "Other"
            ));

    private Categories() {

    }
}
