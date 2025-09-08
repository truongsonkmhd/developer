package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.SignatureInformationAsserts.*;
import static vn.gov.moit.domain.SignatureInformationTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SignatureInformationMapperTest {

    private SignatureInformationMapper signatureInformationMapper;

    @BeforeEach
    void setUp() {
        signatureInformationMapper = new SignatureInformationMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getSignatureInformationSample1();
        var actual = signatureInformationMapper.toEntity(signatureInformationMapper.toDto(expected));
        assertSignatureInformationAllPropertiesEquals(expected, actual);
    }
}
