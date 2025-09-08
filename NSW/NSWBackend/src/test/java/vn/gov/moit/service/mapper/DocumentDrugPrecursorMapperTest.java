package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.DocumentDrugPrecursorAsserts.*;
import static vn.gov.moit.domain.DocumentDrugPrecursorTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DocumentDrugPrecursorMapperTest {

    private DocumentDrugPrecursorMapper documentDrugPrecursorMapper;

    @BeforeEach
    void setUp() {
        documentDrugPrecursorMapper = new DocumentDrugPrecursorMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getDocumentDrugPrecursorSample1();
        var actual = documentDrugPrecursorMapper.toEntity(documentDrugPrecursorMapper.toDto(expected));
        assertDocumentDrugPrecursorAllPropertiesEquals(expected, actual);
    }
}
