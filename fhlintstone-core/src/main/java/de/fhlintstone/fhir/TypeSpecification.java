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
package de.fhlintstone.fhir;

import com.google.common.collect.ImmutableList;
import java.net.URI;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.Singular;
import lombok.extern.slf4j.XSlf4j;

/**
 * Default implementation of {@link ITypeSpecification}
 */
@EqualsAndHashCode
@Builder(setterPrefix = "with")
@XSlf4j
public final class TypeSpecification implements ITypeSpecification {

    @Getter
    @NonNull
    private final String typeCode;

    @Getter
    @NonNull
    private final URI typeCodeURI;

    @Getter
    @Singular(value = "profile")
    private final ImmutableList<String> profiles;

    @Getter
    @Singular(value = "profileURI")
    private final ImmutableList<URI> profileURIs;

    @Getter
    @Singular(value = "targetProfile")
    private final ImmutableList<String> targetProfiles;

    @Getter
    @Singular(value = "targetProfileURI")
    private final ImmutableList<URI> targetProfileURIs;

    @Override
    public boolean hasProfiles() {
        return (!this.profiles.isEmpty() || !this.profileURIs.isEmpty());
    }

    @Override
    public boolean hasTargetProfiles() {
        return (!this.targetProfiles.isEmpty() || !this.targetProfileURIs.isEmpty());
    }
}
