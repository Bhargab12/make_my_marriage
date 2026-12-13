package com.makemymarriage.security;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;

import org.springframework.session.MapSession;
import org.springframework.session.Session;

/**
 * A session plus whether it is already stored. {@link MapSession} is final, so
 * this wraps one. The store inserts new sessions but only updates stored ones,
 * so a request that ends after sign-out cannot bring the deleted session back.
 */
final class MongoSession implements Session {

    private MapSession delegate;
    private boolean stored;

    MongoSession(MapSession delegate, boolean stored) {
        this.delegate = delegate;
        this.stored = stored;
    }

    boolean isStored() {
        return stored;
    }

    /** The id the session had when it was loaded or created; differs from getId() after sign-in. */
    String getOriginalId() {
        return delegate.getOriginalId();
    }

    /** Called after a save: the session is now stored under its current id. */
    void markStored() {
        delegate = new MapSession(delegate);
        stored = true;
    }

    @Override
    public String getId() {
        return delegate.getId();
    }

    @Override
    public String changeSessionId() {
        return delegate.changeSessionId();
    }

    @Override
    public <T> T getAttribute(String name) {
        return delegate.getAttribute(name);
    }

    @Override
    public Set<String> getAttributeNames() {
        return delegate.getAttributeNames();
    }

    @Override
    public void setAttribute(String name, Object value) {
        delegate.setAttribute(name, value);
    }

    @Override
    public void removeAttribute(String name) {
        delegate.removeAttribute(name);
    }

    @Override
    public Instant getCreationTime() {
        return delegate.getCreationTime();
    }

    @Override
    public void setLastAccessedTime(Instant lastAccessedTime) {
        delegate.setLastAccessedTime(lastAccessedTime);
    }

    @Override
    public Instant getLastAccessedTime() {
        return delegate.getLastAccessedTime();
    }

    @Override
    public void setMaxInactiveInterval(Duration interval) {
        delegate.setMaxInactiveInterval(interval);
    }

    @Override
    public Duration getMaxInactiveInterval() {
        return delegate.getMaxInactiveInterval();
    }

    @Override
    public boolean isExpired() {
        return delegate.isExpired();
    }
}
