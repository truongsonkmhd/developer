package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.DocumentVehicleAsserts.*;
import static vn.gov.moit.domain.DocumentVehicleTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DocumentVehicleMapperTest {

    private DocumentVehicleMapper documentVehicleMapper;

    @BeforeEach
    void setUp() {
        documentVehicleMapper = new DocumentVehicleMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getDocumentVehicleSample1();
        var actual = documentVehicleMapper.toEntity(documentVehicleMapper.toDto(expected));
        assertDocumentVehicleAllPropertiesEquals(expected, actual);
    }
}
