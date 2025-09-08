package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.DocumentTestSamples.*;
import static vn.gov.moit.domain.RequestWithdrawDocTestSamples.*;
import static vn.gov.moit.domain.UserTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class RequestWithdrawDocTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(RequestWithdrawDoc.class);
        RequestWithdrawDoc requestWithdrawDoc1 = getRequestWithdrawDocSample1();
        RequestWithdrawDoc requestWithdrawDoc2 = new RequestWithdrawDoc();
        assertThat(requestWithdrawDoc1).isNotEqualTo(requestWithdrawDoc2);

        requestWithdrawDoc2.setId(requestWithdrawDoc1.getId());
        assertThat(requestWithdrawDoc1).isEqualTo(requestWithdrawDoc2);

        requestWithdrawDoc2 = getRequestWithdrawDocSample2();
        assertThat(requestWithdrawDoc1).isNotEqualTo(requestWithdrawDoc2);
    }

    @Test
    void documentTest() throws Exception {
        RequestWithdrawDoc requestWithdrawDoc = getRequestWithdrawDocRandomSampleGenerator();
        Document documentBack = getDocumentRandomSampleGenerator();

        requestWithdrawDoc.setDocument(documentBack);
        assertThat(requestWithdrawDoc.getDocument()).isEqualTo(documentBack);

        requestWithdrawDoc.document(null);
        assertThat(requestWithdrawDoc.getDocument()).isNull();
    }

    @Test
    void processorTest() throws Exception {
        RequestWithdrawDoc requestWithdrawDoc = getRequestWithdrawDocRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        requestWithdrawDoc.setProcessor(userBack);
        assertThat(requestWithdrawDoc.getProcessor()).isEqualTo(userBack);

        requestWithdrawDoc.processor(null);
        assertThat(requestWithdrawDoc.getProcessor()).isNull();
    }
}
