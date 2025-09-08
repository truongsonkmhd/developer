package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.DocumentTestSamples.*;
import static vn.gov.moit.domain.RequestEditDocTestSamples.*;
import static vn.gov.moit.domain.UserTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class RequestEditDocTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(RequestEditDoc.class);
        RequestEditDoc requestEditDoc1 = getRequestEditDocSample1();
        RequestEditDoc requestEditDoc2 = new RequestEditDoc();
        assertThat(requestEditDoc1).isNotEqualTo(requestEditDoc2);

        requestEditDoc2.setId(requestEditDoc1.getId());
        assertThat(requestEditDoc1).isEqualTo(requestEditDoc2);

        requestEditDoc2 = getRequestEditDocSample2();
        assertThat(requestEditDoc1).isNotEqualTo(requestEditDoc2);
    }

    @Test
    void documentTest() throws Exception {
        RequestEditDoc requestEditDoc = getRequestEditDocRandomSampleGenerator();
        Document documentBack = getDocumentRandomSampleGenerator();

        requestEditDoc.setDocument(documentBack);
        assertThat(requestEditDoc.getDocument()).isEqualTo(documentBack);

        requestEditDoc.document(null);
        assertThat(requestEditDoc.getDocument()).isNull();
    }

    @Test
    void processorTest() throws Exception {
        RequestEditDoc requestEditDoc = getRequestEditDocRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        requestEditDoc.setProcessor(userBack);
        assertThat(requestEditDoc.getProcessor()).isEqualTo(userBack);

        requestEditDoc.processor(null);
        assertThat(requestEditDoc.getProcessor()).isNull();
    }
}
