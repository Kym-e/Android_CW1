package org.me.gcu.hannah_kym_s2247460;

import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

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
    private EditText changeTextEditor;
    private String result;
    private TextView displayAnswerTextView;
    private TextView pubdate;
    private TextView exchangeRateDetailsTitle;
    private TextView exchangeRateDetails;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.Theme_CW_currency);

        Log.d(DETAIL_ACTIVITY, "onCreate: DetailActivity started");
        // todo: Review https://www.geeksforgeeks.org/android/actionbar-in-android-with-example/ for more action bar options

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        setupToolbar();

        setupDataFromBundle();

        setupBackToMainScreenArrow();

        // Set the pub date in the TextView onCreate
        pubdate = findViewById(R.id.pubDateTextViewDetail);
        pubdate.setText(PubDate);

        // Set the Exchange Rate Details Title onCreate
        exchangeRateDetailsTitle = findViewById(R.id.exchangeRateDetailsTextViewDetail);

        // Set the Exchange Rate Details onCreate
        exchangeRateDetails = findViewById(R.id.exchangeRateTextViewDetail);
        String exchangeRateDetailsText = "1 " + OriginCode + " = " +
                String.format("%.4f", ExchangeRate) + " " +  DestinationCode;
        exchangeRateDetails.setText(exchangeRateDetailsText);

        // Set up the Calculate Conversion button
        exchangeRateCalculatorButton = (Button)findViewById(R.id.exchangeRateCalculatorButton);
        exchangeRateCalculatorButton.setOnClickListener(this);

        // Set up the Reverse Calculate Conversion button
        exchangeRateReverseCalculatorButton = (Button)findViewById(R.id.exchangeRateReverseCalculatorButton);
        exchangeRateReverseCalculatorButton.setOnClickListener(this);

        // User input text editor.
        changeTextEditor = (EditText)findViewById(R.id.enterNumber);

        // Show text textview.
        displayAnswerTextView = (TextView)findViewById(R.id.displayAnswer);

    }

    private void setupBackToMainScreenArrow() {
        // Enable the Up button for more navigation options
        // https://stackoverflow.com/questions/39052127/how-to-add-an-actionbar-in-android-studio-for-beginners
        getSupportActionBar().setTitle(DestinationLongName); // for set actionbar title
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // for add back arrow in action bar
    }

    private void setupDataFromBundle() {
        // Bundle to get data passed from MainActivity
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
            Log.d(DETAIL_ACTIVITY, String.format("onCreate: title=%s, description=%s, originLongName=%s, originCode=%s, destinationLongName=%s, destinationCode=%s, pubDate=%s, exchangeRate=%.4f",
                    Title, Description, OriginLongName, OriginCode, DestinationLongName, DestinationCode, PubDate, ExchangeRate));
        } else {
            Log.e(DETAIL_ACTIVITY, "onCreate: No data received in intent extras");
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
    }

    private void setupToolbar() {
        // https://developer.android.com/develop/ui/views/components/appbar/setting-up
        Toolbar myToolbar = (Toolbar) findViewById(R.id.my_detail_toolbar);
        setSupportActionBar(myToolbar);
    }

    public void onClick(View aview){

        if(aview == exchangeRateCalculatorButton){
            Log.d(DETAIL_ACTIVITY, "onClick: Exchange Rate Calculator button clicked");
            startCalculatorThread();
        }
        else if(aview == exchangeRateReverseCalculatorButton){

            Log.d(DETAIL_ACTIVITY, "onClick: Exchange Rate Reverse Calculator button clicked");
            startReverseCalculatorThread();
        }
    }

    public void startCalculatorThread(){
        Log.d(DETAIL_ACTIVITY, "startCalculatorThread: Starting calculator thread");
        new Thread(new CalculatorTask()).start();
    }


    private class CalculatorTask implements Runnable {

        Handler mHandler = new Handler(); //Handler to update UI

        public CalculatorTask() {
            // Constructor code here
        }

        @Override
        public void run() {
            // Background task code here
            Log.d("CalculatorTask", "CalculatorTask: Background task running");
            result = calculate();
            mHandler.post(new Runnable() {
                @Override
                public void run(){
                    displayAnswerTextView.setText(result);
                }
            });

        }
    }

    private String calculate(){
        Log.d("Calculate", "calculate: Calculation started");

        // Source: Handler 2
        String answer = "";
        String userInputText = changeTextEditor.getText().toString();

        Log.d("Calculate", "calculate: User input text: " + userInputText);
        Log.d("Calculate", "calculate: Exchange rate: " + ExchangeRate);

        try {
            double amount = Double.parseDouble(userInputText);
            double convertedAmount = amount * ExchangeRate;

            Log.d("Calculate", "calculate: Converted amount: " + convertedAmount);

            answer = String.format("%.2f %s is %.2f %s", amount, OriginCode, convertedAmount, DestinationCode);
            return answer;
        } catch (NumberFormatException ae) {
            Log.e("Calculate", "calculate: Conversion error", ae);

            answer = "Conversion error";
            return answer;
        }
    }

    public void startReverseCalculatorThread(){
        Log.d(DETAIL_ACTIVITY, "startReverseCalculatorThread: Starting reverse calculator thread");
        new Thread(new ReverseCalculatorTask()).start();
    }

    public class ReverseCalculatorTask implements Runnable {

        Handler mHandler = new Handler(); //Handler to update UI
        public ReverseCalculatorTask() {
            // Constructor code here
        }

        @Override
        public void run() {
            // Background task code here
            Log.d("Reverse Calculator Task", "ReverseCalculatorTask: Background task running");
            result = reverseCalculate();
            mHandler.post(new Runnable() {
                @Override
                public void run(){
                    displayAnswerTextView.setText(result);
                }
        }
            );

        }
    }

    private String reverseCalculate(){
        Log.d("Reverse Calculate", "reverseCalculate: Reverse calculation started");

        // Source: Handler 2

        String answer = "";
        String userInputText = changeTextEditor.getText().toString();

        Log.d("Reverse Calculate", "reverseCalculate: User input text: " + userInputText);
        Log.d("Reverse Calculate", "reverseCalculate: Exchange rate: " + ExchangeRate);

        try {
            double amount = Double.parseDouble(userInputText);
            double convertedAmount = amount / ExchangeRate;

            Log.d("Reverse Calculate", "reverseCalculate: Converted amount: " + convertedAmount);

            answer = String.format("%.2f %s is %.2f %s", amount, DestinationCode, convertedAmount, OriginCode);
            return answer;
        } catch (NumberFormatException ae) {
            Log.e("Reverse Calculate", "reverseCalculate: Conversion error", ae);

            answer = "Conversion error";
            return answer;
        }
    }

}
