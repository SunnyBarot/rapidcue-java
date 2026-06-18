package com.rapidcue.validation;

import com.rapidcue.model.XsdValidationResult;
import org.springframework.stereotype.Service;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.nio.file.Path;

@Service
public class XsdValidationService {
    public XsdValidationResult validate(Path xmlPath, Path xsdPath) {
        try {
            SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            Schema schema = schemaFactory.newSchema(xsdPath.toFile());
            Validator validator = schema.newValidator();
            validator.validate(new StreamSource(xmlPath.toFile()));
            return XsdValidationResult.success();
        } catch (SAXException ex) {
            return XsdValidationResult.failure("XSD validation failed: " + ex.getMessage());
        } catch (Exception ex) {
            return XsdValidationResult.failure("Unable to perform XSD validation: " + ex.getMessage());
        }
    }
}
