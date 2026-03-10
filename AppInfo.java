package com.appsilencer.app.model;

public class AppInfo {
    private String packageName;
    private String appName;
    private boolean isSilenced;

    public AppInfo(String packageName, String appName, boolean isSilenced) {
        this.packageName = packageName;
        this.appName = appName;
        this.isSilenced = isSilenced;
    }

    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }

    public String getAppName() { return appName; }
    public void setAppName(String appName) { this.appName = appName; }

    public boolean isSilenced() { return isSilenced; }
    public void setSilenced(boolean silenced) { isSilenced = silenced; }
}
