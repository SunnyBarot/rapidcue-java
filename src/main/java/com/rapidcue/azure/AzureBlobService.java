package com.rapidcue.azure;

import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import com.rapidcue.config.AppConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.file.Path;

@Service
public class AzureBlobService {
    private static final Logger log = LoggerFactory.getLogger(AzureBlobService.class);

    private final AppConfig appConfig;
    private BlobContainerClient containerClient;

    public AzureBlobService(AppConfig appConfig) {
        this.appConfig = appConfig;
    }

    public void upload(Path source, String blobName) {
        log.info("Uploading {} to Azure blob {}", source.getFileName(), blobName);
        getContainerClient().getBlobClient(blobName).uploadFromFile(source.toString(), true);
    }

    private BlobContainerClient getContainerClient() {
        if (containerClient == null) {
            containerClient = new BlobServiceClientBuilder()
                    .connectionString(appConfig.azure().connectionString())
                    .buildClient()
                    .getBlobContainerClient(appConfig.azure().containerName());
            containerClient.createIfNotExists();
        }
        return containerClient;
    }
}
