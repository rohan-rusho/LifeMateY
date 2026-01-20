package com.soultrae4.lifematey;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

public class WaterIntakeFragment extends Fragment {

    private EditText editTextWeight;
    private RadioGroup radioGroupActivityLevel;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_water_intake, container, false);

        editTextWeight = view.findViewById(R.id.editTextWeight);
        radioGroupActivityLevel = view.findViewById(R.id.radioGroupActivityLevel);
        btnCalculate = view.findViewById(R.id.btnCalculate);
        btnCopy = view.findViewById(R.id.btnCopy);
        btnShare = view.findViewById(R.id.btnShare);
        btnReset = view.findViewById(R.id.btnReset);
        resultCard = view.findViewById(R.id.resultCard);
        textResult = view.findViewById(R.id.textResult);

        resultCard.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateWaterIntake());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());

        return view;
    }

    private void calculateWaterIntake() {
        String weightStr = editTextWeight.getText().toString().trim();

        if (weightStr.isEmpty()) {
            Toast.makeText(getContext(), "Enter your weight.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double weight = Double.parseDouble(weightStr);
            int selectedId = radioGroupActivityLevel.getCheckedRadioButtonId();
            RadioButton selectedRadioButton = getView().findViewById(selectedId);
            String activityLevel = selectedRadioButton.getText().toString();

            double waterIntake;
            switch (activityLevel) {
                case "Medium":
                    waterIntake = weight * 0.04;
                    break;
                case "High":
                    waterIntake = weight * 0.05;
                    break;
                default: // Low
                    waterIntake = weight * 0.033;
                    break;
            }

            resultText = String.format("Recommended Water Intake: %.2f liters/day", waterIntake);

            textResult.setText(resultText);
            resultCard.setVisibility(View.VISIBLE);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);

        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Please enter a valid weight.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getActivity().getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("WaterIntake Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(getContext(), "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextWeight.setText("");
        radioGroupActivityLevel.check(R.id.radioLow);
        resultText = "";
        resultCard.setVisibility(View.GONE);
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}
