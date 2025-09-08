package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.DocumentAttachmentTypeAsserts.*;
import static vn.gov.moit.domain.DocumentAttachmentTypeTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DocumentAttachmentTypeMapperTest {

    private DocumentAttachmentTypeMapper documentAttachmentTypeMapper;

    @BeforeEach
    void setUp() {
        documentAttachmentTypeMapper = new DocumentAttachmentTypeMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getDocumentAttachmentTypeSample1();
        var actual = documentAttachmentTypeMapper.toEntity(documentAttachmentTypeMapper.toDto(expected));
        assertDocumentAttachmentTypeAllPropertiesEquals(expected, actual);
    }
}
