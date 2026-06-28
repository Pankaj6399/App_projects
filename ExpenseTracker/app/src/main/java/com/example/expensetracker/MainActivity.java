package com.example.expensetracker;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    DatabaseHelper db;
    RecyclerView recyclerView;
    ExpenseAdapter adapter;
    ArrayList<Expense> expenseList;
    Button saveBtn;
    EditText titleInput, amountInput;
    TextView totalText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);

        titleInput = findViewById(R.id.titleInput);
        amountInput = findViewById(R.id.amountInput);
        saveBtn = findViewById(R.id.saveBtn);
        totalText = findViewById(R.id.totalText);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        saveBtn.setOnClickListener(v -> saveExpense());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadExpenses();
    }

    private void saveExpense() {
        String title = titleInput.getText().toString().trim();
        String amountStr = amountInput.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(this, "Enter title", Toast.LENGTH_SHORT).show();
            return;
        }
        if (amountStr.isEmpty()) {
            Toast.makeText(this, "Enter amount", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
            return;
        }

        long id = db.addExpense(title, amount);
        if (id != -1) {
            Toast.makeText(this, "Expense saved", Toast.LENGTH_SHORT).show();
            titleInput.setText("");
            amountInput.setText("");
            loadExpenses();
        } else {
            Toast.makeText(this, "Save failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadExpenses() {
        expenseList = new ArrayList<>();
        Cursor cursor = db.getAllExpenses();
        while (cursor.moveToNext()) {
            expenseList.add(new Expense(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("title")),
                    cursor.getDouble(cursor.getColumnIndexOrThrow("amount"))
            ));
        }
        cursor.close();
        adapter = new ExpenseAdapter(expenseList);
        recyclerView.setAdapter(adapter);

        double total = db.getTotalAmount();
        totalText.setText(String.format("Total: ₹ %.2f", total));
    }
}
