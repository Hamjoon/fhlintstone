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
package org.fhlintstone.accessors.dependencies;

import static org.mockito.Mockito.*;

import org.fhlintstone.fhir.dependencies.DependencyException;
import org.fhlintstone.fhir.dependencies.IDependency;
import org.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DependencyResourceVisitorR4BTest {

    private DependencyResourceVisitorR4B visitor;
    private IDependencyCollector mockCollector;

    @BeforeEach
    void setUp() {
        visitor = new DependencyResourceVisitorR4B();
        mockCollector = mock(IDependencyCollector.class);
    }

    @Test
    void testVisitStructureDefinition_withBaseDefinition() throws DependencyException {

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setBaseDefinition("http://example.com/base");

        visitor.visit(structureDefinition, mockCollector);

        verify(mockCollector).collect(eq("http://example.com/base"), eq(IDependency.Origin.BASE_DEFINITION));
    }

    @Test
    void testVisitStructureDefinition_withoutBaseDefinition() throws DependencyException {
        StructureDefinition structureDefinition = new StructureDefinition();

        visitor.visit(structureDefinition, mockCollector);

        verify(mockCollector, never()).collect(any(), any());
    }

    @Test
    void testVisitValueSetWithSystemInclusion() throws DependencyException {
        ValueSet valueSet = new ValueSet();
        ValueSet.ConceptSetComponent include = new ValueSet.ConceptSetComponent();
        include.setSystem("http://hl7.org/fhir/CodeSystem/condition-code");
        valueSet.getCompose().addInclude(include);

        visitor.visit(valueSet, mockCollector);

        verify(mockCollector)
                .collect(
                        eq("http://hl7.org/fhir/CodeSystem/condition-code"),
                        eq(IDependency.Origin.COMPOSE_CODE_SYSTEM));
    }

    @Test
    void testVisitCodeSystemWithSupplements() throws DependencyException {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setSupplements("http://hl7.org/fhir/CodeSystem/condition");

        visitor.visit(codeSystem, mockCollector);

        verify(mockCollector)
                .collect(
                        eq("http://hl7.org/fhir/CodeSystem/condition"), eq(IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS));
    }
}
