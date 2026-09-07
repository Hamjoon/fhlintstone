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
package de.fhlintstone.config.io;

import de.fhlintstone.config.api.ILoggingConfig;
import java.util.Locale;
import org.slf4j.event.Level;

/**
 * Applies an {@link ILoggingConfig} at runtime, by setting the {@code slf4j-simple} system
 * properties it reads its log levels from. This has no dependency on a concrete SLF4J binding being
 * present; it is a no-op unless {@code slf4j-simple} is actually on the classpath.
 */
public final class LoggingApplier {

    private static final String DEFAULT_LEVEL_PROPERTY = "org.slf4j.simpleLogger.defaultLogLevel";
    private static final String CLASS_LEVEL_PROPERTY_PREFIX = "org.slf4j.simpleLogger.log.";

    private LoggingApplier() {}

    /**
     * Sets the {@code slf4j-simple} default and per-class log level system properties from {@code
     * config}. Call this once, immediately after loading the configuration and before any other
     * fhlintstone logging occurs.
     *
     * @param config the logging configuration to apply
     */
    public static void apply(ILoggingConfig config) {
        System.setProperty(DEFAULT_LEVEL_PROPERTY, format(config.getDefaultLevel()));
        config.getClassLevels()
                .forEach((className, level) ->
                        System.setProperty(CLASS_LEVEL_PROPERTY_PREFIX + className, format(level)));
    }

    private static String format(Level level) {
        return level.name().toLowerCase(Locale.ROOT);
    }
}
