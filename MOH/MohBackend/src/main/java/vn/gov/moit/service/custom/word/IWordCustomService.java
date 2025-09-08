package vn.gov.moit.service.custom.word;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.OutputStream;
import java.util.UUID;
import org.docx4j.openpackaging.exceptions.Docx4JException;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.License;
import vn.gov.moit.domain.User;

public interface IWordCustomService {
    OutputStream fillDataLicenseToTemplate(UUID licenseId) throws FileNotFoundException, Docx4JException;
    File fillDataLicenseToTemplate(String fileName, UUID licenseId, boolean isView) throws FileNotFoundException, Docx4JException;
    File fillDataLicenseToTemplate(String fileName, License license, User user, boolean isView)
        throws FileNotFoundException, Docx4JException;
    File fillDataLicenseToTemplate(String fileName, License license, Document document, User user, boolean isView)
        throws FileNotFoundException, Docx4JException;

    File fillDataToSupportDocumentTemplate(String fileName, UUID documentId, String templateCode)
        throws FileNotFoundException, Docx4JException;
}
