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
package de.fhlintstone.maven.plugin;

import de.fhlintstone.config.edit.IMutableConfiguration;
import de.fhlintstone.config.io.ConfigurationReadinessValidator;
import de.fhlintstone.config.io.ConfigurationValidationException;
import de.fhlintstone.config.io.IConfigurationRepository;
import de.fhlintstone.config.io.LoggingApplier;
import de.fhlintstone.process.IProcessor;
import de.fhlintstone.process.ProcessException;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import javax.inject.Inject;
import lombok.extern.slf4j.XSlf4j;
import org.apache.maven.execution.MavenSession;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecution;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.PluginParameterExpressionEvaluator;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.codehaus.plexus.component.configurator.expression.ExpressionEvaluationException;
import org.codehaus.plexus.component.configurator.expression.ExpressionEvaluator;
import org.yaml.snakeyaml.error.YAMLException;

/**
 * Goal to generate the source code according to the configuration.
 */
@Mojo(name = "generate-code", defaultPhase = LifecyclePhase.GENERATE_SOURCES)
@XSlf4j
public class CodeGeneratorMojo extends AbstractMojo {

    private final IConfigurationRepository configurationRepository;

    private final IProcessor processor;

    /**
     * The YAML configuration file to use.
     */
    @Parameter(name = "configFile", defaultValue = "${project.basedir}/fhlintstone-config.yaml", required = true)
    private File configFile;

    /**
     * Substitution variables to supply to the configuration file, in addition to those persisted in
     * its own {@code variables:} section.
     */
    @Parameter(name = "variables")
    private List<Variable> variables = new ArrayList<>();

    @Parameter(defaultValue = "${session}", readonly = true)
    private MavenSession session;

    @Parameter(defaultValue = "${mojoExecution}", readonly = true)
    private MojoExecution mojoExecution;

    /**
     * Constructor for dependency injection.
     *
     * @param configurationRepository the {@link IConfigurationRepository} to use
     * @param processor the {@link IProcessor} to use
     */
    @Inject
    public CodeGeneratorMojo(IConfigurationRepository configurationRepository, IProcessor processor) {
        super();
        this.configurationRepository = configurationRepository;
        this.processor = processor;
    }

    @Override
    public void execute() throws MojoExecutionException {
        logger.entry();
        final var configuration = loadConfiguration();
        try {
            this.processor.execute(configuration);
        } catch (final ProcessException e) {
            throw new MojoExecutionException(e.getMessage(), e);
        }
        logger.exit();
    }

    /**
     * Loads the configuration file, applies its logging section, and runs the pre-flight variable
     * resolution check. Separated from {@link #execute()} so tests can inspect the loaded
     * configuration without running the actual code generation.
     *
     * @return the loaded, fully resolvable configuration
     * @throws MojoExecutionException if the configuration cannot be loaded, or if it references an
     *     undefined substitution variable
     */
    IMutableConfiguration loadConfiguration() throws MojoExecutionException {
        logger.entry();
        final var transientVariables = collectTransientVariables(
                this.variables, () -> new PluginParameterExpressionEvaluator(this.session, this.mojoExecution));
        final IMutableConfiguration configuration;
        try {
            configuration = this.configurationRepository.load(this.configFile, transientVariables);
        } catch (final ConfigurationValidationException | IOException | YAMLException e) {
            throw new MojoExecutionException("Unable to load configuration file %s.".formatted(this.configFile), e);
        }
        LoggingApplier.apply(configuration.getLoggingConfig());
        try {
            ConfigurationReadinessValidator.validate(configuration);
        } catch (final ConfigurationValidationException e) {
            throw new MojoExecutionException("Unable to load configuration file %s.".formatted(this.configFile), e);
        }
        return logger.exit(configuration);
    }

    /**
     * Builds the effective transient variable map from {@code variables}, resolving {@code
     * passthrough} entries via {@code expressionEvaluatorSupplier} on demand. The supplier is only
     * invoked once an entry actually needs it (i.e. after its own validation has passed), so that a
     * {@code variables} list with no {@code passthrough} entries never requires a working {@link
     * ExpressionEvaluator} (or the Maven session it depends on) at all -- important for unit testing
     * this method in isolation.
     *
     * @param variables the configured variables to resolve
     * @param expressionEvaluatorSupplier supplies the evaluator used to resolve {@code passthrough}
     *     expressions, invoked at most once
     * @return the effective transient variable map, in configured order
     * @throws MojoExecutionException if a variable is misconfigured, or a passthrough expression
     *     cannot be resolved
     */
    static Map<String, String> collectTransientVariables(
            List<Variable> variables, Supplier<ExpressionEvaluator> expressionEvaluatorSupplier)
            throws MojoExecutionException {
        final var result = new LinkedHashMap<String, String>();
        for (final var variable : variables) {
            if (variable.getPassthrough() != null) {
                if (variable.getKey() != null || variable.getValue() != null) {
                    throw new MojoExecutionException(
                            "A <variable> with <passthrough> must not also set <key>/<value>.");
                }
                result.put(
                        variable.getPassthrough(),
                        resolvePassthrough(variable.getPassthrough(), expressionEvaluatorSupplier.get()));
            } else {
                if (variable.getKey() == null || variable.getValue() == null) {
                    throw new MojoExecutionException(
                            "A <variable> without <passthrough> must set both <key> and <value>.");
                }
                result.put(variable.getKey(), variable.getValue());
            }
        }
        return result;
    }

    private static String resolvePassthrough(String expression, ExpressionEvaluator expressionEvaluator)
            throws MojoExecutionException {
        final Object value;
        try {
            value = expressionEvaluator.evaluate("${%s}".formatted(expression));
        } catch (final ExpressionEvaluationException e) {
            throw new MojoExecutionException("Unable to resolve passthrough expression '%s'.".formatted(expression), e);
        }
        if (value == null) {
            throw new MojoExecutionException(
                    "Passthrough expression '%s' could not be resolved to a value.".formatted(expression));
        }
        return value.toString();
    }
}
