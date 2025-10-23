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
package de.fhlintstone.accessors.dependencies;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

@Tag("UnitTest")
class DependencyResourceVisitorR4BTest {

    @Mock
    IDependencyCollector collector;

    @Mock
    IFrameworkTypeLocator frameworkTypeLocator;

    MockitoSession mockito;

    DependencyResourceVisitor visitor;

    @BeforeEach
    void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
        this.visitor = new DependencyResourceVisitorR4B(this.frameworkTypeLocator);
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    @Test
    void testVisitStructureDefinition_withBaseDefinition() throws DependencyException {

        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setBaseDefinition("http://example.com/base");

        this.visitor.visit(structureDefinition, this.collector);

        verify(this.collector).collect("http://example.com/base", IDependency.Origin.BASE_DEFINITION);
    }

    @Test
    void testVisitStructureDefinition_withoutBaseDefinition() throws DependencyException {
        final StructureDefinition structureDefinition = new StructureDefinition();

        this.visitor.visit(structureDefinition, this.collector);

        verify(this.collector, never()).collect(any(), any());
    }

    @Test
    void testVisitValueSetWithSystemInclusion() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        final ValueSet.ConceptSetComponent include = new ValueSet.ConceptSetComponent();
        include.setSystem("http://hl7.org/fhir/CodeSystem/condition-code");
        valueSet.getCompose().addInclude(include);

        this.visitor.visit(valueSet, this.collector);

        verify(this.collector)
                .collect("http://hl7.org/fhir/CodeSystem/condition-code", IDependency.Origin.COMPOSE_CODE_SYSTEM);
    }

    @Test
    void testVisitCodeSystemWithSupplements() throws DependencyException {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setSupplements("http://hl7.org/fhir/CodeSystem/condition");

        this.visitor.visit(codeSystem, this.collector);

        verify(this.collector)
                .collect("http://hl7.org/fhir/CodeSystem/condition", IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS);
    }
}
