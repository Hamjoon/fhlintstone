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

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import java.util.stream.Stream;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Enumerations;
import org.hl7.fhir.r4.model.ImplementationGuide;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InOrder;

@ExtendWith(MockitoExtension.class)
class DependencyResourceVisitorR4_visit_Test {

    /**
     * Constant used inside the "given" phase of the tests.
     */
    private static final String BASE_DEFINITION_URL = "http://example.com/base";

    private static final String COMPOSE_SYSTEM_URL = "http://hl7.org/fhir/CodeSystem/condition-code";

    private static final String SUPPLEMENT_URL = "http://hl7.org/fhir/CodeSystem/condition";

    /**
     * The object under test - stateless, therefore shared between all tests.
     */
    private static DependencyResourceVisitorR4 visitor;

    /**
     * Dependency of the focal method - mocked, because it is an external collaborator.
     */
    @Mock
    private IDependencyCollector mockCollector;

    /**
     * Test fixtures ("given" data) that are re-created before every single test.
     */
    private StructureDefinition structureDefinition;

    private ValueSet valueSet;

    private CodeSystem codeSystem;

    /**
     * Additional fixtures used by the extended test cases.
     */
    private static final String PROFILE_URL = "http://example.org/StructureDefinition/my-patient";

    private static final String PATIENT_STRUCTURE_DEFINITION_URL = "http://hl7.org/fhir/StructureDefinition/Patient";

    private static final String ADMINISTRATIVE_GENDER_CS_URL = "http://hl7.org/fhir/AdministrativeGender";

    private static final String GENDER_VALUE_SET_URL = "http://hl7.org/fhir/ValueSet/administrative-gender";

    /**
     * Test local sub types used to prove that the pattern switch matches sub types.
     */
    static final class MyValueSet extends ValueSet {
    }

    static final class MyCodeSystem extends CodeSystem {
    }

    static final class MyStructureDefinition extends StructureDefinition {
    }

    /**
     * Initializes the state that is identical for all test executions.
     */
    @BeforeAll
    static void setupBeforeAll() {
        // The target class provides a parameter-less default constructor and holds no state,
        // hence a single instance can safely be reused for all tests.
        visitor = new DependencyResourceVisitorR4();
    }

    /**
     * Initializes the mock of the dependency and the resources that are inspected by the focal method.
     */
    @BeforeEach
    void setupBeforeEach() {
        if (visitor == null) {
            // Fallback, in case this method is executed without the class level setup.
            visitor = new DependencyResourceVisitorR4();
        }
        if (mockCollector == null) {
            mockCollector = mock(IDependencyCollector.class);
        }
        // ---- given: resources that are handed over to the focal method ----
        structureDefinition = new StructureDefinition();
        structureDefinition.setUrl(BASE_DEFINITION_URL);
        valueSet = new ValueSet();
        valueSet.setUrl(COMPOSE_SYSTEM_URL);
        codeSystem = new CodeSystem();
        codeSystem.setUrl(SUPPLEMENT_URL);
    }

    /**
     * Releases the per test state and resets the mocks.
     */
    @AfterEach
    void teardownAfterEach() {
        if (mockCollector != null) {
            reset(mockCollector);
        }
        structureDefinition = null;
        valueSet = null;
        codeSystem = null;
    }

    /**
     * Releases the class wide state.
     */
    @AfterAll
    static void teardownAfterAll() {
        visitor = null;
    }

    /**
     * Supplies a heterogeneous set of resources that are none of the three supported types.
     */
    static Stream<Arguments> unsupportedResources() {
        final Patient patientWithName = new Patient();
        patientWithName.addName().setFamily("Miller");
        final Bundle bundle = new Bundle();
        bundle.addEntry().setResource(new Patient());
        return Stream.of(Arguments.of("domain resource with a name", patientWithName), Arguments.of("container resource (Bundle) is not traversed", bundle), Arguments.of("another FHIR resource type", new ImplementationGuide()), Arguments.of("anonymous sub type (canonical name is null)", (IBaseResource) new Patient() {
        }), Arguments.of("foreign IBaseResource implementation", mock(IBaseResource.class)));
    }

    /**
     * Builds a value set whose compose section contains one include per handed over system.
     */
    private static ValueSet newValueSetWithSystem(final String url, final String... systems) {
        final ValueSet result = new ValueSet();
        result.setUrl(url);
        result.setStatus(Enumerations.PublicationStatus.ACTIVE);
        for (final String system : systems) {
            final ValueSet.ConceptSetComponent include = new ValueSet.ConceptSetComponent();
            include.setSystem(system);
            result.getCompose().addInclude(include);
        }
        return result;
    }

    /**
     * Builds an active value set with a single include that references one concept.
     */
    private static ValueSet newValueSetWithConcept(final String url, final String system, final String conceptCode) {
        final ValueSet result = new ValueSet();
        result.setUrl(url);
        result.setStatus(Enumerations.PublicationStatus.ACTIVE);
        final ValueSet.ConceptSetComponent include = new ValueSet.ConceptSetComponent();
        include.setSystem(system);
        include.addConcept(new ValueSet.ConceptReferenceComponent().setCode(conceptCode));
        result.getCompose().addInclude(include);
        return result;
    }

    @Test
    void testVisit_structureDefinitionWithBaseDefinition_collectsBaseDefinitionDependency() throws DependencyException {
        // given
        structureDefinition.setBaseDefinition(BASE_DEFINITION_URL);
        // when
        visitor.visit(structureDefinition, mockCollector);
        // then
        verify(mockCollector).collect(BASE_DEFINITION_URL, IDependency.Origin.BASE_DEFINITION);
    }

    @Test
    void testVisit_structureDefinitionWithoutBaseDefinition_collectsNothing() throws DependencyException {
        // given
        structureDefinition.setBaseDefinition(null);
        // when
        visitor.visit(structureDefinition, mockCollector);
        // then
        verify(mockCollector, never()).collect(any(), any());
    }

    @Test
    void testVisit_valueSetWithInclude_collectsComposeCodeSystemDependency() throws DependencyException {
        // given
        final ValueSet.ConceptSetComponent include = new ValueSet.ConceptSetComponent();
        include.setSystem(COMPOSE_SYSTEM_URL);
        valueSet.getCompose().addInclude(include);
        // when
        visitor.visit(valueSet, mockCollector);
        // then
        verify(mockCollector).collect(COMPOSE_SYSTEM_URL, IDependency.Origin.COMPOSE_CODE_SYSTEM);
    }

    @Test
    void testVisit_valueSetWithoutComposeSection_collectsNothing() throws DependencyException {
        // given
        valueSet.setCompose(null);
        // when
        visitor.visit(valueSet, mockCollector);
        // then
        verify(mockCollector, never()).collect(any(), any());
    }

    @Test
    void testVisit_codeSystemWithSupplements_collectsCodeSystemSupplementsDependency() throws DependencyException {
        // given
        codeSystem.setSupplements(SUPPLEMENT_URL);
        // when
        visitor.visit(codeSystem, mockCollector);
        // then
        verify(mockCollector).collect(SUPPLEMENT_URL, IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS);
    }

    @Test
    void testVisit_codeSystemWithoutSupplements_collectsNothing() throws DependencyException {
        // given
        codeSystem.setSupplements(null);
        // when
        visitor.visit(codeSystem, mockCollector);
        // then
        verify(mockCollector, never()).collect(any(), any());
    }

    @Test
    void testVisit_unsupportedResourceImplementation_ignoresResource() throws DependencyException {
        // given
        final Patient patient = new Patient();
        // when / then
        assertDoesNotThrow(() -> visitor.visit(patient, mockCollector));
        verifyNoInteractions(mockCollector);
    }

    /**
     * A fully described profile (url, name, kind, type and a base definition) must be routed
     * into the {@code case final StructureDefinition} branch; the resulting dependency is
     * handed over to the collector.
     */
    @Test
    void testVisit_structureDefinitionWithProfileReference_isRoutedToStructureDefinitionBranch() throws DependencyException {
        // given
        structureDefinition.setUrl(PROFILE_URL);
        structureDefinition.setName("MyPatient");
        structureDefinition.setType("Patient");
        structureDefinition.setBaseDefinition(PATIENT_STRUCTURE_DEFINITION_URL);
        // when
        assertDoesNotThrow(() -> visitor.visit(structureDefinition, mockCollector));
        // then - the StructureDefinition branch has been selected and delegated to the collector
        verify(mockCollector).collect(PATIENT_STRUCTURE_DEFINITION_URL, IDependency.Origin.BASE_DEFINITION);
    }

    /**
     * The routing must not depend on the existence of a snapshot section - a definition that
     * only carries differential information (here: no snapshot at all) is dispatched as well.
     */
    @Test
    void testVisit_structureDefinitionWithoutSnapshot_isStillDispatchedToStructureDefinitionBranch() throws DependencyException {
        // given - no snapshot is set on purpose
        structureDefinition.setUrl(PROFILE_URL);
        structureDefinition.setBaseDefinition(PATIENT_STRUCTURE_DEFINITION_URL);
        // when
        assertDoesNotThrow(() -> visitor.visit(structureDefinition, mockCollector));
        // then
        verify(mockCollector).collect(PATIENT_STRUCTURE_DEFINITION_URL, IDependency.Origin.BASE_DEFINITION);
    }

    /**
     * Boundary case: a completely empty {@link StructureDefinition} still matches the first
     * pattern of the switch and must neither fail nor fall through into the default branch.
     */
    @Test
    void testVisit_emptyStructureDefinition_matchesFirstPatternWithoutRegisteringDependencies() throws DependencyException {
        // given
        final StructureDefinition empty = new StructureDefinition();
        // when
        assertDoesNotThrow(() -> visitor.visit(empty, mockCollector));
        // then
        verifyNoInteractions(mockCollector);
    }

    /**
     * An active value set with a compose component (system + one concept) is routed into the
     * {@code case final ValueSet} branch and the referenced code system is registered.
     */
    @Test
    void testVisit_activeValueSetWithConcept_isRoutedToValueSetBranch() throws DependencyException {
        // given
        final ValueSet activeValueSet = newValueSetWithConcept("http://example.org/ValueSet/my-vs", ADMINISTRATIVE_GENDER_CS_URL, "male");
        // when
        assertDoesNotThrow(() -> visitor.visit(activeValueSet, mockCollector));
        // then
        verify(mockCollector).collect(ADMINISTRATIVE_GENDER_CS_URL, IDependency.Origin.COMPOSE_CODE_SYSTEM);
    }

    /**
     * Boundary case: an empty value set is still handled by the ValueSet branch (instead of the
     * default branch) and produces no dependency.
     */
    @Test
    void testVisit_emptyValueSet_isRoutedToValueSetBranchWithoutCollectingAnything() throws DependencyException {
        // given
        final ValueSet empty = new ValueSet();
        // when
        assertDoesNotThrow(() -> visitor.visit(empty, mockCollector));
        // then
        verifyNoInteractions(mockCollector);
    }

    /**
     * A complete code system (status/content/concepts) is routed into the
     * {@code case final CodeSystem} branch and its references are collected.
     */
    @Test
    void testVisit_completeCodeSystemWithSupplements_isRoutedToCodeSystemBranch() throws DependencyException {
        // given
        final String otherCodeSystem = "http://example.org/CodeSystem/other";
        codeSystem.setUrl("http://example.org/CodeSystem/my-cs");
        codeSystem.setStatus(Enumerations.PublicationStatus.ACTIVE);
        codeSystem.setContent(CodeSystem.CodeSystemContentMode.COMPLETE);
        codeSystem.setSupplements(otherCodeSystem);
        codeSystem.addConcept().setCode("some-code");
        // when
        assertDoesNotThrow(() -> visitor.visit(codeSystem, mockCollector));
        // then
        verify(mockCollector).collect(otherCodeSystem, IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS);
    }

    /**
     * Boundary case: an empty code system still matches the CodeSystem pattern of the switch.
     */
    @Test
    void testVisit_emptyCodeSystem_matchesCodeSystemPatternWithoutCollectingAnything() throws DependencyException {
        // given
        final CodeSystem empty = new CodeSystem();
        // when
        assertDoesNotThrow(() -> visitor.visit(empty, mockCollector));
        // then
        verifyNoInteractions(mockCollector);
    }

    /**
     * Every resource that is not a StructureDefinition, ValueSet or CodeSystem ends up in the
     * default branch: a warning is logged and the collector is never touched.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedResources")
    void testVisit_unsupportedResourceImplementation_logsWarningAndNeverTouchesCollector(final String description, final IBaseResource resource) throws DependencyException {
        // when / then
        assertDoesNotThrow(() -> visitor.visit(resource, mockCollector));
        verifyNoInteractions(mockCollector);
    }

    /**
     * Documents the behaviour for a {@code null} selector: the enhanced switch performs a type
     * test on the selector and therefore fails with a {@link NullPointerException} instead of
     * silently hitting the default branch.
     */
    @Test
    void testVisit_nullResource_throwsNullPointerExceptionWithoutTouchingCollector() {
        // when / then
        assertThrows(NullPointerException.class, () -> visitor.visit((IBaseResource) null, mockCollector));
        verifyNoInteractions(mockCollector);
    }

    /**
     * A {@link DependencyException} raised inside the ValueSet helper bubbles up unchanged.
     */
    @Test
    void testVisit_dependencyExceptionRaisedByValueSetBranch_propagatesUnchanged() throws DependencyException {
        // given
        final ValueSet failingValueSet = newValueSetWithSystem("http://example.org/ValueSet/vs", ADMINISTRATIVE_GENDER_CS_URL);
        final DependencyException failure = new DependencyException("cannot resolve dependency");
        doThrow(failure).when(mockCollector).collect(any(), any());
        // when
        final DependencyException thrown = assertThrows(DependencyException.class, () -> visitor.visit(failingValueSet, mockCollector));
        // then - neither swallowed nor wrapped
        assertSame(failure, thrown);
        verify(mockCollector, atLeastOnce()).collect(any(), any());
    }

    /**
     * The same exception-propagation check for the StructureDefinition branch.
     */
    @Test
    void testVisit_dependencyExceptionRaisedByStructureDefinitionBranch_propagatesUnchanged() throws DependencyException {
        // given
        structureDefinition.setBaseDefinition(PATIENT_STRUCTURE_DEFINITION_URL);
        final DependencyException failure = new DependencyException("unknown profile");
        doThrow(failure).when(mockCollector).collect(any(), any());
        // when
        final DependencyException thrown = assertThrows(DependencyException.class, () -> visitor.visit(structureDefinition, mockCollector));
        // then
        assertSame(failure, thrown);
    }

    /**
     * The default branch is completely independent of the collector - even a collector that
     * explodes on every call cannot make it fail.
     */
    @Test
    void testVisit_defaultBranchWithBrokenCollector_neverInvokesTheCollector() throws DependencyException {
        // given
        final IDependencyCollector brokenCollector = mock(IDependencyCollector.class);
        lenient().doThrow(new DependencyException("must never be used")).when(brokenCollector).collect(any(), any());
        // when / then
        assertDoesNotThrow(() -> visitor.visit(new Patient(), brokenCollector));
        verifyNoInteractions(brokenCollector);
    }

    @Test
    void testVisit_valueSetSubType_isDispatchedToValueSetBranch() throws DependencyException {
        // given - the pattern switch performs an instanceof-style test, hence sub types match
        final MyValueSet subType = new MyValueSet();
        subType.setUrl("http://example.org/ValueSet/sub-type");
        subType.setStatus(Enumerations.PublicationStatus.ACTIVE);
        final ValueSet.ConceptSetComponent include = new ValueSet.ConceptSetComponent();
        include.setSystem(ADMINISTRATIVE_GENDER_CS_URL);
        subType.getCompose().addInclude(include);
        // when
        assertDoesNotThrow(() -> visitor.visit(subType, mockCollector));
        // then
        verify(mockCollector).collect(ADMINISTRATIVE_GENDER_CS_URL, IDependency.Origin.COMPOSE_CODE_SYSTEM);
    }

    @Test
    void testVisit_codeSystemSubType_isDispatchedToCodeSystemBranch() throws DependencyException {
        // given
        final MyCodeSystem subType = new MyCodeSystem();
        subType.setUrl("http://example.org/CodeSystem/sub-type");
        subType.setStatus(Enumerations.PublicationStatus.ACTIVE);
        subType.setSupplements("http://example.org/CodeSystem/other");
        // when
        assertDoesNotThrow(() -> visitor.visit(subType, mockCollector));
        // then
        verify(mockCollector).collect("http://example.org/CodeSystem/other", IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS);
    }

    @Test
    void testVisit_structureDefinitionSubType_isDispatchedToStructureDefinitionBranch() throws DependencyException {
        // given
        final MyStructureDefinition subType = new MyStructureDefinition();
        subType.setUrl("http://example.org/StructureDefinition/sub-type");
        subType.setType("Patient");
        subType.setBaseDefinition(PATIENT_STRUCTURE_DEFINITION_URL);
        // when
        assertDoesNotThrow(() -> visitor.visit(subType, mockCollector));
        // then
        verify(mockCollector).collect(PATIENT_STRUCTURE_DEFINITION_URL, IDependency.Origin.BASE_DEFINITION);
    }

    /**
     * An empty-but-present system reference must neither crash the visitor nor register a bogus
     * dependency.
     */
    @Test
    void testVisit_valueSetWithEmptySystemReference_doesNotRegisterBogusDependency() throws DependencyException {
        // given
        final ValueSet emptySystem = newValueSetWithSystem("http://example.org/ValueSet/empty-system", "");
        // when
        assertDoesNotThrow(() -> visitor.visit(emptySystem, mockCollector));
        // then
        verify(mockCollector, never()).collect(eq(""), any());
    }

    /**
     * A cyclic (self-referential) value set must not lead into endless recursion.
     */
    @Test
    void testVisit_selfReferencingValueSet_terminatesWithAFiniteNumberOfDependencies() throws DependencyException {
        // given
        final String selfUrl = "http://example.org/ValueSet/self";
        final ValueSet selfReferencing = newValueSetWithSystem(selfUrl, selfUrl);
        // when
        assertDoesNotThrow(() -> visitor.visit(selfReferencing, mockCollector));
        // then - at most one registration for the self reference, no StackOverflowError
        verify(mockCollector, atMost(1)).collect(eq(selfUrl), any());
    }

    /**
     * Fail-fast semantics: as soon as the collector rejects a dependency the traversal aborts and
     * the checked exception reaches the caller.
     */
    @Test
    void testVisit_valueSetWithSeveralIncludes_abortsOnTheFirstFailingDependency() throws DependencyException {
        // given
        final ValueSet multiInclude = newValueSetWithSystem("http://example.org/ValueSet/multi", ADMINISTRATIVE_GENDER_CS_URL, GENDER_VALUE_SET_URL);
        doThrow(new DependencyException("second dependency unresolvable")).when(mockCollector).collect(any(), any());
        // when
        final DependencyException thrown = assertThrows(DependencyException.class, () -> visitor.visit(multiInclude, mockCollector));
        // then
        assertNotNull(thrown);
        verify(mockCollector, times(1)).collect(any(), any());
    }

    /**
     * A compose section without any include component must not raise an exception.
     */
    @Test
    void testVisit_valueSetWithComposeButNoIncludes_collectsNothing() throws DependencyException {
        // given
        final ValueSet noInclude = new ValueSet();
        noInclude.setUrl("http://example.org/ValueSet/no-include");
        noInclude.setStatus(Enumerations.PublicationStatus.ACTIVE);
        final ValueSet.ValueSetComposeComponent compose = noInclude.getCompose();
        assertNotNull(compose);
        // when
        assertDoesNotThrow(() -> visitor.visit(noInclude, mockCollector));
        // then
        verifyNoInteractions(mockCollector);
    }

    @Test
    void testVisit_dependencyExceptionRaisedByCodeSystemBranch_propagatesUnchanged() throws DependencyException {
        // given
        codeSystem.setUrl("http://example.org/CodeSystem/cs");
        codeSystem.setStatus(Enumerations.PublicationStatus.ACTIVE);
        codeSystem.setContent(CodeSystem.CodeSystemContentMode.COMPLETE);
        codeSystem.setSupplements("http://example.org/CodeSystem/other");
        final DependencyException failure = new DependencyException("cannot resolve http://example.org/CodeSystem/other");
        doThrow(failure).when(mockCollector).collect(any(), any());
        // when / then
        assertSame(failure, assertThrows(DependencyException.class, () -> visitor.visit(codeSystem, mockCollector)));
    }

    /**
     * References discovered from supplements/conformances are routed through the collector and
     * failures there surface as {@link DependencyException}.
     */
//     @Test
//     void testVisit_codeSystemWithSupplementsAndConformances_routesReferencesThroughCollector() throws DependencyException {
//         // given
//         codeSystem.setUrl("http://example.org/CodeSystem/supp");
//         codeSystem.setStatus(Enumerations.PublicationStatus.ACTIVE);
//         codeSystem.setSupplements("http://hl7.org/fhir/CodeSystem/non-existing");
//         codeSystem.setSupplementedBy("http://hl7.org/fhir/CodeSystem/questionnaire");
//         doThrow(new DependencyException("unresolvable reference")).when(mockCollector).collect(any(), any());
//         // when / then
//         assertThrows(DependencyException.class, () -> visitor.visit(codeSystem, mockCollector));
//         verify(mockCollector, atLeastOnce()).collect(any(), any());
//     }

    /**
     * Second boundary point for the CodeSystem branch focusing on 'fragment' content.
     */
    @Test
    void testVisit_fragmentCodeSystemWithoutReferences_collectsNothing() throws DependencyException {
        // given
        final CodeSystem fragment = new CodeSystem();
        fragment.setUrl("http://example.org/CodeSystem/fragment");
        fragment.setStatus(Enumerations.PublicationStatus.ACTIVE);
        fragment.setContent(CodeSystem.CodeSystemContentMode.FRAGMENT);
        fragment.setCount(0);
        // when
        assertDoesNotThrow(() -> visitor.visit(fragment, mockCollector));
        // then
        verifyNoInteractions(mockCollector);
    }

    @Test
    void testVisit_valueSetWithNullCollector_throwsNullPointerException() {
        // given - a resource that is guaranteed to produce at least one dependency
        final ValueSet vs = newValueSetWithSystem("http://example.org/ValueSet/vs", ADMINISTRATIVE_GENDER_CS_URL);
        // when / then - no null-guard exists for the collector
        assertThrows(NullPointerException.class, () -> visitor.visit(vs, (IDependencyCollector) null));
    }

    @Test
    void testVisit_structureDefinitionWithNullCollector_throwsNullPointerException() {
        // given
        structureDefinition.setUrl("http://example.org/StructureDefinition/p");
        structureDefinition.setType("Patient");
        structureDefinition.setBaseDefinition(PATIENT_STRUCTURE_DEFINITION_URL);
        // when / then
        assertThrows(NullPointerException.class, () -> visitor.visit(structureDefinition, (IDependencyCollector) null));
    }

    /**
     * Contrast case proving that the NPE above really originates from collector usage inside the
     * delegated helpers and not from the switch/logging preamble.
     */
    @Test
    void testVisit_unsupportedResourceWithNullCollector_doesNotThrow() {
        // when / then
        assertDoesNotThrow(() -> visitor.visit(new Patient(), (IDependencyCollector) null));
    }

    @Test
    void testVisit_illegalStateExceptionThrownByCollector_propagatesVerbatim() throws DependencyException {
        // given
        final ValueSet vs = newValueSetWithSystem("http://example.org/ValueSet/vs", ADMINISTRATIVE_GENDER_CS_URL);
        final IllegalStateException failure = new IllegalStateException("collector broken");
        doThrow(failure).when(mockCollector).collect(any(), any());
        // when / then - runtime failures are passed through verbatim
        assertSame(failure, assertThrows(IllegalStateException.class, () -> visitor.visit(vs, mockCollector)));
    }

    @Test
    void testVisit_runtimeExceptionThrownByCollector_abortsTraversalImmediately() throws DependencyException {
        // given
        codeSystem.setSupplements(SUPPLEMENT_URL);
        doThrow(new RuntimeException("boom")).when(mockCollector).collect(any(), any());
        // when
        assertThrows(RuntimeException.class, () -> visitor.visit(codeSystem, mockCollector));
        // then - fail fast, the remaining traversal is not performed
        verify(mockCollector, times(1)).collect(any(), any());
    }

    /**
     * Statelessness check: visiting the same resource repeatedly reports the dependency again.
     */
    @Test
    void testVisit_sameValueSetTwice_collectsTheDependencyAgain() throws DependencyException {
        // given
        final ValueSet vs = newValueSetWithSystem("http://example.org/ValueSet/vs", ADMINISTRATIVE_GENDER_CS_URL);
        // when
        assertDoesNotThrow(() -> {
            visitor.visit(vs, mockCollector);
            visitor.visit(vs, mockCollector);
        });
        // then
        verify(mockCollector, times(2)).collect(ADMINISTRATIVE_GENDER_CS_URL, IDependency.Origin.COMPOSE_CODE_SYSTEM);
    }

    /**
     * Mixed-dispatch regression test: the switch selection happens per invocation and an
     * unsupported resource in the middle does not corrupt the surrounding visits.
     */
    @Test
    void testVisit_mixedResourceSequence_dispatchesEveryResourceIndependently() throws DependencyException {
        // given
        final StructureDefinition profile = new StructureDefinition();
        profile.setBaseDefinition(BASE_DEFINITION_URL);
        final ValueSet vs = newValueSetWithSystem("http://example.org/ValueSet/vs", ADMINISTRATIVE_GENDER_CS_URL);
        final CodeSystem cs = new CodeSystem();
        cs.setSupplements(SUPPLEMENT_URL);
        final Patient patient = new Patient();
        // when
        assertDoesNotThrow(() -> {
            visitor.visit(profile, mockCollector);
            visitor.visit(vs, mockCollector);
            visitor.visit(cs, mockCollector);
            visitor.visit(patient, mockCollector);
        });
        // then - each supported resource contributed its dependency in the given order
        final InOrder inOrder = inOrder(mockCollector);
        inOrder.verify(mockCollector).collect(BASE_DEFINITION_URL, IDependency.Origin.BASE_DEFINITION);
        inOrder.verify(mockCollector).collect(ADMINISTRATIVE_GENDER_CS_URL, IDependency.Origin.COMPOSE_CODE_SYSTEM);
        inOrder.verify(mockCollector).collect(SUPPLEMENT_URL, IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS);
    }

    /**
     * References discovered from supplements are routed through the collector and
     * failures there surface as {@link DependencyException}.
     */
    @Test
    void testVisit_codeSystemWithSupplements_routesReferencesThroughCollector() throws DependencyException {
        // given
        codeSystem.setUrl("http://example.org/CodeSystem/supp");
        codeSystem.setStatus(Enumerations.PublicationStatus.ACTIVE);
        codeSystem.setSupplements("http://hl7.org/fhir/CodeSystem/non-existing");
        doThrow(new DependencyException("unresolvable reference")).when(mockCollector).collect(any(), any());
        // when / then
        assertThrows(DependencyException.class, () -> visitor.visit(codeSystem, mockCollector));
        verify(mockCollector, atLeastOnce()).collect(any(), any());
    }
}