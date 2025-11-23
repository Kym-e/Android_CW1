package org.me.gcu.hannah_kym_s2247460;

import android.content.Context;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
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
        TextView itemText1 = currentItemView.findViewById(R.id.ListViewtext1);
        itemText1.setText(currentPosition.getDestinationLongName() + " (" + currentPosition.getDestinationCode() + ")");

        TextView itemText2 = currentItemView.findViewById(R.id.ListViewtext2);
        itemText2.setText(currentPosition.getExchangeRate().toString() + " " + currentPosition.getDestinationCode());

        LinearLayout itemLayout = currentItemView.findViewById(R.id.itemLayout);

        switch (currentPosition.getCurrencyStrength()){
            case "STRONG":
                itemLayout.setBackgroundColor(Color.parseColor("#33cc33"));
                break;
            case "SLIGHTLY-STRONG":
                itemLayout.setBackgroundColor(Color.parseColor("#ffff00"));
                break;
            case "SLIGHTLY-WEAK":
                itemLayout.setBackgroundColor(Color.parseColor("#ff9933"));
                break;
            case "WEAK":
                itemLayout.setBackgroundColor(Color.parseColor("#ff0000"));

                break;
        }


        return currentItemView;
    };
}
