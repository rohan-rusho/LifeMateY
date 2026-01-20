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
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

public class PercentageChangeFragment extends Fragment {

    private EditText editTextOldValue, editTextNewValue;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_percentage_change, container, false);

        editTextOldValue = view.findViewById(R.id.editTextOldValue);
        editTextNewValue = view.findViewById(R.id.editTextNewValue);
        btnCalculate = view.findViewById(R.id.btnCalculate);
        btnCopy = view.findViewById(R.id.btnCopy);
        btnShare = view.findViewById(R.id.btnShare);
        btnReset = view.findViewById(R.id.btnReset);
        resultCard = view.findViewById(R.id.resultCard);
        textResult = view.findViewById(R.id.textResult);

        resultCard.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculatePercentageChange());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());

        return view;
    }

    private void calculatePercentageChange() {
        String oldStr = editTextOldValue.getText().toString().trim();
        String newStr = editTextNewValue.getText().toString().trim();

        if (oldStr.isEmpty() || newStr.isEmpty()) {
            Toast.makeText(getContext(), "Enter both values.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double oldValue = Double.parseDouble(oldStr);
            double newValue = Double.parseDouble(newStr);

            if (oldValue == 0) {
                Toast.makeText(getContext(), "Old value cannot be zero.", Toast.LENGTH_SHORT).show();
                return;
            }

            double change = ((newValue - oldValue) / oldValue) * 100;
            String changeType = change > 0 ? "Increase" : "Decrease";

            resultText = String.format("Percentage %s: %.2f%%", changeType, Math.abs(change));

            textResult.setText(resultText);
            resultCard.setVisibility(View.VISIBLE);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);

        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getActivity().getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("PercentageChange Result", resultText);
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
        editTextOldValue.setText("");
        editTextNewValue.setText("");
        resultText = "";
        resultCard.setVisibility(View.GONE);
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}
