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
package de.fhlintstone.process.config;

import com.google.common.collect.ImmutableSet;
import de.fhlintstone.config.api.ISourceFHIRPackage;
import java.io.File;
import java.util.Optional;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * The configuration of a package source (currently always a file, but might be
 * extended to cover e.g. package downloads in the future).
 */
@EqualsAndHashCode
@Builder(setterPrefix = "with")
public final class PackageSourceConfiguration implements ISourceFHIRPackage {

    private static final ImmutableSet<String> FIELD_NAMES = ImmutableSet.of("sourceFile");

    /**
     * The package source file, if any.
     */
    @Getter
    @Builder.Default
    private final Optional<File> sourceFile = Optional.empty();

    @Override
    public Optional<String> getComment() {
        return Optional.empty();
    }

    @Override
    public Optional<String> getFieldComment(String fieldName) {
        if (!FIELD_NAMES.contains(fieldName)) {
            throw new IllegalArgumentException("'%s' is not a field of ISourceFHIRPackage".formatted(fieldName));
        }
        return Optional.empty();
    }
}
