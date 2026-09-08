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
package de.fhlintstone.maven.plugin;

import lombok.Data;
import org.apache.maven.plugins.annotations.Parameter;

/**
 * A single substitution variable to supply to the configuration file, in one of two forms: a direct
 * {@code key}/{@code value} pair, or a {@code passthrough} of a named Maven expression (e.g. {@code
 * project.basedir}), read from the current build and passed through under that same name as the key.
 * Exactly one of the two forms must be used per entry.
 */
@Data
public class Variable {

    /**
     * The variable name, when using the direct key/value form. Must not be set together with {@link
     * #passthrough}.
     */
    @Parameter(name = "key")
    private String key;

    /**
     * The variable value, when using the direct key/value form. Must not be set together with {@link
     * #passthrough}.
     */
    @Parameter(name = "value")
    private String value;

    /**
     * The name of a Maven expression (e.g. {@code project.basedir}) to resolve and pass through as a
     * variable of the same name. Must not be set together with {@link #key}/{@link #value}.
     */
    @Parameter(name = "passthrough")
    private String passthrough;
}
