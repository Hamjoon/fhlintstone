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
package de.fhlintstone.config.edit;

import de.fhlintstone.config.api.ILoggingConfig;
import org.slf4j.event.Level;

/**
 * The mutable view of the logging configuration section.
 */
public interface IMutableLoggingConfig extends ILoggingConfig, IMutableCommentable {

    /**
     * Sets the default log level, applied to any class without an explicit override in
     * {@link #getClassLevels()}.
     *
     * @param value the default log level
     */
    void setDefaultLevel(Level value);

    /**
     * Sets a per-class log level override.
     *
     * @param className the fully-qualified class name
     * @param value the log level to apply for that class
     */
    void setClassLevel(String className, Level value);

    /**
     * Removes a per-class log level override.
     *
     * @param className the fully-qualified class name
     */
    void clearClassLevel(String className);

    /**
     * Removes all per-class log level overrides.
     */
    void clearClassLevels();
}
