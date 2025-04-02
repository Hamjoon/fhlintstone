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
package org.fhlintstone.cli.config;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import java.io.File;
import javax.inject.Named;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

/**
 * Default implementation of {@link IConfigurationParser}.
 */
@Named
public class ConfigurationParser implements IConfigurationParser {

    final XLogger logger = XLoggerFactory.getXLogger(ConfigurationParser.class);

    @Override
    public GeneratorConfiguration parseGeneratorConfiguration(File inputFile) throws JAXBException {
        this.logger.entry(inputFile);
        final var context = JAXBContext.newInstance(GeneratorConfiguration.class);
        final var unmarshaller = context.createUnmarshaller();
        final var result = (GeneratorConfiguration) unmarshaller.unmarshal(inputFile);
        return this.logger.exit(result);
    }
}
