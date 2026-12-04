package com.coursework1786.bmi;

import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.coursework1786.bmi.calculator.BmiCalculator;
import com.coursework1786.bmi.model.BmiMeasurement;
import com.coursework1786.bmi.validation.BmiValidator;
import com.coursework1786.bmi.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    private final BmiMeasurement measurement = new BmiMeasurement();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        measurement.setUnit(BmiUnit.METRIC);
        updateUnitUi(true);

        binding.radioGroupUnit.setOnCheckedChangeListener((group, checkedId) -> {
            BmiUnit selected = null;
            if (checkedId == binding.radioMetric.getId()) {
                selected = BmiUnit.METRIC;
            } else if (checkedId == binding.radioImperial.getId()) {
                selected = BmiUnit.IMPERIAL;
            } else if (checkedId == binding.radioKgM.getId()) {
                selected = BmiUnit.METRIC;
            }
            if (selected != null) {
                measurement.setUnit(selected);
                updateUnitUi(false);
            }
        });

        binding.btnCalculate.setOnClickListener(v -> calculateBmi());
    }


    private void readInput(BmiMeasurement m) {
        String wText = binding.editWeight.getEditableText().toString().trim();
        String hText = binding.editHeight.getEditableText().toString().trim();

        double weight = parseWeight(wText, m.getUnit());
        double height = parseHeight(hText, m.getUnit());

        m.setWeightInKg(weight);
        m.setHeightInCm(height);
    }


    private double parseWeight(String text, BmiUnit unit) {
        if (text.isEmpty()) {
            showError(getString(R.string.error_empty), getString(R.string.label_weight));
            return 0.0;
        }
        try {
            double raw = Double.parseDouble(text);
            if (unit == BmiUnit.IMPERIAL) {
                return raw / 2.20462; 
            }
            return raw; 
        } catch (NumberFormatException e) {
            showError(getString(R.string.error_invalid), getString(R.string.label_weight));
            return 0.0;
        }
    }


    private double parseHeight(String text, BmiUnit unit) {
        if (text.isEmpty()) {
            showError(getString(R.string.error_empty), getString(R.string.label_height));
            return 0.0;
        }
        try {
            double raw = Double.parseDouble(text);
            if (unit == BmiUnit.IMPERIAL) {
                
                return raw * 2.54;
            }
            if (unit == BmiUnit.METRIC) {
                
                
                return (raw < 100) ? raw : raw * 100.0;
            }
            return raw * 100.0;
        } catch (NumberFormatException e) {
            showError(getString(R.string.error_invalid), getString(R.string.label_height));
            return 0.0;
        }
    }


    private void showError(String message, String field) {
        binding.tvError.setText(String.format(message, field));
        binding.tvError.setVisibility(View.VISIBLE);
    }


    private void updateUnitUi(boolean initial) {
        if (initial) {

            setUnitHints(measurement.getUnit());
        }

    }


    private void setUnitHints(BmiUnit unit) {
        if (unit == BmiUnit.IMPERIAL) {
            binding.editWeight.setHint(getString(R.string.hint_imperial_weight));
            binding.editHeight.setHint(getString(R.string.hint_imperial_height));
        } else if (unit == BmiUnit.METRIC) {
            binding.editWeight.setHint(getString(R.string.hint_metric_weight));
            binding.editHeight.setHint(getString(R.string.hint_metric_height));
        } else {
            binding.editWeight.setHint(getString(R.string.hint_kg_m_weight));
            binding.editHeight.setHint(getString(R.string.hint_kg_m_height));
        }
    }


    private void calculateBmi() {
        binding.tvError.setVisibility(View.GONE);

        readInput(measurement);

        double weight = measurement.getWeightInKg();
        double height = measurement.getHeightInCm();
        String error = BmiValidator.validateAll(weight, height,
                2.0, 500.0, 40.0, 250.0);
        if (!error.isEmpty()) {
            showError(error + "\nTry again.", getString(R.string.label_weight));
            return;
        }

        double bmi = BmiCalculator.calculateBmi(measurement);
        String category = BmiCalculator.getCategory(bmi);
        String categoryCode = BmiCalculator.getCategoryCode(bmi);

        binding.tvBmiValue.setText(String.format(getString(R.string.result_value), bmi));
        binding.tvCategory.setText(String.format(getString(R.string.result_category), category));

        int colorRes;
        if ("underweight".equals(categoryCode)) {
            colorRes = R.color.resultUnderweight;
        } else if ("normal".equals(categoryCode)) {
            colorRes = R.color.resultNormal;
        } else if ("overweight".equals(categoryCode)) {
            colorRes = R.color.resultOverweight;
        } else {
            colorRes = R.color.resultObese;
        }
        int color = getResources().getColor(colorRes, null);
        binding.tvBmiValue.setTextColor(color);
        binding.tvCategory.setTextColor(color);

        binding.cardResult.setVisibility(View.VISIBLE);
        binding.tvHint.setVisibility(View.GONE);
    }
}
