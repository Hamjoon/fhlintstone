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
package org.fhlintstone.cli;

import jakarta.xml.bind.JAXBException;
import java.io.File;
import java.util.concurrent.Callable;
import javax.inject.Inject;
import javax.inject.Named;
import lombok.extern.slf4j.XSlf4j;
import org.fhlintstone.cli.config.GeneratorConfiguration;
import org.fhlintstone.cli.config.IConfigurationParser;
import org.fhlintstone.process.IProcessor;
import org.fhlintstone.process.ProcessException;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

/**
 * The <a href="https://picocli.info/#_subcommands">subcommands</a> to generate the Java code.
 */
@Named
@Command(
        name = "generate-code",
        description = "Generates the Java implementation as specified by the configuration file")
@XSlf4j
public class GenerateCodeCommand implements Callable<Integer> {

    private final IConfigurationParser configurationParser;

    private final IProcessor processor;

    @Parameters(index = "0", arity = "1", description = "the generator configuration file to use")
    private File configFile;

    /**
     * Constructor for dependency injection
     * @param configurationParser the {@link IConfigurationParser} to use
     * @param processor the {@link IProcessor} to use
     */
    @Inject
    public GenerateCodeCommand(IConfigurationParser configurationParser, IProcessor processor) {
        super();
        this.configurationParser = configurationParser;
        this.processor = processor;
    }

    @Override
    public Integer call() {
        Integer rc = 0;
        logger.entry();
        logger.info("Loading configuration from file {}", this.configFile.getName());
        GeneratorConfiguration configuration = null;
        try {
            configuration = this.configurationParser.parseGeneratorConfiguration(this.configFile);
        } catch (final JAXBException e) {
            logger.error("Unable to parse configuration file", e);
            rc = 1;
        }
        if (configuration != null) {
            try {
                logger.info("Starting generator...");
                this.processor.execute(configuration.toProcessorConfiguration());
                logger.info("Done.");
            } catch (final ProcessException e) {
                logger.error(e.getMessage(), e);
                rc = 2;
            }
        }
        return logger.exit(rc);
    }
}
