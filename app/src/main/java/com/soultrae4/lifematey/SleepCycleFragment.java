package com.soultrae4.lifematey;

import android.app.TimePickerDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class SleepCycleFragment extends Fragment {

    private TextView tvSelectedTime;
    private AppCompatButton btnCalculateWakeUp, btnCalculateBedtime, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";
    private Calendar selectedTime = Calendar.getInstance();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sleep_cycle, container, false);

        tvSelectedTime = view.findViewById(R.id.tvSelectedTime);
        btnCalculateWakeUp = view.findViewById(R.id.btnCalculateWakeUp);
        btnCalculateBedtime = view.findViewById(R.id.btnCalculateBedtime);
        btnCopy = view.findViewById(R.id.btnCopy);
        btnShare = view.findViewById(R.id.btnShare);
        btnReset = view.findViewById(R.id.btnReset);
        resultCard = view.findViewById(R.id.resultCard);
        textResult = view.findViewById(R.id.textResult);

        resultCard.setVisibility(View.GONE);

        tvSelectedTime.setOnClickListener(v -> showTimePickerDialog());
        btnCalculateWakeUp.setOnClickListener(v -> calculateSleepCycles(true));
        btnCalculateBedtime.setOnClickListener(v -> calculateSleepCycles(false));
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());

        updateSelectedTimeDisplay();

        return view;
    }

    private void showTimePickerDialog() {
        new TimePickerDialog(getContext(), (view, hourOfDay, minute) -> {
            selectedTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
            selectedTime.set(Calendar.MINUTE, minute);
            updateSelectedTimeDisplay();
        }, selectedTime.get(Calendar.HOUR_OF_DAY), selectedTime.get(Calendar.MINUTE), false).show();
    }

    private void updateSelectedTimeDisplay() {
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        tvSelectedTime.setText(sdf.format(selectedTime.getTime()));
    }

    private void calculateSleepCycles(boolean isWakeUp) {
        resultText = "";
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        Calendar time = (Calendar) selectedTime.clone();

        if (isWakeUp) {
            resultText = "If you go to bed now, you should wake up at:\n";
            for (int i = 1; i <= 6; i++) {
                time.add(Calendar.MINUTE, 90);
                resultText += sdf.format(time.getTime()) + (i < 6 ? ", " : "");
            }
        } else {
            resultText = "If you want to wake up at " + sdf.format(time.getTime()) + ", you should go to bed at:\n";
            for (int i = 1; i <= 6; i++) {
                time.add(Calendar.MINUTE, -90);
                resultText += sdf.format(time.getTime()) + (i < 6 ? ", " : "");
            }
        }

        textResult.setText(resultText);
        resultCard.setVisibility(View.VISIBLE);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getActivity().getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("SleepCycle Result", resultText);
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
        selectedTime = Calendar.getInstance();
        updateSelectedTimeDisplay();
        resultText = "";
        resultCard.setVisibility(View.GONE);
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}
