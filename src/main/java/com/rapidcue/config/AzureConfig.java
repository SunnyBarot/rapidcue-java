package com.rapidcue.config;

public class AzureConfig {
    private String connectionString;
    private String containerName;

    public String getConnectionString() {
        return connectionString;
    }

    public void setConnectionString(String connectionString) {
        this.connectionString = connectionString;
    }

    public String getContainerName() {
        return containerName;
    }

    public void setContainerName(String containerName) {
        this.containerName = containerName;
    }

    public String connectionString() {
        return connectionString;
    }

    public String containerName() {
        return containerName;
    }
}
