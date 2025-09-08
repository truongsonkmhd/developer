package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.DocumentCustomFormalityAsserts.*;
import static vn.gov.moit.domain.DocumentCustomFormalityTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DocumentCustomFormalityMapperTest {

    private DocumentCustomFormalityMapper documentCustomFormalityMapper;

    @BeforeEach
    void setUp() {
        documentCustomFormalityMapper = new DocumentCustomFormalityMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getDocumentCustomFormalitySample1();
        var actual = documentCustomFormalityMapper.toEntity(documentCustomFormalityMapper.toDto(expected));
        assertDocumentCustomFormalityAllPropertiesEquals(expected, actual);
    }
}
