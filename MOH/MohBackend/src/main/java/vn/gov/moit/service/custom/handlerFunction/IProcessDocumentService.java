package vn.gov.moit.service.custom.handlerFunction;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.docx4j.openpackaging.exceptions.Docx4JException;
import vn.gov.moit.service.dto.custom.request.processDocument.ProcessDocumentDto;

import java.io.FileNotFoundException;

public interface IProcessDocumentService {

    boolean process(ProcessDocumentDto processDocumentDto) throws JsonProcessingException, FileNotFoundException, Docx4JException;
}
