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
package de.fhlintstone.generator.structuredefinition;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.fhir.dependencies.IDependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.structuredefinition.code.ICodeEmitter;
import de.fhlintstone.generator.structuredefinition.code.ITopLevelClass;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformationBuilder;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformationConverter;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.process.config.ProcessConfiguration;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

class StructureDefinitionGeneratorTest {

    @Mock
    ITypeInformationBuilder typeInformationBuilder;

    @Mock
    ITypeInformationConverter typeInformationConverter;

    @Mock
    ICodeEmitter codeEmitter;

    @Mock
    ProcessConfiguration processConfiguration;

    MockitoSession mockito;

    private StructureDefinitionGenerator generator;

    @BeforeEach
    void setup() throws GeneratorException {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
        this.generator = new StructureDefinitionGenerator(
                this.typeInformationBuilder, this.typeInformationConverter, this.codeEmitter);
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    @Test
    void test_MustIgnoreValueSets() throws GeneratorException {
        final var valueSetNode = mock(IDependencyNode.class);
        when(valueSetNode.getResourceType()).thenReturn(Optional.of(FhirResourceType.VALUE_SET));
        final var dependencyGraph = mockDependencyGraph(valueSetNode);

        this.generator.generate(this.processConfiguration, dependencyGraph);
        verify(this.typeInformationBuilder, never()).buildTypeInformation(any(), any(), any());
        verify(this.typeInformationConverter, never()).buildGeneratorModel(any(), any());
        verify(this.codeEmitter, never()).generate(any());
    }

    @Test
    void test_MustCallGenerators() throws GeneratorException {
        final var structureDefinitionNode = mock(IDependencyNode.class);
        when(structureDefinitionNode.getResourceType()).thenReturn(Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
        final var dependencyGraph = mockDependencyGraph(structureDefinitionNode);

        final var typeInformation = mock(ITypeInformation.class);
        when(typeInformation.isGenerated()).thenReturn(true);
        when(this.typeInformationBuilder.buildTypeInformation(
                        eq(this.processConfiguration), any(), eq(structureDefinitionNode)))
                .thenReturn(Optional.of(typeInformation));

        final var topLevelClass = mock(ITopLevelClass.class);
        when(this.typeInformationConverter.buildGeneratorModel(this.processConfiguration, typeInformation))
                .thenReturn(topLevelClass);

        this.generator.generate(this.processConfiguration, dependencyGraph);
        verify(this.typeInformationBuilder)
                .buildTypeInformation(eq(this.processConfiguration), any(), eq(structureDefinitionNode));
        verify(this.typeInformationConverter).buildGeneratorModel(this.processConfiguration, typeInformation);
        verify(this.codeEmitter).generate(topLevelClass);
    }

    @Test
    void test_MustHandleExistingType() throws GeneratorException {
        final var structureDefinitionNode = mock(IDependencyNode.class);
        when(structureDefinitionNode.getResourceType()).thenReturn(Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
        final var dependencyGraph = mockDependencyGraph(structureDefinitionNode);

        final var typeInformation = mock(ITypeInformation.class);
        when(typeInformation.isGenerated()).thenReturn(false);
        when(this.typeInformationBuilder.buildTypeInformation(
                        eq(this.processConfiguration), any(), eq(structureDefinitionNode)))
                .thenReturn(Optional.of(typeInformation));

        final var topLevelClass = mock(ITopLevelClass.class);
        when(this.typeInformationConverter.buildGeneratorModel(this.processConfiguration, typeInformation))
                .thenReturn(topLevelClass);

        this.generator.generate(this.processConfiguration, dependencyGraph);
        verify(this.typeInformationBuilder)
                .buildTypeInformation(eq(this.processConfiguration), any(), eq(structureDefinitionNode));
        verify(this.typeInformationConverter, never()).buildGeneratorModel(any(), any());
        verify(this.codeEmitter, never()).generate(any());
    }

    @Test
    void test_MustHandleEmptyTypeInformation() throws GeneratorException {
        final var structureDefinitionNode = mock(IDependencyNode.class);
        when(structureDefinitionNode.getResourceType()).thenReturn(Optional.of(FhirResourceType.STRUCTURE_DEFINITION));
        final var dependencyGraph = mockDependencyGraph(structureDefinitionNode);

        when(this.typeInformationBuilder.buildTypeInformation(
                        eq(this.processConfiguration), any(), eq(structureDefinitionNode)))
                .thenReturn(Optional.empty());

        this.generator.generate(this.processConfiguration, dependencyGraph);
        verify(this.typeInformationBuilder)
                .buildTypeInformation(eq(this.processConfiguration), any(), eq(structureDefinitionNode));
        verify(this.typeInformationConverter, never()).buildGeneratorModel(any(), any());
        verify(this.codeEmitter, never()).generate(any());
    }

    // Note: More sophisticated tests will be added later when the dependency graph is actually used.

    private IDependencyGraph mockDependencyGraph(IDependencyNode... nodes) {
        final var dependencyGraph = mock(IDependencyGraph.class);
        when(dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.copyOf(nodes));
        return dependencyGraph;
    }
}
