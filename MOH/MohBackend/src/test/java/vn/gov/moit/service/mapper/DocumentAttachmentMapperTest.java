package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.DocumentAttachmentAsserts.*;
import static vn.gov.moit.domain.DocumentAttachmentTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DocumentAttachmentMapperTest {

    private DocumentAttachmentMapper documentAttachmentMapper;

    @BeforeEach
    void setUp() {
        documentAttachmentMapper = new DocumentAttachmentMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getDocumentAttachmentSample1();
        var actual = documentAttachmentMapper.toEntity(documentAttachmentMapper.toDto(expected));
        assertDocumentAttachmentAllPropertiesEquals(expected, actual);
    }
}
