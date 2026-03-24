package com.example.conversionapp;

import android.os.Bundle;

import com.google.android.material.snackbar.Snackbar;

import androidx.appcompat.app.AppCompatActivity;

import android.view.View;

import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.example.conversionapp.databinding.ActivityMainBinding;

import android.view.Menu;
import android.view.MenuItem;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {

    private AppBarConfiguration appBarConfiguration;
    private ActivityMainBinding binding;

    Spinner spinnerCategory, spinnerFrom, spinnerTo;
    EditText editTextValue;
    Button buttonConvert;
    TextView textResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ✅ Set layout FIRST
        setContentView(R.layout.activity_main);

        // ✅ Now connect UI
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerFrom = findViewById(R.id.spinnerFrom);
        spinnerTo = findViewById(R.id.spinnerTo);
        editTextValue = findViewById(R.id.editTextValue);
        buttonConvert = findViewById(R.id.buttonConvert);
        textResult = findViewById(R.id.textResult);

        String[] categories = {"Currency", "Fuel", "Temperature"};

        ArrayAdapter<String> categoryAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);

        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        //spinnerCategory.setSelection(0);

        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                String selected = spinnerCategory.getSelectedItem().toString();
                String[] units;

                if (selected.equals("Currency")) {
                    units = new String[]{"USD", "AUD", "EUR", "JPY", "GBP"};
                } else if (selected.equals("Fuel")) {
                    units = new String[]{"mpg", "km/L", "liters", "gallons", "Nautical Mile"};
                } else {
                    units = new String[]{"Celsius", "Fahrenheit", "Kelvin"};
                }

                ArrayAdapter<String> adapter =
                        new ArrayAdapter<>(MainActivity.this,
                                android.R.layout.simple_spinner_item, units);

                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

                spinnerFrom.setAdapter(adapter);
                spinnerTo.setAdapter(adapter);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        buttonConvert.setOnClickListener(v -> {

            String input = editTextValue.getText().toString();

            // ❌ Empty input
            if (input.isEmpty()) {
                textResult.setText("Please enter a value");
                return;
            }

            double value;

            try {
                value = Double.parseDouble(input);
            } catch (Exception e) {
                textResult.setText("Invalid number");
                return;
            }

            String category = spinnerCategory.getSelectedItem().toString();
            String from = spinnerFrom.getSelectedItem().toString();
            String to = spinnerTo.getSelectedItem().toString();

            // ❌ Same unit
            if (from.equals(to)) {
                textResult.setText("Same units selected");
                return;
            }

            // ❌ Negative check (only for Fuel)
            if (category.equals("Fuel") && value < 0) {
                textResult.setText("Fuel values cannot be negative");
                return;
            }

            double result = convert(category, from, to, value);
            textResult.setText("Result: " + String.format("%.2f", result));
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_settings) {
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        return NavigationUI.navigateUp(navController, appBarConfiguration)
                || super.onSupportNavigateUp();
    }

    public double convert(String category, String from, String to, double value) {

        if (category.equals("Currency")) {
            return convertCurrency(from, to, value);
        } else if (category.equals("Fuel")) {
            return convertFuel(from, to, value);
        } else {
            return convertTemperature(from, to, value);
        }
    }

    public double convertCurrency(String from, String to, double value) {

        double usd;

        // Convert everything to USD first
        switch (from) {
            case "USD": usd = value; break;
            case "AUD": usd = value / 1.55; break;
            case "EUR": usd = value / 0.92; break;
            case "JPY": usd = value / 148.50; break;
            case "GBP": usd = value / 0.78; break;
            default: return value;
        }

        // Convert USD to target
        switch (to) {
            case "USD": return usd;
            case "AUD": return usd * 1.55;
            case "EUR": return usd * 0.92;
            case "JPY": return usd * 148.50;
            case "GBP": return usd * 0.78;
            default: return usd;
        }
    }

    public double convertFuel(String from, String to, double value) {

        if (from.equals("mpg") && to.equals("km/L")) {
            return value * 0.425;
        }

        if (from.equals("km/L") && to.equals("mpg")) {
            return value / 0.425;
        }

        if (from.equals("liters") && to.equals("mpg")) {
            return value / 3.785;
        }

        if (from.equals("liters") && to.equals("gallons")) {
            return value / 3.785;
        }

        if (from.equals("gallons") && to.equals("liters")) {
            return value * 3.785;
        }

        return value;
    }

    public double convertTemperature(String from, String to, double value) {

        if (from.equals("Celsius") && to.equals("Fahrenheit")) {
            return (value * 1.8) + 32;
        }

        if (from.equals("Fahrenheit") && to.equals("Celsius")) {
            return (value - 32) / 1.8;
        }

        if (from.equals("Celsius") && to.equals("Kelvin")) {
            return value + 273.15;
        }

        return value;
    }




}
