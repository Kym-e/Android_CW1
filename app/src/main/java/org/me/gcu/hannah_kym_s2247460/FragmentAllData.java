package org.me.gcu.hannah_kym_s2247460;

import android.os.Bundle;
import android.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.util.Log;
import android.widget.TextView;

public class FragmentAllData extends Fragment{
    private TextView fragmentAllData;

    public FragmentAllData()
    {
        Log.d("FragmentAllData", "FragmentAllData: Constructor called");
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
        Bundle savedInstanceState)
    {
        Log.d("FragmentAllData", "onCreateView: Inflating layout for FragmentAllData");
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_all_data, container, false);
    }
}
