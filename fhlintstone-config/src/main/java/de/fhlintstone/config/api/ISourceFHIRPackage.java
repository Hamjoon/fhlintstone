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

import java.io.File;
import java.util.Optional;

/**
 * A single FHIR NPM package that source artifacts (StructureDefinitions, ValueSets) are read from.
 */
public interface ISourceFHIRPackage extends ICommentable {

    /**
     * The package archive file to load.
     *
     * @return the source file, or {@link Optional#empty()} if not set
     */
    Optional<File> getSourceFile();
}
