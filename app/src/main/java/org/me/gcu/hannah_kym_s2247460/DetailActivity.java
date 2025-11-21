package org.me.gcu.hannah_kym_s2247460;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.os.Bundle;
import android.widget.TextView;
import android.util.Log;
import android.widget.Button;
import android.view.View;
import android.view.View.OnClickListener;

import android.app.Fragment;
import android.app.FragmentManager;
import android.app.FragmentTransaction;

public class DetailActivity extends AppCompatActivity implements OnClickListener {
    // Tag for logging
    public static final String DETAIL_ACTIVITY = "DetailActivity";

    // Variables to hold the data passed from MainActivity
    String Title;
    String Description;
    String OriginLongName;
    String OriginCode;
    String DestinationLongName;
    String DestinationCode;
    String PubDate;
    Double ExchangeRate;

    // components
    private Button exchangeRateCalculatorButton;
    private Button exchangeRateReverseCalculatorButton;

    // Fragment components
    private Fragment fr;
    private Fragment CalculatorFragment;
    private Fragment ReverseCalculatorFragment;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d("DetailActivity", "onCreate: DetailActivity started");
        // todo: Review https://www.geeksforgeeks.org/android/actionbar-in-android-with-example/ for more action bar options

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            Log.d(DETAIL_ACTIVITY, "onCreate: Data received in intent extras");
            Title = bundle.getString("title");
            Description = bundle.getString("description");
            OriginLongName = bundle.getString("originLongName");
            OriginCode = bundle.getString("originCode");
            DestinationLongName = bundle.getString("destinationLongName");
            DestinationCode = bundle.getString("destinationCode");
            PubDate = bundle.getString("pubDate");
            ExchangeRate = bundle.getDouble("exchangeRate");
            Log.d("DetailActivity", String.format("onCreate: title=%s, description=%s, originLongName=%s, originCode=%s, destinationLongName=%s, destinationCode=%s, pubDate=%s, exchangeRate=%.4f",
                    Title, Description, OriginLongName, OriginCode, DestinationLongName, DestinationCode, PubDate, ExchangeRate));
        } else {
            Log.e("DetailActivity", "onCreate: No data received in intent extras");
            Title = "N/A";
            Description = "N/A";
            OriginLongName = "N/A";
            OriginCode = "N/A";
            DestinationLongName = "N/A";
            DestinationCode = "N/A";
            PubDate = "N/A";
            ExchangeRate = 0.0;
            Log.d(DETAIL_ACTIVITY, "onCreate: Default values assigned");
        }

        // Enable the Up button for more navigation options
        // https://stackoverflow.com/questions/39052127/how-to-add-an-actionbar-in-android-studio-for-beginners
        getSupportActionBar().setTitle(DestinationLongName); // for set actionbar title
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // for add back arrow in action bar

        // Set the details in the TextView onCreate
        TextView itemDetail = findViewById(R.id.itemDetails);

        String detailText = "Rate correct as of " + PubDate + "\n\n" +
                "1 " + OriginLongName + " (" + OriginCode + ") = " +
                String.format("%.4f", ExchangeRate) + " " +
                DestinationLongName + " (" + DestinationCode + ")";

        itemDetail.setText(detailText);

        // Set up the Calculate Conversion button
        exchangeRateCalculatorButton = (Button)findViewById(R.id.exchangeRateCalculatorButton);
        exchangeRateCalculatorButton.setOnClickListener(this);

        // Set up the Reverse Calculate Conversion button
        exchangeRateReverseCalculatorButton = (Button)findViewById(R.id.exchangeRateReverseCalculatorButton);
        exchangeRateReverseCalculatorButton.setOnClickListener(this);

        // Initialize fragments
        CalculatorFragment = new FragmentExchangeRateCalculator();
        ReverseCalculatorFragment = new FragmentExchangeRateReverseCalculator();
        fr = CalculatorFragment;

        FragmentManager manager = getFragmentManager();
        FragmentTransaction transaction = manager.beginTransaction();
        transaction.replace(R.id.itemDetailFragment, fr);
        transaction.commit();
    }
    public void onClick(View aview){
        if(aview == exchangeRateCalculatorButton){
            fr = CalculatorFragment;
            Log.d(DETAIL_ACTIVITY, "onClick: Exchange Rate Calculator button clicked");
            startCalculatorThread();
        }
        else if(aview == exchangeRateReverseCalculatorButton){
            fr = ReverseCalculatorFragment;
            Log.d(DETAIL_ACTIVITY, "onClick: Exchange Rate Reverse Calculator button clicked");
            startReverseCalculatorThread();
        }
        FragmentManager manager = getFragmentManager();
        FragmentTransaction transaction = manager.beginTransaction();
        transaction.replace(R.id.itemDetailFragment, fr);
        transaction.commit();

    }

    public void startCalculatorThread(){
        new Thread(new CalculatorTask()).start();
    }

    public void startReverseCalculatorThread(){
        new Thread(new ReverseCalculatorTask()).start();
    }

    private class CalculatorTask implements Runnable {

        public CalculatorTask() {
            // Constructor code here
        }

        @Override
        public void run() {
            // Background task code here
            Log.d(DETAIL_ACTIVITY, "CalculatorTask: Background task running");

            // ui thread
            DetailActivity.this.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    // UI update code here
                    Log.d(DETAIL_ACTIVITY, "CalculatorTask: Updating UI from background task");
                }
            });
        }
    }

    public class ReverseCalculatorTask implements Runnable {

        public ReverseCalculatorTask() {
            // Constructor code here
        }

        @Override
        public void run() {
            // Background task code here
            Log.d(DETAIL_ACTIVITY, "ReverseCalculatorTask: Background task running");

            // ui thread
            DetailActivity.this.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    // UI update code here
                    Log.d(DETAIL_ACTIVITY, "ReverseCalculatorTask: Updating UI from background task");
                }
            });
        }
    }

}
