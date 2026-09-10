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

import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import de.fhlintstone.config.api.ISourceFHIRPackage;
import de.fhlintstone.config.edit.IMutableConfiguration;
import de.fhlintstone.config.edit.IMutableLoggingConfig;
import de.fhlintstone.config.io.ConfigurationValidationException;
import de.fhlintstone.config.io.IConfigurationRepository;
import de.fhlintstone.process.IProcessor;
import de.fhlintstone.process.ProcessException;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.slf4j.event.Level;
import org.yaml.snakeyaml.error.YAMLException;
import picocli.CommandLine;

@Tag("UnitTest")
class GenerateCodeCommandTest {

    private final IConfigurationRepository repository = Mockito.mock(IConfigurationRepository.class);
    private final IProcessor processor = Mockito.mock(IProcessor.class);

    private int execute(String... args) {
        final var command = new GenerateCodeCommand(this.repository, this.processor);
        return new CommandLine(command).execute(args);
    }

    @SuppressWarnings("unchecked")
    private static ArgumentCaptor<Map<String, String>> variablesCaptor() {
        return ArgumentCaptor.forClass(Map.class);
    }

    private IMutableConfiguration mockConfiguration() {
        final var configuration = Mockito.mock(IMutableConfiguration.class);
        Mockito.doReturn(ImmutableMap.<String, String>of()).when(configuration).getVariables();
        Mockito.doReturn(Optional.<String>empty()).when(configuration).getRawValue(Mockito.anyString());
        Mockito.doReturn(ImmutableList.of()).when(configuration).getMutablePackageSources();
        Mockito.doReturn(ImmutableList.of()).when(configuration).getMutableValueSets();
        Mockito.doReturn(ImmutableList.of()).when(configuration).getMutableStructureDefinitions();
        Mockito.doReturn(ImmutableList.of(Mockito.mock(ISourceFHIRPackage.class)))
                .when(configuration)
                .getPackageSources();
        Mockito.doReturn(ImmutableList.of()).when(configuration).getValueSets();
        Mockito.doReturn(ImmutableList.of()).when(configuration).getStructureDefinitions();
        final var loggingConfig = Mockito.mock(IMutableLoggingConfig.class);
        Mockito.doReturn(Level.INFO).when(loggingConfig).getDefaultLevel();
        Mockito.doReturn(ImmutableMap.<String, Level>of()).when(loggingConfig).getClassLevels();
        Mockito.doReturn(loggingConfig).when(configuration).getLoggingConfig();
        return configuration;
    }

    @Test
    void test_Call_WithValidConfiguration_InvokesProcessorAndReturnsZero() throws Exception {
        final var configuration = mockConfiguration();
        Mockito.doReturn(configuration).when(this.repository).load(Mockito.any(File.class), Mockito.anyMap());

        final var rc = execute("config.yaml");

        assertThat(rc).isZero();
        Mockito.verify(this.processor).execute(configuration);
    }

    @Test
    void test_Call_WithDefines_PassesThemAsTransientVariables() throws Exception {
        final var configuration = mockConfiguration();
        Mockito.doReturn(configuration).when(this.repository).load(Mockito.any(File.class), Mockito.anyMap());

        execute("config.yaml", "--define", "a=one", "--define", "b=two");

        final var captor = variablesCaptor();
        Mockito.verify(this.repository).load(Mockito.any(File.class), captor.capture());
        assertThat(captor.getValue()).containsEntry("a", "one").containsEntry("b", "two");
    }

    @Test
    void test_Call_WithPassEnv_PassesEnvironmentVariableThrough() throws Exception {
        final var configuration = mockConfiguration();
        Mockito.doReturn(configuration).when(this.repository).load(Mockito.any(File.class), Mockito.anyMap());
        final var existingEnvVar = System.getenv().keySet().stream().findFirst().orElseThrow();

        execute("config.yaml", "--pass-env", existingEnvVar);

        final var captor = variablesCaptor();
        Mockito.verify(this.repository).load(Mockito.any(File.class), captor.capture());
        assertThat(captor.getValue()).containsEntry(existingEnvVar, System.getenv(existingEnvVar));
    }

    @Test
    void test_Call_WithPassEnvOfUndefinedVariable_ReturnsOneAndNeverLoads() throws Exception {
        final var rc = execute("config.yaml", "--pass-env", "THIS_VARIABLE_SHOULD_NOT_BE_SET_12345");

        assertThat(rc).isEqualTo(1);
        Mockito.verifyNoInteractions(this.repository);
    }

    @Test
    void test_Call_WhenLoadThrowsConfigurationValidationException_ReturnsOne() throws Exception {
        Mockito.doThrow(new ConfigurationValidationException("bad config"))
                .when(this.repository)
                .load(Mockito.any(File.class), Mockito.anyMap());

        assertThat(execute("config.yaml")).isEqualTo(1);
        Mockito.verifyNoInteractions(this.processor);
    }

    @Test
    void test_Call_WhenLoadThrowsIOException_ReturnsOne() throws Exception {
        Mockito.doThrow(new IOException("file not found"))
                .when(this.repository)
                .load(Mockito.any(File.class), Mockito.anyMap());

        assertThat(execute("config.yaml")).isEqualTo(1);
    }

    @Test
    void test_Call_WhenLoadThrowsYamlException_ReturnsOne() throws Exception {
        Mockito.doThrow(new YAMLException("malformed"))
                .when(this.repository)
                .load(Mockito.any(File.class), Mockito.anyMap());

        assertThat(execute("config.yaml")).isEqualTo(1);
    }

    @Test
    void test_Call_WhenProcessorThrowsProcessException_ReturnsTwo() throws Exception {
        final var configuration = mockConfiguration();
        Mockito.doReturn(configuration).when(this.repository).load(Mockito.any(File.class), Mockito.anyMap());
        Mockito.doThrow(new ProcessException("generation failed"))
                .when(this.processor)
                .execute(configuration);

        assertThat(execute("config.yaml")).isEqualTo(2);
    }
}
