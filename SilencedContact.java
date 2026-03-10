package com.appsilencer.app.model;

public class SilencedContact {
    private String phoneNumber;
    private String displayName;
    private String sourceApp; // which app this number belongs to (optional label)

    public SilencedContact(String phoneNumber, String displayName, String sourceApp) {
        this.phoneNumber = phoneNumber;
        this.displayName = displayName;
        this.sourceApp = sourceApp;
    }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getSourceApp() { return sourceApp; }
    public void setSourceApp(String sourceApp) { this.sourceApp = sourceApp; }
}
