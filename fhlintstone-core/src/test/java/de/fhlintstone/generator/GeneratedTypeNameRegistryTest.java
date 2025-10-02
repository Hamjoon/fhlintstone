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
package de.fhlintstone.generator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import java.net.URI;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

class GeneratedTypeNameRegistryTest {

    GeneratedTypeNameRegistry registry;

    MockitoSession mockito;

    @BeforeEach
    void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
        this.registry = new GeneratedTypeNameRegistry();
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    @Test
    void test_NoConfiguration() {
        assertThat(this.registry.getEnumName(URI.create("http://some.uri/of/a/ValueSet")))
                .isEmpty();
        assertThat(this.registry.getClassName(URI.create("http://some.uri/of/a/StructureDefinition")))
                .isEmpty();
    }

    @Test
    void test_EmptyConfiguration() throws GeneratorException {
        final var processConfig = mock(ProcessConfiguration.class);
        when(processConfig.getDefaultNamespace()).thenReturn(Optional.empty());
        when(processConfig.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(processConfig.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        this.registry.setConfiguration(processConfig);

        assertThat(this.registry.getEnumName(URI.create("http://some.uri/of/a/ValueSet")))
                .isEmpty();
        assertThat(this.registry.getClassName(URI.create("http://some.uri/of/a/StructureDefinition")))
                .isEmpty();
    }

    @Test
    void test_MissingNamespaceForValueSet() {
        final var valueSetURI = mock(URI.class, "value set");
        final var valueSetConfig = mock(ValueSetEnumConfiguration.class);
        when(valueSetConfig.getValueSet()).thenReturn(valueSetURI);
        when(valueSetConfig.getEnumName()).thenReturn("TheEnumName");
        when(valueSetConfig.getTargetNamespace()).thenReturn(Optional.empty());

        final var processConfig = mock(ProcessConfiguration.class);
        when(processConfig.getDefaultNamespace()).thenReturn(Optional.empty());
        when(processConfig.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetConfig));
        when(processConfig.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());

        assertThatExceptionOfType(GeneratorException.class)
                .isThrownBy(() -> this.registry.setConfiguration(processConfig));
    }

    @Test
    void test_MissingNamespaceForClass() {
        final var structureDefinitionURI = mock(URI.class, "structure definition");
        final var structureDefinitionConfig = mock(StructureDefinitionClassConfiguration.class);
        when(structureDefinitionConfig.getStructureDefinition()).thenReturn(structureDefinitionURI);
        when(structureDefinitionConfig.getClassName()).thenReturn("TheClassName");
        when(structureDefinitionConfig.getTargetNamespace()).thenReturn(Optional.empty());
        when(structureDefinitionConfig.getNestedClasses()).thenReturn(ImmutableList.of());

        final var processConfig = mock(ProcessConfiguration.class);
        when(processConfig.getDefaultNamespace()).thenReturn(Optional.empty());
        when(processConfig.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(processConfig.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(structureDefinitionConfig));

        assertThatExceptionOfType(GeneratorException.class)
                .isThrownBy(() -> this.registry.setConfiguration(processConfig));
    }

    @Test
    void test_GetClassName_WithLocalNamespaceOnly() throws GeneratorException {
        final var structureDefinitionURI = mock(URI.class, "structure definition");
        final var structureDefinitionConfig = mock(StructureDefinitionClassConfiguration.class);
        when(structureDefinitionConfig.getStructureDefinition()).thenReturn(structureDefinitionURI);
        when(structureDefinitionConfig.getClassName()).thenReturn("TheClassName");
        when(structureDefinitionConfig.getTargetNamespace()).thenReturn(Optional.of("local"));
        when(structureDefinitionConfig.getNestedClasses()).thenReturn(ImmutableList.of());

        final var processConfig = mock(ProcessConfiguration.class);
        when(processConfig.getDefaultNamespace()).thenReturn(Optional.empty());
        when(processConfig.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(processConfig.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(structureDefinitionConfig));
        this.registry.setConfiguration(processConfig);

        final var className = this.registry.getClassName(structureDefinitionURI);
        assertThat(className).contains(ClassName.get("local", "TheClassName"));
    }

    @Test
    void test_GetClassName_WithInvalidName() {
        final var structureDefinitionURI = mock(URI.class, "structure definition");
        final var structureDefinitionConfig = mock(StructureDefinitionClassConfiguration.class);
        when(structureDefinitionConfig.getStructureDefinition()).thenReturn(structureDefinitionURI);
        when(structureDefinitionConfig.getClassName()).thenReturn("$0m2th1ng/sWr0n&");
        when(structureDefinitionConfig.getTargetNamespace()).thenReturn(Optional.of("local"));
        when(structureDefinitionConfig.getNestedClasses()).thenReturn(ImmutableList.of());

        final var processConfig = mock(ProcessConfiguration.class);
        when(processConfig.getDefaultNamespace()).thenReturn(Optional.empty());
        when(processConfig.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(processConfig.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(structureDefinitionConfig));

        assertThatExceptionOfType(GeneratorException.class)
                .isThrownBy(() -> this.registry.setConfiguration(processConfig));
    }

    @Test
    void test_GetClassName_WithDefaultNamespaceOnly() throws GeneratorException {
        final var structureDefinitionURI = mock(URI.class, "structure definition");
        final var structureDefinitionConfig = mock(StructureDefinitionClassConfiguration.class);
        when(structureDefinitionConfig.getStructureDefinition()).thenReturn(structureDefinitionURI);
        when(structureDefinitionConfig.getClassName()).thenReturn("TheClassName");
        when(structureDefinitionConfig.getTargetNamespace()).thenReturn(Optional.empty());
        when(structureDefinitionConfig.getNestedClasses()).thenReturn(ImmutableList.of());

        final var processConfig = mock(ProcessConfiguration.class);
        when(processConfig.getDefaultNamespace()).thenReturn(Optional.of("default"));
        when(processConfig.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(processConfig.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(structureDefinitionConfig));
        this.registry.setConfiguration(processConfig);

        final var className = this.registry.getClassName(structureDefinitionURI);
        assertThat(className).contains(ClassName.get("default", "TheClassName"));
    }

    @Test
    void test_GetClassName_WithDefaultAndLocalNamespace() throws GeneratorException {
        final var structureDefinitionURI = mock(URI.class, "structure definition");
        final var structureDefinitionConfig = mock(StructureDefinitionClassConfiguration.class);
        when(structureDefinitionConfig.getStructureDefinition()).thenReturn(structureDefinitionURI);
        when(structureDefinitionConfig.getClassName()).thenReturn("TheClassName");
        when(structureDefinitionConfig.getTargetNamespace()).thenReturn(Optional.of("local"));
        when(structureDefinitionConfig.getNestedClasses()).thenReturn(ImmutableList.of());

        final var processConfig = mock(ProcessConfiguration.class);
        when(processConfig.getDefaultNamespace()).thenReturn(Optional.of("default"));
        when(processConfig.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(processConfig.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(structureDefinitionConfig));
        this.registry.setConfiguration(processConfig);

        final var className = this.registry.getClassName(structureDefinitionURI);
        assertThat(className).contains(ClassName.get("local", "TheClassName"));
    }

    @Test
    void test_GetNestedClassName_ForExistingClass() throws GeneratorException {
        final var nestedClassConfig = mock(NestedClassConfiguration.class);
        when(nestedClassConfig.getElementId()).thenReturn("The.Element.id");
        when(nestedClassConfig.getClassName()).thenReturn("NestedClassName");

        final var structureDefinitionURI = mock(URI.class, "structure definition");
        final var structureDefinitionConfig = mock(StructureDefinitionClassConfiguration.class);
        when(structureDefinitionConfig.getStructureDefinition()).thenReturn(structureDefinitionURI);
        when(structureDefinitionConfig.getClassName()).thenReturn("TheClassName");
        when(structureDefinitionConfig.getTargetNamespace()).thenReturn(Optional.of("local"));
        when(structureDefinitionConfig.getNestedClasses()).thenReturn(ImmutableList.of(nestedClassConfig));

        final var processConfig = mock(ProcessConfiguration.class);
        when(processConfig.getDefaultNamespace()).thenReturn(Optional.empty());
        when(processConfig.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(processConfig.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(structureDefinitionConfig));
        this.registry.setConfiguration(processConfig);

        final var className = this.registry.getNestedClassName(structureDefinitionURI, "The.Element.id");
        assertThat(className).contains(ClassName.get("local", "TheClassName", "NestedClassName"));
    }

    @Test
    void test_GetNestedClassName_ForMissingClass() throws GeneratorException {
        final var structureDefinitionURI = mock(URI.class, "structure definition");
        final var structureDefinitionConfig = mock(StructureDefinitionClassConfiguration.class);
        when(structureDefinitionConfig.getStructureDefinition()).thenReturn(structureDefinitionURI);
        when(structureDefinitionConfig.getClassName()).thenReturn("TheClassName");
        when(structureDefinitionConfig.getTargetNamespace()).thenReturn(Optional.of("local"));
        when(structureDefinitionConfig.getNestedClasses()).thenReturn(ImmutableList.of());

        final var processConfig = mock(ProcessConfiguration.class);
        when(processConfig.getDefaultNamespace()).thenReturn(Optional.empty());
        when(processConfig.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(processConfig.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(structureDefinitionConfig));
        this.registry.setConfiguration(processConfig);

        final var className = this.registry.getNestedClassName(structureDefinitionURI, "The.Element.id");
        assertThat(className).isEmpty();
    }

    @Test
    void test_GetNestedClassName_WithInvalidName() {
        final var nestedClassConfig = mock(NestedClassConfiguration.class);
        when(nestedClassConfig.getElementId()).thenReturn("The.Element.id");
        when(nestedClassConfig.getClassName()).thenReturn("\"$0m2th1ng/sWr0n&\"");

        final var structureDefinitionURI = mock(URI.class, "structure definition");
        final var structureDefinitionConfig = mock(StructureDefinitionClassConfiguration.class);
        when(structureDefinitionConfig.getStructureDefinition()).thenReturn(structureDefinitionURI);
        when(structureDefinitionConfig.getClassName()).thenReturn("TheClassName");
        when(structureDefinitionConfig.getTargetNamespace()).thenReturn(Optional.of("local"));
        when(structureDefinitionConfig.getNestedClasses()).thenReturn(ImmutableList.of(nestedClassConfig));

        final var processConfig = mock(ProcessConfiguration.class);
        when(processConfig.getDefaultNamespace()).thenReturn(Optional.empty());
        when(processConfig.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(processConfig.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(structureDefinitionConfig));
        assertThatExceptionOfType(GeneratorException.class)
                .isThrownBy(() -> this.registry.setConfiguration(processConfig));
    }

    @Test
    void test_GetNestedSuperclassName_ForExistingClass() throws GeneratorException {
        final var nestedClassConfig = mock(NestedClassConfiguration.class);
        when(nestedClassConfig.getElementId()).thenReturn("The.Element.id");
        when(nestedClassConfig.getClassName()).thenReturn("NestedClassName");
        when(nestedClassConfig.getSuperClass()).thenReturn("foo.bar.SuperClass");

        final var structureDefinitionURI = mock(URI.class, "structure definition");
        final var structureDefinitionConfig = mock(StructureDefinitionClassConfiguration.class);
        when(structureDefinitionConfig.getStructureDefinition()).thenReturn(structureDefinitionURI);
        when(structureDefinitionConfig.getClassName()).thenReturn("TheClassName");
        when(structureDefinitionConfig.getTargetNamespace()).thenReturn(Optional.of("local"));
        when(structureDefinitionConfig.getNestedClasses()).thenReturn(ImmutableList.of(nestedClassConfig));

        final var processConfig = mock(ProcessConfiguration.class);
        when(processConfig.getDefaultNamespace()).thenReturn(Optional.empty());
        when(processConfig.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(processConfig.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(structureDefinitionConfig));
        this.registry.setConfiguration(processConfig);

        final var className = this.registry.getNestedSuperclassName(structureDefinitionURI, "The.Element.id");
        assertThat(className).contains(ClassName.get("foo.bar", "SuperClass"));
    }

    @Test
    void test_GetNestedSuperclassName_ForMissingClass() throws GeneratorException {
        final var structureDefinitionURI = mock(URI.class, "structure definition");
        final var structureDefinitionConfig = mock(StructureDefinitionClassConfiguration.class);
        when(structureDefinitionConfig.getStructureDefinition()).thenReturn(structureDefinitionURI);
        when(structureDefinitionConfig.getClassName()).thenReturn("TheClassName");
        when(structureDefinitionConfig.getTargetNamespace()).thenReturn(Optional.of("local"));
        when(structureDefinitionConfig.getNestedClasses()).thenReturn(ImmutableList.of());

        final var processConfig = mock(ProcessConfiguration.class);
        when(processConfig.getDefaultNamespace()).thenReturn(Optional.empty());
        when(processConfig.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(processConfig.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(structureDefinitionConfig));
        this.registry.setConfiguration(processConfig);

        final var className = this.registry.getNestedSuperclassName(structureDefinitionURI, "The.Element.id");
        assertThat(className).isEmpty();
    }

    @Test
    void test_GetNestedSuperclassName_WithParameterizedClass() throws GeneratorException {
        final var nestedClassConfig = mock(NestedClassConfiguration.class);
        when(nestedClassConfig.getElementId()).thenReturn("The.Element.id");
        when(nestedClassConfig.getClassName()).thenReturn("NestedClassName");
        when(nestedClassConfig.getSuperClass())
                .thenReturn(
                        "org.hl7.fhir.r4.model.Enumeration<org.hl7.fhir.r4.model.Enumerations.AdministrativeGender>");

        final var structureDefinitionURI = mock(URI.class, "structure definition");
        final var structureDefinitionConfig = mock(StructureDefinitionClassConfiguration.class);
        when(structureDefinitionConfig.getStructureDefinition()).thenReturn(structureDefinitionURI);
        when(structureDefinitionConfig.getClassName()).thenReturn("TheClassName");
        when(structureDefinitionConfig.getTargetNamespace()).thenReturn(Optional.of("local"));
        when(structureDefinitionConfig.getNestedClasses()).thenReturn(ImmutableList.of(nestedClassConfig));

        final var processConfig = mock(ProcessConfiguration.class);
        when(processConfig.getDefaultNamespace()).thenReturn(Optional.empty());
        when(processConfig.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(processConfig.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(structureDefinitionConfig));
        this.registry.setConfiguration(processConfig);

        final var className = this.registry.getNestedSuperclassName(structureDefinitionURI, "The.Element.id");
        assertThat(className).hasValueSatisfying(name -> assertThat(name)
                .hasToString(
                        "org.hl7.fhir.r4.model.Enumeration<org.hl7.fhir.r4.model.Enumerations.AdministrativeGender>"));
    }

    @Test
    void test_GetNestedSuperclassName_WithInvalidName() {
        final var nestedClassConfig = mock(NestedClassConfiguration.class);
        when(nestedClassConfig.getElementId()).thenReturn("The.Element.id");
        when(nestedClassConfig.getClassName()).thenReturn("NestedClassName");
        when(nestedClassConfig.getSuperClass()).thenReturn("\"$0m2th1ng/sWr0n&\"");

        final var structureDefinitionURI = mock(URI.class, "structure definition");
        final var structureDefinitionConfig = mock(StructureDefinitionClassConfiguration.class);
        when(structureDefinitionConfig.getStructureDefinition()).thenReturn(structureDefinitionURI);
        when(structureDefinitionConfig.getClassName()).thenReturn("TheClassName");
        when(structureDefinitionConfig.getTargetNamespace()).thenReturn(Optional.of("local"));
        when(structureDefinitionConfig.getNestedClasses()).thenReturn(ImmutableList.of(nestedClassConfig));

        final var processConfig = mock(ProcessConfiguration.class);
        when(processConfig.getDefaultNamespace()).thenReturn(Optional.empty());
        when(processConfig.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(processConfig.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(structureDefinitionConfig));
        assertThatExceptionOfType(GeneratorException.class)
                .isThrownBy(() -> this.registry.setConfiguration(processConfig));
    }

    @Test
    void test_GetEnumName_WithInvalidName() {
        final var valueSetURI = mock(URI.class, "structure definition");
        final var valueSetConfig = mock(ValueSetEnumConfiguration.class);
        when(valueSetConfig.getValueSet()).thenReturn(valueSetURI);
        when(valueSetConfig.getEnumName()).thenReturn("$0m2th1ng/sWr0n&");
        when(valueSetConfig.getTargetNamespace()).thenReturn(Optional.of("local"));

        final var processConfig = mock(ProcessConfiguration.class);
        when(processConfig.getDefaultNamespace()).thenReturn(Optional.empty());
        when(processConfig.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetConfig));
        when(processConfig.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());

        assertThatExceptionOfType(GeneratorException.class)
                .isThrownBy(() -> this.registry.setConfiguration(processConfig));
    }

    @Test
    void test_GetEnumName_WithLocalNamespaceOnly() throws GeneratorException {
        final var valueSetURI = mock(URI.class, "structure definition");
        final var valueSetConfig = mock(ValueSetEnumConfiguration.class);
        when(valueSetConfig.getValueSet()).thenReturn(valueSetURI);
        when(valueSetConfig.getEnumName()).thenReturn("TheEnumName");
        when(valueSetConfig.getTargetNamespace()).thenReturn(Optional.of("local"));

        final var processConfig = mock(ProcessConfiguration.class);
        when(processConfig.getDefaultNamespace()).thenReturn(Optional.empty());
        when(processConfig.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetConfig));
        when(processConfig.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        this.registry.setConfiguration(processConfig);

        final var className = this.registry.getEnumName(valueSetURI);
        assertThat(className).contains(ClassName.get("local", "TheEnumName"));
    }

    @Test
    void test_GetEnumName_WithDefaultNamespaceOnly() throws GeneratorException {
        final var valueSetURI = mock(URI.class, "structure definition");
        final var valueSetConfig = mock(ValueSetEnumConfiguration.class);
        when(valueSetConfig.getValueSet()).thenReturn(valueSetURI);
        when(valueSetConfig.getEnumName()).thenReturn("TheEnumName");
        when(valueSetConfig.getTargetNamespace()).thenReturn(Optional.empty());

        final var processConfig = mock(ProcessConfiguration.class);
        when(processConfig.getDefaultNamespace()).thenReturn(Optional.of("default"));
        when(processConfig.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetConfig));
        when(processConfig.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        this.registry.setConfiguration(processConfig);

        final var className = this.registry.getEnumName(valueSetURI);
        assertThat(className).contains(ClassName.get("default", "TheEnumName"));
    }

    @Test
    void test_GetEnumName_WithDefaultAndLocalNamespace() throws GeneratorException {
        final var valueSetURI = mock(URI.class, "structure definition");
        final var valueSetConfig = mock(ValueSetEnumConfiguration.class);
        when(valueSetConfig.getValueSet()).thenReturn(valueSetURI);
        when(valueSetConfig.getEnumName()).thenReturn("TheEnumName");
        when(valueSetConfig.getTargetNamespace()).thenReturn(Optional.of("local"));

        final var processConfig = mock(ProcessConfiguration.class);
        when(processConfig.getDefaultNamespace()).thenReturn(Optional.of("default"));
        when(processConfig.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetConfig));
        when(processConfig.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        this.registry.setConfiguration(processConfig);

        final var className = this.registry.getEnumName(valueSetURI);
        assertThat(className).contains(ClassName.get("local", "TheEnumName"));
    }
}
