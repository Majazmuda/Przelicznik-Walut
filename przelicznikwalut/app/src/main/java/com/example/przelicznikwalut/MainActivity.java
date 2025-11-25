package com.example.przelicznikwalut;

import androidx.appcompat.app.AppCompatActivity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.*;
import java.util.HashMap;

public class MainActivity extends AppCompatActivity {

    private EditText amountInput;
    private Spinner fromCurrencySpinner, toCurrencySpinner;
    private TextView resultText;
    private ImageView fromFlag, toFlag;

    private SharedPreferences prefs;

    private final String[] currencies = {"PLN", "EUR", "USD", "GBP"};

    private final HashMap<String, Double> rates = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences("currency_prefs", MODE_PRIVATE);

        amountInput = findViewById(R.id.amountInput);
        fromCurrencySpinner = findViewById(R.id.fromCurrencySpinner);
        toCurrencySpinner = findViewById(R.id.toCurrencySpinner);
        resultText = findViewById(R.id.resultText);
        fromFlag = findViewById(R.id.fromFlag);
        toFlag = findViewById(R.id.toFlag);

        rates.put("PLN", 1.0);
        rates.put("EUR", 4.30);
        rates.put("USD", 4.00);
        rates.put("GBP", 5.00);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                currencies
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        fromCurrencySpinner.setAdapter(adapter);
        toCurrencySpinner.setAdapter(adapter);

        int savedFrom = prefs.getInt("from_pos", 0);
        int savedTo = prefs.getInt("to_pos", 1);

        fromCurrencySpinner.setSelection(savedFrom);
        toCurrencySpinner.setSelection(savedTo);

        fromCurrencySpinner.setOnItemSelectedListener(listener);
        toCurrencySpinner.setOnItemSelectedListener(listener);

        amountInput.addTextChangedListener(textWatcher);

        convertCurrency();
    }

    private final AdapterView.OnItemSelectedListener listener = new AdapterView.OnItemSelectedListener() {
        @Override
        public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
            updateFlags();
            convertCurrency();
        }

        @Override
        public void onNothingSelected(AdapterView<?> adapterView) { }
    };

    private final TextWatcher textWatcher = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) { }

        @Override
        public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            convertCurrency();
        }

        @Override
        public void afterTextChanged(Editable editable) { }
    };

    private void convertCurrency() {
        String amountStr = amountInput.getText().toString();

        if (amountStr.isEmpty()) {
            resultText.setText("0.00");
            return;
        }

        double amount = Double.parseDouble(amountStr);

        String from = fromCurrencySpinner.getSelectedItem().toString();
        String to = toCurrencySpinner.getSelectedItem().toString();

        prefs.edit()
                .putInt("from_pos", fromCurrencySpinner.getSelectedItemPosition())
                .putInt("to_pos", toCurrencySpinner.getSelectedItemPosition())
                .apply();

        double inPLN = amount * rates.get(from);
        double result = inPLN / rates.get(to);

        resultText.setText(String.format("%.2f %s", result, to));
    }

    private void updateFlags() {
        setFlag(fromFlag, fromCurrencySpinner.getSelectedItem().toString());
        setFlag(toFlag, toCurrencySpinner.getSelectedItem().toString());
    }

    private void setFlag(ImageView view, String currency) {
        switch (currency) {
            case "PLN": view.setImageResource(R.drawable.pln); break;
            case "EUR": view.setImageResource(R.drawable.eur); break;
            case "USD": view.setImageResource(R.drawable.usd); break;
            case "GBP": view.setImageResource(R.drawable.gbp); break;
        }
    }
}
