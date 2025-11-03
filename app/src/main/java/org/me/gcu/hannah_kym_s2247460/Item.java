package org.me.gcu.hannah_kym_s2247460;

import android.util.Log;

public class Item {
    private String title;
    private String description;
    private String originLongName;
    private String originCode;
    private String destinationLongName;
    private String destinationCode;
    private Double exchangeRate;
    private String currencyName;

    // Default constructor
    public Item() {}

    // Getters and Setters
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
        String[] parts = title.split("/");

        try {
            // Extract origin code and long name

            // Origin part is before the '/'
            String originNamePart = parts[0].trim();
            int bracketIndex = originNamePart.indexOf('(');
            if (bracketIndex != -1) {
                this.originLongName = originNamePart.substring(0, bracketIndex).trim();
                Log.d("Item", String.format("Origin Long Name: %s", this.originLongName));

                this.originCode = originNamePart.substring(bracketIndex + 1, originNamePart.indexOf(')')).trim();
                Log.d("Item", String.format("Origin Code: %s", this.originCode));
            }

            // Destination part is after the '/'
            String destinationNamePart = parts[1].trim();
            bracketIndex = destinationNamePart.indexOf('(');
            if (bracketIndex != -1) {
                this.destinationLongName = destinationNamePart.substring(0, bracketIndex).trim();
                Log.d("Item", String.format("Destination Long Name: %s", this.destinationLongName));

                this.destinationCode = destinationNamePart.substring(bracketIndex + 1, destinationNamePart.indexOf(')')).trim();
                Log.d("Item", String.format("Destination Code: %s", this.destinationCode));
            }

        } catch (Exception e) {
            this.originLongName = "";
            this.originCode = "";
            this.destinationLongName = "";
            this.destinationCode = "";
            Log.e("Item", "Error parsing origin information from title.  Setting default empty values.");
        }
    }

    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
        String[] parts = description.split("=");

        try {
            // Extract exchange rate and currency name
            String ratePart = parts[1].trim();
            String[] rateAndCurrency = ratePart.split(" ");
            this.exchangeRate = Double.parseDouble(rateAndCurrency[0].trim());
            Log.d("Item", String.format("Exchange Rate: %f", this.exchangeRate));

            for (int i = 1; i < rateAndCurrency.length; i++) {
                Log.d("Item", String.format("Currency Part %d: %s", i, rateAndCurrency[i].trim()));

                this.currencyName += rateAndCurrency[i] + " ";  // Something here is causing a leading "null" to appear in currencyName
                Log.d("Item", String.format("Currency Name so far: %s", this.currencyName));
            }

            // TODO: Fix leading "null" issue in currencyName
            // A temporary workaround is to remove the first four characters
            this.currencyName = this.currencyName.substring(4).trim(); // Remove leading spaces
            Log.d("Item", String.format("Currency Name: %s", this.currencyName));

        } catch (Exception e) {
            this.exchangeRate = 0.0;
            this.currencyName = "";
            Log.e("Item", "Error parsing exchange rate from description.  Setting default values.");
        }
    }


    public String getOriginLongName() {
        return originLongName;
    }
    public void setOriginLongName(String originLongName) {
        this.originLongName = originLongName;
    }

    public String getOriginCode() {
        return originCode;
    }
    public void setOriginCode(String originCode) {
        this.originCode = originCode;
    }

    public String getDestinationLongName() {
        return destinationLongName;
    }
    public void setDestinationLongName(String destinationLongName) {
        this.destinationLongName = destinationLongName;
    }

    public String getDestinationCode() {
        return destinationCode;
    }
    public void setDestinationCode(String destinationCode) {
        this.destinationCode = destinationCode;
    }

    public Double getExchangeRate() {
        return exchangeRate;
    }

    public void setExchangeRate(Double exchangeRate) {
        this.exchangeRate = exchangeRate;
    }

    // toString method for easy representation
    @Override
    public String toString() {
        return "Item{" +
                "originLongName='" + originLongName + '\'' +
                ", originCode='" + originCode + '\'' +
                ", destinationLongName='" + destinationLongName + '\'' +
                ", destinationCode='" + destinationCode + '\'' +
                ", exchangeRate=" + exchangeRate +
                '}';
    }
}
