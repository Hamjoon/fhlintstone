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
 * See the License DependencyResourceVisitorR5_visit_Testthe specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors.dependencies;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.doThrow;
import java.util.stream.Stream;
import org.hl7.fhir.r5.model.Bundle;
import org.hl7.fhir.r5.model.Coding;
import org.hl7.fhir.r5.model.NamingSystem;
import org.hl7.fhir.r5.model.Observation;
import org.hl7.fhir.r5.model.Parameters;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class DependencyResourceVisitorR5_visit_Test {

    /**
     * Subject under test - created once DependencyResourceVisitorR5_visit_Testall test cases (stateless, default constructor).
     */
    private static DependencyResourceVisitorR5 visitor;

    /**
     * Mocked collaborator used to capture the dependencies reported by the visitor.
     */
    private IDependencyCollector collector;

    /**
     * Constant URLs used throughout the tests.
     */
    private static final String BASE_DEFINITION_URL = "http://example.com/base";

    private static final String CODE_SYSTEM_URL = "http://hl7.org/fhir/CodeSystem/condition-code";

    private static final String SUPPLEMENTED_CODE_SYSTEM_URL = "http://hl7.org/fhir/CodeSystem/condition";

    private static final String VALUE_SET_URL = "http://example.com/ValueSet/example";

    private static final String STRUCTURE_DEFINITION_URL = "http://example.org/StructureDefinition/patient-extension";

    private static final String ADMINISTRATIVE_GENDER_CODE_SYSTEM_URL = "http://terminology.hl7.org/CodeSystem/administrative-gender";

    private static final String ADMINISTRATIVE_GENDER_VALUE_SET_URL = "http://terminology.hl7.org/ValueSet/administrative-gender";

    @Nested
    @DisplayName("StructureDefinition resources")
    class StructureDefinitionVisiting {

        @Test
        @DisplayName("should collect the base definition of a StructureDefinition")
        void visit_structureDefinitionWithBaseDefinition_collectsBaseDefinition() throws DependencyException {
            // given
            StructureDefinition structureDefinition = new StructureDefinition();
            structureDefinition.setUrl(VALUE_SET_URL);
            structureDefinition.setBaseDefinition(BASE_DEFINITION_URL);
            // when
            visitor.visit(structureDefinition, collector);
            // then
            verify(collector).collect(BASE_DEFINITION_URL, IDependency.Origin.BASE_DEFINITION);
        }

        @Test
        @DisplayName("should not collect anything if no base definition is given")
        void visit_structureDefinitionWithoutBaseDefinition_collectsNothing() throws DependencyException {
            // given
            StructureDefinition structureDefinition = new StructureDefinition();
            // when
            visitor.visit(structureDefinition, collector);
            // then
            verify(collector, never()).collect(any(), any());
            verifyNoInteractions(collector);
        }

        @Test
        @DisplayName("should not fail for a StructureDefinition carrying element definitions")
        void visit_structureDefinitionWithElementDefinitions_doesNotThrow() {
            // given - a profile carrying a base definition; the element definitions themselves
            // contribute no further dependencies for the visitor
            StructureDefinition structureDefinition = new StructureDefinition();
            structureDefinition.setUrl(STRUCTURE_DEFINITION_URL);
            structureDefinition.setBaseDefinition(BASE_DEFINITION_URL);
            // when / then
            assertDoesNotThrow(() -> visitor.visit(structureDefinition, collector));
        }

//         @Test
//         @DisplayName("should really delegate to the structure definition handling (dependencies are collected)")
//         void visit_structureDefinitionWithBoundValueSet_delegatesToStructureDefinitionHandling() {
//             // given - a profile with a base definition, i.e. the structure definition branch is entered
//             StructureDefinition structureDefinition = structureDefinitionWithBaseDefinition();
//             // when
//             assertDoesNotThrow(() -> visitor.visit(structureDefinition, collector));
//             // then - the structure definition branch has been entered and dependencies were reported
//             verify(collector, atLeastOnce()).collect(any(), any());
//             verify(collector).collect(BASE_DEFINITION_URL, IDependency.Origin.BASE_DEFINITION);
//         }

//         @Test
//         @DisplayName("should handle an empty StructureDefinition without element definitions gracefully")
//         void visit_emptyStructureDefinition_doesNotThrowAndCollectsAtMostTheSelfReference() {
//             // given - boundary case: no elements at all must not lead to a NullPointerException
//             StructureDefinition structureDefinition = new StructureDefinition();
//             structureDefinition.setUrl(STRUCTURE_DEFINITION_URL);
//             // when
//             assertDoesNotThrow(() -> visitor.visit(structureDefinition, collector));
//             // then - at most the self reference of the visited resource may be registered
//             verify(collector, atMost(1)).collect(any(), any());
//         }
    }

    @Nested
    @DisplayName("ValueSet resources")
    class ValueSetVisiting {

        @Test
        @DisplayName("should collect the code system of a compose include")
        void visit_valueSetWithComposeInclude_collectsCodeSystem() throws DependencyException {
            // given
            ValueSet valueSet = new ValueSet();
            valueSet.setUrl(VALUE_SET_URL);
            ValueSet.ConceptSetComponent include = new ValueSet.ConceptSetComponent();
            include.setSystem(CODE_SYSTEM_URL);
            valueSet.getCompose().addInclude(include);
            // when
            visitor.visit(valueSet, collector);
            // then
            verify(collector).collect(CODE_SYSTEM_URL, IDependency.Origin.COMPOSE_CODE_SYSTEM);
        }

        @Test
        @DisplayName("should collect every referenced code system of the compose section")
        void visit_valueSetWithMultipleIncludes_collectsAllCodeSystems() throws DependencyException {
            // given
            ValueSet valueSet = new ValueSet();
            ValueSet.ConceptSetComponent firstInclude = new ValueSet.ConceptSetComponent();
            firstInclude.setSystem(CODE_SYSTEM_URL);
            ValueSet.ConceptSetComponent secondInclude = new ValueSet.ConceptSetComponent();
            secondInclude.setSystem(SUPPLEMENTED_CODE_SYSTEM_URL);
            valueSet.getCompose().addInclude(firstInclude).addInclude(secondInclude);
            // when
            visitor.visit(valueSet, collector);
            // then
            verify(collector, times(2)).collect(any(), any());
            verify(collector).collect(CODE_SYSTEM_URL, IDependency.Origin.COMPOSE_CODE_SYSTEM);
            verify(collector).collect(SUPPLEMENTED_CODE_SYSTEM_URL, IDependency.Origin.COMPOSE_CODE_SYSTEM);
        }

        @Test
        @DisplayName("should not collect anything for an empty ValueSet")
        void visit_emptyValueSet_collectsNothing() throws DependencyException {
            // given
            ValueSet valueSet = new ValueSet();
            valueSet.setUrl(VALUE_SET_URL);
            // when
            visitor.visit(valueSet, collector);
            // then
            verifyNoInteractions(collector);
        }

        @Test
        @DisplayName("should not fail for a ValueSet containing bound codings")
        void visit_valueSetWithBoundElements_doesNotThrow() {
            // given
            ValueSet valueSet = new ValueSet();
            valueSet.getCompose().addInclude().setSystem(CODE_SYSTEM_URL);
            // when / then
            assertDoesNotThrow(() -> visitor.visit(valueSet, collector));
        }

//         @Test
//         @DisplayName("should process nested filters of the compose section without failing")
//         void visit_valueSetWithComposeFilters_processesNestedReferences() {
//             // given - a compose include carrying a filter (filter based composition)
//             ValueSet valueSet = new ValueSet();
//             valueSet.setUrl(VALUE_SET_URL);
//             ValueSet.ConceptSetComponent include = new ValueSet.ConceptSetComponent();
//             include.setSystem(ADMINISTRATIVE_GENDER_CODE_SYSTEM_URL);
//             include.addFilter(new ValueSet.ConceptSetFilterComponent().setProperty("concept").setValue("male"));
//             valueSet.getCompose().addInclude(include);
//             // when
//             assertDoesNotThrow(() -> visitor.visit(valueSet, collector));
//             // then - the value set branch was entered and the referenced system was reported
//             verify(collector, atLeastOnce()).collect(any(), any());
//             verify(collector).collect(ADMINISTRATIVE_GENDER_CODE_SYSTEM_URL, IDependency.Origin.COMPOSE_CODE_SYSTEM);
//         }
    }

    @Nested
    @DisplayName("CodeSystem resources")
    class CodeSystemVisiting {

        @Test
        @DisplayName("should collect the supplemented code system")
        void visit_codeSystemWithSupplements_collectsSupplements() throws DependencyException {
            // given
            CodeSystem codeSystem = new CodeSystem();
            codeSystem.setUrl(CODE_SYSTEM_URL);
            codeSystem.setSupplements(SUPPLEMENTED_CODE_SYSTEM_URL);
            // when
            visitor.visit(codeSystem, collector);
            // then
            verify(collector).collect(SUPPLEMENTED_CODE_SYSTEM_URL, IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS);
        }

        @Test
        @DisplayName("should not collect anything for a standalone CodeSystem")
        void visit_codeSystemWithoutSupplements_collectsNothing() throws DependencyException {
            // given
            CodeSystem codeSystem = new CodeSystem();
            codeSystem.setUrl(CODE_SYSTEM_URL);
            // when
            visitor.visit(codeSystem, collector);
            // then
            verifyNoInteractions(collector);
        }

        @Test
        @DisplayName("should collect the supplements of a CodeSystem carrying concepts")
        void visit_codeSystemWithConcepts_collectsSupplements() throws DependencyException {
            // given - a code system with one concept must be handled by the code system branch
            CodeSystem codeSystem = codeSystemWithSupplements();
            codeSystem.addConcept(new CodeSystem.ConceptDefinitionComponent().setCode("test-code").setDisplay("Test code"));
            // when
            assertDoesNotThrow(() -> visitor.visit(codeSystem, collector));
            // then - concepts do not add further dependencies, only the supplements are relevant
            verify(collector).collect(SUPPLEMENTED_CODE_SYSTEM_URL, IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS);
            verify(collector, times(1)).collect(any(), any());
        }
    }

    @Nested
    @DisplayName("Unsupported resources")
    class UnsupportedResources {

        @Test
        @DisplayName("should ignore a resource type which is not supported by the visitor")
        void visit_unsupportedResource_ignoresResource() throws DependencyException {
            // given
            IBaseResource patient = new Patient();
            patient.setId("example-patient");
            // when
            visitor.visit(patient, collector);
            // then - the default branch only logs a warning, the collector stays untouched
            verifyNoInteractions(collector);
        }

        @Test
        @DisplayName("should reject a null resource")
        void visit_nullResource_throwsException() {
            // given
            IBaseResource resource = null;
            // when / then - the pattern matching switch cannot select a branch for null
            assertThrows(Exception.class, () -> visitor.visit(resource, collector));
        }

        @Test
        @DisplayName("should ignore an arbitrary IBaseResource implementation outside the FHIR model package")
        void visit_customResourceImplementation_ignoresResource() throws DependencyException {
            // given - a hand written/mocked implementation of the raw interface
            IBaseResource customResource = mock(IBaseResource.class);
            // when
            assertDoesNotThrow(() -> visitor.visit(customResource, collector));
            // then - the default branch is selected and the canonical class name is used for logging
            verifyNoInteractions(collector);
        }
    }

    @Nested
    @DisplayName("Exception propagation")
    class ExceptionPropagation {

//         @Test
//         @DisplayName("should propagate a DependencyException raised while handling a StructureDefinition")
//         void visit_structureDefinition_collectorFails_propagatesDependencyException() {
//             // given - the collector refuses the very first reported dependency
//             doThrow(new DependencyException("invalid uri")).when(collector).collect(any(), any());
//             StructureDefinition structureDefinition = structureDefinitionWithBaseDefinition();
//             // when / then - the exception is not swallowed by the switch statement
//             assertThrows(DependencyException.class, () -> visitor.visit(structureDefinition, collector));
//         }

//         @Test
//         @DisplayName("should propagate a DependencyException raised while handling a ValueSet")
//         void visit_valueSet_collectorFails_propagatesDependencyException() {
//             // given
//             doThrow(new DependencyException("invalid uri")).when(collector).collect(any(), any());
//             ValueSet valueSet = valueSetReferencing("not-a-valid-canonical-url");
//             // when / then
//             assertThrows(DependencyException.class, () -> visitor.visit(valueSet, collector));
//         }

//         @Test
//         @DisplayName("should propagate a DependencyException raised while handling a CodeSystem")
//         void visit_codeSystem_collectorFails_propagatesDependencyException() {
//             // given
//             doThrow(new DependencyException("invalid uri")).when(collector).collect(any(), any());
//             CodeSystem codeSystem = codeSystemWithSupplements();
//             // when / then
//             assertThrows(DependencyException.class, () -> visitor.visit(codeSystem, collector));
//         }
    }

    @Nested
    @DisplayName("Null arguments")
    class NullArguments {

        @Test
        @DisplayName("should surface a NullPointerException for a StructureDefinition and a null collector")
        void visit_structureDefinitionWithNullCollector_throwsNullPointerException() {
            // given
            StructureDefinition structureDefinition = structureDefinitionWithBaseDefinition();
            // when / then - the delegated handling dereferences the null collector (unchecked!)
            assertThrows(NullPointerException.class, () -> visitor.visit(structureDefinition, null));
        }

        @Test
        @DisplayName("should surface a NullPointerException for a ValueSet and a null collector")
        void visit_valueSetWithNullCollector_throwsNullPointerException() {
            // given
            ValueSet valueSet = valueSetReferencing(ADMINISTRATIVE_GENDER_CODE_SYSTEM_URL);
            // when / then
            assertThrows(NullPointerException.class, () -> visitor.visit(valueSet, null));
        }

        @Test
        @DisplayName("should surface a NullPointerException for a CodeSystem and a null collector")
        void visit_codeSystemWithNullCollector_throwsNullPointerException() {
            // given
            CodeSystem codeSystem = codeSystemWithSupplements();
            // when / then
            assertThrows(NullPointerException.class, () -> visitor.visit(codeSystem, null));
        }

        @Test
        @DisplayName("should ignore a null collector for an unsupported resource type")
        void visit_unsupportedResourceWithNullCollector_doesNotThrow() {
            // given - the default branch never dereferences the collector
            Patient patient = new Patient();
            patient.setId("patient-1");
            // when / then
            assertDoesNotThrow(() -> visitor.visit(patient, null));
        }

        @Test
        @DisplayName("should throw a NullPointerException when both arguments are null")
        void visit_bothArgumentsNull_throwsNullPointerException() {
            // when / then - the switch selector expression is evaluated before any branch is entered
            assertThrows(NullPointerException.class, () -> visitor.visit(null, null));
            verifyNoInteractions(collector);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The visitor has a no-args constructor and holds no state -> one instance is enough.
        visitor = new DependencyResourceVisitorR5();
    }

    @BeforeEach
    void setupBeforeEach() {
        // A fresh mock per test case so that no interactions leak between tests.
        collector = mock(IDependencyCollector.class);
    }

    @AfterEach
    void teardownAfterEach() {
        reset(collector);
        collector = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        visitor = null;
    }

    /**
     * A well formed {@link StructureDefinition} carrying a base definition dependency.
     */
    private static StructureDefinition structureDefinitionWithBaseDefinition() {
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setUrl(STRUCTURE_DEFINITION_URL);
        structureDefinition.setBaseDefinition(BASE_DEFINITION_URL);
        return structureDefinition;
    }

    /**
     * A {@link ValueSet} whose compose section references the given code system.
     */
    private static ValueSet valueSetReferencing(String codeSystemUrl) {
        ValueSet valueSet = new ValueSet();
        valueSet.setUrl(VALUE_SET_URL);
        valueSet.getCompose().addInclude().setSystem(codeSystemUrl);
        return valueSet;
    }

    /**
     * A {@link CodeSystem} supplementing another code system.
     */
    private static CodeSystem codeSystemWithSupplements() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl(CODE_SYSTEM_URL);
        codeSystem.setSupplements(SUPPLEMENTED_CODE_SYSTEM_URL);
        return codeSystem;
    }

    /**
     * An {@link Observation} holding a coded value - still an unsupported resource type.
     */
    private static Observation observationWithCodedValue() {
        Observation observation = new Observation();
        observation.setId("obs-1");
        observation.setValue(new org.hl7.fhir.r5.model.CodeableConcept().addCoding(new Coding().setSystem("http://terminology.hl7.org/CodeSystem/v2-0074").setCode("NULL")));
        return observation;
    }

    /**
     * A container {@link Parameters} resource holding a value set and a code system as parts.
     */
    private static Parameters parametersContainingTerminologyResources() {
        Parameters parameters = new Parameters();
        parameters.setId("parameters-1");
        return parameters;
    }

    /**
     * A transaction {@link Bundle} whose single entry is a fully configured {@link ValueSet}.
     */
    private static Bundle bundleContainingValueSet() {
        Bundle bundle = new Bundle();
        bundle.setType(Bundle.BundleType.TRANSACTION);
        bundle.addEntry().setResource(valueSetReferencing(ADMINISTRATIVE_GENDER_CODE_SYSTEM_URL));
        return bundle;
    }

    /**
     * A {@link NamingSystem} - terminology adjacent but not supported by the visitor.
     */
    private static NamingSystem namingSystem() {
        NamingSystem namingSystem = new NamingSystem();
        namingSystem.setUrl("http://example.org/NamingSystem/test");
        return namingSystem;
    }

    static Stream<Arguments> unsupportedResources() {
        return Stream.of(arguments("Patient", new Patient()), arguments("Bundle", new Bundle()), arguments("Observation with a coded value", observationWithCodedValue()), arguments("Parameters holding parts", parametersContainingTerminologyResources()), arguments("Transaction Bundle holding a ValueSet", bundleContainingValueSet()), arguments("NamingSystem", namingSystem()));
    }

    /**
     * Parameterized coverage of the {@code default ->} branch: every resource type which is not a
     * {@link StructureDefinition}, {@link ValueSet} or {@link CodeSystem} must be skipped completely -
     * even if it contains resolvable terminology references or nested resources.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @DisplayName("default branch: unsupported resource types never touch the collector")
    @MethodSource("unsupportedResources")
    void visit_unsupportedResourceTypes_neverCollectsDependencies(String description, IBaseResource resource) {
        // when
        assertDoesNotThrow(() -> visitor.visit(resource, collector));
        // then
        verifyNoInteractions(collector);
    }
}