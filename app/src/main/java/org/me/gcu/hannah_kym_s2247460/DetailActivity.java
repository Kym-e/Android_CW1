package org.me.gcu.hannah_kym_s2247460;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.os.Bundle;
import android.widget.TextView;
import android.util.Log;

public class DetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d("DetailActivity", "onCreate: DetailActivity started");

        // Enable the Up button for more navigation options
        // https://stackoverflow.com/questions/39052127/how-to-add-an-actionbar-in-android-studio-for-beginners
        getSupportActionBar().setTitle("Your Activity Title"); // for set actionbar title
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // for add back arrow in action bar


        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

//        TextView textView = findViewById(R.id.textView);
    }

}
