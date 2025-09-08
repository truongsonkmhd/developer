package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.DocumentBorderGateAsserts.*;
import static vn.gov.moit.domain.DocumentBorderGateTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DocumentBorderGateMapperTest {

    private DocumentBorderGateMapper documentBorderGateMapper;

    @BeforeEach
    void setUp() {
        documentBorderGateMapper = new DocumentBorderGateMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getDocumentBorderGateSample1();
        var actual = documentBorderGateMapper.toEntity(documentBorderGateMapper.toDto(expected));
        assertDocumentBorderGateAllPropertiesEquals(expected, actual);
    }
}
