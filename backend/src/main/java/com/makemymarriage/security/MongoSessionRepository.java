package com.makemymarriage.security;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.springframework.core.serializer.support.DeserializingConverter;
import org.springframework.core.serializer.support.SerializingConverter;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.session.MapSession;
import org.springframework.session.SessionRepository;

/**
 * Keeps sessions in MongoDB so a Render restart or sleep does not sign everyone
 * out. Spring Session 4 dropped its MongoDB module, so this small store takes its
 * place: Spring Session's filter does the cookie and request work, and this class
 * only loads, saves and deletes {@link SessionDocument}s.
 */
class MongoSessionRepository implements SessionRepository<MapSession> {

    private final MongoOperations mongo;
    private final Duration maxInactive;
    private final SerializingConverter serializer = new SerializingConverter();
    private final DeserializingConverter deserializer =
            new DeserializingConverter(MongoSessionRepository.class.getClassLoader());

    MongoSessionRepository(MongoOperations mongo, Duration maxInactive) {
        this.mongo = mongo;
        this.maxInactive = maxInactive;
    }

    @Override
    public MapSession createSession() {
        MapSession session = new MapSession();
        session.setMaxInactiveInterval(maxInactive);
        return session;
    }

    @Override
    public void save(MapSession session) {
        // Sign-in changes the session id (session fixation protection): drop the old one.
        if (!session.getId().equals(session.getOriginalId())) {
            deleteById(session.getOriginalId());
        }
        mongo.save(toDocument(session));
    }

    @Override
    public MapSession findById(String id) {
        SessionDocument document = mongo.findById(id, SessionDocument.class);
        if (document == null) {
            return null;
        }
        MapSession session = toSession(document);
        if (session.isExpired()) {
            deleteById(id);
            return null;
        }
        return session;
    }

    @Override
    public void deleteById(String id) {
        SessionDocument document = new SessionDocument();
        document.id = id;
        mongo.remove(document);
    }

    SessionDocument toDocument(MapSession session) {
        Map<String, Object> attributes = new HashMap<>();
        for (String name : session.getAttributeNames()) {
            attributes.put(name, session.getAttribute(name));
        }
        SessionDocument document = new SessionDocument();
        document.id = session.getId();
        document.createdAt = session.getCreationTime();
        document.lastAccessedAt = session.getLastAccessedTime();
        document.maxInactiveSeconds = session.getMaxInactiveInterval().toSeconds();
        document.expireAt = session.getLastAccessedTime().plus(session.getMaxInactiveInterval());
        document.attributes = serializer.convert(attributes);
        return document;
    }

    @SuppressWarnings("unchecked")
    MapSession toSession(SessionDocument document) {
        MapSession session = new MapSession(document.id);
        session.setCreationTime(document.createdAt);
        session.setLastAccessedTime(document.lastAccessedAt);
        session.setMaxInactiveInterval(Duration.ofSeconds(document.maxInactiveSeconds));
        if (document.attributes != null) {
            Map<String, Object> attributes = (Map<String, Object>) deserializer.convert(document.attributes);
            attributes.forEach(session::setAttribute);
        }
        return session;
    }
}
