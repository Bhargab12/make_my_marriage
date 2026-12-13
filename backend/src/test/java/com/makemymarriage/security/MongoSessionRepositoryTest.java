package com.makemymarriage.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.session.MapSession;

class MongoSessionRepositoryTest {

    private final MongoOperations mongo = mock(MongoOperations.class);
    private final MongoSessionRepository repository = new MongoSessionRepository(mongo, Duration.ofDays(30));

    @Test
    void newSessionsLastThirtyDays() {
        assertThat(repository.createSession().getMaxInactiveInterval()).isEqualTo(Duration.ofDays(30));
    }

    @Test
    void attributesAndTimesSurviveARoundTrip() {
        MapSession session = repository.createSession();
        session.setAttribute("principal", new SignedInUser("6573a1b2c3d4e5f6a7b8c9d0"));

        SessionDocument document = repository.toDocument(session);
        assertThat(document.expireAt).isEqualTo(session.getLastAccessedTime().plus(Duration.ofDays(30)));

        MapSession loaded = repository.toSession(document);
        assertThat(loaded.getId()).isEqualTo(session.getId());
        assertThat(loaded.<SignedInUser>getAttribute("principal"))
                .isEqualTo(new SignedInUser("6573a1b2c3d4e5f6a7b8c9d0"));
        assertThat(loaded.getCreationTime()).isEqualTo(session.getCreationTime());
    }

    @Test
    void savingAfterAnIdChangeDeletesTheOldSession() {
        MapSession session = repository.toSession(repository.toDocument(repository.createSession()));
        String oldId = session.getId();
        session.changeSessionId();

        repository.save(session);

        verify(mongo).remove(argThat((Object d) -> d instanceof SessionDocument s && s.id.equals(oldId)));
        verify(mongo).save(argThat((SessionDocument d) -> d.id.equals(session.getId())));
    }

    @Test
    void savingWithTheSameIdDeletesNothing() {
        MapSession session = repository.toSession(repository.toDocument(repository.createSession()));
        repository.save(session);
        verify(mongo, never()).remove(any(Object.class));
    }

    @Test
    void anExpiredSessionIsNotReturned() {
        MapSession session = repository.createSession();
        session.setLastAccessedTime(Instant.now().minus(Duration.ofDays(31)));
        SessionDocument document = repository.toDocument(session);
        when(mongo.findById(session.getId(), SessionDocument.class)).thenReturn(document);

        assertThat(repository.findById(session.getId())).isNull();
    }
}
