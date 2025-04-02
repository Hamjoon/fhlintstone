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
package org.fhlintstone.packages;

/**
 * This exception signals that a FHIR package file could not be processed by the package registry.
 */
public class PackageFileException extends Exception {

    private static final long serialVersionUID = 5097257248721269106L;

    /**
     * Constructs a new exception with the specified detail message and
     * cause.
     * @param message the detail message
     * @param cause the cause
     */
    public PackageFileException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs a new exception with the specified detail message.
     * @param message the detail message
     */
    public PackageFileException(String message) {
        super(message);
    }
}
