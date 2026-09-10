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
package de.fhlintstone.cli;

import de.fhlintstone.config.io.ConfigurationReadinessValidator;
import de.fhlintstone.config.io.ConfigurationValidationException;
import de.fhlintstone.config.io.IConfigurationRepository;
import de.fhlintstone.config.io.LoggingApplier;
import de.fhlintstone.process.IProcessor;
import de.fhlintstone.process.ProcessException;
import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import javax.inject.Inject;
import javax.inject.Named;
import lombok.extern.slf4j.XSlf4j;
import org.yaml.snakeyaml.error.YAMLException;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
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

    private final IConfigurationRepository configurationRepository;

    private final IProcessor processor;

    @Parameters(index = "0", arity = "1", description = "the generator configuration file to use")
    private File configFile;

    @Option(names = "--define", description = "defines a substitution variable as key=value, may be repeated")
    private Map<String, String> defines = new LinkedHashMap<>();

    @Option(
            names = "--pass-env",
            description =
                    "passes through the named environment variable as a substitution variable of the same name, may be repeated")
    private List<String> passEnv = List.of();

    /**
     * Constructor for dependency injection
     * @param configurationRepository the {@link IConfigurationRepository} to use
     * @param processor the {@link IProcessor} to use
     */
    @Inject
    public GenerateCodeCommand(IConfigurationRepository configurationRepository, IProcessor processor) {
        super();
        this.configurationRepository = configurationRepository;
        this.processor = processor;
    }

    @Override
    public Integer call() {
        logger.entry();
        int rc;
        try {
            final var variables = collectTransientVariables();
            logger.info("Loading configuration from file {}", this.configFile.getName());
            final var configuration = this.configurationRepository.load(this.configFile, variables);
            LoggingApplier.apply(configuration.getLoggingConfig());
            ConfigurationReadinessValidator.validate(configuration);
            logger.info("Starting generator...");
            this.processor.execute(configuration);
            logger.info("Done.");
            rc = 0;
        } catch (final IllegalStateException | ConfigurationValidationException | YAMLException | IOException e) {
            logger.error("Unable to load configuration file", e);
            rc = 1;
        } catch (final ProcessException e) {
            logger.error(e.getMessage(), e);
            rc = 2;
        }
        return logger.exit(rc);
    }

    private Map<String, String> collectTransientVariables() {
        final var variables = new LinkedHashMap<>(this.defines);
        for (final var name : this.passEnv) {
            final var value = System.getenv(name);
            if (value == null) {
                throw new IllegalStateException("--pass-env %s: no such environment variable is set.".formatted(name));
            }
            variables.put(name, value);
        }
        return variables;
    }
}
