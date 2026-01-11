package io.mobojoy.pvt;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextScreenHours, editTextBrightness;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textScreenPressureResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextScreenHours = findViewById(R.id.editTextScreenHours);
        editTextBrightness = findViewById(R.id.editTextBrightness);
        btnCalculate = findViewById(R.id.btnCalculateScreenPressure);
        btnCopy = findViewById(R.id.btnCopyScreenPressure);
        btnShare = findViewById(R.id.btnShareScreenPressure);
        btnReset = findViewById(R.id.btnResetScreenPressure);
        resultCard = findViewById(R.id.resultCardScreenPressure);
        textScreenPressureResult = findViewById(R.id.textScreenPressureResult);

        resultCard.setVisibility(View.VISIBLE);
        textScreenPressureResult.setText("Eye strain level will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateEyeStrain());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateEyeStrain() {
        String hoursStr = editTextScreenHours.getText().toString().trim();
        String brightnessStr = editTextBrightness.getText().toString().trim();

        if (hoursStr.isEmpty() || brightnessStr.isEmpty()) {
            Toast.makeText(this, "Enter both screen hours and brightness.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            float hours = Float.parseFloat(hoursStr);
            int brightness = Integer.parseInt(brightnessStr);

            if (hours < 0 || brightness < 1 || brightness > 10) {
                resultText = "Hours ≥0, Brightness 1–10.";
            } else {
                float score = hours * brightness;
                String strain;
                if (score < 10) strain = "Low";
                else if (score < 20) strain = "Moderate";
                else if (score < 30) strain = "High";
                else strain = "Extreme";
                resultText = "Eye Strain Level: " + strain;
            }

            textScreenPressureResult.setText(resultText);
            btnCopy.setVisibility(resultText.startsWith("Eye Strain Level:") ? View.VISIBLE : View.GONE);
            btnShare.setVisibility(resultText.startsWith("Eye Strain Level:") ? View.VISIBLE : View.GONE);

        } catch (NumberFormatException e) {
            resultText = "Please enter valid numbers.";
            textScreenPressureResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Eye Strain Level:")) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("ScreenPressure Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Eye Strain Level:")) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextScreenHours.setText("");
        editTextBrightness.setText("");
        resultText = "";
        textScreenPressureResult.setText("Eye strain level will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}