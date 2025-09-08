package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.RankTestSamples.*;
import static vn.gov.moit.domain.UserTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class RankTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Rank.class);
        Rank rank1 = getRankSample1();
        Rank rank2 = new Rank();
        assertThat(rank1).isNotEqualTo(rank2);

        rank2.setId(rank1.getId());
        assertThat(rank1).isEqualTo(rank2);

        rank2 = getRankSample2();
        assertThat(rank1).isNotEqualTo(rank2);
    }

    @Test
    void createdTest() throws Exception {
        Rank rank = getRankRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        rank.setCreated(userBack);
        assertThat(rank.getCreated()).isEqualTo(userBack);

        rank.created(null);
        assertThat(rank.getCreated()).isNull();
    }

    @Test
    void modifiedTest() throws Exception {
        Rank rank = getRankRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        rank.setModified(userBack);
        assertThat(rank.getModified()).isEqualTo(userBack);

        rank.modified(null);
        assertThat(rank.getModified()).isNull();
    }

    @Test
    void deletedTest() throws Exception {
        Rank rank = getRankRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        rank.setDeleted(userBack);
        assertThat(rank.getDeleted()).isEqualTo(userBack);

        rank.deleted(null);
        assertThat(rank.getDeleted()).isNull();
    }
}
