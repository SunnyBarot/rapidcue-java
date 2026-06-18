package com.rapidcue;

import com.rapidcue.ack.AcknowledgementGenerator;
import com.rapidcue.azure.AzureBlobService;
import com.rapidcue.config.AppConfig;
import com.rapidcue.config.SubmitterConfig;
import com.rapidcue.db.DatabaseValidationService;
import com.rapidcue.model.Acknowledgement;
import com.rapidcue.model.DatabaseValidationResult;
import com.rapidcue.model.ProcessingStatus;
import com.rapidcue.model.XsdValidationResult;
import com.rapidcue.sftp.SftpService;
import com.rapidcue.validation.XsdValidationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;

@Service
public class RapidCueProcessor {
    private static final Logger log = LoggerFactory.getLogger(RapidCueProcessor.class);

    private final AppConfig appConfig;
    private final SftpService sftpService;
    private final XsdValidationService xsdValidationService;
    private final DatabaseValidationService databaseValidationService;
    private final AzureBlobService azureBlobService;
    private final AcknowledgementGenerator acknowledgementGenerator;

    public RapidCueProcessor(AppConfig appConfig,
                             SftpService sftpService,
                             XsdValidationService xsdValidationService,
                             DatabaseValidationService databaseValidationService,
                             AzureBlobService azureBlobService,
                             AcknowledgementGenerator acknowledgementGenerator) {
        this.appConfig = appConfig;
        this.sftpService = sftpService;
        this.xsdValidationService = xsdValidationService;
        this.databaseValidationService = databaseValidationService;
        this.azureBlobService = azureBlobService;
        this.acknowledgementGenerator = acknowledgementGenerator;
    }

    @Scheduled(fixedDelayString = "${rapidcue.poll-interval-seconds:60}000")
    public void pollOnce() {
        for (SubmitterConfig submitter : appConfig.submitters()) {
            try {
                processSubmitter(submitter);
            } catch (Exception ex) {
                log.error("Submitter {} failed during poll", submitter.id(), ex);
            }
        }
    }

    private void processSubmitter(SubmitterConfig submitter) throws Exception {
        Files.createDirectories(appConfig.localWorkDir());
        List<String> fileNames = sftpService.listFiles(submitter);
        log.info("Submitter {} has {} candidate file(s)", submitter.id(), fileNames.size());

        for (String fileName : fileNames) {
            if (!fileName.matches(submitter.filePattern())) {
                continue;
            }

            Path localFile = appConfig.localWorkDir().resolve(submitter.id() + "-" + fileName);
            Path ackFile = appConfig.localWorkDir().resolve(submitter.id() + "-" + fileName + ".ack.xml");

            try {
                sftpService.download(submitter, fileName, localFile);
                ProcessingOutcome outcome = validateFile(submitter, fileName, localFile);
                Acknowledgement ack = new Acknowledgement(
                        submitter.id(),
                        fileName,
                        outcome.status(),
                        outcome.message(),
                        OffsetDateTime.now()
                );

                acknowledgementGenerator.write(ack, ackFile);
                uploadResults(submitter, fileName, localFile, ackFile, outcome.status());
            } catch (Exception ex) {
                log.error("File {} for submitter {} failed unexpectedly", fileName, submitter.id(), ex);
                Acknowledgement ack = new Acknowledgement(
                        submitter.id(),
                        fileName,
                        ProcessingStatus.SYSTEM_ERROR,
                        ex.getMessage(),
                        OffsetDateTime.now()
                );
                acknowledgementGenerator.write(ack, ackFile);
                uploadResults(submitter, fileName, localFile, ackFile, ProcessingStatus.SYSTEM_ERROR);
            } finally {
                Files.deleteIfExists(localFile);
                Files.deleteIfExists(ackFile);
            }
        }
    }

    private ProcessingOutcome validateFile(SubmitterConfig submitter, String fileName, Path localFile) {
        XsdValidationResult xsdResult = xsdValidationService.validate(localFile, submitter.xsdPath());
        if (!xsdResult.valid()) {
            return new ProcessingOutcome(ProcessingStatus.XSD_FAILED, xsdResult.message());
        }

        DatabaseValidationResult dbResult = databaseValidationService.validate(submitter, localFile);
        if (!dbResult.valid()) {
            return new ProcessingOutcome(ProcessingStatus.DB_FAILED, dbResult.message());
        }

        return new ProcessingOutcome(ProcessingStatus.ACCEPTED, "File " + fileName + " passed XSD and database validation");
    }

    private void uploadResults(SubmitterConfig submitter,
                               String fileName,
                               Path localFile,
                               Path ackFile,
                               ProcessingStatus status) throws Exception {
        sftpService.upload(submitter, ackFile, submitter.remoteAckDir() + "/" + ackFile.getFileName());
        azureBlobService.upload(ackFile, submitter.id() + "/ack/" + ackFile.getFileName());

        if (Files.exists(localFile)) {
            String remoteDir = status == ProcessingStatus.ACCEPTED ? submitter.remoteArchiveDir() : submitter.remoteErrorDir();
            sftpService.upload(submitter, localFile, remoteDir + "/" + fileName);
            azureBlobService.upload(localFile, submitter.id() + "/" + status.name().toLowerCase() + "/" + fileName);
            sftpService.deleteInbound(submitter, fileName);
        }
    }

    private record ProcessingOutcome(ProcessingStatus status, String message) {
    }
}
