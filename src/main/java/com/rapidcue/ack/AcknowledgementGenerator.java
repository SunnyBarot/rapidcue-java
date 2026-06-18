package com.rapidcue.ack;

import com.rapidcue.model.Acknowledgement;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class AcknowledgementGenerator {
    public void write(Acknowledgement acknowledgement, Path destination) throws Exception {
        Files.createDirectories(destination.getParent());

        Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        Element root = document.createElement("RapidCueAcknowledgement");
        document.appendChild(root);

        append(document, root, "submitterId", acknowledgement.submitterId());
        append(document, root, "fileName", acknowledgement.fileName());
        append(document, root, "status", acknowledgement.status().name());
        append(document, root, "message", acknowledgement.message());
        append(document, root, "processedAt", acknowledgement.processedAt().toString());

        Transformer transformer = TransformerFactory.newInstance().newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        transformer.transform(new DOMSource(document), new StreamResult(destination.toFile()));
    }

    private static void append(Document document, Element parent, String name, String value) {
        Element element = document.createElement(name);
        element.setTextContent(value == null ? "" : value);
        parent.appendChild(element);
    }
}
