/*  Starter project for Mobile Platform Development - 1st diet 25/26
    You should use this project as the starting point for your assignment.
    This project simply reads the data from the required URL and displays the
    raw data in a TextField
*/

//
// Name                 Kym Hannah
// Student ID           S2247460
// Programme of Study   Graduate Apprentice BSc/BSc(Hons) Software Development
//

// Sources used:
//   - Loading spinner: https://www.tutorialspoint.com/android/android_loading_spinner.htm
//   - String Builder: https://sonarcloud.io/organizations/kym-e/rules?open=java%3AS1643&rule_key=java%3AS1643


package org.me.gcu.hannah_kym_s2247460;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.StrictMode;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.TextView;
import android.view.View.OnClickListener;
import android.widget.ProgressBar;
import android.content.Intent;

import android.app.Fragment;
import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;

import com.google.android.material.snackbar.Snackbar;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.Currency;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity implements OnClickListener {

    private String result;
    private String urlSource="https://www.fx-exchange.com/gbp/rss.xml";
    private ArrayList<Item> allItems;
    private ListView listView;

    // Declare the progress bar
    private ProgressBar spinner;  //declare the progress bar as spinner

    // Tag strings for logging
    private static final String LOADINGSPINNER = "LoadSpinnerSetup";
    private static final String FRAGMENTS = "FragementsSetup";
    private static final String TOOLBAR = "ToolbarSetup";
    private static final String ONCREATE = "OnCreate";
    private static final String PARSING = "Parsing";
    private static final String SEARCHTHREAD = "SearchThread";
    private static final String GETDATAFROMURL = "GetDataFromUrl";
    private static final String MYSEARCHTASK = "MySearchTask";
    private static final String MYSEARCHTASKRESULTS = "MySearchTaskResults";
    private static final String TARGETED_PARSING = "Targeted Parsing";

    // Fragments
    private Fragment searchRatesFragment;
    private Fragment fr;

    // Data Status
    public Boolean dataReady = false;

    // data pubdate set
    private HashSet<String> pubDates = new HashSet<String>();
    private TextView pubDateText;

    // snackbar
    private CoordinatorLayout layout;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.Theme_CW_currency);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setupToolbar();

        setupLoadingSpinner();

        setupFragments();

        if (isConnectedToInternet()){
            spinner.setVisibility(View.VISIBLE); //show the spinner when the task starts
            startSearchThread();
        } else {
            dataReady = true;
            // https://anna-scott.medium.com/clickable-listview-items-with-clickable-buttons-e52fa6030d36
            Intent intent = new Intent(MainActivity.this, NoConnection.class);
            startActivity(intent);

        }

        // https://stackoverflow.com/questions/18953632/how-to-set-image-from-url-for-imageview
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);

        // Set up an OnPreDrawListener to the root view. - https://developer.android.com/develop/ui/views/launch/splash-screen
        final View content = findViewById(android.R.id.content);
        content.getViewTreeObserver().addOnPreDrawListener(
                new ViewTreeObserver.OnPreDrawListener() {
                    @Override
                    public boolean onPreDraw() {
                        // Check whether the initial data is ready.
                        if (dataReady == true) {
                            // The content is ready. Start drawing.
                            content.getViewTreeObserver().removeOnPreDrawListener(this);
                            return true;
                        } else {
                            // The content isn't ready. Suspend.
                            return false;
                        }
                    }
                });

        Log.d(ONCREATE, "On Create Finished");
    }

    private void setupLoadingSpinner() {
        // Set up the spinner
        spinner= findViewById(R.id.progressBar);
        spinner.setVisibility(View.GONE);

        Log.d(LOADINGSPINNER, "Loading Spinner setup");
    }

    private void setupFragments() {
        // Set up the fragment to search rates
        searchRatesFragment = new FragmentSearchData();

        // Load the fragment into the activity
        fr = searchRatesFragment;

        FragmentManager manager = getFragmentManager();
        FragmentTransaction transaction = manager.beginTransaction();
        transaction.replace(R.id.fragment, fr);
        transaction.commit();

        Log.d(FRAGMENTS, "Fragments Set Up");
    }

    private void setupToolbar() {
        // https://developer.android.com/develop/ui/views/components/appbar/setting-up
        Toolbar myToolbar = (Toolbar) findViewById(R.id.my_toolbar);
        setSupportActionBar(myToolbar);
        getSupportActionBar().setTitle("");

        Log.d(TOOLBAR, "Toolbar Setup");
    }

    public void onClick(View aview) {}

    public void startSearchThread()
    {
        new Thread(new SearchTask(urlSource)).start();

        Log.d(SEARCHTHREAD, "Search Thread Started");
    }

    private class SearchTask implements Runnable
    {
        Handler mHandler = new Handler();
        private String url;
        public SearchTask(String aurl){
            // Constructor Code Here
            url = aurl;
        }

        @Override
        public void run(){
            Log.d(MYSEARCHTASK, "SearchTask: Background Task Running");

            // Get data from Exchange Rate URL
            getDataFromUrl();

            // Initialise the array list to contain Item objects
            allItems = new ArrayList<>();

            // Now parse the data
            parseData(result);

            Log.d(MYSEARCHTASK,"Finished parsing");

            //Prepare data for the list view and publication date on main screen
            ArrayList<String> listData = new ArrayList<>();
            for(Item item : allItems){ //functional programming-style for syntax!

                item.setCurrencyStrength(currencyStrength(item.getExchangeRate()));
                Log.d(MYSEARCHTASKRESULTS,"Item: " + item);

                listData.add(item.getDestinationLongName() + " (" + item.getDestinationCode() + ") - 1 GBP = " + item.getExchangeRate().toString() + " " + item.getDestinationCode());

                pubDates.add(item.getPubDate());
                pubDateText = findViewById(R.id.pubDateTextView);

            }

            Log.d("PubDateHashSet", pubDates.toString());
            dataReady = true;

            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    Log.d("mHandler", "mHandler started to handle the UI");

                    spinner.setVisibility(View.GONE); //hide the spinner when the task is done

                    // https://www.geeksforgeeks.org/java/how-to-get-elements-by-index-from-hashset-in-java/
                    String[] pubDatesArray = pubDates.toArray(new String[pubDates.size()]);

                    // Set pub date on main screen
                    pubDateText.setText(pubDatesArray[0]);

                    // Set up the list view - https://www.geeksforgeeks.org/android/android-listview-in-java-with-example/
                    listView = findViewById(R.id.listViewSearchData);

                    // Custom Adapter - https://www.geeksforgeeks.org/android/custom-arrayadapter-with-listview-in-android/
                    ItemAdapter itemAdapter = new ItemAdapter(MainActivity.this, allItems);
                    listView.setAdapter(itemAdapter);

                    // Initialize search widgets -
                    initSearchWidgets();

                    // Handle Item Clicks - https://www.tutorialspoint.com/how-to-handle-the-click-event-in-listview-in-android
                    listView.setOnItemClickListener((parent, view, position, id) -> {
                        String selectedItem = listData.get(position);
                        Log.d(MYSEARCHTASK, "Selected Item: " + selectedItem);

                        // Bundle data to send to DetailActivity - 4b
                        Bundle bundle = new Bundle();
                        Item item = allItems.get(position);
                        bundle.putString("title", item.getTitle());
                        bundle.putString("description", item.getDescription());
                        bundle.putString("originLongName", item.getOriginLongName());
                        bundle.putString("originCode", item.getOriginCode());
                        bundle.putString("destinationLongName", item.getDestinationLongName());
                        bundle.putString("destinationCode", item.getDestinationCode());
                        bundle.putString("pubDate", item.getPubDate());
                        bundle.putDouble("exchangeRate", item.getExchangeRate());

                        // https://anna-scott.medium.com/clickable-listview-items-with-clickable-buttons-e52fa6030d36
                        Intent intent = new Intent(MainActivity.this, DetailActivity.class);
                        intent.putExtras(bundle);
                        startActivity(intent);
                    });
                }
            });

        }

        private void getDataFromUrl() {
            URL aurl;
            URLConnection yc;
            BufferedReader in = null;
            String inputLine = "";

            try
            {
                Log.d(GETDATAFROMURL,"Trying to get data");
                aurl = new URL(url);
                yc = aurl.openConnection();
                in = new BufferedReader(new InputStreamReader(yc.getInputStream()));

                StringBuilder bld = new StringBuilder();
                while ((inputLine = in.readLine()) != null){
                    bld.append(inputLine);
                }
                result = bld.toString();
                in.close();
            }
            catch (IOException ae) {
                Log.e(GETDATAFROMURL, "ioexception: " + ae);
            }

            //Clean up any leading garbage characters
            int i = result.indexOf("<?"); //initial tag
            result = result.substring(i);

            //Clean up any trailing garbage at the end of the file
            i = result.indexOf("</rss>"); //final tag
            result = result.substring(0, i + 6);
            Log.d(GETDATAFROMURL,"Finished downloading");
        }

    }

    private void initSearchWidgets(){
        SearchView searchView = (SearchView) findViewById(R.id.SearchView);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {;
            @Override
            public boolean onQueryTextSubmit(String query) {
                // Perform the final search
                Log.d(MYSEARCHTASK, "Search submitted: " + query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Filter as you type

                // https://www.youtube.com/watch?v=M73Vec1oieM
                Log.d(MYSEARCHTASK, "Search text changed: " + newText);
                ArrayList<Item> filteredItems = new ArrayList<Item>();
                for (Item item : allItems) {
                    if (item.getDestinationLongName().toLowerCase().contains(newText.toLowerCase()) ||
                        item.getDestinationCode().toLowerCase().contains(newText.toLowerCase())) {
                        filteredItems.add(item);
                    }
                }
                // Update the list view with filtered items
                ArrayList<String> listData = new ArrayList<>();
                for(Item item : filteredItems){
                    Log.d(MYSEARCHTASK,"Filtered Item: " + item.toString());
                    listData.add(item.getDestinationLongName() + " (" + item.getDestinationCode() + ") - 1 GBP = " + item.getExchangeRate().toString() + " " + item.getDestinationCode());
                }

                // Custom Adapter - https://www.geeksforgeeks.org/android/custom-arrayadapter-with-listview-in-android/
                listView = findViewById(R.id.listViewSearchData);
                ItemAdapter itemAdapter = new ItemAdapter(MainActivity.this, filteredItems);
                listView.setAdapter(itemAdapter);

                // Handle Item Clicks - https://www.tutorialspoint.com/how-to-handle-the-click-event-in-listview-in-android
                listView.setOnItemClickListener((parent, view, position, id) -> {
                    String selectedItem = listData.get(position);
                    Log.d(MYSEARCHTASK, "Selected Item: " + selectedItem);

                    // Bundle data to send to DetailActivity - 4b
                    Bundle bundle = new Bundle();
                    Item item = filteredItems.get(position);
                    bundle.putString("title", item.getTitle());
                    bundle.putString("description", item.getDescription());
                    bundle.putString("originLongName", item.getOriginLongName());
                    bundle.putString("originCode", item.getOriginCode());
                    bundle.putString("destinationLongName", item.getDestinationLongName());
                    bundle.putString("destinationCode", item.getDestinationCode());
                    bundle.putString("pubDate", item.getPubDate());
                    bundle.putDouble("exchangeRate", item.getExchangeRate());

                    // https://anna-scott.medium.com/clickable-listview-items-with-clickable-buttons-e52fa6030d36
                    Intent intent = new Intent(MainActivity.this, DetailActivity.class);
                    intent.putExtras(bundle);
                    startActivity(intent);

                });
                return false;
            }
        });
    }

    private String currencyStrength(Double exchangeRate){
        if (exchangeRate < 1.0) {
            return "STRONG";
        } else if (exchangeRate >= 1.0 && exchangeRate < 5.0) {
            return "SLIGHTLY-STRONG";
        } else if (exchangeRate >= 5.0 && exchangeRate < 10.0) {
            return "SLIGHTLY-WEAK";
        } else if (exchangeRate >= 10.0) {
            return "WEAK";
        } else {
            return "ERROR-UNKNOWN";
        }
    }

    private void parseData(String result) {
        // Create an Item object to hold the parsed data
        Item item = null;

        // Now that you have the xml data into result, you can parse it
        try {
            XmlPullParserFactory factory =
                    XmlPullParserFactory.newInstance();
            factory.setNamespaceAware(true);
            XmlPullParser xpp = factory.newPullParser();
            xpp.setInput( new StringReader( result ) );

            boolean insideItem = false; //flag indicating when the parser is traversing an item

            int eventType = xpp.getEventType();
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if(eventType == XmlPullParser.START_TAG) {
                    Log.d(PARSING,"*** Start tag "+xpp.getName());

                    if (xpp.getName().equalsIgnoreCase("item")) {
                        Log.d(TARGETED_PARSING,"Start of an item");
                        insideItem = true;

                        // Create a new Item object
                        item = new Item();

                    } else if (xpp.getName().equalsIgnoreCase("title") && insideItem) {
                        String temp = xpp.nextText();
                        item.setTitle(temp);
                        Log.d(TARGETED_PARSING, "Title is: " + temp);

                    } else if (xpp.getName().equalsIgnoreCase("description") && insideItem) {
                        String temp = xpp.nextText();
                        item.setDescription(temp);
                        Log.d(TARGETED_PARSING, "Description is: " + temp);

                    } else if (xpp.getName().equalsIgnoreCase("pubDate") && insideItem) {
                        String temp = xpp.nextText();
                        item.setPubDate(temp);
                        Log.d(TARGETED_PARSING, "Publication Date is: " + temp);
                    }


                } else if(eventType == XmlPullParser.END_TAG) {
                    Log.d(PARSING,"*** End tag "+xpp.getName());

                    if (xpp.getName().equalsIgnoreCase("item")) {
                        Log.d(TARGETED_PARSING,"End of an item");
                        // Add the current item to the list
                        allItems.add(item);
                        insideItem = false;
                    }

                } else if(eventType == XmlPullParser.TEXT) {
                    Log.d(PARSING,"Text "+xpp.getText());
                }
                eventType = xpp.next();
            }

        } catch (XmlPullParserException e) {
            Log.e(PARSING,"EXCEPTION" + e);
            throw new RuntimeException(e);
        } catch (IOException e) {
            Log.e(PARSING,"I/O EXCEPTION" + e);
            throw new RuntimeException(e);

        }
    }

    // Source - https://stackoverflow.com/a
// Posted by Vikalp Patel, modified by community. See post 'Timeline' for change history
// Retrieved 2025-11-25, License - CC BY-SA 3.0

    public boolean isConnectedToInternet(){
        ConnectivityManager connectivity = (ConnectivityManager)getApplicationContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivity != null)
        {
            NetworkInfo[] info = connectivity.getAllNetworkInfo();
            if (info != null)
                for (int i = 0; i < info.length; i++)
                    if (info[i].getState() == NetworkInfo.State.CONNECTED)
                    {
                        Log.d("CONNECTIVITY", "CONNECTED");
                        return true;
                    }

        }
        Log.d("CONNECTIVITY", "NOT CONNECTED");
        return false;
    }


}