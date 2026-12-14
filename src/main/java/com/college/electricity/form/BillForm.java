package com.college.electricity.form;

/**
 * Holds exactly what the user typed into the web form.
 * Everything is a String on purpose: the service checks and converts the values,
 * so a mistake such as "abc" gives a friendly message instead of a crash.
 */
public class BillForm {

    private String consumerName = "";
    private String consumerId = "";
    private String connectionType = "DOMESTIC";
    private String previousReading = "";
    private String currentReading = "";

    public String getConsumerName() { return consumerName; }
    public void setConsumerName(String consumerName) { this.consumerName = consumerName; }

    public String getConsumerId() { return consumerId; }
    public void setConsumerId(String consumerId) { this.consumerId = consumerId; }

    public String getConnectionType() { return connectionType; }
    public void setConnectionType(String connectionType) { this.connectionType = connectionType; }

    public String getPreviousReading() { return previousReading; }
    public void setPreviousReading(String previousReading) { this.previousReading = previousReading; }

    public String getCurrentReading() { return currentReading; }
    public void setCurrentReading(String currentReading) { this.currentReading = currentReading; }
}
