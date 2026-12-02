package com.example.bmicalculator;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputLayout;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private ScrollView rootScrollView;
    private MaterialCardView cardWeight, cardHeight, cardBmiResult;
    private TextView tvSubtitleTop, tvAppTitle, tvAppDesc, tvWeightLabel, tvHeightLabel, tvResultHeader;
    private MaterialButton btnToggleDarkMode, btnResetBmi;
    private MaterialButton btnKg, btnLb, btnCm, btnM, btnFtIn;

    private MaterialButtonToggleGroup toggleWeightUnit, toggleHeightUnit;
    private TextInputLayout tilWeight, tilHeightSingle, tilFeet, tilInches;
    private EditText edtWeight, edtHeightSingle, edtFeet, edtInches;
    private LinearLayout layoutHeightFtIn;
    private Button btnCalculateBmi;
    private TextView tvBmiScore, tvBmiCategory, tvBmiAdvice;

    private int currentWeightUnitId = R.id.btnKg;
    private int currentHeightUnitId = R.id.btnCm;
    private boolean isDarkMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        rootScrollView = findViewById(R.id.rootScrollView);
        cardWeight = findViewById(R.id.cardWeight);
        cardHeight = findViewById(R.id.cardHeight);
        cardBmiResult = findViewById(R.id.cardBmiResult);

        tvSubtitleTop = findViewById(R.id.tvSubtitleTop);
        tvAppTitle = findViewById(R.id.tvAppTitle);
        tvAppDesc = findViewById(R.id.tvAppDesc);
        tvWeightLabel = findViewById(R.id.tvWeightLabel);
        tvHeightLabel = findViewById(R.id.tvHeightLabel);
        tvResultHeader = findViewById(R.id.tvResultHeader);

        btnToggleDarkMode = findViewById(R.id.btnToggleDarkMode);
        btnKg = findViewById(R.id.btnKg);
        btnLb = findViewById(R.id.btnLb);
        btnCm = findViewById(R.id.btnCm);
        btnM = findViewById(R.id.btnM);
        btnFtIn = findViewById(R.id.btnFtIn);

        toggleWeightUnit = findViewById(R.id.toggleWeightUnit);
        toggleHeightUnit = findViewById(R.id.toggleHeightUnit);
        tilWeight = findViewById(R.id.tilWeight);
        tilHeightSingle = findViewById(R.id.tilHeightSingle);
        tilFeet = findViewById(R.id.tilFeet);
        tilInches = findViewById(R.id.tilInches);

        edtWeight = findViewById(R.id.edtWeight);
        edtHeightSingle = findViewById(R.id.edtHeightSingle);
        edtFeet = findViewById(R.id.edtFeet);
        edtInches = findViewById(R.id.edtInches);
        layoutHeightFtIn = findViewById(R.id.layoutHeightFtIn);

        btnCalculateBmi = findViewById(R.id.btnCalculateBmi);
        btnResetBmi = findViewById(R.id.btnResetBmi);
        tvBmiScore = findViewById(R.id.tvBmiScore);
        tvBmiCategory = findViewById(R.id.tvBmiCategory);
        tvBmiAdvice = findViewById(R.id.tvBmiAdvice);

        btnToggleDarkMode.setOnClickListener(v -> {
            isDarkMode = !isDarkMode;
            applyThemeMode();
        });

        toggleWeightUnit.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) handleWeightUnitSwitch(checkedId);
        });

        toggleHeightUnit.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) handleHeightUnitSwitch(checkedId);
        });

        btnCalculateBmi.setOnClickListener(v -> calculateBmi());
        btnResetBmi.setOnClickListener(v -> resetFields());
    }

    private void applyThemeMode() {
        int bgColor = isDarkMode ? Color.parseColor("#0F172A") : Color.parseColor("#F1F5F9");
        int cardBg = isDarkMode ? Color.parseColor("#1E293B") : Color.parseColor("#FFFFFF");
        int strokeColor = isDarkMode ? Color.parseColor("#334155") : Color.parseColor("#E2E8F0");
        int primaryText = isDarkMode ? Color.parseColor("#F8FAFC") : Color.parseColor("#0F172A");
        int secondaryText = isDarkMode ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B");
        int inputText = isDarkMode ? Color.parseColor("#F1F5F9") : Color.parseColor("#1E293B");
        int accentText = isDarkMode ? Color.parseColor("#818CF8") : Color.parseColor("#4F46E5");

        rootScrollView.setBackgroundColor(bgColor);

        cardWeight.setCardBackgroundColor(cardBg);
        cardWeight.setStrokeColor(strokeColor);
        cardHeight.setCardBackgroundColor(cardBg);
        cardHeight.setStrokeColor(strokeColor);
        cardBmiResult.setCardBackgroundColor(cardBg);
        cardBmiResult.setStrokeColor(strokeColor);

        tvSubtitleTop.setTextColor(accentText);
        tvAppTitle.setTextColor(primaryText);
        tvAppDesc.setTextColor(secondaryText);
        tvWeightLabel.setTextColor(primaryText);
        tvHeightLabel.setTextColor(primaryText);
        tvResultHeader.setTextColor(secondaryText);
        tvBmiAdvice.setTextColor(isDarkMode ? Color.parseColor("#CBD5E1") : Color.parseColor("#334155"));

        edtWeight.setTextColor(inputText);
        edtHeightSingle.setTextColor(inputText);
        edtFeet.setTextColor(inputText);
        edtInches.setTextColor(inputText);

        ColorStateList hintColor = ColorStateList.valueOf(secondaryText);
        tilWeight.setDefaultHintTextColor(hintColor);
        tilWeight.setSuffixTextColor(hintColor);
        tilHeightSingle.setDefaultHintTextColor(hintColor);
        tilHeightSingle.setSuffixTextColor(hintColor);
        tilFeet.setDefaultHintTextColor(hintColor);
        tilFeet.setSuffixTextColor(hintColor);
        tilInches.setDefaultHintTextColor(hintColor);
        tilInches.setSuffixTextColor(hintColor);

        MaterialButton[] unitButtons = {btnKg, btnLb, btnCm, btnM, btnFtIn};
        for (MaterialButton btn : unitButtons) {
            btn.setTextColor(primaryText);
            btn.setStrokeColor(ColorStateList.valueOf(strokeColor));
        }

        btnResetBmi.setTextColor(isDarkMode ? Color.parseColor("#CBD5E1") : Color.parseColor("#475569"));
        btnResetBmi.setStrokeColor(ColorStateList.valueOf(strokeColor));

        btnToggleDarkMode.setText(isDarkMode ? "☀️ Light" : "🌙 Dark");
        btnToggleDarkMode.setTextColor(primaryText);
        btnToggleDarkMode.setStrokeColor(ColorStateList.valueOf(strokeColor));
    }

    private void handleWeightUnitSwitch(int newCheckedId) {
        if (newCheckedId == currentWeightUnitId) return;
        String text = edtWeight.getText().toString().trim();
        if (!text.isEmpty()) {
            try {
                double val = Double.parseDouble(text);
                double converted = (newCheckedId == R.id.btnLb) ? val * 2.20462 : val / 2.20462;
                edtWeight.setText(String.format(Locale.US, "%.1f", converted));
            } catch (NumberFormatException ignored) {}
        }
        currentWeightUnitId = newCheckedId;
        tilWeight.setSuffixText(newCheckedId == R.id.btnKg ? "kg" : "lb");
        validateWeight();
    }

    private void handleHeightUnitSwitch(int newCheckedId) {
        if (newCheckedId == currentHeightUnitId) return;

        Double meters = null;
        try {
            if (currentHeightUnitId == R.id.btnCm) {
                String s = edtHeightSingle.getText().toString().trim();
                if (!s.isEmpty()) meters = Double.parseDouble(s) / 100.0;
            } else if (currentHeightUnitId == R.id.btnM) {
                String s = edtHeightSingle.getText().toString().trim();
                if (!s.isEmpty()) meters = Double.parseDouble(s);
            } else if (currentHeightUnitId == R.id.btnFtIn) {
                String fStr = edtFeet.getText().toString().trim();
                String iStr = edtInches.getText().toString().trim();
                double ft = fStr.isEmpty() ? 0 : Double.parseDouble(fStr);
                double in = iStr.isEmpty() ? 0 : Double.parseDouble(iStr);
                if (ft > 0 || in > 0) meters = (ft * 12 + in) * 0.0254;
            }
        } catch (NumberFormatException ignored) {}

        if (newCheckedId == R.id.btnFtIn) {
            tilHeightSingle.setVisibility(View.GONE);
            layoutHeightFtIn.setVisibility(View.VISIBLE);
            if (meters != null && meters > 0) {
                double totalInches = meters / 0.0254;
                int feet = (int) (totalInches / 12);
                double inches = totalInches % 12;
                edtFeet.setText(String.valueOf(feet));
                edtInches.setText(String.format(Locale.US, "%.1f", inches));
            }
        } else {
            layoutHeightFtIn.setVisibility(View.GONE);
            tilHeightSingle.setVisibility(View.VISIBLE);
            tilHeightSingle.setSuffixText(newCheckedId == R.id.btnCm ? "cm" : "m");
            if (meters != null && meters > 0) {
                if (newCheckedId == R.id.btnCm) {
                    edtHeightSingle.setText(String.format(Locale.US, "%.0f", meters * 100));
                } else {
                    edtHeightSingle.setText(String.format(Locale.US, "%.2f", meters));
                }
            }
        }

        currentHeightUnitId = newCheckedId;
        tilHeightSingle.setError(null);
        tilFeet.setError(null);
        tilInches.setError(null);
    }

    private Double validateWeight() {
        String s = edtWeight.getText().toString().trim();
        if (s.isEmpty()) {
            tilWeight.setError("Please enter your weight");
            return null;
        }
        try {
            double val = Double.parseDouble(s);
            if (currentWeightUnitId == R.id.btnKg) {
                if (val < 30.0 || val > 200.0) {
                    tilWeight.setError("Weight must be between 30.0 and 200.0 kg");
                    return null;
                }
                tilWeight.setError(null);
                return val;
            } else {
                if (val < 66.1 || val > 440.9) {
                    tilWeight.setError("Weight must be between 66.1 and 440.9 lb");
                    return null;
                }
                tilWeight.setError(null);
                return val / 2.20462;
            }
        } catch (NumberFormatException e) {
            tilWeight.setError("Invalid number");
            return null;
        }
    }

    private Double validateHeightMeters() {
        try {
            if (currentHeightUnitId == R.id.btnCm) {
                String s = edtHeightSingle.getText().toString().trim();
                double cm = Double.parseDouble(s);
                if (cm < 100 || cm > 220) {
                    tilHeightSingle.setError("Height must be between 100 and 220 cm");
                    return null;
                }
                tilHeightSingle.setError(null);
                return cm / 100.0;
            } else if (currentHeightUnitId == R.id.btnM) {
                String s = edtHeightSingle.getText().toString().trim();
                double m = Double.parseDouble(s);
                if (m < 1.00 || m > 2.20) {
                    tilHeightSingle.setError("Height must be between 1.00 and 2.20 m");
                    return null;
                }
                tilHeightSingle.setError(null);
                return m;
            } else {
                double ft = Double.parseDouble(edtFeet.getText().toString().trim());
                String iStr = edtInches.getText().toString().trim();
                double in = iStr.isEmpty() ? 0 : Double.parseDouble(iStr);
                double totalInches = ft * 12 + in;
                if (totalInches < 39.4 || totalInches > 86.6 || in < 0 || in >= 12) {
                    tilFeet.setError("Range: 3 ft 4 in – 7 ft 2 in");
                    tilInches.setError("Inches 0–11.9");
                    return null;
                }
                tilFeet.setError(null);
                tilInches.setError(null);
                return totalInches * 0.0254;
            }
        } catch (Exception e) {
            if (currentHeightUnitId == R.id.btnFtIn) {
                tilFeet.setError("Required");
            } else {
                tilHeightSingle.setError("Please enter valid height");
            }
            return null;
        }
    }

    private void calculateBmi() {
        Double weightKg = validateWeight();
        Double heightM = validateHeightMeters();

        if (weightKg == null || heightM == null) {
            cardBmiResult.setVisibility(View.GONE);
            return;
        }

        double bmi = weightKg / (heightM * heightM);
        tvBmiScore.setText(String.format(Locale.US, "%.1f", bmi));

        int textColor;
        int badgeBgColor;
        if (bmi < 18.5) {
            textColor = Color.parseColor("#2563EB");
            badgeBgColor = Color.parseColor("#DBEAFE");
            tvBmiCategory.setText("UNDERWEIGHT");
            tvBmiAdvice.setText("You are below the healthy range. Try to eat more balanced, nutritious meals.");
        } else if (bmi < 25.0) {
            textColor = Color.parseColor("#16A34A");
            badgeBgColor = Color.parseColor("#DCFCE7");
            tvBmiCategory.setText("NORMAL WEIGHT");
            tvBmiAdvice.setText("Great! Your weight is in the healthy range. Keep up your healthy habits.");
        } else if (bmi < 30.0) {
            textColor = Color.parseColor("#D97706");
            badgeBgColor = Color.parseColor("#FEF3C7");
            tvBmiCategory.setText("OVERWEIGHT");
            tvBmiAdvice.setText("You are a bit above the healthy range. Regular exercise and a balanced diet can help.");
        } else {
            textColor = Color.parseColor("#DC2626");
            badgeBgColor = Color.parseColor("#FEE2E2");
            tvBmiCategory.setText("OBESE");
            tvBmiAdvice.setText("Your BMI is in the obese range. It is a good idea to talk to a doctor for advice.");
        }

        tvBmiScore.setTextColor(textColor);
        tvBmiCategory.setTextColor(textColor);
        tvBmiCategory.setBackgroundColor(badgeBgColor);
        cardBmiResult.setVisibility(View.VISIBLE);
    }

    private void resetFields() {
        edtWeight.setText("");
        edtHeightSingle.setText("");
        edtFeet.setText("");
        edtInches.setText("");
        tilWeight.setError(null);
        tilHeightSingle.setError(null);
        tilFeet.setError(null);
        tilInches.setError(null);
        cardBmiResult.setVisibility(View.GONE);
    }
}