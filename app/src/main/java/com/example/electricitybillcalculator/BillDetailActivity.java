
package com.example.electricitybillcalculator;

import android.database.Cursor;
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

public class BillDetailActivity extends AppCompatActivity {

    Spinner spinnerDetailMonth;
    EditText etDetailUnits;
    SeekBar seekBarDetailRebate;

    TextView tvDetailRebate;
    TextView tvDetailTotal;
    TextView tvDetailFinal;

    Button btnUpdateBill, btnDeleteBill;

    DatabaseHelper dbHelper;

    int billId;
    double totalCharges;
    double finalCost;

    String[] months = {
            "January", "February", "March",
            "April", "May", "June",
            "July", "August", "September",
            "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_detail);

        // Initialize database
        dbHelper = new DatabaseHelper(this);

        // Connect components
        spinnerDetailMonth = findViewById(R.id.spinnerDetailMonth);
        etDetailUnits = findViewById(R.id.etDetailUnits);
        seekBarDetailRebate = findViewById(R.id.seekBarDetailRebate);

        tvDetailRebate = findViewById(R.id.tvDetailRebate);
        tvDetailTotal = findViewById(R.id.tvDetailTotal);
        tvDetailFinal = findViewById(R.id.tvDetailFinal);

        btnUpdateBill = findViewById(R.id.btnUpdateBill);
        btnDeleteBill = findViewById(R.id.btnDeleteBill);

        // Setup month dropdown
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerDetailMonth.setAdapter(adapter);

        // Get selected bill ID
        billId = getIntent().getIntExtra("billId", -1);

        if (billId == -1) {
            Toast.makeText(this,
                    "Bill not found!",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load bill information
        loadBillDetails();

        // Rebate slider
        seekBarDetailRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        tvDetailRebate.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        // Update button
        btnUpdateBill.setOnClickListener(v -> updateBill());

        // Delete button
        btnDeleteBill.setOnClickListener(v -> deleteBill());
    }

    // Load selected bill
    private void loadBillDetails() {

        Cursor cursor = dbHelper.getBillById(billId);

        if (cursor != null) {

            if (cursor.moveToFirst()) {

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow("month")
                );

                int units = cursor.getInt(
                        cursor.getColumnIndexOrThrow("units")
                );

                int rebate = cursor.getInt(
                        cursor.getColumnIndexOrThrow("rebate")
                );

                totalCharges = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("totalCharges")
                );

                finalCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("finalCost")
                );

                spinnerDetailMonth.setSelection(
                        getMonthPosition(month)
                );

                etDetailUnits.setText(String.valueOf(units));

                seekBarDetailRebate.setProgress(rebate);

                tvDetailRebate.setText(rebate + "%");

                displayResults();
            } else {
                Toast.makeText(this,
                        "Bill record not found!",
                        Toast.LENGTH_SHORT).show();
                finish();
            }

            cursor.close();
        }
    }

    // Find month position
    private int getMonthPosition(String month) {

        for (int i = 0; i < months.length; i++) {

            if (months[i].equals(month)) {
                return i;
            }
        }

        return 0;
    }

    // Calculate charges
    private void calculateCharges(int units) {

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

        int rebate = seekBarDetailRebate.getProgress();

        finalCost = totalCharges -
                (totalCharges * rebate / 100.0);
    }

    // Display calculation results
    private void displayResults() {

        tvDetailTotal.setText(
                String.format(Locale.US,
                        "RM %.2f", totalCharges)
        );

        tvDetailFinal.setText(
                String.format(Locale.US,
                        "RM %.2f", finalCost)
        );
    }

    // Update bill
    private void updateBill() {

        String unitsInput =
                etDetailUnits.getText().toString().trim();

        if (unitsInput.isEmpty()) {

            etDetailUnits.setError("Please enter electricity usage");
            return;
        }

        int units;

        try {
            units = Integer.parseInt(unitsInput);
        } catch (NumberFormatException e) {
            etDetailUnits.setError("Enter a valid number");
            return;
        }

        if (units < 1 || units > 1000) {

            etDetailUnits.setError(
                    "Enter units between 1 and 1000"
            );
            return;
        }

        etDetailUnits.setError(null);

        String month =
                spinnerDetailMonth.getSelectedItem().toString();

        int rebate = seekBarDetailRebate.getProgress();

        calculateCharges(units);

        boolean updated = dbHelper.updateBill(
                billId,
                month,
                units,
                rebate,
                totalCharges,
                finalCost
        );

        if (updated) {

            displayResults();

            Toast.makeText(this,
                    "Bill updated successfully!",
                    Toast.LENGTH_SHORT).show();

        } else {

            Toast.makeText(this,
                    "Failed to update bill!",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // Delete bill
    private void deleteBill() {

        boolean deleted = dbHelper.deleteBill(billId);

        if (deleted) {

            Toast.makeText(this,
                    "Bill deleted successfully!",
                    Toast.LENGTH_SHORT).show();

            finish();

        } else {

            Toast.makeText(this,
                    "Failed to delete bill!",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
