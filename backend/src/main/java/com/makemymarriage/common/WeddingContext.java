package com.makemymarriage.common;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Component;

import com.makemymarriage.wedding.WeddingService;

/**
 * Says which wedding the current request acts on. Every request uses the real
 * wedding for now; the demo phase points /api/demo/... requests at the demo wedding.
 */
@Component
public class WeddingContext {

    private final WeddingService weddings;

    public WeddingContext(WeddingService weddings) {
        this.weddings = weddings;
    }

    public ObjectId currentWeddingId() {
        return weddings.realWeddingId();
    }
}
