package org.me.gcu.hannah_kym_s2247460;

import android.os.Bundle;
import android.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.util.Log;
import android.widget.TextView;

public class FragmentExchangeRateCalculator extends Fragment{
    private TextView fragmentExchangeRateCalculator;

    public FragmentExchangeRateCalculator()
    {
        Log.d("FragmentExchangeRateCalculator", "FragmentExchangeRateCalculator: Constructor called");
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
        Bundle savedInstanceState)
    {

        Log.d("FragmentExchangeRateCalculator", "onCreateView: Inflating layout for FragmentExchangeRateCalculator");

        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_exchange_rate_calculator, container, false);
    }

}
