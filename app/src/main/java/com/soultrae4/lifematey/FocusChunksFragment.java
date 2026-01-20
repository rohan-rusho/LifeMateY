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

public class FocusChunksFragment extends Fragment {

    private EditText editTextMinutes;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_focus_chunks, container, false);

        editTextMinutes = view.findViewById(R.id.editTextMinutes);
        btnCalculate = view.findViewById(R.id.btnCalculate);
        btnCopy = view.findViewById(R.id.btnCopy);
        btnShare = view.findViewById(R.id.btnShare);
        btnReset = view.findViewById(R.id.btnReset);
        resultCard = view.findViewById(R.id.resultCard);
        textResult = view.findViewById(R.id.textResult);

        resultCard.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateFocusChunks());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());

        return view;
    }

    private void calculateFocusChunks() {
        String minStr = editTextMinutes.getText().toString().trim();

        if (minStr.isEmpty()) {
            Toast.makeText(getContext(), "Enter available minutes.", Toast.LENGTH_SHORT).show();
            return;
        }
        int totalMinutes;
        try {
            totalMinutes = Integer.parseInt(minStr);
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Please enter a valid number.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (totalMinutes <= 0) {
            resultText = "Enter a positive number of minutes.";
            textResult.setText(resultText);
            resultCard.setVisibility(View.VISIBLE);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }

        // Default block: 25 min work, 5 min break (Pomodoro)
        int focusMinutes = 25;
        int breakMinutes = 5;
        int blockLength = focusMinutes + breakMinutes;
        int blocks = totalMinutes / blockLength;

        if (blocks > 0) {
            resultText = "You can fit " + blocks + " optimal focus "
                    + (blocks == 1 ? "block" : "blocks")
                    + " ("
                    + focusMinutes + " min work + " + breakMinutes + " min break each)\n"
                    + "Total focus time: " + (blocks * focusMinutes) + " min\n"
                    + "Break time: " + (blocks * breakMinutes) + " min";
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } else {
            resultText = "Not enough time for a full focus block. Try at least " + blockLength + " minutes!";
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }

        textResult.setText(resultText);
        resultCard.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getActivity().getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("FocusChunks Result", resultText);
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
        editTextMinutes.setText("");
        resultText = "";
        resultCard.setVisibility(View.GONE);
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}
