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
package org.fhlintstone.accessors.implementations;

import com.palantir.javapoet.TypeName;
import java.net.URI;
import java.util.Optional;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * Default implementation of {@link IMappedType}
 */
@EqualsAndHashCode
@Builder(setterPrefix = "with")
public class MappedType implements IMappedType {

    @Getter
    @Builder.Default
    private final Optional<String> profile = Optional.empty();

    @Getter
    @Builder.Default
    private final Optional<URI> profileURI = Optional.empty();

    @Getter
    @Builder.Default
    private final Optional<String> typeCode = Optional.empty();

    @Getter
    @Builder.Default
    private final Optional<URI> typeCodeURI = Optional.empty();

    @Getter
    @Builder.Default
    private final Optional<TypeName> preferredType = Optional.empty();

    @Getter
    @Builder.Default
    private final Optional<TypeName> frameworkType = Optional.empty();

    @Override
    public Optional<TypeName> getType() {
        return this.preferredType.isPresent() ? this.preferredType : this.frameworkType;
    }
}
