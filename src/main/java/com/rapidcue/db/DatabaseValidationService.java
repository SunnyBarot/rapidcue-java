package com.rapidcue.db;

import com.rapidcue.config.SubmitterConfig;
import com.rapidcue.model.DatabaseValidationResult;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@Service
public class DatabaseValidationService {
    private final DataSource dataSource;

    public DatabaseValidationService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public DatabaseValidationResult validate(SubmitterConfig submitter, Path xmlPath) {
        try {
            String memberId = readRequiredElement(xmlPath, "memberId");
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement statement = connection.prepareStatement(submitter.dbValidationSql())) {
                statement.setString(1, memberId);

                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next() && resultSet.getInt(1) > 0) {
                        return DatabaseValidationResult.success();
                    }
                }
            }
            return DatabaseValidationResult.failure("Database validation failed: memberId " + memberId + " is not active or not found");
        } catch (Exception ex) {
            return DatabaseValidationResult.failure("Database validation error: " + ex.getMessage());
        }
    }

    private static String readRequiredElement(Path xmlPath, String elementName) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setNamespaceAware(false);

        Document document = factory.newDocumentBuilder().parse(xmlPath.toFile());
        NodeList elements = document.getElementsByTagName(elementName);
        if (elements.getLength() == 0 || elements.item(0).getTextContent().isBlank()) {
            throw new IllegalArgumentException("Missing required XML element: " + elementName);
        }
        return elements.item(0).getTextContent().trim();
    }
}
