package com.sportflow.competition.event;

public interface EventPublisher {
    void publishCompetitionCreated(CompetitionCreatedEvent event);
    void publishRegistrationCreated(RegistrationCreatedEvent event);
    void publishRegistrationRejected(RegistrationRejectedEvent event);
}
