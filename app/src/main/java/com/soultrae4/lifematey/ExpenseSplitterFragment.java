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

public class ExpenseSplitterFragment extends Fragment {

    private EditText editTextTotalAmount, editTextNumberOfPeople, editTextServiceCharge;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_expense_splitter, container, false);

        editTextTotalAmount = view.findViewById(R.id.editTextTotalAmount);
        editTextNumberOfPeople = view.findViewById(R.id.editTextNumberOfPeople);
        editTextServiceCharge = view.findViewById(R.id.editTextServiceCharge);
        btnCalculate = view.findViewById(R.id.btnCalculate);
        btnCopy = view.findViewById(R.id.btnCopy);
        btnShare = view.findViewById(R.id.btnShare);
        btnReset = view.findViewById(R.id.btnReset);
        resultCard = view.findViewById(R.id.resultCard);
        textResult = view.findViewById(R.id.textResult);

        resultCard.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateExpenseSplit());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());

        return view;
    }

    private void calculateExpenseSplit() {
        String totalAmountStr = editTextTotalAmount.getText().toString().trim();
        String numPeopleStr = editTextNumberOfPeople.getText().toString().trim();
        String serviceChargeStr = editTextServiceCharge.getText().toString().trim();

        if (totalAmountStr.isEmpty() || numPeopleStr.isEmpty()) {
            Toast.makeText(getContext(), "Enter total amount and number of people.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double totalAmount = Double.parseDouble(totalAmountStr);
            int numberOfPeople = Integer.parseInt(numPeopleStr);
            double serviceChargePercent = serviceChargeStr.isEmpty() ? 0 : Double.parseDouble(serviceChargeStr);

            if (numberOfPeople <= 0) {
                Toast.makeText(getContext(), "Number of people must be greater than zero.", Toast.LENGTH_SHORT).show();
                return;
            }

            double totalWithService = totalAmount * (1 + (serviceChargePercent / 100));
            double perPersonAmount = totalWithService / numberOfPeople;

            resultText = String.format("Total Payable: %.2f\nPer Person: %.2f", totalWithService, perPersonAmount);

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
        ClipData clip = ClipData.newPlainText("ExpenseSplitter Result", resultText);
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
        editTextTotalAmount.setText("");
        editTextNumberOfPeople.setText("");
        editTextServiceCharge.setText("");
        resultText = "";
        resultCard.setVisibility(View.GONE);
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}
