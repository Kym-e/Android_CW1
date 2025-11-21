package org.me.gcu.hannah_kym_s2247460;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.os.Bundle;
import android.widget.TextView;
import android.util.Log;

public class DetailActivity extends AppCompatActivity {
    public static final String DETAIL_ACTIVITY = "DetailActivity";
    String Title;
    String Description;
    String OriginLongName;
    String OriginCode;
    String DestinationLongName;
    String DestinationCode;
    String PubDate;
    Double ExchangeRate;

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
    }

}
