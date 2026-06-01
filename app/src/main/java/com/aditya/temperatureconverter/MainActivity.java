package com.aditya.temperatureconverter;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText etTemperature;
    private Spinner unitSpinner;
    private TextView tvCelsiusResult, tvFahrenheitResult, tvKelvinResult;
    private Button btnConvert;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Edge-to-edge setup
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        
        setContentView(R.layout.activity_main);

        etTemperature = findViewById(R.id.etTemperature);
        unitSpinner = findViewById(R.id.unitSpinner);
        tvCelsiusResult = findViewById(R.id.tvCelsiusResult);
        tvFahrenheitResult = findViewById(R.id.tvFahrenheitResult);
        tvKelvinResult = findViewById(R.id.tvKelvinResult);
        btnConvert = findViewById(R.id.btnConvert);

        setupSpinner();
        setupListeners();
    }

    private void setupSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.temp_units, R.layout.spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        unitSpinner.setAdapter(adapter);
    }

    private void setupListeners() {
        // Trigger conversion on button click
        btnConvert.setOnClickListener(v -> performConversion());

        // Also trigger conversion when 'Done' is pressed on keyboard
        etTemperature.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                performConversion();
                return true;
            }
            return false;
        });

        // Clear results when unit changes (optional, keeps UI clean)
        unitSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                clearResults();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void performConversion() {
        String input = etTemperature.getText().toString().trim();
        if (input.isEmpty()) {
            clearResults();
            return;
        }

        try {
            double value = Double.parseDouble(input);
            int selectedPosition = unitSpinner.getSelectedItemPosition();

            double celsius, fahrenheit, kelvin;

            // 0: Celsius, 1: Fahrenheit, 2: Kelvin
            switch (selectedPosition) {
                case 0: // Celsius
                    celsius = value;
                    fahrenheit = (celsius * 9 / 5) + 32;
                    kelvin = celsius + 273.15;
                    break;
                case 1: // Fahrenheit
                    fahrenheit = value;
                    celsius = (fahrenheit - 32) * 5 / 9;
                    kelvin = celsius + 273.15;
                    break;
                case 2: // Kelvin
                    kelvin = value;
                    celsius = kelvin - 273.15;
                    fahrenheit = (celsius * 9 / 5) + 32;
                    break;
                default:
                    return;
            }

            displayResults(celsius, fahrenheit, kelvin);
        } catch (NumberFormatException e) {
            clearResults();
        }
    }

    private void displayResults(double c, double f, double k) {
        tvCelsiusResult.setText(String.format(Locale.getDefault(), "%.2f °C", c));
        tvFahrenheitResult.setText(String.format(Locale.getDefault(), "%.2f °F", f));
        tvKelvinResult.setText(String.format(Locale.getDefault(), "%.2f K", k));
    }

    private void clearResults() {
        tvCelsiusResult.setText("0.00 °C");
        tvFahrenheitResult.setText("32.00 °F");
        tvKelvinResult.setText("273.15 K");
    }
}