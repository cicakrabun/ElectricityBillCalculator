
package com.example.electricitybillcalculator;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class BillsActivity extends AppCompatActivity {

    ListView listViewBills;
    DatabaseHelper dbHelper;
    Cursor cursor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bills);

        listViewBills = findViewById(R.id.listViewBills);

        dbHelper = new DatabaseHelper(this);

        displayBills();
    }

    private void displayBills() {

        cursor = dbHelper.getAllBills();

        if (cursor == null || cursor.getCount() == 0) {

            Toast.makeText(
                    this,
                    "No saved bills found!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String[] from = {
                "month",
                "finalCost"
        };

        int[] to = {
                R.id.tvBillMonth,
                R.id.tvBillFinalCost
        };

        SimpleCursorAdapter adapter =
                new SimpleCursorAdapter(
                        this,
                        R.layout.row_bill,
                        cursor,
                        from,
                        to,
                        0
                );

        adapter.setViewBinder((view, cursor, columnIndex) -> {

            if (view.getId() == R.id.tvBillFinalCost) {

                double cost = cursor.getDouble(columnIndex);

                ((TextView) view).setText(
                        String.format(
                                Locale.US,
                                "RM %.2f",
                                cost
                        )
                );

                return true;
            }

            return false;
        });

        listViewBills.setAdapter(adapter);

        // Open Bill Detail Page
        listViewBills.setOnItemClickListener(
                (parent, view, position, id) -> {

                    android.content.Intent intent =
                            new android.content.Intent(
                                    BillsActivity.this,
                                    BillDetailActivity.class
                            );

                    intent.putExtra("billId", (int) id);

                    startActivity(intent);
                }
        );
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (cursor != null) {
            cursor.close();
        }
    }
}
