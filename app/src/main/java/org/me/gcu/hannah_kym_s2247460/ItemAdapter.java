package org.me.gcu.hannah_kym_s2247460;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.ArrayList;

public class ItemAdapter extends ArrayAdapter<Item> {
    private static final String ITEMADAPTER = "ItemAdapter";

    public ItemAdapter(Context context, ArrayList<Item> arrayList){
        super(context, 0, arrayList);
        Log.d(ITEMADAPTER, "Inside Constructor");
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent){
        View currentItemView = convertView;

        if (currentItemView == null){
            currentItemView = LayoutInflater.from(getContext()).inflate(R.layout.dropdown_item, parent, false);
        }

        Item currentPosition = getItem(position);

        // Each items text in the list view
        TextView itemText = currentItemView.findViewById(R.id.ListViewtext);
        itemText.setText(currentPosition.getDestinationLongName() + " (" + currentPosition.getDestinationCode() + ") - 1 GBP = " + currentPosition.getExchangeRate().toString() + " " + currentPosition.getDestinationCode());

        return currentItemView;
    };
}
