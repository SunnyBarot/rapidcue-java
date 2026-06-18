package com.rapidcue.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "rapidcue")
public class AppConfig {
    private long pollIntervalSeconds = 60;
    private Path localWorkDir = Path.of("work/rapidcue");
    private AzureConfig azure = new AzureConfig();
    private List<SubmitterConfig> submitters = new ArrayList<>();

    public long getPollIntervalSeconds() {
        return pollIntervalSeconds;
    }

    public void setPollIntervalSeconds(long pollIntervalSeconds) {
        this.pollIntervalSeconds = pollIntervalSeconds;
    }

    public Path getLocalWorkDir() {
        return localWorkDir;
    }

    public void setLocalWorkDir(Path localWorkDir) {
        this.localWorkDir = localWorkDir;
    }

    public AzureConfig getAzure() {
        return azure;
    }

    public void setAzure(AzureConfig azure) {
        this.azure = azure;
    }

    public List<SubmitterConfig> getSubmitters() {
        return submitters;
    }

    public void setSubmitters(List<SubmitterConfig> submitters) {
        this.submitters = submitters;
    }

    public long pollIntervalSeconds() {
        return pollIntervalSeconds;
    }

    public Path localWorkDir() {
        return localWorkDir;
    }

    public AzureConfig azure() {
        return azure;
    }

    public List<SubmitterConfig> submitters() {
        return submitters;
    }
}
