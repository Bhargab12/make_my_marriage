package com.makemymarriage.common;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

/** Fills createdAt and updatedAt on documents (@CreatedDate, @LastModifiedDate). */
@Configuration
@EnableMongoAuditing
public class MongoConfig {
}
