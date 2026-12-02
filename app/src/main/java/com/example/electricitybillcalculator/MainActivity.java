
package com.example.electricitybillcalculator;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // Declare components
    Spinner spinnerMonth;
    EditText etUnits;
    SeekBar seekBarRebate;
    TextView tvRebate;
    TextView tvTotalCharges;
    TextView tvFinalCost;

    Button btnCalculate, btnSave, btnViewBills, btnAbout;

    // Declare variables
    double totalCharges = 0;
    double finalCost = 0;
    boolean isCalculated = false;

    // Database
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize database
        dbHelper = new DatabaseHelper(this);

        // Connect XML components
        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);

        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnViewBills = findViewById(R.id.btnViewBills);
        btnAbout = findViewById(R.id.btnAbout);

        // Month Dropdown
        String[] months = {
                "January", "February", "March",
                "April", "May", "June",
                "July", "August", "September",
                "October", "November", "December"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        // Rebate Slider
        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        tvRebate.setText(progress + "%");
                        isCalculated = false;
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        // Calculate Button
        btnCalculate.setOnClickListener(v -> calculateBill());

        // Save Button
        btnSave.setOnClickListener(v -> saveBill());

        // View Saved Bills Button
        btnViewBills.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    BillsActivity.class
            );

            startActivity(intent);
        });

        // About Application Button
        btnAbout.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    AboutActivity.class
            );

            startActivity(intent);
        });

    }

    // Calculate Electricity Bill
    private void calculateBill() {

        String unitsInput = etUnits.getText().toString().trim();

        // Check empty input
        if (unitsInput.isEmpty()) {
            etUnits.setError("Please enter electricity usage");
            etUnits.requestFocus();
            isCalculated = false;
            return;
        }

        int units;

        try {
            units = Integer.parseInt(unitsInput);
        } catch (NumberFormatException e) {
            etUnits.setError("Please enter a valid number");
            etUnits.requestFocus();
            isCalculated = false;
            return;
        }

        // Validate units
        if (units < 1 || units > 1000) {
            etUnits.setError("Enter units between 1 and 1000");
            etUnits.requestFocus();
            isCalculated = false;
            return;
        }

        etUnits.setError(null);

        // Calculate charges based on electricity blocks
        if (units <= 200) {

            totalCharges = units * 0.218;

        } else if (units <= 300) {

            totalCharges =
                    (200 * 0.218) +
                            ((units - 200) * 0.334);

        } else if (units <= 600) {

            totalCharges =
                    (200 * 0.218) +
                            (100 * 0.334) +
                            ((units - 300) * 0.516);

        } else {

            totalCharges =
                    (200 * 0.218) +
                            (100 * 0.334) +
                            (300 * 0.516) +
                            ((units - 600) * 0.546);
        }

        // Get rebate percentage
        int rebate = seekBarRebate.getProgress();

        // Calculate final cost
        finalCost = totalCharges -
                (totalCharges * rebate / 100.0);

        // Display Total Charges
        tvTotalCharges.setText(
                String.format(Locale.US,
                        "RM %.2f", totalCharges)
        );

        // Display Final Cost
        tvFinalCost.setText(
                String.format(Locale.US,
                        "RM %.2f", finalCost)
        );

        isCalculated = true;

        Toast.makeText(
                this,
                "Bill calculated successfully!",
                Toast.LENGTH_SHORT
        ).show();
    }

    // Save Bill into SQLite Database
    private void saveBill() {

        if (!isCalculated) {
            Toast.makeText(
                    this,
                    "Please calculate your bill first!",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();

        int units = Integer.parseInt(
                etUnits.getText().toString().trim()
        );

        int rebate = seekBarRebate.getProgress();

        boolean inserted = dbHelper.insertBill(
                month,
                units,
                rebate,
                totalCharges,
                finalCost
        );

        if (inserted) {

            Toast.makeText(
                    this,
                    "Bill saved successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            isCalculated = false;

        } else {

            Toast.makeText(
                    this,
                    "Failed to save bill!",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
