package com.rapidcue.config;

import java.nio.file.Path;

public class SubmitterConfig {
    private String id;
    private String host;
    private int port = 22;
    private String username;
    private String password;
    private String remoteInboundDir;
    private String remoteArchiveDir;
    private String remoteErrorDir;
    private String remoteAckDir;
    private String filePattern = ".*\\.xml";
    private Path xsdPath;
    private String dbValidationSql;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRemoteInboundDir() {
        return remoteInboundDir;
    }

    public void setRemoteInboundDir(String remoteInboundDir) {
        this.remoteInboundDir = remoteInboundDir;
    }

    public String getRemoteArchiveDir() {
        return remoteArchiveDir;
    }

    public void setRemoteArchiveDir(String remoteArchiveDir) {
        this.remoteArchiveDir = remoteArchiveDir;
    }

    public String getRemoteErrorDir() {
        return remoteErrorDir;
    }

    public void setRemoteErrorDir(String remoteErrorDir) {
        this.remoteErrorDir = remoteErrorDir;
    }

    public String getRemoteAckDir() {
        return remoteAckDir;
    }

    public void setRemoteAckDir(String remoteAckDir) {
        this.remoteAckDir = remoteAckDir;
    }

    public String getFilePattern() {
        return filePattern;
    }

    public void setFilePattern(String filePattern) {
        this.filePattern = filePattern;
    }

    public Path getXsdPath() {
        return xsdPath;
    }

    public void setXsdPath(Path xsdPath) {
        this.xsdPath = xsdPath;
    }

    public String getDbValidationSql() {
        return dbValidationSql;
    }

    public void setDbValidationSql(String dbValidationSql) {
        this.dbValidationSql = dbValidationSql;
    }

    public String id() {
        return id;
    }

    public String host() {
        return host;
    }

    public int port() {
        return port;
    }

    public String username() {
        return username;
    }

    public String password() {
        return password;
    }

    public String remoteInboundDir() {
        return remoteInboundDir;
    }

    public String remoteArchiveDir() {
        return remoteArchiveDir;
    }

    public String remoteErrorDir() {
        return remoteErrorDir;
    }

    public String remoteAckDir() {
        return remoteAckDir;
    }

    public String filePattern() {
        return filePattern;
    }

    public Path xsdPath() {
        return xsdPath;
    }

    public String dbValidationSql() {
        return dbValidationSql;
    }
}
