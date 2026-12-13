package com.makemymarriage.security;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.serializer.support.DeserializingConverter;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.core.serializer.support.SerializingConverter;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.session.MapSession;
import org.springframework.session.SessionRepository;

/**
 * Keeps sessions in MongoDB so a Render restart or sleep does not sign everyone
 * out. Spring Session 4 dropped its MongoDB module, so this small store takes its
 * place: Spring Session's filter does the cookie and request work, and this class
 * only loads, saves and deletes {@link SessionDocument}s.
 */
class MongoSessionRepository implements SessionRepository<MongoSession> {

    private static final Logger log = LoggerFactory.getLogger(MongoSessionRepository.class);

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
    public MongoSession createSession() {
        MapSession session = new MapSession();
        session.setMaxInactiveInterval(maxInactive);
        return new MongoSession(session, false);
    }

    @Override
    public void save(MongoSession session) {
        boolean idChanged = !session.getId().equals(session.getOriginalId());
        if (idChanged) {
            // Sign-in changes the session id (session fixation protection): drop the old one.
            deleteById(session.getOriginalId());
        }
        SessionDocument document = toDocument(session);
        boolean inserted = false;
        if (!session.isStored() || idChanged) {
            try {
                mongo.insert(document);
                inserted = true;
            } catch (DuplicateKeyException e) {
                // A retried save of a session that did get stored: update it instead.
            }
        }
        if (!inserted) {
            // Update only: if sign-out deleted the session meanwhile, it stays deleted.
            mongo.updateFirst(query(where("_id").is(document.id)), new Update()
                    .set("lastAccessedAt", document.lastAccessedAt)
                    .set("maxInactiveSeconds", document.maxInactiveSeconds)
                    .set("expireAt", document.expireAt)
                    .set("attributes", document.attributes), SessionDocument.class);
        }
        session.markStored();
    }

    @Override
    public MongoSession findById(String id) {
        SessionDocument document = mongo.findById(id, SessionDocument.class);
        if (document == null) {
            return null;
        }
        MongoSession session;
        try {
            session = toSession(document);
        } catch (RuntimeException e) {
            // A class changed since the session was saved (for example after an upgrade):
            // start the visitor on a fresh session instead of failing every request.
            log.warn("Dropped a session that could not be read: {}", e.getClass().getSimpleName());
            deleteById(id);
            return null;
        }
        if (session.isExpired()) {
            deleteById(id);
            return null;
        }
        return session;
    }

    @Override
    public void deleteById(String id) {
        mongo.remove(query(where("_id").is(id)), SessionDocument.class);
    }

    SessionDocument toDocument(MongoSession session) {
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
    MongoSession toSession(SessionDocument document) {
        MapSession session = new MapSession(document.id);
        session.setCreationTime(document.createdAt);
        session.setLastAccessedTime(document.lastAccessedAt);
        session.setMaxInactiveInterval(Duration.ofSeconds(document.maxInactiveSeconds));
        if (document.attributes != null) {
            Map<String, Object> attributes = (Map<String, Object>) deserializer.convert(document.attributes);
            attributes.forEach(session::setAttribute);
        }
        return new MongoSession(session, true);
    }
}
