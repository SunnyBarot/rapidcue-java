# RapidCUE Spring Boot File Processor

This project is a Spring Boot service that polls one or more submitter SFTP locations, downloads XML files, validates each file against an XSD, runs database validation, generates acknowledgement XML, and uploads files to SFTP and Azure Blob Storage.

## Architecture

- `RapidCueApplication` starts Spring Boot and enables scheduling.
- `RapidCueProcessor` is a scheduled Spring service that runs the file-processing workflow.
- `SftpService` handles list, download, upload, and processed-file deletion on SFTP.
- `XsdValidationService` validates XML files against XSD.
- `DatabaseValidationService` validates XML data against the configured database.
- `AcknowledgementGenerator` creates acknowledgement XML.
- `AzureBlobService` uploads acknowledgements and processed files to Azure Blob Storage.
- `AppConfig`, `AzureConfig`, and `SubmitterConfig` bind `rapidcue.*` properties from `application.properties`.

## Flow

1. Spring Boot starts the application.
2. `@Scheduled` calls `RapidCueProcessor.pollOnce()` every `rapidcue.poll-interval-seconds`.
3. Each configured submitter SFTP inbound folder is scanned.
4. Matching XML files are downloaded.
5. XML is validated against the submitter XSD.
6. If XSD validation fails, an acknowledgement XML is generated with `XSD_FAILED`.
7. If XSD passes, database validation runs.
8. The acknowledgement XML is uploaded to SFTP and Azure.
9. Accepted files go to archive; failed files go to error; processed inbound files are deleted.

## Requirements

- Java 17+
- Maven or Maven Daemon
- PostgreSQL or another JDBC database
- SFTP credentials
- Azure Storage account

## Configuration

Edit:

```text
src/main/resources/application.properties
```

Database uses standard Spring Boot datasource properties:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/rapidcue
spring.datasource.username=rapidcue
spring.datasource.password=rapidcue
spring.datasource.driver-class-name=org.postgresql.Driver
```

RapidCUE properties:

```properties
rapidcue.poll-interval-seconds=60
rapidcue.local-work-dir=work/rapidcue
rapidcue.azure.connection-string=YOUR_AZURE_CONNECTION_STRING
rapidcue.azure.container-name=rapidcue-files
```

Submitters are configured as a list:

```properties
rapidcue.submitters[0].id=submitterA
rapidcue.submitters[0].host=sftp.example.com
rapidcue.submitters[0].port=22
rapidcue.submitters[0].username=user_a
rapidcue.submitters[0].password=password_a
rapidcue.submitters[0].remote-inbound-dir=/inbound
rapidcue.submitters[0].remote-archive-dir=/archive
rapidcue.submitters[0].remote-error-dir=/error
rapidcue.submitters[0].remote-ack-dir=/ack
rapidcue.submitters[0].file-pattern=.*\\.xml
rapidcue.submitters[0].xsd-path=config/xsd/rapidcue.xsd
rapidcue.submitters[0].db-validation-sql=select count(*) from rapidcue_reference where member_id = ? and active = true
```

The database validation SQL must return a numeric count in the first column. A value greater than zero means validation passed. The current implementation binds XML `<memberId>` as SQL parameter `1`.

## Build

Using Maven Daemon:

```powershell
D:\Maven\maven-mvnd-1.0.6-windows-amd64\bin\mvnd.cmd clean package
```

If `mvnd` is already in your `Path`:

```powershell
mvnd clean package
```

## Run

```powershell
java -jar target\rapidcue-file-processor-1.0.0.jar
```

Run with an external config file:

```powershell
java -jar target\rapidcue-file-processor-1.0.0.jar --spring.config.location=file:C:\rapidcue\application-local.properties
```

## Database

Sample PostgreSQL setup:

```bash
psql -d rapidcue -f config/sql/schema.sql
```

For Oracle, SQL Server, or MySQL, replace the JDBC driver in `pom.xml`, update `spring.datasource.driver-class-name`, and update the DDL.

## GitHub Safety

Do not commit real passwords, SFTP credentials, or Azure keys. Keep real local values in an ignored file such as:

```text
application-local.properties
```
