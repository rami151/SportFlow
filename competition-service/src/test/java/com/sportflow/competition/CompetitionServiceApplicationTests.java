package com.sportflow.competition;

import com.sportflow.competition.client.FederationClient;
import com.sportflow.competition.client.MockFederationClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class CompetitionServiceApplicationTests {

    @Autowired
    private FederationClient federationClient;

    @Test
    void contextLoads() {
        assertThat(federationClient).isInstanceOf(MockFederationClient.class);
    }
}
