package com.soultrae4.lifematey;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        CardView cardMoney = view.findViewById(R.id.cardMoney);
        CardView cardHealth = view.findViewById(R.id.cardHealth);
        CardView cardTime = view.findViewById(R.id.cardTime);
        CardView cardStudy = view.findViewById(R.id.cardStudy);
        CardView cardPercentage = view.findViewById(R.id.cardPercentage);

        cardMoney.setOnClickListener(v -> openFragment(new ExpenseSplitterFragment(), R.id.navigation_money));
        cardHealth.setOnClickListener(v -> openFragment(new WaterIntakeFragment(), R.id.navigation_health));
        cardTime.setOnClickListener(v -> openFragment(new SleepCycleFragment(), R.id.navigation_time));
        cardStudy.setOnClickListener(v -> openFragment(new FocusChunksFragment(), R.id.navigation_study));
        cardPercentage.setOnClickListener(v -> openFragment(new PercentageChangeFragment(), R.id.navigation_more));

        return view;
    }

    private void openFragment(Fragment fragment, int navId) {
        if (getActivity() != null) {
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            fragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit();

            BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_navigation);
            bottomNav.setSelectedItemId(navId);
        }
    }
}
