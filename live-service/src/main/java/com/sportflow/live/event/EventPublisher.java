package com.sportflow.live.event;

public interface EventPublisher {
    void publishMatchFinished(MatchFinishedEvent event);
}
