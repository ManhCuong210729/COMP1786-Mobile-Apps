// GIỮ NGUYÊN DÒNG package ...; CỦA DỰ ÁN BẠN Ở ĐÂY

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputLayout;
import java.util.Locale;

public class BmiActivity extends AppCompatActivity {

    private RadioGroup rgWeightUnit, rgHeightUnit;
    private TextInputLayout tilWeight, tilHeightSingle, tilFeet, tilInches;
    private EditText edtWeight, edtHeightSingle, edtFeet, edtInches;
    private LinearLayout layoutHeightFtIn;
    private Button btnCalculateBmi, btnResetBmi;
    private MaterialCardView cardBmiResult;
    private TextView tvBmiScore, tvBmiCategory, tvBmiAdvice;

    private int currentWeightUnitId = R.id.rbKg;
    private int currentHeightUnitId = R.id.rbCm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bmi);

        rgWeightUnit = findViewById(R.id.rgWeightUnit);
        rgHeightUnit = findViewById(R.id.rgHeightUnit);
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
        cardBmiResult = findViewById(R.id.cardBmiResult);
        tvBmiScore = findViewById(R.id.tvBmiScore);
        tvBmiCategory = findViewById(R.id.tvBmiCategory);
        tvBmiAdvice = findViewById(R.id.tvBmiAdvice);

        rgWeightUnit.setOnCheckedChangeListener((group, checkedId) -> handleWeightUnitSwitch(checkedId));
        rgHeightUnit.setOnCheckedChangeListener((group, checkedId) -> handleHeightUnitSwitch(checkedId));

        btnCalculateBmi.setOnClickListener(v -> calculateBmi());
        btnResetBmi.setOnClickListener(v -> resetFields());
    }

    private void handleWeightUnitSwitch(int newCheckedId) {
        if (newCheckedId == currentWeightUnitId) return;
        String text = edtWeight.getText().toString().trim();
        if (!text.isEmpty()) {
            try {
                double val = Double.parseDouble(text);
                double converted = (newCheckedId == R.id.rbLb) ? val * 2.20462 : val / 2.20462;
                edtWeight.setText(String.format(Locale.US, "%.1f", converted));
            } catch (NumberFormatException ignored) {}
        }
        currentWeightUnitId = newCheckedId;
        tilWeight.setHint(newCheckedId == R.id.rbKg ? "Enter your weight (kg)" : "Enter your weight (lb)");
        validateWeight();
    }

    private void handleHeightUnitSwitch(int newCheckedId) {
        if (newCheckedId == currentHeightUnitId) return;

        Double meters = null;
        try {
            if (currentHeightUnitId == R.id.rbCm) {
                String s = edtHeightSingle.getText().toString().trim();
                if (!s.isEmpty()) meters = Double.parseDouble(s) / 100.0;
            } else if (currentHeightUnitId == R.id.rbM) {
                String s = edtHeightSingle.getText().toString().trim();
                if (!s.isEmpty()) meters = Double.parseDouble(s);
            } else if (currentHeightUnitId == R.id.rbFtIn) {
                String fStr = edtFeet.getText().toString().trim();
                String iStr = edtInches.getText().toString().trim();
                double ft = fStr.isEmpty() ? 0 : Double.parseDouble(fStr);
                double in = iStr.isEmpty() ? 0 : Double.parseDouble(iStr);
                if (ft > 0 || in > 0) meters = (ft * 12 + in) * 0.0254;
            }
        } catch (NumberFormatException ignored) {}

        if (newCheckedId == R.id.rbFtIn) {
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
            tilHeightSingle.setHint(newCheckedId == R.id.rbCm ? "Enter your height (cm)" : "Enter your height (m)");
            if (meters != null && meters > 0) {
                if (newCheckedId == R.id.rbCm) {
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
            if (currentWeightUnitId == R.id.rbKg) {
                if (val < 20.0 || val > 300.0) {
                    tilWeight.setError("Weight must be between 20.0 and 300.0 kg");
                    return null;
                }
                tilWeight.setError(null);
                return val;
            } else {
                if (val < 44.1 || val > 661.4) {
                    tilWeight.setError("Weight must be between 44.1 and 661.4 lb");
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
            if (currentHeightUnitId == R.id.rbCm) {
                String s = edtHeightSingle.getText().toString().trim();
                double cm = Double.parseDouble(s);
                if (cm < 50 || cm > 250) {
                    tilHeightSingle.setError("Height must be between 50 and 250 cm");
                    return null;
                }
                tilHeightSingle.setError(null);
                return cm / 100.0;
            } else if (currentHeightUnitId == R.id.rbM) {
                String s = edtHeightSingle.getText().toString().trim();
                double m = Double.parseDouble(s);
                if (m < 0.5 || m > 2.5) {
                    tilHeightSingle.setError("Height must be between 0.50 and 2.50 m");
                    return null;
                }
                tilHeightSingle.setError(null);
                return m;
            } else {
                double ft = Double.parseDouble(edtFeet.getText().toString().trim());
                String iStr = edtInches.getText().toString().trim();
                double in = iStr.isEmpty() ? 0 : Double.parseDouble(iStr);
                if (ft < 1 || ft > 8 || in < 0 || in >= 12) {
                    tilFeet.setError("Feet 1–8");
                    tilInches.setError("Inches 0–11.9");
                    return null;
                }
                tilFeet.setError(null);
                tilInches.setError(null);
                return (ft * 12 + in) * 0.0254;
            }
        } catch (Exception e) {
            if (currentHeightUnitId == R.id.rbFtIn) {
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

        int color;
        if (bmi < 18.5) {
            color = Color.parseColor("#1976D2");
            tvBmiCategory.setText("UNDERWEIGHT");
            tvBmiAdvice.setText("You are below the healthy range. Try to eat more balanced, nutritious meals.");
        } else if (bmi < 25.0) {
            color = Color.parseColor("#2E7D32");
            tvBmiCategory.setText("NORMAL WEIGHT");
            tvBmiAdvice.setText("Great! Your weight is in the healthy range. Keep up your healthy habits.");
        } else if (bmi < 30.0) {
            color = Color.parseColor("#EF6C00");
            tvBmiCategory.setText("OVERWEIGHT");
            tvBmiAdvice.setText("You are slightly above the healthy range. Regular exercise and balanced diet can help.");
        } else {
            color = Color.parseColor("#C62828");
            tvBmiCategory.setText("OBESE");
            tvBmiAdvice.setText("Your BMI indicates obesity. Consider consulting a healthcare professional.");
        }

        tvBmiScore.setTextColor(color);
        tvBmiCategory.setTextColor(color);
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