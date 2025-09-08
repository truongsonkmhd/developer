package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.SignatureInformationTestSamples.*;
import static vn.gov.moit.domain.UserTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class SignatureInformationTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(SignatureInformation.class);
        SignatureInformation signatureInformation1 = getSignatureInformationSample1();
        SignatureInformation signatureInformation2 = new SignatureInformation();
        assertThat(signatureInformation1).isNotEqualTo(signatureInformation2);

        signatureInformation2.setId(signatureInformation1.getId());
        assertThat(signatureInformation1).isEqualTo(signatureInformation2);

        signatureInformation2 = getSignatureInformationSample2();
        assertThat(signatureInformation1).isNotEqualTo(signatureInformation2);
    }

    @Test
    void userTest() throws Exception {
        SignatureInformation signatureInformation = getSignatureInformationRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        signatureInformation.setUser(userBack);
        assertThat(signatureInformation.getUser()).isEqualTo(userBack);

        signatureInformation.user(null);
        assertThat(signatureInformation.getUser()).isNull();
    }
}
