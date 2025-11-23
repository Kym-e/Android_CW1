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

import android.os.Bundle;
import android.util.Log;
import android.view.View;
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

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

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

public class MainActivity extends AppCompatActivity implements OnClickListener {

    private TextView allDataDisplay;
    private Button startButton;
    private Button searchButton;
    private String result;
    private String url1="";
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
    private Fragment allRatesFragment;
    private Fragment searchRatesFragment;
    private Fragment fr;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setupToolbar();

        setupLoadingSpinner();

        setupFragments();

        spinner.setVisibility(View.VISIBLE); //show the spinner when the task starts

        startSearchThread();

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
        getSupportActionBar().setTitle("Exchange Rates");

        Log.d(TOOLBAR, "Toolbar Setup");
    }

    public void onClick(View aview) {}


    public void startSearchThread()
    {
        new Thread(new SearchTask(urlSource)).start();

        Log.d(SEARCHTHREAD, "Search Thread Started");
    }

    // Need separate thread to access the internet resource over network
    // Other neater solutions should be adopted in later iterations.


    private class SearchTask implements Runnable
    {
        private String url;
        public SearchTask(String aurl){
            url = aurl;
        }
        @Override
        public void run(){
            // Get data from Exchange Rate URL
            getDataFromUrl();

            // Initialise the array list to contain Item objects
            allItems = new ArrayList<>();

            // Now parse the data
            parseData(result);
            Log.d(MYSEARCHTASK,"Finished parsing");

            //Prepare data for the list view
            ArrayList<String> listData = new ArrayList<>();
            for(Item item : allItems){ //functional programming-style for syntax!

                item.setCurrencyStrength(currencyStrength(item.getExchangeRate()));
                Log.d(MYSEARCHTASKRESULTS,"Item: " + item);
                listData.add(item.getDestinationLongName() + " (" + item.getDestinationCode() + ") - 1 GBP = " + item.getExchangeRate().toString() + " " + item.getDestinationCode());
            }

            // Update the UI thread with the result

            MainActivity.this.runOnUiThread(new Runnable()
            {
                public void run() {
                    Log.d("UI thread", "I am the UI thread");

                    spinner.setVisibility(View.GONE); //hide the spinner when the task is done

                    // Set up the list view
                    // https://www.geeksforgeeks.org/android/android-listview-in-java-with-example/
                    listView = findViewById(R.id.listViewSearchData);

                    ArrayAdapter<String> arr;

                    arr = new ArrayAdapter<>(MainActivity.this, R.layout.dropdown_item, listData);
                    listView.setAdapter(arr);

                    // todo: set background colours - https://www.youtube.com/watch?v=6qYNxtG0LNE - possibly need custom adapter
                    // https://stackoverflow.com/questions/18033260/set-background-color-android
//                    listView.setBackgroundColor(Color.parseColor("#48f542"));  // example for the whole list


                    // Initialize search widgets
                    // https://stackoverflow.com/questions/9833834/android-listview-only-show-the-first-result
                    initSearchWidgets();

                    listView.getItemAtPosition(4);

                    // Handle Item Clicks
                    // https://www.tutorialspoint.com/how-to-handle-the-click-event-in-listview-in-android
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
                ArrayAdapter<String> arr;
                arr = new ArrayAdapter<>(MainActivity.this, R.layout.dropdown_item, listData);
                listView.setAdapter(arr);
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

}