package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.DocumentTestSamples.*;
import static vn.gov.moit.domain.UserInDocumentTestSamples.*;
import static vn.gov.moit.domain.UserTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class UserInDocumentTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(UserInDocument.class);
        UserInDocument userInDocument1 = getUserInDocumentSample1();
        UserInDocument userInDocument2 = new UserInDocument();
        assertThat(userInDocument1).isNotEqualTo(userInDocument2);

        userInDocument2.setId(userInDocument1.getId());
        assertThat(userInDocument1).isEqualTo(userInDocument2);

        userInDocument2 = getUserInDocumentSample2();
        assertThat(userInDocument1).isNotEqualTo(userInDocument2);
    }

    @Test
    void documentTest() throws Exception {
        UserInDocument userInDocument = getUserInDocumentRandomSampleGenerator();
        Document documentBack = getDocumentRandomSampleGenerator();

        userInDocument.setDocument(documentBack);
        assertThat(userInDocument.getDocument()).isEqualTo(documentBack);

        userInDocument.document(null);
        assertThat(userInDocument.getDocument()).isNull();
    }

    @Test
    void userTest() throws Exception {
        UserInDocument userInDocument = getUserInDocumentRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        userInDocument.setUser(userBack);
        assertThat(userInDocument.getUser()).isEqualTo(userBack);

        userInDocument.user(null);
        assertThat(userInDocument.getUser()).isNull();
    }
}
