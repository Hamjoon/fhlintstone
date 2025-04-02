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

import java.net.URI;

/**
 * This exception is thrown if the {@link IPackageRegistry} is queried for a resource URI that is supposed to be
 * unique, but multiple resources are found claiming that URI.
 */
public class AmbiguousResourceURIException extends Exception {

    private static final long serialVersionUID = 9152401533437377742L;

    private final URI uri;

    /**
     * Creates a new exception for the given URI.
     * @param uri the URI that has multiple ressources assigned to it
     */
    public AmbiguousResourceURIException(URI uri) {
        super(String.format("The URI %s is not unique within the loaded packages", uri));
        this.uri = uri;
    }

    /**
     * Returns the ambiguous URI.
     * @return the ambiguous URI
     */
    public URI getURI() {
        return this.uri;
    }

    // TODO #23 improve error handling: carry the list of conflicting source resources in this Exception

}
