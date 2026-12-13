package com.makemymarriage.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

class MongoSessionRepositoryTest {

    private final MongoOperations mongo = mock(MongoOperations.class);
    private final MongoSessionRepository repository = new MongoSessionRepository(mongo, Duration.ofDays(30));

    private MongoSession storedSession() {
        return repository.toSession(repository.toDocument(repository.createSession()));
    }

    @Test
    void newSessionsLastThirtyDays() {
        assertThat(repository.createSession().getMaxInactiveInterval()).isEqualTo(Duration.ofDays(30));
    }

    @Test
    void attributesAndTimesSurviveARoundTrip() {
        MongoSession session = repository.createSession();
        session.setAttribute("principal", new SignedInUser("6573a1b2c3d4e5f6a7b8c9d0"));

        SessionDocument document = repository.toDocument(session);
        assertThat(document.expireAt).isEqualTo(session.getLastAccessedTime().plus(Duration.ofDays(30)));

        MongoSession loaded = repository.toSession(document);
        assertThat(loaded.getId()).isEqualTo(session.getId());
        assertThat(loaded.<SignedInUser>getAttribute("principal"))
                .isEqualTo(new SignedInUser("6573a1b2c3d4e5f6a7b8c9d0"));
        assertThat(loaded.getCreationTime()).isEqualTo(session.getCreationTime());
        assertThat(loaded.isStored()).isTrue();
    }

    @Test
    void aNewSessionIsInserted() {
        MongoSession session = repository.createSession();
        repository.save(session);
        verify(mongo).insert(argThat((SessionDocument d) -> d.id.equals(session.getId())));
        assertThat(session.isStored()).isTrue();
    }

    @Test
    void aStoredSessionIsOnlyUpdatedSoSignOutCannotBeUndone() {
        MongoSession session = storedSession();
        repository.save(session);
        verify(mongo).updateFirst(any(Query.class), any(Update.class), eq(SessionDocument.class));
        verify(mongo, never()).insert(any(SessionDocument.class));
        verify(mongo, never()).save(any());
    }

    @Test
    void savingAfterAnIdChangeDeletesTheOldSessionAndInsertsTheNewOne() {
        MongoSession session = storedSession();
        String oldId = session.getId();
        session.changeSessionId();

        repository.save(session);

        verify(mongo).remove(argThat((Query q) -> q.getQueryObject().get("_id").equals(oldId)),
                eq(SessionDocument.class));
        verify(mongo).insert(argThat((SessionDocument d) -> d.id.equals(session.getId())));
        assertThat(session.getOriginalId()).isEqualTo(session.getId());
    }

    @Test
    void anExpiredSessionIsNotReturned() {
        MongoSession session = repository.createSession();
        session.setLastAccessedTime(Instant.now().minus(Duration.ofDays(31)));
        when(mongo.findById(session.getId(), SessionDocument.class)).thenReturn(repository.toDocument(session));

        assertThat(repository.findById(session.getId())).isNull();
    }

    @Test
    void anUnreadableSessionIsDroppedInsteadOfFailing() {
        SessionDocument broken = repository.toDocument(repository.createSession());
        broken.attributes = new byte[] { 1, 2, 3 };
        when(mongo.findById(broken.id, SessionDocument.class)).thenReturn(broken);

        assertThat(repository.findById(broken.id)).isNull();
        verify(mongo).remove(any(Query.class), eq(SessionDocument.class));
    }
}
