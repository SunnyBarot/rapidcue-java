package com.rapidcue.sftp;

import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;
import com.rapidcue.config.SubmitterConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import java.util.Vector;

@Service
public class SftpService {
    private static final Logger log = LoggerFactory.getLogger(SftpService.class);

    public List<String> listFiles(SubmitterConfig submitter) throws Exception {
        return withClient(submitter, channel -> {
            @SuppressWarnings("unchecked")
            Vector<ChannelSftp.LsEntry> entries = channel.ls(submitter.remoteInboundDir());
            return entries.stream()
                    .filter(entry -> !entry.getAttrs().isDir())
                    .map(ChannelSftp.LsEntry::getFilename)
                    .toList();
        });
    }

    public void download(SubmitterConfig submitter, String fileName, Path destination) throws Exception {
        withClient(submitter, channel -> {
            Files.createDirectories(destination.getParent());
            String remotePath = submitter.remoteInboundDir() + "/" + fileName;
            log.info("Downloading {} from submitter {}", remotePath, submitter.id());
            try (OutputStream outputStream = Files.newOutputStream(destination)) {
                channel.get(remotePath, outputStream);
            }
            return null;
        });
    }

    public void upload(SubmitterConfig submitter, Path source, String remotePath) throws Exception {
        withClient(submitter, channel -> {
            ensureRemoteDirectory(channel, parentOf(remotePath));
            log.info("Uploading {} to {}", source.getFileName(), remotePath);
            try (InputStream inputStream = Files.newInputStream(source)) {
                channel.put(inputStream, remotePath);
            }
            return null;
        });
    }

    public void deleteInbound(SubmitterConfig submitter, String fileName) throws Exception {
        withClient(submitter, channel -> {
            String remotePath = submitter.remoteInboundDir() + "/" + fileName;
            log.info("Deleting processed inbound file {}", remotePath);
            channel.rm(remotePath);
            return null;
        });
    }

    private <T> T withClient(SubmitterConfig submitter, SftpOperation<T> operation) throws Exception {
        JSch jsch = new JSch();
        Session session = jsch.getSession(submitter.username(), submitter.host(), submitter.port());
        session.setPassword(submitter.password());

        Properties config = new Properties();
        config.put("StrictHostKeyChecking", "no");
        session.setConfig(config);
        session.connect(30_000);

        ChannelSftp channel = (ChannelSftp) session.openChannel("sftp");
        channel.connect(30_000);

        try {
            return operation.execute(channel);
        } finally {
            channel.disconnect();
            session.disconnect();
        }
    }

    private static String parentOf(String remotePath) {
        int index = remotePath.lastIndexOf('/');
        return index <= 0 ? "/" : remotePath.substring(0, index);
    }

    private static void ensureRemoteDirectory(ChannelSftp channel, String directory) throws Exception {
        if (directory == null || directory.isBlank() || "/".equals(directory)) {
            return;
        }

        StringBuilder current = new StringBuilder();
        for (String part : directory.split("/")) {
            if (part.isBlank()) {
                continue;
            }
            current.append('/').append(part);
            try {
                channel.cd(current.toString());
            } catch (Exception ex) {
                channel.mkdir(current.toString());
            }
        }
    }

    @FunctionalInterface
    private interface SftpOperation<T> {
        T execute(ChannelSftp channel) throws Exception;
    }
}
