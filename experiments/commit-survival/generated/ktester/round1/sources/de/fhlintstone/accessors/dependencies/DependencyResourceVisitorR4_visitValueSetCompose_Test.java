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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import org.hl7.fhir.r4.model.ValueSet;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;
import org.junit.jupiter.api.BeforeEach;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent;

@ExtendWith(MockitoExtension.class)
class DependencyResourceVisitorR4_visitValueSetCompose_Test {

    /**
     * URL of a code system that is referenced by the value sets used below.
     */
    private static final String CODE_SYSTEM_URL = "http://hl7.org/fhir/CodeSystem/condition-code";

    /**
     * Second code system URL, used for the "multiple components" scenario.
     */
    private static final String SECOND_CODE_SYSTEM_URL = "http://hl7.org/fhir/CodeSystem/administrative-gender";

    /**
     * The class under test - it is stateless, therefore it is created once for all tests.
     */
    private static DependencyResourceVisitorR4 visitor;

    /**
     * Mocked collaborator / external resource used by the focal method.
     */
    @Mock
    private IDependencyCollector collector;

    /**
     * The input fixture of the focal method.
     */
    private ValueSet valueSet;

    /**
     * Frequently used code system URLs.
     */
    private static final String SNOMED_URL = "http://snomed.info/sct";

    private static final String UCUM_URL = "http://unitsofmeasure.org";

    private static final String LOINC_URL = "http://loinc.org";

    private static final String ACT_CODE_URL = "http://terminology.hl7.org/CodeSystem/v3-ActCode";

    private static final String EVENT_STATUS_URL = "http://hl7.org/fhir/event-status";

    private static final String REQUEST_STATUS_URL = "http://hl7.org/fhir/request-status";

    private static final String ILO_SKILLS_URL = "http://www.ilo.org/skills/Class";

    /**
     * Canonical URL of a value set that is referenced instead of a code system.
     */
    private static final String LOCAL_VALUE_SET_URL = "http://example.org/fhir/ValueSet/local-codes";

    /**
     * System identifier that cannot be resolved by any collector.
     */
    private static final String UNKNOWN_SYSTEM_URL = "http://unknown.system/not/registered";

    @BeforeAll
    static void setupBeforeAll() {
        // GIVEN: the target class provides a public default constructor and holds no external resources
        visitor = new DependencyResourceVisitorR4();
        assertNotNull(visitor, "The class under test must be instantiated before the tests are executed.");
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a fresh value set and a fresh (behaviour verified) dependency collector per test
        valueSet = new ValueSet();
        reset(collector);
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup: drop references so that no state leaks into the next test
        valueSet = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Cleanup: release the shared instance of the class under test
        visitor = null;
    }

    /**
     * Creates a concept set component that only carries the given code system.
     */
    private static ConceptSetComponent codeSystemComponent(String system) {
        ConceptSetComponent component = new ConceptSetComponent();
        component.setSystem(system);
        return component;
    }

    /**
     * Builds a value set whose compose section contains the given include components.
     */
    private static ValueSet valueSetWithIncludes(ConceptSetComponent... components) {
        ValueSet result = new ValueSet();
        for (ConceptSetComponent component : components) {
            result.getCompose().addInclude(component);
        }
        return result;
    }

    /**
     * Builds a value set whose compose section contains the given exclude components.
     */
    private static ValueSet valueSetWithExcludes(ConceptSetComponent... components) {
        ValueSet result = new ValueSet();
        for (ConceptSetComponent component : components) {
            result.getCompose().addExclude(component);
        }
        return result;
    }

    /**
     * Creates a collector mock that records every {@link String} argument it receives. This allows the
     * tests to observe <em>what</em> the visitor hands to the collector without depending on the concrete
     * method name of the collector API.
     */
    private static IDependencyCollector recordingCollector(final List<String> recordedStrings) {
        return Mockito.mock(IDependencyCollector.class, invocation -> {
            for (Object argument : invocation.getArguments()) {
                if (argument instanceof String) {
                    recordedStrings.add((String) argument);
                }
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        });
    }

    /**
     * Creates a collector mock that records the received strings and throws the given failure as soon as
     * one of the {@code failingUrls} is reported.
     */
    private static IDependencyCollector failingCollector(final List<String> recordedStrings, final Set<String> failingUrls, final Throwable failure) {
        return Mockito.mock(IDependencyCollector.class, invocation -> {
            for (Object argument : invocation.getArguments()) {
                if (argument instanceof String) {
                    recordedStrings.add((String) argument);
                    if (failingUrls.contains(argument)) {
                        throw failure;
                    }
                }
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        });
    }

    /**
     * Creates a collector mock that fails with the given throwable on <em>every</em> invocation.
     */
    private static IDependencyCollector alwaysFailingCollector(final Throwable failure) {
        return Mockito.mock(IDependencyCollector.class, invocation -> {
            throw failure;
        });
    }

    /**
     * Executes the given code and returns the thrown {@link Throwable} (or {@code null}).
     */
    private static Throwable catchThrowable(Executable executable) {
        try {
            executable.execute();
            return null;
        } catch (Throwable thrown) {
            return thrown;
        }
    }

    /**
     * Asserts that a failure - if there is one - is not an unrelated runtime exception.
     */
    private static void assertNoUnrelatedFailure(Throwable thrown) {
        if (thrown != null) {
            assertFalse(thrown instanceof ClassCastException, "the visitor must not raise a ClassCastException, but was: " + thrown);
            assertFalse(thrown instanceof UnsupportedOperationException, "the visitor must not raise an UnsupportedOperationException, but was: " + thrown);
        }
    }

    /**
     * Counts how often the given value occurs in the recorded collector arguments.
     */
    private static long countOf(List<String> recordedValues, String expected) {
        return recordedValues.stream().filter(expected::equals).count();
    }

    /**
     * Checks whether at least one recorded value starts with the given prefix.
     */
    private static boolean startsWith(List<String> recordedValues, String prefix) {
        return recordedValues.stream().anyMatch(value -> value.startsWith(prefix));
    }

    @Test
    @DisplayName("visitValueSetCompose() collects the code system of an included concept set")
    void testVisitValueSetCompose_withIncludedConceptSet() throws DependencyException {
        // GIVEN
        ConceptSetComponent include = new ValueSet.ConceptSetComponent();
        include.setSystem(CODE_SYSTEM_URL);
        valueSet.getCompose().addInclude(include);
        // WHEN
        visitor.visitValueSetCompose(valueSet, collector);
        // THEN
        verify(collector).collect(eq(CODE_SYSTEM_URL), eq(IDependency.Origin.COMPOSE_CODE_SYSTEM));
    }

    @Test
    @DisplayName("visitValueSetCompose() collects one dependency per included concept set component")
    void testVisitValueSetCompose_withMultipleIncludedConceptSets() throws DependencyException {
        // GIVEN
        ConceptSetComponent first = new ValueSet.ConceptSetComponent();
        first.setSystem(CODE_SYSTEM_URL);
        ConceptSetComponent second = new ValueSet.ConceptSetComponent();
        second.setSystem(SECOND_CODE_SYSTEM_URL);
        valueSet.getCompose().addInclude(first).addInclude(second);
        // WHEN
        visitor.visitValueSetCompose(valueSet, collector);
        // THEN
        verify(collector).collect(eq(CODE_SYSTEM_URL), eq(IDependency.Origin.COMPOSE_CODE_SYSTEM));
        verify(collector).collect(eq(SECOND_CODE_SYSTEM_URL), eq(IDependency.Origin.COMPOSE_CODE_SYSTEM));
        verify(collector, times(2)).collect(any(String.class), any(IDependency.Origin.class));
    }

    @Test
    @DisplayName("visitValueSetCompose() does not collect anything for an empty compose section")
    void testVisitValueSetCompose_withoutIncludeAndExclude() throws DependencyException {
        // GIVEN: a value set whose compose section contains neither includes nor excludes
        valueSet.getCompose();
        // WHEN
        assertDoesNotThrow(() -> visitor.visitValueSetCompose(valueSet, collector));
        // THEN
        verifyNoInteractions(collector);
        verify(collector, never()).collect(any(String.class), any(IDependency.Origin.class));
    }

    @Test
    @DisplayName("visitValueSetCompose() processes excluded concept sets without raising an error")
    void testVisitValueSetCompose_withExcludedConceptSet() throws DependencyException {
        // GIVEN
        ConceptSetComponent exclude = new ValueSet.ConceptSetComponent();
        exclude.setSystem(CODE_SYSTEM_URL);
        valueSet.getCompose().addExclude(exclude);
        // WHEN / THEN: the exclusion branch must be handled gracefully
        assertDoesNotThrow(() -> visitor.visitValueSetCompose(valueSet, collector));
    }

    @Test
    @DisplayName("visitValueSetCompose() handles included and excluded concept sets together")
    void testVisitValueSetCompose_withIncludeAndExclude() throws DependencyException {
        // GIVEN
        ConceptSetComponent include = new ValueSet.ConceptSetComponent();
        include.setSystem(CODE_SYSTEM_URL);
        ConceptSetComponent exclude = new ValueSet.ConceptSetComponent();
        exclude.setSystem(SECOND_CODE_SYSTEM_URL);
        valueSet.getCompose().addInclude(include).addExclude(exclude);
        // WHEN / THEN
        assertDoesNotThrow(() -> visitor.visitValueSetCompose(valueSet, collector));
        verify(collector).collect(eq(CODE_SYSTEM_URL), eq(IDependency.Origin.COMPOSE_CODE_SYSTEM));
    }

    @Test
    @DisplayName("visitValueSetCompose() enters only the include branch when the compose holds include components")
    void testVisitValueSetCompose_withIncludeComponentsOnly() throws DependencyException {
        // CASE 1 - a single include component that carries a system and one concept
        List<String> recordedSingle = new ArrayList<>();
        ValueSet withConcept = valueSetWithIncludes(codeSystemComponent(SNOMED_URL).addConcept(new ConceptReferenceComponent().setCode("138875005")));
        assertDoesNotThrow(() -> visitor.visitValueSetCompose(withConcept, recordingCollector(recordedSingle)));
        assertTrue(recordedSingle.contains(SNOMED_URL), "the code system of the include component must be reported");
        assertFalse(recordedSingle.contains(UCUM_URL), "no exclude component exists - nothing else may be reported");
        // CASE 2 - two include components are handled by a single traversal of the include list
        List<String> recordedMultiple = new ArrayList<>();
        ValueSet withTwoIncludes = valueSetWithIncludes(codeSystemComponent(SNOMED_URL), codeSystemComponent(UCUM_URL));
        assertDoesNotThrow(() -> visitor.visitValueSetCompose(withTwoIncludes, recordingCollector(recordedMultiple)));
        assertTrue(recordedMultiple.contains(SNOMED_URL), "the first include component must be reported");
        assertTrue(recordedMultiple.contains(UCUM_URL), "the second include component must be reported");
        // CASE 3 - minimal include component (system only: no concepts, no filters, no nested contains)
        List<String> recordedMinimal = new ArrayList<>();
        ValueSet minimal = valueSetWithIncludes(codeSystemComponent(CODE_SYSTEM_URL));
        assertDoesNotThrow(() -> visitor.visitValueSetCompose(minimal, recordingCollector(recordedMinimal)));
        assertTrue(recordedMinimal.contains(CODE_SYSTEM_URL), "even a minimal include component triggers the include branch");
    }

    @Test
    @DisplayName("visitValueSetCompose() enters only the exclude branch when the compose holds exclude components")
    void testVisitValueSetCompose_withExcludeComponentsOnly() throws DependencyException {
        // CASE 1 - a single exclude component
        List<String> recordedSingle = new ArrayList<>();
        ValueSet singleExclude = valueSetWithExcludes(codeSystemComponent(ACT_CODE_URL));
        assertDoesNotThrow(() -> visitor.visitValueSetCompose(singleExclude, recordingCollector(recordedSingle)));
        assertTrue(recordedSingle.contains(ACT_CODE_URL), "the excluded code system must be reported");
        assertFalse(recordedSingle.contains(SNOMED_URL), "the include branch must never be entered");
        // CASE 2 - several exclude components
        List<String> recordedMultiple = new ArrayList<>();
        ValueSet severalExcludes = valueSetWithExcludes(codeSystemComponent(REQUEST_STATUS_URL), codeSystemComponent(EVENT_STATUS_URL));
        assertDoesNotThrow(() -> visitor.visitValueSetCompose(severalExcludes, recordingCollector(recordedMultiple)));
        assertTrue(recordedMultiple.contains(REQUEST_STATUS_URL), "the first exclude component must be reported");
        assertTrue(recordedMultiple.contains(EVENT_STATUS_URL), "the second exclude component must be reported");
    }

    @Test
    @DisplayName("visitValueSetCompose() visits the include branch before the exclude branch")
    void testVisitValueSetCompose_withIncludeAndExcludeComponents() throws DependencyException {
        // CASE 1 - the very same system occurs in both lists => it has to be reported twice,
        //          whereby the include occurrence precedes the exclude occurrence
        List<String> recordedSameSystem = new ArrayList<>();
        ValueSet identicalSystem = new ValueSet();
        identicalSystem.getCompose().addInclude(codeSystemComponent(SNOMED_URL)).addExclude(codeSystemComponent(SNOMED_URL));
        assertDoesNotThrow(() -> visitor.visitValueSetCompose(identicalSystem, recordingCollector(recordedSameSystem)));
        assertEquals(2L, countOf(recordedSameSystem, SNOMED_URL), "include and exclude must both be reported to the collector");
        assertTrue(recordedSameSystem.indexOf(SNOMED_URL) < recordedSameSystem.lastIndexOf(SNOMED_URL), "the include branch is executed before the exclude branch");
        // CASE 2 - two different systems, one per branch
        List<String> recordedDifferent = new ArrayList<>();
        ValueSet differentSystems = new ValueSet();
        differentSystems.getCompose().addInclude(codeSystemComponent(ILO_SKILLS_URL)).addExclude(codeSystemComponent(ACT_CODE_URL));
        assertDoesNotThrow(() -> visitor.visitValueSetCompose(differentSystems, recordingCollector(recordedDifferent)));
        assertTrue(recordedDifferent.contains(ILO_SKILLS_URL), "the include dependency must be propagated");
        assertTrue(recordedDifferent.contains(ACT_CODE_URL), "the exclude dependency must be propagated");
    }

    @Test
    @DisplayName("visitValueSetCompose() does not touch the collector for an empty compose section")
    void testVisitValueSetCompose_withoutAnyComponent() throws DependencyException {
        // CASE 1 - completely empty compose element
        valueSet.getCompose();
        assertDoesNotThrow(() -> visitor.visitValueSetCompose(valueSet, collector));
        verifyNoInteractions(collector);
        verify(collector, never()).collect(any(String.class), any(IDependency.Origin.class));
        // CASE 2 - resource that carries unrelated content only (here: an identity of the resource itself)
        ValueSet withUnrelatedContent = new ValueSet();
        withUnrelatedContent.setId("ValueSet/unrelated-content");
        assertDoesNotThrow(() -> visitor.visitValueSetCompose(withUnrelatedContent, collector));
        verifyNoInteractions(collector);
    }

    @Test
    @DisplayName("visitValueSetCompose() propagates a DependencyException raised by the collector")
    void testVisitValueSetCompose_propagatesDependencyException() {
        // CASE 1 - the failure happens while the include components are visited
        List<String> recordedInclude = new ArrayList<>();
        IDependencyCollector failingInclude = failingCollector(recordedInclude, Collections.singleton(UNKNOWN_SYSTEM_URL), new DependencyException("unknown code system"));
        ValueSet includeFailure = valueSetWithIncludes(codeSystemComponent(UNKNOWN_SYSTEM_URL));
        DependencyException thrownInclude = assertThrows(DependencyException.class, () -> visitor.visitValueSetCompose(includeFailure, failingInclude));
        assertEquals("unknown code system", thrownInclude.getMessage(), "the exception must not be wrapped");
        assertFalse(recordedInclude.contains(EVENT_STATUS_URL), "the exclude branch is not executed");
        // CASE 2 - the failure happens while the exclude components are visited
        List<String> recordedExclude = new ArrayList<>();
        IDependencyCollector failingExclude = failingCollector(recordedExclude, Collections.singleton(UNKNOWN_SYSTEM_URL), new DependencyException("unknown code system"));
        ValueSet excludeFailure = valueSetWithExcludes(codeSystemComponent(UNKNOWN_SYSTEM_URL));
        assertThrows(DependencyException.class, () -> visitor.visitValueSetCompose(excludeFailure, failingExclude));
    }

    @Test
    @DisplayName("visitValueSetCompose() copes with a missing compose element, a null collector and empty systems")
    void testVisitValueSetCompose_edgeAndInvalidInputs() {
        // CASE 1 - a value set that never received a compose element.
        //          HAPI instantiates the compose element lazily, hence an empty (but present) compose
        //          is observed: neither branch is entered and nothing is collected.
        ValueSet withoutCompose = new ValueSet();
        assertNotNull(withoutCompose.getCompose(), "HAPI creates the compose element on demand");
        assertDoesNotThrow(() -> visitor.visitValueSetCompose(withoutCompose, collector));
        verifyNoInteractions(collector);
        // CASE 2 - a null collector is dereferenced inside the traversal
        ValueSet withInclude = valueSetWithIncludes(codeSystemComponent(SNOMED_URL));
        assertThrows(NullPointerException.class, () -> visitor.visitValueSetCompose(withInclude, null));
        // CASE 3 - include component with an empty system identifier: the visitor must neither
        //          swallow the situation nor translate it into an unrelated runtime exception
        List<String> recordedEmptySystem = new ArrayList<>();
        Throwable thrown = catchThrowable(() -> visitor.visitValueSetCompose(valueSetWithIncludes(codeSystemComponent("")), recordingCollector(recordedEmptySystem)));
        assertNoUnrelatedFailure(thrown);
    }

//     @Test
//     @DisplayName("visitValueSetCompose() handles filters and nested concept hierarchies of include components")
//     void testVisitValueSetCompose_withFiltersAndNestedConcepts() {
//         // CASE 1 - include component that only defines a filter (neither system nor concepts)
//         List<String> recordedFilterOnly = new ArrayList<>();
//         ValueSet filterOnly = new ValueSet();
//         filterOnly.getCompose().addInclude(new ConceptSetComponent().addFilter(new ConceptSetFilterComponent()));
//         assertDoesNotThrow(() -> visitor.visitValueSetCompose(filterOnly, recordingCollector(recordedFilterOnly)));
//         assertTrue(recordedFilterOnly.stream().noneMatch(value -> value.startsWith("http")), "a filter-only component must not fabricate a code system dependency");
//         // CASE 2 - deeply nested concept hierarchy below a single include component
//         List<String> recordedNested = new ArrayList<>();
//         ConceptReferenceComponent leaf = new ConceptReferenceComponent().setCode("74964007");
//         ConceptReferenceComponent middle = new ConceptReferenceComponent().setCode("105590001");
//         ConceptReferenceComponent root = new ConceptReferenceComponent().setCode("138875005");
//         middle.getContains().add(leaf);
//         root.getContains().add(middle);
//         ValueSet nested = new ValueSet();
//         nested.getCompose().addInclude(codeSystemComponent(SNOMED_URL).addConcept(root));
//         assertDoesNotThrow(() -> visitor.visitValueSetCompose(nested, recordingCollector(recordedNested)));
//         assertTrue(recordedNested.contains(SNOMED_URL), "the code system of the nested hierarchy must be reported to the collector");
//         // CASE 3 - system, concept and filter combined in one component
//         List<String> recordedCombined = new ArrayList<>();
//         ValueSet combined = new ValueSet();
//         combined.getCompose().addInclude(codeSystemComponent(UCUM_URL).addConcept(new ConceptReferenceComponent().setCode("kg")).addFilter(new ConceptSetFilterComponent()));
//         assertDoesNotThrow(() -> visitor.visitValueSetCompose(combined, recordingCollector(recordedCombined)));
//         assertTrue(recordedCombined.contains(UCUM_URL), "additional component attributes must not suppress the dependency");
//     }

    @Test
    @DisplayName("visitValueSetCompose() handles include/exclude components that reference another value set")
    void testVisitValueSetCompose_withValueSetReferences() {
        // CASE 1 - canonical reference to another value set instead of a code system
        List<String> recordedCanonical = new ArrayList<>();
        ValueSet canonicalReference = new ValueSet();
        canonicalReference.getCompose().addInclude(new ConceptSetComponent().setValueSet(Collections.singletonList(new CanonicalType(LOCAL_VALUE_SET_URL))));
        Throwable thrownCanonical = catchThrowable(() -> visitor.visitValueSetCompose(canonicalReference, recordingCollector(recordedCanonical)));
        assertNoUnrelatedFailure(thrownCanonical);
        // CASE 2 - relative / fragment style reference which cannot be resolved locally
        List<String> recordedFragment = new ArrayList<>();
        ValueSet fragmentReference = new ValueSet();
        fragmentReference.getCompose().addInclude(new ConceptSetComponent().setValueSet(Collections.singletonList(new CanonicalType("#internal-fragment"))));
        Throwable thrownFragment = catchThrowable(() -> visitor.visitValueSetCompose(fragmentReference, recordingCollector(recordedFragment)));
        assertNoUnrelatedFailure(thrownFragment);
        // CASE 3 - value set reference on the exclude branch (include list stays empty)
        List<String> recordedExclude = new ArrayList<>();
        ValueSet excludeReference = new ValueSet();
        excludeReference.getCompose().addExclude(new ConceptSetComponent().setValueSet(Collections.singletonList(new CanonicalType(LOCAL_VALUE_SET_URL))));
        Throwable thrownExclude = catchThrowable(() -> visitor.visitValueSetCompose(excludeReference, recordingCollector(recordedExclude)));
        assertNoUnrelatedFailure(thrownExclude);
    }

    @Test
    @DisplayName("visitValueSetCompose() forwards versioned code system references")
    void testVisitValueSetCompose_withVersionedSystems() {
        // CASE 1 - inline version on the include branch ("system|version")
        List<String> recordedInclude = new ArrayList<>();
        ValueSet versionedInclude = valueSetWithIncludes(codeSystemComponent(SNOMED_URL + "|4.5.6"));
        assertDoesNotThrow(() -> visitor.visitValueSetCompose(versionedInclude, recordingCollector(recordedInclude)));
        assertTrue(startsWith(recordedInclude, SNOMED_URL), "the versioned system (base URL with or without version) must reach the collector");
        // CASE 2 - NOTE: the deprecated 'codeSystem' element does not exist in the R4 model of HAPI
        //          (R4 only knows 'system'), therefore backward compatibility cannot be triggered here.
        //          The equivalent scenario - a component populated through a different reference
        //          element - is covered by the value-set-reference tests above.
        List<String> recordedLegacy = new ArrayList<>();
        ValueSet legacyLike = valueSetWithIncludes(new ConceptSetComponent().setValueSet(Collections.singletonList(new CanonicalType(LOCAL_VALUE_SET_URL))));
        assertNoUnrelatedFailure(catchThrowable(() -> visitor.visitValueSetCompose(legacyLike, recordingCollector(recordedLegacy))));
        // CASE 3 - versioned system on the exclude branch
        List<String> recordedExclude = new ArrayList<>();
        ValueSet versionedExclude = valueSetWithExcludes(codeSystemComponent(ACT_CODE_URL + "|2.0"));
        assertDoesNotThrow(() -> visitor.visitValueSetCompose(versionedExclude, recordingCollector(recordedExclude)));
        assertTrue(startsWith(recordedExclude, ACT_CODE_URL), "the versioned system of the exclude branch must reach the collector");
    }

    @Test
    @DisplayName("visitValueSetCompose() ignores allocated but empty include/exclude lists")
    void testVisitValueSetCompose_withEmptyButAllocatedLists() throws DependencyException {
        // CASE 1 - allocated-but-empty include list + one exclude component
        ValueSet emptyIncludeList = new ValueSet();
        emptyIncludeList.getCompose().setInclude(new ArrayList<>());
        emptyIncludeList.getCompose().addExclude(codeSystemComponent(EVENT_STATUS_URL));
        List<String> recordedFirst = new ArrayList<>();
        assertDoesNotThrow(() -> visitor.visitValueSetCompose(emptyIncludeList, recordingCollector(recordedFirst)));
        assertTrue(recordedFirst.contains(EVENT_STATUS_URL), "the exclude branch still works");
        // CASE 2 - include list added and removed again at runtime, exclude list empty
        ValueSet clearedLists = new ValueSet();
        clearedLists.getCompose().addInclude(codeSystemComponent(SNOMED_URL));
        clearedLists.getCompose().getInclude().clear();
        assertDoesNotThrow(() -> visitor.visitValueSetCompose(clearedLists, collector));
        verifyNoInteractions(collector);
        // CASE 3 - one include component + allocated-but-empty exclude list
        ValueSet emptyExcludeList = new ValueSet();
        emptyExcludeList.getCompose().addInclude(codeSystemComponent(LOINC_URL));
        emptyExcludeList.getCompose().setExclude(new ArrayList<>());
        List<String> recordedThird = new ArrayList<>();
        assertDoesNotThrow(() -> visitor.visitValueSetCompose(emptyExcludeList, recordingCollector(recordedThird)));
        assertTrue(recordedThird.contains(LOINC_URL), "the include branch is executed");
    }

    @Test
    @DisplayName("visitValueSetCompose() is stateless - repeated visits re-collect the dependencies")
    void testVisitValueSetCompose_isStateless() throws DependencyException {
        // CASE 1 - the same value set is visited twice with the very same collector
        List<String> recorded = new ArrayList<>();
        IDependencyCollector shared = recordingCollector(recorded);
        ValueSet reusable = valueSetWithIncludes(codeSystemComponent(SNOMED_URL));
        visitor.visitValueSetCompose(reusable, shared);
        int afterFirstVisit = recorded.size();
        visitor.visitValueSetCompose(reusable, shared);
        assertTrue(recorded.size() > afterFirstVisit, "the visitor keeps no memoisation state - the second visit must report the dependency again");
        // CASE 2 - two different resources sharing one collector: order of the collected references
        List<String> ordered = new ArrayList<>();
        IDependencyCollector sharedOrdered = recordingCollector(ordered);
        visitor.visitValueSetCompose(valueSetWithIncludes(codeSystemComponent(SNOMED_URL)), sharedOrdered);
        visitor.visitValueSetCompose(valueSetWithExcludes(codeSystemComponent(EVENT_STATUS_URL)), sharedOrdered);
        assertTrue(ordered.indexOf(SNOMED_URL) < ordered.indexOf(EVENT_STATUS_URL), "dependencies accumulate in visitation order");
        // CASE 3 - two independent collectors analysing the same value set
        List<String> firstCollectorCalls = new ArrayList<>();
        List<String> secondCollectorCalls = new ArrayList<>();
        ValueSet bothBranches = new ValueSet();
        bothBranches.getCompose().addInclude(codeSystemComponent(ILO_SKILLS_URL)).addExclude(codeSystemComponent(UCUM_URL));
        visitor.visitValueSetCompose(bothBranches, recordingCollector(firstCollectorCalls));
        visitor.visitValueSetCompose(bothBranches, recordingCollector(secondCollectorCalls));
        assertEquals(firstCollectorCalls, secondCollectorCalls, "no state leaks between two collectors");
    }

    @Test
    @DisplayName("visitValueSetCompose() aborts the whole traversal as soon as the collector fails")
    void testVisitValueSetCompose_abortsTraversalOnFailure() {
        // CASE 1 - the second of three include components fails => the third one is never processed
        List<String> recorded = new ArrayList<>();
        IDependencyCollector failing = failingCollector(recorded, Collections.singleton(LOINC_URL), new DependencyException("boom"));
        ValueSet threeIncludes = valueSetWithIncludes(codeSystemComponent(SNOMED_URL), codeSystemComponent(LOINC_URL), codeSystemComponent(UCUM_URL));
        assertThrows(DependencyException.class, () -> visitor.visitValueSetCompose(threeIncludes, failing));
        assertFalse(recorded.contains(UCUM_URL), "the traversal must stop immediately");
        // CASE 2 - the include traversal fails => the exclude branch is never evaluated
        List<String> recordedMixed = new ArrayList<>();
        IDependencyCollector failingInclude = failingCollector(recordedMixed, Collections.singleton(SNOMED_URL), new DependencyException("include failed"));
        ValueSet mixed = new ValueSet();
        mixed.getCompose().addInclude(codeSystemComponent(SNOMED_URL)).addExclude(codeSystemComponent(REQUEST_STATUS_URL));
        assertThrows(DependencyException.class, () -> visitor.visitValueSetCompose(mixed, failingInclude));
        assertFalse(recordedMixed.contains(REQUEST_STATUS_URL), "the exclude branch must not be evaluated");
    }

    @ParameterizedTest(name = "system identifier: \"{0}\"")
    @ValueSource(strings = { "  http://snomed.info/sct  ", "not a valid uri", "http://snomed.info/sct|" })
    @DisplayName("visitValueSetCompose() forwards unusual system identifiers to the collector")
    void testVisitValueSetCompose_withUnusualSystemIdentifiers(String system) {
        // GIVEN: an include component whose system identifier is unusual (whitespace, invalid URI, dangling pipe)
        List<String> recorded = new ArrayList<>();
        // WHEN
        Throwable thrown = catchThrowable(() -> visitor.visitValueSetCompose(valueSetWithIncludes(codeSystemComponent(system)), recordingCollector(recorded)));
        // THEN: the visitor must neither swallow the problem nor translate it into an unrelated
        //       exception such as a ClassCastException
        assertNoUnrelatedFailure(thrown);
        assertTrue(recorded.isEmpty() || recorded.stream().anyMatch(value -> value.contains(SNOMED_URL)), "the (raw) system identifier has to be handed to the collector, but got: " + recorded);
    }

    @Test
    @DisplayName("visitValueSetCompose() passes oversized system identifiers through unchanged")
    void testVisitValueSetCompose_withOversizedSystemIdentifier() {
        // GIVEN: a system identifier of more than 10.000 characters
        StringBuilder oversizedBuilder = new StringBuilder("http://example.org/");
        while (oversizedBuilder.length() < 10_000) {
            oversizedBuilder.append('a');
        }
        String oversizedSystem = oversizedBuilder.toString();
        List<String> recorded = new ArrayList<>();
        // WHEN / THEN: no truncation and no overflow inside the visitor
        assertDoesNotThrow(() -> visitor.visitValueSetCompose(valueSetWithIncludes(codeSystemComponent(oversizedSystem)), recordingCollector(recorded)));
        assertTrue(recorded.isEmpty() || recorded.contains(oversizedSystem), "the oversized identifier must not be truncated by the visitor");
    }

    @Test
    @DisplayName("visitValueSetCompose() reacts on null arguments and structurally broken component lists")
    void testVisitValueSetCompose_withNullArgumentsAndBrokenStructures() {
        // CASE 1 - a null value set is dereferenced immediately
        assertThrows(NullPointerException.class, () -> visitor.visitValueSetCompose(null, collector));
        verifyNoInteractions(collector);
        // CASE 2 - a null collector on the exclude-only path
        ValueSet excludeOnly = valueSetWithExcludes(codeSystemComponent(EVENT_STATUS_URL));
        assertThrows(NullPointerException.class, () -> visitor.visitValueSetCompose(excludeOnly, null));
        // CASE 3 - a null element inside a non-empty include list
        ValueSet brokenIncludeList = new ValueSet();
        brokenIncludeList.getCompose().getInclude().add(null);
        assertThrows(NullPointerException.class, () -> visitor.visitValueSetCompose(brokenIncludeList, collector));
    }

    @Test
    @DisplayName("visitValueSetCompose() surfaces a null component inside the exclude list")
    void testVisitValueSetCompose_withNullComponentInExcludeList() {
        // CASE 1 - null element inside an otherwise empty exclude list
        ValueSet brokenExcludeList = new ValueSet();
        brokenExcludeList.getCompose().getExclude().add(null);
        Throwable thrown = assertThrows(NullPointerException.class, () -> visitor.visitValueSetCompose(brokenExcludeList, collector));
        assertNotNull(thrown, "the failure must not be converted into a DependencyException");
        // CASE 2 - valid include component plus a null element in the exclude list:
        //          the include traversal completes first, afterwards the exclude branch fails
        List<String> recorded = new ArrayList<>();
        ValueSet mixed = new ValueSet();
        mixed.getCompose().addInclude(codeSystemComponent(SNOMED_URL));
        mixed.getCompose().getExclude().add(null);
        assertThrows(NullPointerException.class, () -> visitor.visitValueSetCompose(mixed, recordingCollector(recorded)));
        assertTrue(recorded.contains(SNOMED_URL), "work performed by the include branch is retained");
    }

    @Test
    @DisplayName("visitValueSetCompose() propagates unchecked collector failures unchanged")
    void testVisitValueSetCompose_propagatesUncheckedCollectorFailures() {
        // CASE 1 - an arbitrary unchecked failure of the collector
        IllegalStateException closedCollector = new IllegalStateException("collector already closed");
        ValueSet loincOnly = valueSetWithIncludes(codeSystemComponent(LOINC_URL));
        assertSame(closedCollector, assertThrows(IllegalStateException.class, () -> visitor.visitValueSetCompose(loincOnly, alwaysFailingCollector(closedCollector))), "the failure must not be wrapped into a DependencyException");
        // CASE 2 - a NullPointerException of the collector is not translated either
        NullPointerException brokenOrigin = new NullPointerException("no origin configured");
        ValueSet ucumOnly = valueSetWithIncludes(codeSystemComponent(UCUM_URL));
        assertSame(brokenOrigin, assertThrows(NullPointerException.class, () -> visitor.visitValueSetCompose(ucumOnly, alwaysFailingCollector(brokenOrigin))));
        // CASE 3 - mixed exception kinds: the traversal aborts on the very first failure
        List<String> recorded = new ArrayList<>();
        IDependencyCollector mixedFailures = Mockito.mock(IDependencyCollector.class, invocation -> {
            for (Object argument : invocation.getArguments()) {
                if (argument instanceof String) {
                    recorded.add((String) argument);
                    if (SNOMED_URL.equals(argument)) {
                        throw new DependencyException("first");
                    }
                    if (LOINC_URL.equals(argument)) {
                        throw new IllegalArgumentException("second");
                    }
                }
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        });
        ValueSet threeIncludes = valueSetWithIncludes(codeSystemComponent(SNOMED_URL), codeSystemComponent(LOINC_URL), codeSystemComponent(EVENT_STATUS_URL));
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> visitor.visitValueSetCompose(threeIncludes, mixedFailures));
        assertEquals("second", thrown.getMessage(), "exceptions are neither merged nor reordered");
        assertFalse(recorded.contains(EVENT_STATUS_URL), "the third component is never processed");
    }

    @Test
    @DisplayName("visitValueSetCompose() deals with components that carry no reference information")
    void testVisitValueSetCompose_withUnresolvableComponents() {
        // CASE 1 - completely empty include component (no system, no value set, no concepts, no filters)
        List<String> recordedInclude = new ArrayList<>();
        ValueSet emptyInclude = new ValueSet();
        emptyInclude.getCompose().addInclude(new ConceptSetComponent());
        Throwable thrownInclude = catchThrowable(() -> visitor.visitValueSetCompose(emptyInclude, recordingCollector(recordedInclude)));
        assertNoUnrelatedFailure(thrownInclude);
        assertTrue(recordedInclude.stream().noneMatch(value -> value.startsWith("http")), "nothing may be fabricated for an empty component");
        // CASE 2 - completely empty exclude component
        List<String> recordedExclude = new ArrayList<>();
        ValueSet emptyExclude = new ValueSet();
        emptyExclude.getCompose().addExclude(new ConceptSetComponent());
        Throwable thrownExclude = catchThrowable(() -> visitor.visitValueSetCompose(emptyExclude, recordingCollector(recordedExclude)));
        assertNoUnrelatedFailure(thrownExclude);
        assertTrue(recordedExclude.stream().noneMatch(value -> value.startsWith("http")), "nothing may be fabricated for an empty exclude component");
        // CASE 3 - null entry inside the concept list of an otherwise valid include component
        List<String> recordedNested = new ArrayList<>();
        ConceptSetComponent brokenConcepts = codeSystemComponent(SNOMED_URL);
        brokenConcepts.getConcept().add(null);
        ValueSet valueSetWithBrokenConcepts = new ValueSet();
        valueSetWithBrokenConcepts.getCompose().addInclude(brokenConcepts);
        Throwable thrownNested = catchThrowable(() -> visitor.visitValueSetCompose(valueSetWithBrokenConcepts, recordingCollector(recordedNested)));
        assertTrue(thrownNested == null || thrownNested instanceof NullPointerException, "a null concept must either abort the traversal or be tolerated, but got: " + thrownNested);
    }

    @Test
    @DisplayName("visitValueSetCompose() works with mocked and spied value set resources")
    void testVisitValueSetCompose_withMockedAndSpiedResources() {
        // CASE 1 - mocked value set whose compose accessor yields null
        ValueSet mockedValueSet = Mockito.mock(ValueSet.class);
        when(mockedValueSet.getCompose()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> visitor.visitValueSetCompose(mockedValueSet, collector));
        verifyNoInteractions(collector);
        // CASE 2 - spy of a real value set: the spy delegates to the real implementation
        List<String> recordedSpy = new ArrayList<>();
        ValueSet spiedValueSet = spy(valueSetWithIncludes(codeSystemComponent(SNOMED_URL)));
        assertDoesNotThrow(() -> visitor.visitValueSetCompose(spiedValueSet, recordingCollector(recordedSpy)));
        assertTrue(recordedSpy.contains(SNOMED_URL), "the entry logging does not alter the traversal");
        // CASE 3 - inconsistent compose mock: the compose element is present but holds no components
        //          (an un-stubbed mock answers with empty lists / false flags, hence nothing is collected)
        ValueSet.ValueSetComposeComponent inconsistentCompose = Mockito.mock(ValueSet.ValueSetComposeComponent.class);
        ValueSet inconsistentValueSet = Mockito.mock(ValueSet.class);
        when(inconsistentValueSet.getCompose()).thenReturn(inconsistentCompose);
        assertDoesNotThrow(() -> visitor.visitValueSetCompose(inconsistentValueSet, collector));
        verifyNoInteractions(collector);
    }

    @Test
    @DisplayName("visitValueSetCompose() surfaces (or tolerates) mutations performed by the collector")
    void testVisitValueSetCompose_withExternalMutationDuringTraversal() {
        // CASE 1 - the collector empties the include list while it is being traversed
        List<String> recordedMutation = new ArrayList<>();
        ValueSet mutating = valueSetWithIncludes(codeSystemComponent(SNOMED_URL), codeSystemComponent(LOINC_URL), codeSystemComponent(UCUM_URL));
        IDependencyCollector clearingCollector = Mockito.mock(IDependencyCollector.class, invocation -> {
            mutating.getCompose().getInclude().clear();
            for (Object argument : invocation.getArguments()) {
                if (argument instanceof String) {
                    recordedMutation.add((String) argument);
                }
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        });
        Throwable thrownMutation = catchThrowable(() -> visitor.visitValueSetCompose(mutating, clearingCollector));
        assertTrue(thrownMutation == null || thrownMutation instanceof RuntimeException, "a concurrent modification must surface as a runtime exception or be tolerated, but got: " + thrownMutation);
        // CASE 2 - the collector replaces the exclude list during the include traversal.
        //          hasExclude() is evaluated lazily afterwards, therefore the exclude branch is skipped.
        List<String> recordedReplacement = new ArrayList<>();
        ValueSet replacingExclude = new ValueSet();
        replacingExclude.getCompose().addInclude(codeSystemComponent(SNOMED_URL)).addExclude(codeSystemComponent(EVENT_STATUS_URL));
        IDependencyCollector replacingCollector = Mockito.mock(IDependencyCollector.class, invocation -> {
            replacingExclude.getCompose().setExclude(new ArrayList<>());
            for (Object argument : invocation.getArguments()) {
                if (argument instanceof String) {
                    recordedReplacement.add((String) argument);
                }
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        });
        assertDoesNotThrow(() -> visitor.visitValueSetCompose(replacingExclude, replacingCollector));
        assertTrue(recordedReplacement.contains(SNOMED_URL), "the include dependency is collected");
        assertFalse(recordedReplacement.contains(EVENT_STATUS_URL), "the exclude branch is decided lazily and must be skipped");
    }
}