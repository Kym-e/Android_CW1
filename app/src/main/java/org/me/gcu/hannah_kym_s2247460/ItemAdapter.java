package org.me.gcu.hannah_kym_s2247460;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Objects;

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

        // Flags
        ImageView flagImage = currentItemView.findViewById(R.id.imageFlag);

        String countryCode;
        if (Objects.equals(currentPosition.getDestinationCode(), "BTC")) {

            // https://stackoverflow.com/questions/16906528/change-image-of-imageview-programmatically-in-android
            flagImage.setImageResource(R.drawable.bitcoin);
        } else if (Objects.equals(currentPosition.getDestinationCode(), "ANG")) {
            countryCode = currentPosition.getDestinationCode().substring(0, 2);
            String url = "https://flagsapi.com/" + countryCode + "/flat/64.png";
            flagImage.setImageBitmap(getBitmapFromURL(url));

        } else if (Objects.equals(currentPosition.getDestinationCode(), "XPF")) {
            // Pacific Franc - French Polynesia
            countryCode = "pf";
            String url = "https://flagcdn.com/64x48/" + countryCode + ".png";
            flagImage.setImageBitmap(getBitmapFromURL(url));

        } else if (Objects.equals(currentPosition.getDestinationCode(), "XOF")) {
            flagImage.setImageResource(R.drawable.logo_bceao);

        } else if (Objects.equals(currentPosition.getDestinationCode(), "XCD")) {
            flagImage.setImageResource(R.drawable.eastern_caribbean_central_bank_logo);

        } else if (currentPosition.getDestinationCode().length() == 3){
            countryCode = currentPosition.getDestinationCode().substring(0, 2);
            String url = "https://flagcdn.com/64x48/" + countryCode.toLowerCase() + ".png";
            flagImage.setImageBitmap(getBitmapFromURL(url));
        }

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

    // Source - https://stackoverflow.com/a
// Posted by kalyan pvs, modified by community. See post 'Timeline' for change history
// Retrieved 2025-11-23, License - CC BY-SA 3.0

    public static Bitmap getBitmapFromURL(String src) {
        try {
            Log.d("Bitmap",src);
            URL url = new URL(src);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoInput(true);
            connection.connect();
            InputStream input = connection.getInputStream();
            Bitmap myBitmap = BitmapFactory.decodeStream(input);
            Log.d("Bitmap","returned");
            return myBitmap;
        } catch (IOException e) {
//            e.printStackTrace();
            Log.e("Bitmap", "Exception");
            return null;
        }
    }

}
