package org.me.gcu.hannah_kym_s2247460;

import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class NoConnection extends AppCompatActivity {

    private static final String TOOLBAR = "ToolbarSetup";
    private ImageView sadAndroid;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.Theme_CW_currency);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.no_connection);

        setupToolbar();

        sadAndroid = findViewById(R.id.sad_android);
        sadAndroid.setImageResource(R.drawable.sad_android);


    }

    private void setupToolbar() {
        // https://developer.android.com/develop/ui/views/components/appbar/setting-up
        Toolbar myToolbar = (Toolbar) findViewById(R.id.my_toolbar);
        setSupportActionBar(myToolbar);
        getSupportActionBar().setTitle("No Connection");

        Log.d(TOOLBAR, "Toolbar Setup");
    }
}
