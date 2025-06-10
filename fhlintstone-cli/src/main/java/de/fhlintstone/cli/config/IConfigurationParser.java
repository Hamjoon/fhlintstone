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
package de.fhlintstone.cli.config;

import jakarta.xml.bind.JAXBException;
import java.io.File;

/**
 * A parser that reads a configuration file and returns the unmarshalled representation.
 */
public interface IConfigurationParser {

    /**
     * Reads a configuration file and returns the unmarshalled representation.
     * @param inputFile the configuration file to read
     * @return the contents of the configuration
     * @throws JAXBException if any unexpected errors occur while parsing the configuration
     */
    GeneratorConfiguration parseGeneratorConfiguration(File inputFile) throws JAXBException;
}
