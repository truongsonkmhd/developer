package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.DocumentAttachmentHistoryAsserts.*;
import static vn.gov.moit.domain.DocumentAttachmentHistoryTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DocumentAttachmentHistoryMapperTest {

    private DocumentAttachmentHistoryMapper documentAttachmentHistoryMapper;

    @BeforeEach
    void setUp() {
        documentAttachmentHistoryMapper = new DocumentAttachmentHistoryMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getDocumentAttachmentHistorySample1();
        var actual = documentAttachmentHistoryMapper.toEntity(documentAttachmentHistoryMapper.toDto(expected));
        assertDocumentAttachmentHistoryAllPropertiesEquals(expected, actual);
    }
}
