package com.utkarsh.currencyconverter;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import android.widget.ArrayAdapter;

import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText etAmount;
    private TextInputLayout tilAmount;
    private TextInputLayout tilFromCurrency;
    private TextInputLayout tilToCurrency;
    private MaterialAutoCompleteTextView dropdownFrom;
    private MaterialAutoCompleteTextView dropdownTo;
    private MaterialButton btnConvert;
    private MaterialButton btnSwap;
    private MaterialCardView cardResult;
    private View tvFromAmount;
    private View tvResultAmount;
    private View tvExchangeRate;

    private final String[] currencies = {"INR", "USD", "JPY", "EUR"};
    private final Map<String, Double> conversionRates = new HashMap<>();
    private final DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
    private final DecimalFormat rateFormat = new DecimalFormat("0.00");

    private static final String KEY_FROM_CURRENCY = "from_currency";
    private static final String KEY_TO_CURRENCY = "to_currency";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SettingsActivity.applyTheme(this);

        setContentView(R.layout.activity_main);

        initializeConversionRates();
        initializeViews();
        setupDropdowns(savedInstanceState);
        setupListeners();
    }

    private void initializeConversionRates() {
        conversionRates.put("INR", 83.5);
        conversionRates.put("USD", 1.0);
        conversionRates.put("JPY", 149.5);
        conversionRates.put("EUR", 0.92);
    }

    private void initializeViews() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        etAmount = findViewById(R.id.et_amount);
        tilAmount = findViewById(R.id.til_amount);
        tilFromCurrency = findViewById(R.id.til_from_currency);
        tilToCurrency = findViewById(R.id.til_to_currency);
        dropdownFrom = findViewById(R.id.dropdown_from);
        dropdownTo = findViewById(R.id.dropdown_to);
        btnConvert = findViewById(R.id.btn_convert);
        btnSwap = findViewById(R.id.btn_swap);
        cardResult = findViewById(R.id.card_result);
        tvFromAmount = findViewById(R.id.tv_from_amount);
        tvResultAmount = findViewById(R.id.tv_result_amount);
        tvExchangeRate = findViewById(R.id.tv_exchange_rate);
    }

    private void setupDropdowns(Bundle savedInstanceState) {
        // Create separate adapters for each dropdown to avoid shared state issues
        ArrayAdapter<String> adapterFrom = new ArrayAdapter<>(this, R.layout.dropdown_item, currencies);
        ArrayAdapter<String> adapterTo = new ArrayAdapter<>(this, R.layout.dropdown_item, currencies);

        dropdownFrom.setAdapter(adapterFrom);
        dropdownTo.setAdapter(adapterTo);

        // Only set defaults if no saved state exists
        if (savedInstanceState == null) {
            dropdownFrom.setText("USD", false);
            dropdownTo.setText("INR", false);
        } else {
            // Restore saved values
            String savedFrom = savedInstanceState.getString(KEY_FROM_CURRENCY, "USD");
            String savedTo = savedInstanceState.getString(KEY_TO_CURRENCY, "INR");
            dropdownFrom.setText(savedFrom, false);
            dropdownTo.setText(savedTo, false);
        }

        // Ensure dropdown shows all items properly
        dropdownFrom.setThreshold(100); // Prevent filtering
        dropdownTo.setThreshold(100); // Prevent filtering
    }

    private void setupListeners() {
        btnConvert.setOnClickListener(v -> performConversion());

        btnSwap.setOnClickListener(v -> {
            String fromCurrency = dropdownFrom.getText().toString();
            String toCurrency = dropdownTo.getText().toString();

            dropdownFrom.setText(toCurrency, false);
            dropdownTo.setText(fromCurrency, false);

            if (cardResult.getVisibility() == View.VISIBLE) {
                performConversion();
            }
        });

        dropdownFrom.setOnItemClickListener((parent, view, position, id) -> {
            if (cardResult.getVisibility() == View.VISIBLE) {
                performConversion();
            }
        });

        dropdownTo.setOnItemClickListener((parent, view, position, id) -> {
            if (cardResult.getVisibility() == View.VISIBLE) {
                performConversion();
            }
        });
    }

    private void performConversion() {
        String amountStr = etAmount.getText() != null ? etAmount.getText().toString().trim() : "";

        if (amountStr.isEmpty()) {
            tilAmount.setError("Please enter an amount");
            return;
        }

        tilAmount.setError(null);

        try {
            double amount = Double.parseDouble(amountStr);
            String fromCurrency = dropdownFrom.getText().toString();
            String toCurrency = dropdownTo.getText().toString();

            if (fromCurrency.isEmpty() || toCurrency.isEmpty()) {
                return;
            }

            double fromRate = conversionRates.getOrDefault(fromCurrency, 1.0);
            double toRate = conversionRates.getOrDefault(toCurrency, 1.0);

            double result = amount * (toRate / fromRate);
            double singleUnitRate = toRate / fromRate;

            ((android.widget.TextView) tvFromAmount).setText(
                    getString(R.string.result_from_format,
                            decimalFormat.format(amount), fromCurrency)
            );
            ((android.widget.TextView) tvResultAmount).setText(
                    getString(R.string.result_to_format,
                            decimalFormat.format(result), toCurrency)
            );
            ((android.widget.TextView) tvExchangeRate).setText(
                    getString(R.string.result_rate_format,
                            fromCurrency, rateFormat.format(singleUnitRate), toCurrency)
            );

            cardResult.setVisibility(View.VISIBLE);

        } catch (NumberFormatException e) {
            tilAmount.setError("Invalid amount");
        }
    }

    @Override
    public boolean onCreateOptionsMenu(@NonNull Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_settings) {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (dropdownFrom != null && dropdownTo != null) {
            outState.putString(KEY_FROM_CURRENCY, dropdownFrom.getText().toString());
            outState.putString(KEY_TO_CURRENCY, dropdownTo.getText().toString());
        }
    }
}
