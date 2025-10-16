package com.Islamiclovestatus;

import android.app.DatePickerDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    EditText inputDate;
    Button btnGenerate, btnReset, btnCopy, btnShare;
    TextView textResult;

    int pickedDay = -1, pickedMonth = -1, pickedYear = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputDate = findViewById(R.id.inputDate);
        btnGenerate = findViewById(R.id.btnGenerate);
        btnReset = findViewById(R.id.btnReset);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        textResult = findViewById(R.id.textResult);

        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        // Date picker on EditText
        inputDate.setOnClickListener(v -> showDatePicker());

        btnGenerate.setOnClickListener(v -> generateLuckyColor());
        btnReset.setOnClickListener(v -> resetAll());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
    }

    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = pickedYear > 0 ? pickedYear : calendar.get(Calendar.YEAR);
        int month = pickedMonth > 0 ? pickedMonth : calendar.get(Calendar.MONTH);
        int day = pickedDay > 0 ? pickedDay : calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePicker = new DatePickerDialog(this, (view, y, m, d) -> {
            pickedYear = y;
            pickedMonth = m + 1; // Calendar MONTH is 0-based
            pickedDay = d;
            inputDate.setText(String.format("%02d/%02d/%04d", pickedDay, pickedMonth, pickedYear));
        }, year, month, day);

        datePicker.show();
    }

    private void generateLuckyColor() {
        String dateStr = inputDate.getText().toString().trim();
        if (TextUtils.isEmpty(dateStr) || pickedDay < 0 || pickedMonth < 0 || pickedYear < 0) {
            Toast.makeText(this, "Please select your birthdate.", Toast.LENGTH_SHORT).show();
            return;
        }
        // Format: "#DDMMYYYY"
        String hex = String.format("#%02d%02d%04d", pickedDay, pickedMonth, pickedYear);
        StringBuilder result = new StringBuilder();
        result.append("Lucky Color for ").append(dateStr).append(":\n");
        result.append("HEX Code: ").append(hex);

        textResult.setText(result.toString());

        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void resetAll() {
        inputDate.setText("");
        pickedDay = pickedMonth = pickedYear = -1;
        textResult.setText("");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }

    private void copyResult() {
        String result = textResult.getText().toString();
        if (!result.isEmpty()) {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Lucky Color", result);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Color info copied to clipboard!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Nothing to copy!", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareResult() {
        String result = textResult.getText().toString();
        if (!result.isEmpty()) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, result);
            startActivity(Intent.createChooser(shareIntent, "Share Lucky Color"));
        } else {
            Toast.makeText(this, "Nothing to share!", Toast.LENGTH_SHORT).show();
        }
    }
}