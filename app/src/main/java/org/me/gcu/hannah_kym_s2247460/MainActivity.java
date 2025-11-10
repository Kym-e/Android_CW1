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
import android.widget.Button;
import android.widget.TextView;
import android.view.View.OnClickListener;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;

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
    private TextView rawDataDisplay;
    private Button startButton;
    private String result;
    private String url1="";
    private String urlSource="https://www.fx-exchange.com/gbp/rss.xml";
    private ArrayList<Item> allItems;
    private ProgressBar spinner;  //declare the progress bar as spinner

    private static final String MYTASK = "MyTask";
    private static final String PARSING = "Parsing";

    private static final String TARGETED_PARSING = "Targeted Parsing";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        // Set up the raw links to the graphical components
        rawDataDisplay = (TextView)findViewById(R.id.rawDataDisplay);

        // Set up the button
        startButton = (Button)findViewById(R.id.startButton);
        startButton.setOnClickListener(this);

        // More Code goes here

        // Set up the spinner
        spinner= findViewById(R.id.progressBar);
        spinner.setVisibility(View.GONE);

    }

    public void onClick(View aview)
    {
        spinner.setVisibility(View.VISIBLE);
        startProgress();
    }

    public void startProgress()
    {
        // Run network access on a separate thread;
        new Thread(new Task(urlSource)).start();
    } //

    // Need separate thread to access the internet resource over network
    // Other neater solutions should be adopted in later iterations.
    private class Task implements Runnable
    {
        private String url;
        public Task(String aurl){
            url = aurl;
        }
        @Override
        public void run(){
            URL aurl;
            URLConnection yc;
            BufferedReader in = null;
            String inputLine = "";


            Log.d(MYTASK,"in run");

            try
            {
                Log.d(MYTASK,"in try");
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
                Log.e(MYTASK, "ioexception");
            }

            //Clean up any leading garbage characters
            int i = result.indexOf("<?"); //initial tag
            result = result.substring(i);

            //Clean up any trailing garbage at the end of the file
            i = result.indexOf("</rss>"); //final tag
            result = result.substring(0, i + 6);
            Log.d(MYTASK,"Finished downloading");

            // Initialise the array list to contain Item objects
            allItems = new ArrayList<>();

            // Now parse the data
            parseData(result);
            Log.d(MYTASK,"Finished parsing");

            // Prepare the parsed result for display
            StringBuilder parsedResultString = new StringBuilder();
            for(Item item : allItems){ //functional programming-style for syntax!
                parsedResultString.append(item.toString()).append("\n");
            }
            String parsedResult = parsedResultString.toString();

            Log.d(MYTASK,"Parsed Result: " + parsedResult);

            // Update the UI thread with the result

            MainActivity.this.runOnUiThread(new Runnable()
            {
                public void run() {
                    Log.d("UI thread", "I am the UI thread");

                    spinner.setVisibility(View.GONE); //hide the spinner when the task is done
                    rawDataDisplay.append("Exchange Rates for British Pound Sterling (GBP):\n\n");

                    // display 1 of the pubDate from the feed
                    if (!allItems.isEmpty()) {
                        rawDataDisplay.append("Rates published on: " + allItems.get(0).getPubDate() + "\n\n");
                    }

                    for (Item item : allItems) {
                        Log.d("UI thread", item.toString());

                        //display each item in the TextView
                        rawDataDisplay.append(item.getDestinationLongName() + " (" + item.getDestinationCode() + ") " +  "\n");
                        rawDataDisplay.append("1 GBP = " + item.getExchangeRate().toString() + " " + item.getDestinationCode() + "\n");
                        rawDataDisplay.append("\n");
                    }
                }
            });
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