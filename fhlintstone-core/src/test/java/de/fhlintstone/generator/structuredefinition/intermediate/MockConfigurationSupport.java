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
package de.fhlintstone.generator.structuredefinition.intermediate;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.config.api.IConfiguration;
import de.fhlintstone.config.api.INestedClassRule;
import de.fhlintstone.config.api.IStructureDefinitionRule;
import de.fhlintstone.config.api.StructureClassInstantiation;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.mockito.Mockito;

/**
 * Fluent builders producing Mockito mocks for the {@code config.api} interfaces, shared by
 * {@link TypeInformationBuilderIT} and {@link TypeInformationConverterIT}.
 */
final class MockConfigurationSupport {

    private MockConfigurationSupport() {}

    /**
     * Fluent builder producing an {@link IConfiguration} mock. Uses {@link Mockito#CALLS_REAL_METHODS}
     * so that default methods (e.g. {@code getStructureDefinition(URI)}) are derived from the stubbed
     * values instead of also needing to be stubbed individually.
     */
    static final class TestConfiguration {
        static Builder builder() {
            return new Builder();
        }

        static final class Builder {
            private FhirVersionEnum fhirVersion;
            private Optional<String> defaultNamespace = Optional.empty();
            private final List<IStructureDefinitionRule> structureDefinitions = new ArrayList<>();

            Builder withFhirVersion(FhirVersionEnum value) {
                this.fhirVersion = value;
                return this;
            }

            Builder withDefaultNamespace(Optional<String> value) {
                this.defaultNamespace = value;
                return this;
            }

            Builder withStructureDefinitionClasses(List<? extends IStructureDefinitionRule> values) {
                this.structureDefinitions.addAll(values);
                return this;
            }

            IConfiguration build() {
                final var configuration = mock(IConfiguration.class, Mockito.CALLS_REAL_METHODS);
                when(configuration.getFhirVersion()).thenReturn(this.fhirVersion);
                when(configuration.getDefaultNamespace()).thenReturn(this.defaultNamespace);
                when(configuration.getStructureDefinitions())
                        .thenReturn(ImmutableList.copyOf(this.structureDefinitions));
                return configuration;
            }
        }
    }

    /**
     * Fluent builder producing an {@link IStructureDefinitionRule} mock. Uses
     * {@link Mockito#CALLS_REAL_METHODS} so that default methods (e.g. {@code isAbstract()}) are
     * derived from the stubbed values instead of also needing to be stubbed individually.
     */
    static final class TestStructureDefinitionRule {
        static Builder builder() {
            return new Builder();
        }

        static final class Builder {
            private URI canonicalURI;
            private String className;
            private StructureClassInstantiation instantiation = StructureClassInstantiation.DEFAULT;
            private final List<INestedClassRule> nestedClasses = new ArrayList<>();

            Builder withStructureDefinition(URI value) {
                this.canonicalURI = value;
                return this;
            }

            Builder withInstantiation(StructureClassInstantiation value) {
                this.instantiation = value;
                return this;
            }

            Builder withClassName(String value) {
                this.className = value;
                return this;
            }

            Builder withNestedClass(INestedClassRule value) {
                this.nestedClasses.add(value);
                return this;
            }

            IStructureDefinitionRule build() {
                final var rule = mock(IStructureDefinitionRule.class, Mockito.CALLS_REAL_METHODS);
                when(rule.getCanonicalURI()).thenReturn(this.canonicalURI);
                when(rule.getClassName()).thenReturn(this.className);
                when(rule.getInstantiation()).thenReturn(this.instantiation);
                when(rule.getNestedClasses()).thenReturn(ImmutableList.copyOf(this.nestedClasses));
                return rule;
            }
        }
    }

    /**
     * Fluent builder producing an {@link INestedClassRule} mock. Uses
     * {@link Mockito#CALLS_REAL_METHODS} so that default methods (e.g. {@code isAbstract()}) are
     * derived from the stubbed values instead of also needing to be stubbed individually.
     * {@link Builder#withSuperTypeName(TypeName)} takes the resolved JavaPoet type directly rather
     * than a raw superclass string, so this builder does not need to duplicate
     * {@code YamlNestedClassRule}'s superclass-name parsing logic.
     */
    static final class TestNestedClassRule {
        static Builder builder() {
            return new Builder();
        }

        static final class Builder {
            private String elementId;
            private String className;
            private TypeName superTypeName;
            private StructureClassInstantiation instantiation = StructureClassInstantiation.DEFAULT;

            Builder withElementId(String value) {
                this.elementId = value;
                return this;
            }

            Builder withClassName(String value) {
                this.className = value;
                return this;
            }

            Builder withSuperTypeName(TypeName value) {
                this.superTypeName = value;
                return this;
            }

            Builder withInstantiation(StructureClassInstantiation value) {
                this.instantiation = value;
                return this;
            }

            INestedClassRule build() {
                final var rule = mock(INestedClassRule.class, Mockito.CALLS_REAL_METHODS);
                when(rule.getElementId()).thenReturn(this.elementId);
                when(rule.getClassName()).thenReturn(this.className);
                when(rule.getInstantiation()).thenReturn(this.instantiation);
                when(rule.getSuperTypeName()).thenReturn(Optional.ofNullable(this.superTypeName));
                return rule;
            }
        }
    }
}
