/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.config.api;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import java.util.Optional;
import org.slf4j.event.Level;

/**
 * The logging configuration section: a single default log level plus optional per-class overrides,
 * applied at runtime via {@code config.io.LoggingApplier} (see the architecture documentation for the
 * underlying mechanism).
 */
public interface ILoggingConfig extends ICommentable {

    /**
     * The valid field names for {@link ICommentable#getFieldComment(String)} on this interface.
     */
    ImmutableSet<String> FIELD_NAMES = ImmutableSet.of("defaultLevel", "classLevels");

    /**
     * The default log level, applied to any class without an explicit override in
     * {@link #getClassLevels()}.
     *
     * @return the default log level
     */
    Level getDefaultLevel();

    /**
     * Per-class log level overrides.
     *
     * @return an immutable map from fully-qualified class name to the log level to apply for that
     *     class, overriding {@link #getDefaultLevel()}
     */
    ImmutableMap<String, Level> getClassLevels();

    /**
     * A no-op logging configuration (default level {@link Level#INFO}, no per-class overrides, no
     * comments), used as the default value of {@code IConfiguration.getLoggingConfig()} when no
     * logging section is configured.
     */
    ILoggingConfig NONE = new ILoggingConfig() {
        @Override
        public Level getDefaultLevel() {
            return Level.INFO;
        }

        @Override
        public ImmutableMap<String, Level> getClassLevels() {
            return ImmutableMap.of();
        }

        @Override
        public Optional<String> getComment() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getFieldComment(String fieldName) {
            if (!FIELD_NAMES.contains(fieldName)) {
                throw new IllegalArgumentException("'%s' is not a field of ILoggingConfig".formatted(fieldName));
            }
            return Optional.empty();
        }
    };
}
