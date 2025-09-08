package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.DocumentTestSamples.*;
import static vn.gov.moit.domain.GiveBackRequestTestSamples.*;
import static vn.gov.moit.domain.UserTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class GiveBackRequestTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(GiveBackRequest.class);
        GiveBackRequest giveBackRequest1 = getGiveBackRequestSample1();
        GiveBackRequest giveBackRequest2 = new GiveBackRequest();
        assertThat(giveBackRequest1).isNotEqualTo(giveBackRequest2);

        giveBackRequest2.setId(giveBackRequest1.getId());
        assertThat(giveBackRequest1).isEqualTo(giveBackRequest2);

        giveBackRequest2 = getGiveBackRequestSample2();
        assertThat(giveBackRequest1).isNotEqualTo(giveBackRequest2);
    }

    @Test
    void documentTest() throws Exception {
        GiveBackRequest giveBackRequest = getGiveBackRequestRandomSampleGenerator();
        Document documentBack = getDocumentRandomSampleGenerator();

        giveBackRequest.setDocument(documentBack);
        assertThat(giveBackRequest.getDocument()).isEqualTo(documentBack);

        giveBackRequest.document(null);
        assertThat(giveBackRequest.getDocument()).isNull();
    }

    @Test
    void senderTest() throws Exception {
        GiveBackRequest giveBackRequest = getGiveBackRequestRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        giveBackRequest.setSender(userBack);
        assertThat(giveBackRequest.getSender()).isEqualTo(userBack);

        giveBackRequest.sender(null);
        assertThat(giveBackRequest.getSender()).isNull();
    }

    @Test
    void processerTest() throws Exception {
        GiveBackRequest giveBackRequest = getGiveBackRequestRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        giveBackRequest.setProcesser(userBack);
        assertThat(giveBackRequest.getProcesser()).isEqualTo(userBack);

        giveBackRequest.processer(null);
        assertThat(giveBackRequest.getProcesser()).isNull();
    }
}
