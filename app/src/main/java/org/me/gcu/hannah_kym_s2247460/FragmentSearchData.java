package org.me.gcu.hannah_kym_s2247460;

import android.widget.TextView;

import android.os.Bundle;
import android.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.util.Log;

public class FragmentSearchData extends Fragment {
    private TextView fragmentSearchData;

    public FragmentSearchData() {
        Log.d("FragmentSearchData", "FragmentSearchData: Constructor called");
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState)
    {
        Log.d("FragmentSearchData", "onCreateView: Inflating layout for FragmentSearchData");
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_search_data, container, false);
    }



}
