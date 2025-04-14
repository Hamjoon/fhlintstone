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
package org.fhlintstone.demo;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Optional;
import lombok.extern.slf4j.XSlf4j;
import org.hl7.fhir.utilities.npm.NpmPackage;

/**
 * Auxiliary class to load demo resources contained in the NPM package generated for this
 * project. This class does not contain any code that is necessary to use Fhlintstone and
 * can safely be ignored.
 */
@XSlf4j
public class ResourceLoader {

    private static final String DEMO_PACKAGE_FILE = "target/maven-shared-archive-resources/demo-data.tgz";

    private ResourceLoader() {
        // do not instantiate
    }

    /**
     * Reads the contents of a resource file from the NPM package file.
     * @param fileName the name of the file to read
     * @return the contents of the file, if it could be read
     */
    public static Optional<String> readResource(String fileName) {
        try (var fileInputStream = new FileInputStream(DEMO_PACKAGE_FILE)) {
            // prepare access to contents and check folder structure
            final var npmPackage = NpmPackage.fromPackage(fileInputStream);
            final var inputStream = npmPackage.loadResource(fileName);
            final var resourceContents = new String(inputStream.readAllBytes());
            return Optional.of(resourceContents);
        } catch (final IOException e) {
            logger.error("Unable to load pre-generated demo resource", e);
        }
        return Optional.empty();
    }
}
