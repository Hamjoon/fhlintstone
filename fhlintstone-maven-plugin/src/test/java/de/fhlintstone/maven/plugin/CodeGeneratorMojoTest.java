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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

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
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import org.apache.maven.plugin.MojoExecutionException;
import org.codehaus.plexus.component.configurator.expression.ExpressionEvaluationException;
import org.codehaus.plexus.component.configurator.expression.ExpressionEvaluator;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.slf4j.event.Level;
import org.yaml.snakeyaml.error.YAMLException;

@Tag("UnitTest")
class CodeGeneratorMojoTest {

    private static void setField(CodeGeneratorMojo mojo, String name, Object value) throws Exception {
        final Field field = CodeGeneratorMojo.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(mojo, value);
    }

    private static IMutableConfiguration mockConfiguration() {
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

    private static Variable keyValue(String key, String value) {
        final var variable = new Variable();
        variable.setKey(key);
        variable.setValue(value);
        return variable;
    }

    private static Variable passthrough(String expression) {
        final var variable = new Variable();
        variable.setPassthrough(expression);
        return variable;
    }

    @SuppressWarnings("unchecked")
    private static Supplier<ExpressionEvaluator> failingSupplier() {
        return (Supplier<ExpressionEvaluator>) Mockito.mock(Supplier.class);
    }

    @Test
    void test_CollectTransientVariables_WithKeyValue_ReturnsIt() throws Exception {
        final var result =
                CodeGeneratorMojo.collectTransientVariables(List.of(keyValue("myKey", "myValue")), failingSupplier());
        assertThat(result).containsExactly(Map.entry("myKey", "myValue"));
    }

    @Test
    void test_CollectTransientVariables_WithPassthrough_ResolvesViaEvaluator() throws Exception {
        final var expressionEvaluator = Mockito.mock(ExpressionEvaluator.class);
        Mockito.doReturn("/home/build").when(expressionEvaluator).evaluate("${project.basedir}");

        final var result = CodeGeneratorMojo.collectTransientVariables(
                List.of(passthrough("project.basedir")), () -> expressionEvaluator);

        assertThat(result).containsExactly(Map.entry("project.basedir", "/home/build"));
    }

    @Test
    void test_CollectTransientVariables_WithMultipleVariables_PreservesOrder() throws Exception {
        final var expressionEvaluator = Mockito.mock(ExpressionEvaluator.class);
        Mockito.doReturn("/home/build").when(expressionEvaluator).evaluate("${project.basedir}");

        final var result = CodeGeneratorMojo.collectTransientVariables(
                List.of(keyValue("a", "one"), passthrough("project.basedir"), keyValue("b", "two")),
                () -> expressionEvaluator);

        assertThat(result)
                .containsExactly(
                        Map.entry("a", "one"), Map.entry("project.basedir", "/home/build"), Map.entry("b", "two"));
    }

    @Test
    void test_CollectTransientVariables_WithNeitherKeyValueNorPassthrough_ThrowsWithoutEvaluator() {
        final var supplier = failingSupplier();
        assertThatExceptionOfType(MojoExecutionException.class)
                .isThrownBy(() -> CodeGeneratorMojo.collectTransientVariables(List.of(keyValue(null, null)), supplier));
        Mockito.verifyNoInteractions(supplier);
    }

    @Test
    void test_CollectTransientVariables_WithBothKeyValueAndPassthrough_ThrowsWithoutEvaluator() {
        final var supplier = failingSupplier();
        final var variable = keyValue("myKey", "myValue");
        variable.setPassthrough("project.basedir");
        assertThatExceptionOfType(MojoExecutionException.class)
                .isThrownBy(() -> CodeGeneratorMojo.collectTransientVariables(List.of(variable), supplier));
        Mockito.verifyNoInteractions(supplier);
    }

    @Test
    void test_CollectTransientVariables_WithOnlyKey_ThrowsWithoutEvaluator() {
        final var supplier = failingSupplier();
        assertThatExceptionOfType(MojoExecutionException.class)
                .isThrownBy(
                        () -> CodeGeneratorMojo.collectTransientVariables(List.of(keyValue("myKey", null)), supplier));
        Mockito.verifyNoInteractions(supplier);
    }

    @Test
    void test_CollectTransientVariables_WithOnlyValue_ThrowsWithoutEvaluator() {
        final var supplier = failingSupplier();
        assertThatExceptionOfType(MojoExecutionException.class)
                .isThrownBy(() ->
                        CodeGeneratorMojo.collectTransientVariables(List.of(keyValue(null, "myValue")), supplier));
        Mockito.verifyNoInteractions(supplier);
    }

    @Test
    void test_CollectTransientVariables_WhenEvaluatorThrows_WrapsInMojoExecutionException() throws Exception {
        final var expressionEvaluator = Mockito.mock(ExpressionEvaluator.class);
        Mockito.doThrow(new ExpressionEvaluationException("bad expression"))
                .when(expressionEvaluator)
                .evaluate("${bogus}");

        assertThatExceptionOfType(MojoExecutionException.class)
                .isThrownBy(() -> CodeGeneratorMojo.collectTransientVariables(
                        List.of(passthrough("bogus")), () -> expressionEvaluator));
    }

    @Test
    void test_CollectTransientVariables_WhenEvaluatorReturnsNull_Throws() throws Exception {
        final var expressionEvaluator = Mockito.mock(ExpressionEvaluator.class);
        Mockito.doReturn(null).when(expressionEvaluator).evaluate("${unresolvable}");

        assertThatExceptionOfType(MojoExecutionException.class)
                .isThrownBy(() -> CodeGeneratorMojo.collectTransientVariables(
                        List.of(passthrough("unresolvable")), () -> expressionEvaluator));
    }

    @Test
    void test_Execute_WithValidConfiguration_InvokesProcessor() throws Exception {
        final var repository = Mockito.mock(IConfigurationRepository.class);
        final var processor = Mockito.mock(IProcessor.class);
        final var configuration = mockConfiguration();
        Mockito.doReturn(configuration).when(repository).load(Mockito.any(File.class), Mockito.anyMap());

        final var mojo = new CodeGeneratorMojo(repository, processor);
        setField(mojo, "configFile", new File("config.yaml"));

        mojo.execute();

        Mockito.verify(processor).execute(configuration);
    }

    @Test
    void test_Execute_WhenProcessorThrowsProcessException_ThrowsMojoExecutionException() throws Exception {
        final var repository = Mockito.mock(IConfigurationRepository.class);
        final var processor = Mockito.mock(IProcessor.class);
        final var configuration = mockConfiguration();
        Mockito.doReturn(configuration).when(repository).load(Mockito.any(File.class), Mockito.anyMap());
        Mockito.doThrow(new ProcessException("generation failed"))
                .when(processor)
                .execute(configuration);

        final var mojo = new CodeGeneratorMojo(repository, processor);
        setField(mojo, "configFile", new File("config.yaml"));

        assertThatExceptionOfType(MojoExecutionException.class).isThrownBy(mojo::execute);
    }

    @Test
    void test_LoadConfiguration_WhenLoadThrowsConfigurationValidationException_ThrowsMojoExecutionException()
            throws Exception {
        final var repository = Mockito.mock(IConfigurationRepository.class);
        Mockito.doThrow(new ConfigurationValidationException("bad config"))
                .when(repository)
                .load(Mockito.any(File.class), Mockito.anyMap());

        final var mojo = new CodeGeneratorMojo(repository, Mockito.mock(IProcessor.class));
        setField(mojo, "configFile", new File("config.yaml"));

        assertThatExceptionOfType(MojoExecutionException.class).isThrownBy(mojo::loadConfiguration);
    }

    @Test
    void test_LoadConfiguration_WhenLoadThrowsIOException_ThrowsMojoExecutionException() throws Exception {
        final var repository = Mockito.mock(IConfigurationRepository.class);
        Mockito.doThrow(new IOException("file not found"))
                .when(repository)
                .load(Mockito.any(File.class), Mockito.anyMap());

        final var mojo = new CodeGeneratorMojo(repository, Mockito.mock(IProcessor.class));
        setField(mojo, "configFile", new File("config.yaml"));

        assertThatExceptionOfType(MojoExecutionException.class).isThrownBy(mojo::loadConfiguration);
    }

    @Test
    void test_LoadConfiguration_WhenLoadThrowsYamlException_ThrowsMojoExecutionException() throws Exception {
        final var repository = Mockito.mock(IConfigurationRepository.class);
        Mockito.doThrow(new YAMLException("malformed"))
                .when(repository)
                .load(Mockito.any(File.class), Mockito.anyMap());

        final var mojo = new CodeGeneratorMojo(repository, Mockito.mock(IProcessor.class));
        setField(mojo, "configFile", new File("config.yaml"));

        assertThatExceptionOfType(MojoExecutionException.class).isThrownBy(mojo::loadConfiguration);
    }

    @Test
    void test_LoadConfiguration_WithUnresolvedVariable_ThrowsMojoExecutionException() throws Exception {
        final var repository = Mockito.mock(IConfigurationRepository.class);
        final var configuration = mockConfiguration();
        Mockito.doReturn(Optional.of("${undefined}")).when(configuration).getRawValue("outputPath");
        Mockito.doReturn(configuration).when(repository).load(Mockito.any(File.class), Mockito.anyMap());

        final var mojo = new CodeGeneratorMojo(repository, Mockito.mock(IProcessor.class));
        setField(mojo, "configFile", new File("config.yaml"));

        assertThatExceptionOfType(MojoExecutionException.class).isThrownBy(mojo::loadConfiguration);
    }
}
