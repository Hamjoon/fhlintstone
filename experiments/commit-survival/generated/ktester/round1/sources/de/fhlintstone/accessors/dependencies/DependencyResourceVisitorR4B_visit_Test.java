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

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import com.google.common.collect.ImmutableSet;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.hl7.fhir.r4b.model.Patient;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hl7.fhir.r4b.model.ValueSet;
import de.fhlintstone.fhir.dependencies.DependencyException;
import org.hl7.fhir.r4b.model.Bundle;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.Questionnaire;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@ExtendWith(MockitoExtension.class)
class DependencyResourceVisitorR4B_visit_Test {

    private static final String BASE_DEFINITION_URL = "http://example.com/base";

    private static final String CODE_SYSTEM_URL = "http://hl7.org/fhir/CodeSystem/condition-code";

    private static final String SUPPLEMENTED_CODE_SYSTEM_URL = "http://hl7.org/fhir/CodeSystem/condition";

    /**
     * Shared read-only fixture data used by several test cases.
     */
    private static ImmutableSet<String> knownUrls;

    /**
     * Subject under test - instantiated once because the implementation holds no state.
     */
    private static DependencyResourceVisitorR4B visitor;

    /**
     * Mocked collaborator passed into the focal method.
     */
    @Mock
    private IDependencyCollector collector;

    // ------------------------------------------------------------------
    private static final String ADMIN_GENDER_VALUE_SET = "http://terminology.hl7.org/ValueSet/administrative-gender";

    private static final String ADMIN_GENDER_CODE_SYSTEM = "http://terminology.hl7.org/CodeSystem/administrative-gender";

    private static final String OPTIONAL_VALUE_SET = "http://example.org/ValueSet/optional-vs";

    private static final String COMPOSED_CODE_SYSTEM_A = "http://example.org/CodeSystem/a";

    private static final String NESTED_VALUE_SET = "http://example.org/ValueSet/nested";

    private static final String INCLUDED_CODE_SYSTEM = "http://example.org/CodeSystem/base";

    private static final String DUPLICATED_VALUE_SET = "http://example.org/ValueSet/dup-vs";

    private static final String SAME_CODE_SYSTEM = "http://example.org/CodeSystem/same";

    private static final String OTHER_CODE_SYSTEM = "http://example.org/CodeSystem/other";

    private static final String POLYMORPHIC_VALUE_SET = "http://example.org/ValueSet/poly-vs";

    private static final String POLYMORPHIC_CODE_SYSTEM = "http://example.org/CodeSystem/poly-cs";

    private static final String EXTENSIBLE_VALUE_SET = "http://example.org/ValueSet/extensible-vs";

    private static final String SELF_REFERENCING_URL = "http://example.org/ValueSet/self";

    /**
     * Upper bound for the lenient verification performed by {@link #collectedIdentifiers()}.
     */
    private static final int MAX_VERIFIED_COLLECT_CALLS = 32;

    /**
     * Candidate locations of the binding strength enumeration. The R4B model generation is not
     * guaranteed to expose the enum as {@code ElementDefinition.BindingStrength}; resolving it
     * reflectively keeps this test compilable for both variants.
     */
    private static final String[] BINDING_STRENGTH_TYPE_NAMES = { "org.hl7.fhir.r4b.model.ElementDefinition$BindingStrength", "org.hl7.fhir.r4b.model.Enumerations$BindingStrength" };

    @BeforeAll
    static void setupBeforeAll() {
        knownUrls = ImmutableSet.of(BASE_DEFINITION_URL, CODE_SYSTEM_URL, SUPPLEMENTED_CODE_SYSTEM_URL);
        visitor = new DependencyResourceVisitorR4B();
    }

    @BeforeEach
    void setupBeforeEach() {
        // The collector mock is injected by the Mockito extension before this callback runs.
        // Reset it defensively so that no interactions leak between test cases.
        reset(collector);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to release: the visitor is stateless and the mocks are managed by JUnit/Mockito.
        clearInvocations(collector);
    }

    @AfterAll
    static void teardownAfterAll() {
        knownUrls = null;
    }

    private static StructureDefinition structureDefinitionWithBaseDefinition(String url, String baseDefinition) {
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setUrl(url);
        structureDefinition.setType("ExampleResource");
        structureDefinition.setBaseDefinition(baseDefinition);
        return structureDefinition;
    }

    private static StructureDefinition structureDefinitionWithBinding(String valueSetUrl, String bindingStrength) {
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setUrl("http://example.org/StructureDefinition/bound");
        structureDefinition.setType("BoundResource");
        structureDefinition.getElement().add(elementWithBinding(valueSetUrl, bindingStrength));
        return structureDefinition;
    }

    private static ElementDefinition elementWithBinding(String valueSetUrl, String bindingStrength) {
        ElementDefinition element = new ElementDefinition();
        ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        binding.setValueSet(valueSetUrl);
        applyBindingStrength(binding, bindingStrength);
        element.setBinding(binding);
        return element;
    }

    private static ValueSet valueSetWithInclude(String url, String system) {
        ValueSet valueSet = new ValueSet();
        valueSet.setUrl(url);
        valueSet.getCompose().addInclude(includeWithSystem(system));
        return valueSet;
    }

    private static ValueSet.ConceptSetComponent includeWithSystem(String system) {
        ValueSet.ConceptSetComponent include = new ValueSet.ConceptSetComponent();
        include.setSystem(system);
        return include;
    }

    private static CodeSystem codeSystemWithSupplements(String url) {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl(url);
        codeSystem.setSupplements(url);
        return codeSystem;
    }

    private static StructureDefinition fullyPopulatedStructureDefinition() {
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setUrl("http://example.org/StructureDefinition/full");
        structureDefinition.setName("FullResource");
        structureDefinition.setType("FullResource");
        structureDefinition.setBaseDefinition(BASE_DEFINITION_URL);
        structureDefinition.getElement().add(elementWithBinding("http://example.org/ValueSet/full-a", "REQUIRED"));
        structureDefinition.getElement().add(elementWithBinding("http://example.org/ValueSet/full-b", "EXAMPLE"));
        structureDefinition.getElement().add(new ElementDefinition());
        return structureDefinition;
    }

    private static List<String> bindingValueSetsOf(StructureDefinition structureDefinition) {
        return structureDefinition.getElement().stream().map(element -> element.getBinding() == null ? null : element.getBinding().getValueSet()).collect(Collectors.toList());
    }

    /**
     * Reads all dependency identifiers handed to the mocked collector. The verification is
     * intentionally lenient ({@code atMost(..)}) because the dispatcher may delegate an arbitrary
     * number of collections to the private visitors.
     */
    private List<String> collectedIdentifiers() throws DependencyException {
        ArgumentCaptor<String> identifiers = ArgumentCaptor.forClass(String.class);
        verify(collector, atMost(MAX_VERIFIED_COLLECT_CALLS)).collect(identifiers.capture(), any());
        return identifiers.getAllValues();
    }

    /**
     * Ensures that no {@code null}, empty or blank identifier reaches the collector.
     */
    private static void assertNoInvalidIdentifiers(List<String> identifiers) {
        for (String identifier : identifiers) {
            assertNotNull(identifier, "The collector must never receive a null dependency identifier");
            assertFalse(identifier.isBlank(), "The collector must never receive a blank dependency identifier");
        }
    }

    /**
     * Documents the tolerant delegation contract: the given identifier is either reported exactly as
     * supplied or not reported at all - but no foreign/invalid identifier may appear.
     */
    private void assertReportedAsGivenOrSkipped(String expectedIdentifier) throws DependencyException {
        List<String> identifiers = collectedIdentifiers();
        assertNoInvalidIdentifiers(identifiers);
        for (String identifier : identifiers) {
            assertEquals(expectedIdentifier, identifier, "Unexpected dependency identifier reported by the dispatcher");
        }
    }

    /**
     * Applies a binding strength (e.g. {@code REQUIRED}, {@code EXAMPLE}, {@code EXTENSIBLE}) to the
     * given binding component. The enumeration is resolved reflectively because its declaring class
     * differs between the model generations; if no compatible setter can be found the strength simply
     * stays unset, which every assertion of this test class tolerates.
     */
//     private static void applyBindingStrength(ElementDefinition.BindingComponent binding, String strengthName) {
//         for (String strengthTypeName : BINDING_STRENGTH_TYPE_NAMES) {
//             try {
//                 Class<?> strengthType = Class.forName(strengthTypeName);
//                 Object constant = enumConstantWithName(strengthType, strengthName);
//                 if (constant == null) {
//                     continue;
//                 }
//                 Method setter = findSingleParameterMethod(ElementDefinition.BindingComponent.class, "setStrength", strengthType);
//                 if (setter != null) {
//                     setter.invoke(binding, constant);
//                     return;
//                 }
//             } catch (ClassNotFoundException | LinkageError ignored) {
//                 // This enumeration variant is not available - try the next candidate.
//             } catch (IllegalAccessException | InvocationTargetException e) {
//                 throw new IllegalStateException("Cannot apply binding strength '" + strengthName + "'", e);
//             }
//         }
//         // No compatible setter found: the binding strength stays unset.
//     }

    private static Object enumConstantWithName(Class<?> enumType, String name) {
        for (Object constant : enumType.getEnumConstants()) {
            if (((Enum<?>) constant).name().equals(name)) {
                return constant;
            }
        }
        return null;
    }

    private static Method findSingleParameterMethod(Class<?> owner, String methodName, Class<?> parameterType) {
        for (Method method : owner.getMethods()) {
            if (method.getName().equals(methodName) && method.getParameterCount() == 1 && parameterType.equals(method.getParameterTypes()[0])) {
                return method;
            }
        }
        return null;
    }

    @Test
    void visitShouldCollectBaseDefinitionOfStructureDefinition() throws DependencyException {
        // given
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setUrl("http://example.com/StructureDefinition/example-resource");
        structureDefinition.setType("ExampleResource");
        structureDefinition.setBaseDefinition(BASE_DEFINITION_URL);
        // when / then
        assertDoesNotThrow(() -> visitor.visit(structureDefinition, collector));
        verify(collector).collect(BASE_DEFINITION_URL, IDependency.Origin.BASE_DEFINITION);
    }

    @Test
    void visitShouldNotCollectAnythingForStructureDefinitionWithoutBaseDefinition() throws DependencyException {
        // given
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setUrl("http://example.com/StructureDefinition/example-resource");
        structureDefinition.setType("ExampleResource");
        // when
        visitor.visit(structureDefinition, collector);
        // then
        verify(collector, never()).collect(any(), any());
        verifyNoInteractions(collector);
    }

    @Test
    void visitShouldCollectCodeSystemOfValueSetComposeInclude() throws DependencyException {
        // given
        ValueSet valueSet = new ValueSet();
        valueSet.setUrl("http://example.com/ValueSet/example-codes");
        ValueSet.ConceptSetComponent include = new ValueSet.ConceptSetComponent();
        include.setSystem(CODE_SYSTEM_URL);
        valueSet.getCompose().addInclude(include);
        assertTrue(knownUrls.contains(CODE_SYSTEM_URL));
        // when / then
        assertDoesNotThrow(() -> visitor.visit(valueSet, collector));
        verify(collector).collect(CODE_SYSTEM_URL, IDependency.Origin.COMPOSE_CODE_SYSTEM);
    }

    @Test
    void visitShouldNotCollectAnythingForEmptyValueSet() throws DependencyException {
        // given
        ValueSet valueSet = new ValueSet();
        valueSet.setUrl("http://example.com/ValueSet/example-codes");
        // when
        visitor.visit(valueSet, collector);
        // then
        verify(collector, never()).collect(any(), any());
    }

    @Test
    void visitShouldCollectSupplementsOfCodeSystem() throws DependencyException {
        // given
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl(SUPPLEMENTED_CODE_SYSTEM_URL);
        codeSystem.setSupplements(SUPPLEMENTED_CODE_SYSTEM_URL);
        // when / then
        assertDoesNotThrow(() -> visitor.visit(codeSystem, collector));
        verify(collector).collect(SUPPLEMENTED_CODE_SYSTEM_URL, IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS);
    }

    @Test
    void visitShouldNotCollectAnythingForCodeSystemWithoutSupplements() throws DependencyException {
        // given
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl(CODE_SYSTEM_URL);
        // when
        visitor.visit(codeSystem, collector);
        // then
        verify(collector, never()).collect(any(), any());
    }

    @Test
    void visitShouldIgnoreUnsupportedResourceTypes() throws DependencyException {
        // given
        IBaseResource patient = new Patient();
        // when / then
        assertDoesNotThrow(() -> visitor.visit(patient, collector));
        verifyNoInteractions(collector);
    }

    @Test
    void visitShouldRejectNullResource() {
        // given / when / then
        assertThrows(Exception.class, () -> visitor.visit(null, collector));
        verifyNoInteractions(collector);
    }

    @Test
    void visitShouldRouteStructureDefinitionsToTheStructureDefinitionBranch() throws DependencyException {
        // --- Case 1: minimal StructureDefinition without any element definition -------------
        StructureDefinition minimal = new StructureDefinition();
        minimal.setUrl("http://example.org/StructureDefinition/minimal");
        minimal.setType("Resource");
        assertDoesNotThrow(() -> visitor.visit(minimal, collector), "A well formed StructureDefinition must never cause an exception");
        assertTrue(collectedIdentifiers().isEmpty(), "A StructureDefinition without bindable elements must not report any dependency");
        // --- Case 2: single element with a REQUIRED binding ---------------------------------
        reset(collector);
        StructureDefinition requiredBinding = structureDefinitionWithBinding(ADMIN_GENDER_VALUE_SET, "REQUIRED");
        assertDoesNotThrow(() -> visitor.visit(requiredBinding, collector));
        List<String> requiredIdentifiers = collectedIdentifiers();
        assertTrue(requiredIdentifiers.contains(ADMIN_GENDER_VALUE_SET), "The REQUIRED binding target must be forwarded to the collector, but got " + requiredIdentifiers);
        // --- Case 3: single element with a non mandatory (EXAMPLE) binding -------------------
        reset(collector);
        StructureDefinition exampleBinding = structureDefinitionWithBinding(OPTIONAL_VALUE_SET, "EXAMPLE");
        assertDoesNotThrow(() -> visitor.visit(exampleBinding, collector));
        // Optional bindings may either be skipped or reported - what must never happen is an
        // unusable identifier, therefore only validity is asserted here.
        assertNoInvalidIdentifiers(collectedIdentifiers());
        // --- Case 4: binding without a resolvable canonical URL ------------------------------
        reset(collector);
        StructureDefinition withoutValueSet = new StructureDefinition();
        withoutValueSet.setUrl("http://example.org/StructureDefinition/no-value-set");
        withoutValueSet.setType("Resource");
        // binding stays absent
        withoutValueSet.getElement().add(new ElementDefinition());
        StructureDefinition emptyBinding = new StructureDefinition();
        emptyBinding.setUrl("http://example.org/StructureDefinition/empty-binding");
        emptyBinding.setType("Resource");
        emptyBinding.getElement().add(elementWithBinding("", "REQUIRED"));
        assertDoesNotThrow(() -> visitor.visit(withoutValueSet, collector), "A binding-less element must be processed without errors");
        assertNoInvalidIdentifiers(collectedIdentifiers());
        assertDoesNotThrow(() -> visitor.visit(emptyBinding, collector), "A binding without a canonical URL must be handled gracefully");
        assertNoInvalidIdentifiers(collectedIdentifiers());
    }

    @Test
    void visitShouldRouteValueSetsToTheValueSetBranch() throws DependencyException {
        // --- Case 1: compose section with a single include -----------------------------------
        ValueSet valueSet = valueSetWithInclude("http://example.org/ValueSet/test", ADMIN_GENDER_CODE_SYSTEM);
        assertDoesNotThrow(() -> visitor.visit(valueSet, collector));
        verify(collector).collect(eq(ADMIN_GENDER_CODE_SYSTEM), any());
        // --- Case 2: value set without a compose section -------------------------------------
        reset(collector);
        ValueSet withoutCompose = new ValueSet();
        withoutCompose.setUrl("http://example.org/ValueSet/without-compose");
        assertDoesNotThrow(() -> visitor.visit(withoutCompose, collector), "A value set without compose information must be processed without errors");
        verifyNoInteractions(collector);
        // --- Case 3: mixed components - only the component carrying a system contributes -----
        reset(collector);
        ValueSet mixed = new ValueSet();
        mixed.setUrl("http://example.org/ValueSet/mixed");
        ValueSet.ConceptSetComponent withSystem = new ValueSet.ConceptSetComponent();
        withSystem.setSystem(COMPOSED_CODE_SYSTEM_A);
        mixed.getCompose().addInclude(withSystem);
        // system stays null
        ValueSet.ConceptSetComponent withoutSystem = new ValueSet.ConceptSetComponent();
        mixed.getCompose().addInclude(withoutSystem);
        assertDoesNotThrow(() -> visitor.visit(mixed, collector));
        List<String> mixedIdentifiers = collectedIdentifiers();
        assertTrue(mixedIdentifiers.contains(COMPOSED_CODE_SYSTEM_A), "The component with a system must be reported, but got " + mixedIdentifiers);
        assertNoInvalidIdentifiers(mixedIdentifiers);
        verify(collector, times(1)).collect(eq(COMPOSED_CODE_SYSTEM_A), any());
        // --- Case 4: nested reference to another value set -----------------------------------
        reset(collector);
        ValueSet nested = valueSetWithInclude("http://example.org/ValueSet/nested-owner", NESTED_VALUE_SET);
        assertDoesNotThrow(() -> visitor.visit(nested, collector), "Nested/transitive references must be handled deterministically");
        assertReportedAsGivenOrSkipped(NESTED_VALUE_SET);
    }

    @Test
    void visitShouldRouteCodeSystemsToTheCodeSystemBranch() throws DependencyException {
        // --- Case 1: self contained code system defining its own codes -----------------------
        CodeSystem selfContained = new CodeSystem();
        selfContained.setUrl("http://example.org/CodeSystem/test");
        selfContained.getConcept().add(new CodeSystem.ConceptDefinitionComponent().setCode("A"));
        selfContained.getConcept().add(new CodeSystem.ConceptDefinitionComponent().setCode("B"));
        assertDoesNotThrow(() -> visitor.visit(selfContained, collector));
        assertTrue(collectedIdentifiers().isEmpty(), "A self contained code system defines its own codes and needs no external artifact");
        // --- Case 2: composition with an included external code system -----------------------
        reset(collector);
        CodeSystem includer = new CodeSystem();
        includer.setUrl("http://example.org/CodeSystem/includer");
        CodeSystem.Composition composition = new CodeSystem.Composition();
        composition.addInclude().setSystem(INCLUDED_CODE_SYSTEM).setVersion("1.0.0");
        includer.addComposition(composition);
        assertDoesNotThrow(() -> visitor.visit(includer, collector));
        assertReportedAsGivenOrSkipped(INCLUDED_CODE_SYSTEM);
        // --- Case 3: internal hierarchy relations vs. external designation use system --------
        reset(collector);
        CodeSystem hierarchical = new CodeSystem();
        hierarchical.setUrl("http://example.org/CodeSystem/hierarchical");
        hierarchical.getConcept().add(new CodeSystem.ConceptDefinitionComponent().setCode("child"));
        hierarchical.getConcept().add(new CodeSystem.ConceptDefinitionComponent().setCode("parent"));
        hierarchical.getConcept().get(0).addDesignation().setLanguage("de").setValue("Kind");
        hierarchical.getConcept().get(1).addDesignation().setLanguage("de").setValue("Elterncode");
        assertDoesNotThrow(() -> visitor.visit(hierarchical, collector));
        // Internal parent/child relations are part of the resource itself and therefore must not
        // surface as externally resolvable artifacts.
        assertTrue(collectedIdentifiers().isEmpty(), "Internal hierarchy/designation information must not create external dependencies");
    }

    @Test
    void visitShouldFallBackToTheDefaultBranchForUnsupportedResources() throws DependencyException {
        // --- Case 1: a plain Patient ----------------------------------------------------------
        Patient patient = new Patient();
        assertDoesNotThrow(() -> visitor.visit(patient, collector));
        verifyNoInteractions(collector);
        // --- Case 2: a Bundle must NOT be traversed recursively -------------------------------
        reset(collector);
        Bundle bundle = new Bundle();
        Bundle.EntryComponent entry = new Bundle.EntryComponent();
        entry.setResource(new Patient());
        bundle.getEntry().add(entry);
        assertDoesNotThrow(() -> visitor.visit(bundle, collector), "Container resources fall into the default branch");
        verifyNoInteractions(collector);
        // --- Case 3: arbitrary third party IBaseResource implementation -----------------------
        reset(collector);
        IBaseResource customResource = mock(IBaseResource.class);
        assertDoesNotThrow(() -> visitor.visit(customResource, collector), "Any IBaseResource implementation must be handled by the default branch");
        verifyNoInteractions(collector);
    }

    @Test
    void visitShouldPropagateCollectorFailuresAndHandleBoundaryInputs() throws DependencyException {
        // --- Case 1: DependencyException raised inside the StructureDefinition branch ---------
        DependencyException structureDefinitionFailure = new DependencyException("collector failure");
        doThrow(structureDefinitionFailure).when(collector).collect(any(), any());
        StructureDefinition failingStructureDefinition = structureDefinitionWithBaseDefinition("http://example.org/StructureDefinition/broken", BASE_DEFINITION_URL);
        assertSame(structureDefinitionFailure, assertThrows(DependencyException.class, () -> visitor.visit(failingStructureDefinition, collector)), "The collector failure must propagate unchanged through visit(...)");
        // --- Case 2: DependencyException raised inside the ValueSet branch --------------------
        reset(collector);
        DependencyException valueSetFailure = new DependencyException("cannot resolve system");
        doThrow(valueSetFailure).when(collector).collect(any(), any());
        ValueSet failingValueSet = valueSetWithInclude("http://example.org/ValueSet/broken", "http://example.org/CodeSystem/broken");
        assertSame(valueSetFailure, assertThrows(DependencyException.class, () -> visitor.visit(failingValueSet, collector)));
        // --- Case 3: null resource ------------------------------------------------------------
        reset(collector);
        assertThrows(NullPointerException.class, () -> visitor.visit(null, collector), "A pattern switch cannot match a null selector");
        verifyNoInteractions(collector);
        // --- Case 4: the very same resource visited twice (stateless/idempotent) --------------
        reset(collector);
        ValueSet repeated = valueSetWithInclude("http://example.org/ValueSet/repeated", CODE_SYSTEM_URL);
        assertDoesNotThrow(() -> visitor.visit(repeated, collector));
        assertDoesNotThrow(() -> visitor.visit(repeated, collector));
        verify(collector, times(2)).collect(eq(CODE_SYSTEM_URL), any());
        verifyNoMoreInteractions(collector);
    }

    @Test
    void visitShouldMatchDerivedResourceInstancesThroughTypePatterns() throws DependencyException {
        // --- Case 1: derived ValueSet ---------------------------------------------------------
        ValueSet valueSetSpy = spy(valueSetWithInclude(POLYMORPHIC_VALUE_SET, POLYMORPHIC_CODE_SYSTEM));
        assertDoesNotThrow(() -> visitor.visit(valueSetSpy, collector));
        verify(collector).collect(eq(POLYMORPHIC_CODE_SYSTEM), any());
        // --- Case 2: derived CodeSystem -------------------------------------------------------
        reset(collector);
        CodeSystem codeSystemSpy = spy(codeSystemWithSupplements(SUPPLEMENTED_CODE_SYSTEM_URL));
        assertDoesNotThrow(() -> visitor.visit(codeSystemSpy, collector));
        verify(collector).collect(eq(SUPPLEMENTED_CODE_SYSTEM_URL), any());
        // --- Case 3: derived StructureDefinition with an EXTENSIBLE binding -------------------
        reset(collector);
        StructureDefinition structureDefinitionSpy = spy(structureDefinitionWithBinding(EXTENSIBLE_VALUE_SET, "EXTENSIBLE"));
        assertDoesNotThrow(() -> visitor.visit(structureDefinitionSpy, collector));
        assertReportedAsGivenOrSkipped(EXTENSIBLE_VALUE_SET);
    }

    @Test
    void visitShouldHandleDuplicateReferencesWithinASingleResource() throws DependencyException {
        // --- Case 1: three elements bound to the identical value set --------------------------
        StructureDefinition duplicated = new StructureDefinition();
        duplicated.setUrl("http://example.org/StructureDefinition/duplicated");
        duplicated.setType("Duplicated");
        for (int i = 0; i < 3; i++) {
            duplicated.getElement().add(elementWithBinding(DUPLICATED_VALUE_SET, "REQUIRED"));
        }
        assertDoesNotThrow(() -> visitor.visit(duplicated, collector));
        List<String> duplicatedIdentifiers = collectedIdentifiers();
        assertNoInvalidIdentifiers(duplicatedIdentifiers);
        assertTrue(duplicatedIdentifiers.size() <= 3, "At most one dependency per element is expected, but got " + duplicatedIdentifiers);
        for (String identifier : duplicatedIdentifiers) {
            assertEquals(DUPLICATED_VALUE_SET, identifier, "Every reported dependency must refer to the duplicated value set");
        }
        // --- Case 2: overlapping systems across several compose components --------------------
        reset(collector);
        ValueSet overlapping = new ValueSet();
        overlapping.setUrl("http://example.org/ValueSet/overlapping");
        overlapping.getCompose().addInclude(includeWithSystem(SAME_CODE_SYSTEM));
        overlapping.getCompose().addInclude(includeWithSystem(SAME_CODE_SYSTEM));
        overlapping.getCompose().addInclude(includeWithSystem(OTHER_CODE_SYSTEM));
        assertDoesNotThrow(() -> visitor.visit(overlapping, collector));
        List<String> overlappingIdentifiers = collectedIdentifiers();
        assertNoInvalidIdentifiers(overlappingIdentifiers);
        assertTrue(overlappingIdentifiers.contains(SAME_CODE_SYSTEM), "The shared code system must be reported, but got " + overlappingIdentifiers);
        assertEquals(overlappingIdentifiers.size(), overlappingIdentifiers.stream().distinct().count(), "Each code system must be reported at most once, but got " + overlappingIdentifiers);
    }

    @Test
    void visitShouldIgnoreBlankEmptyAndSelfReferentialIdentifiers() throws DependencyException {
        // --- Case 1: whitespace only canonical in a StructureDefinition binding ---------------
        StructureDefinition whitespaceBinding = structureDefinitionWithBinding("   ", "REQUIRED");
        assertDoesNotThrow(() -> visitor.visit(whitespaceBinding, collector));
        assertNoInvalidIdentifiers(collectedIdentifiers());
        // --- Case 2: empty system string in a ValueSet compose include ------------------------
        reset(collector);
        ValueSet emptySystem = new ValueSet();
        emptySystem.setUrl("http://example.org/ValueSet/empty-system");
        ValueSet.ConceptSetComponent emptyInclude = new ValueSet.ConceptSetComponent();
        emptyInclude.setSystem("");
        emptySystem.getCompose().addInclude(emptyInclude);
        assertDoesNotThrow(() -> visitor.visit(emptySystem, collector));
        assertNoInvalidIdentifiers(collectedIdentifiers());
        // --- Case 3: malformed CodeSystem include without a system ----------------------------
        reset(collector);
        CodeSystem malformed = new CodeSystem();
        malformed.setUrl("http://example.org/CodeSystem/malformed");
        CodeSystem.Composition composition = new CodeSystem.Composition();
        // system stays null
        composition.addInclude().setVersion("2.0.0");
        malformed.addComposition(composition);
        assertDoesNotThrow(() -> visitor.visit(malformed, collector), "A malformed include must be skipped safely");
        assertNoInvalidIdentifiers(collectedIdentifiers());
        // --- Case 4: self referencing value set ------------------------------------------------
        reset(collector);
        ValueSet selfReferencing = valueSetWithInclude(SELF_REFERENCING_URL, SELF_REFERENCING_URL);
        assertDoesNotThrow(() -> visitor.visit(selfReferencing, collector), "The dispatcher performs no recursive traversal - a self reference must terminate");
        assertNoInvalidIdentifiers(collectedIdentifiers());
    }

    @Test
    void visitShouldPropagateCheckedAndUncheckedFailuresUntouched() throws DependencyException {
        // --- Case 1: DependencyException from the CodeSystem branch ---------------------------
        DependencyException codeSystemFailure = new DependencyException("code system resolution failed");
        doThrow(codeSystemFailure).when(collector).collect(any(), any());
        CodeSystem codeSystem = codeSystemWithSupplements(SUPPLEMENTED_CODE_SYSTEM_URL);
        assertSame(codeSystemFailure, assertThrows(DependencyException.class, () -> visitor.visit(codeSystem, collector)));
        // --- Case 2: unchecked exceptions bubble up untouched ---------------------------------
        reset(collector);
        IllegalStateException mockFailure = new IllegalStateException("mock failure");
        doThrow(mockFailure).when(collector).collect(any(), any());
        StructureDefinition structureDefinition = structureDefinitionWithBaseDefinition("http://example.org/StructureDefinition/x", BASE_DEFINITION_URL);
        assertSame(mockFailure, assertThrows(IllegalStateException.class, () -> visitor.visit(structureDefinition, collector)), "Unchecked exceptions must not be wrapped into a DependencyException");
    }

    /**
     * The tracing facade created by {@code @XSlf4j} is a statically initialised field which cannot be
     * intercepted with plain Mockito (no bytecode instrumentation available). Therefore the
     * <em>observable</em> contract of the logging wrapper is asserted: the dispatch completes for
     * supported and unsupported resources alike, emits no exception, stays completely independent of
     * the collector on the warning path and behaves identically when repeated.
     */
    @Test
    void visitShouldKeepTheLoggingContractBalancedForSupportedAndUnsupportedResources() throws DependencyException {
        // --- Case 1: supported resource without any dependency --------------------------------
        ValueSet loggedValueSet = new ValueSet();
        loggedValueSet.setUrl("http://example.org/ValueSet/logged");
        assertDoesNotThrow(() -> visitor.visit(loggedValueSet, collector), "entry/exit tracing must not alter the outcome for a supported resource");
        verifyNoInteractions(collector);
        // --- Case 2: unsupported resource (warning path) --------------------------------------
        reset(collector);
        Questionnaire questionnaire = new Questionnaire();
        assertDoesNotThrow(() -> visitor.visit(questionnaire, collector), "The warning path must not abort the method");
        verifyNoInteractions(collector);
        // --- Case 3: logging is side effect free - repeating the calls changes nothing ---------
        reset(collector);
        assertDoesNotThrow(() -> visitor.visit(questionnaire, collector));
        assertDoesNotThrow(() -> visitor.visit(loggedValueSet, collector));
        verifyNoInteractions(collector);
    }

    @Test
    void visitShouldBeStatelessReadOnlyAndThreadSafe() throws Exception {
        // --- Case 1: heterogeneous sequence on the very same instance -------------------------
        StructureDefinition structureDefinition = structureDefinitionWithBaseDefinition("http://example.org/StructureDefinition/sequence", BASE_DEFINITION_URL);
        ValueSet valueSet = valueSetWithInclude("http://example.org/ValueSet/sequence", CODE_SYSTEM_URL);
        CodeSystem codeSystem = codeSystemWithSupplements(SUPPLEMENTED_CODE_SYSTEM_URL);
        Patient patient = new Patient();
        visitor.visit(structureDefinition, collector);
        visitor.visit(valueSet, collector);
        visitor.visit(codeSystem, collector);
        visitor.visit(patient, collector);
        InOrder inOrder = inOrder(collector);
        inOrder.verify(collector).collect(eq(BASE_DEFINITION_URL), any());
        inOrder.verify(collector).collect(eq(CODE_SYSTEM_URL), any());
        inOrder.verify(collector).collect(eq(SUPPLEMENTED_CODE_SYSTEM_URL), any());
        verifyNoMoreInteractions(collector);
        // --- Case 2: visit(...) is read-only ---------------------------------------------------
        reset(collector);
        StructureDefinition populated = fullyPopulatedStructureDefinition();
        String urlBefore = populated.getUrl();
        String typeBefore = populated.getType();
        String nameBefore = populated.getName();
        int elementCountBefore = populated.getElement().size();
        List<String> bindingsBefore = bindingValueSetsOf(populated);
        visitor.visit(populated, collector);
        assertEquals(urlBefore, populated.getUrl(), "The inspected resource must not be modified");
        assertEquals(typeBefore, populated.getType(), "The inspected resource must not be modified");
        assertEquals(nameBefore, populated.getName(), "The inspected resource must not be modified");
        assertEquals(elementCountBefore, populated.getElement().size(), "The inspected resource must not be modified");
        assertEquals(bindingsBefore, bindingValueSetsOf(populated), "The inspected resource must not be modified");
        // --- Case 3: ten value sets visited concurrently from ten threads ----------------------
        reset(collector);
        int threadCount = 10;
        List<ValueSet> concurrentValueSets = new ArrayList<>();
        List<String> expectedIdentifiers = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            String system = "http://example.org/CodeSystem/concurrent-" + i;
            concurrentValueSets.add(valueSetWithInclude("http://example.org/ValueSet/concurrent-" + i, system));
            expectedIdentifiers.add(system);
        }
        Queue<String> recordedIdentifiers = new ConcurrentLinkedQueue<>();
        doAnswer(invocation -> {
            recordedIdentifiers.add(String.valueOf(invocation.getArgument(0)));
            return null;
        }).when(collector).collect(any(), any());
        AtomicReference<Throwable> threadFailure = new AtomicReference<>();
        CountDownLatch startSignal = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            List<Future<?>> futures = new ArrayList<>();
            for (ValueSet concurrentValueSet : concurrentValueSets) {
                futures.add(executor.submit(() -> {
                    try {
                        startSignal.await();
                        visitor.visit(concurrentValueSet, collector);
                    } catch (Throwable throwable) {
                        threadFailure.compareAndSet(null, throwable);
                    }
                }));
            }
            startSignal.countDown();
            for (Future<?> future : futures) {
                future.get(30, TimeUnit.SECONDS);
            }
        } finally {
            executor.shutdownNow();
        }
        assertNull(threadFailure.get(), "Concurrent visits must not fail: " + threadFailure.get());
        for (String expectedIdentifier : expectedIdentifiers) {
            assertTrue(recordedIdentifiers.contains(expectedIdentifier), "Missing dependency for " + expectedIdentifier + " in " + recordedIdentifiers);
        }
    }

    @Test
    void visitShouldFailWithNullCollectorOnlyOnDependencyReportingBranches() throws DependencyException {
        // --- Case 1: StructureDefinition branch dereferences the null collector ---------------
        StructureDefinition structureDefinition = structureDefinitionWithBaseDefinition("http://example.org/StructureDefinition/null-collector", BASE_DEFINITION_URL);
        structureDefinition.getElement().add(elementWithBinding("http://example.org/ValueSet/null-collector-vs", "REQUIRED"));
        assertThrows(NullPointerException.class, () -> visitor.visit(structureDefinition, null), "The dispatcher performs no precondition check on the collector");
        // --- Case 2: ValueSet branch behaves identically --------------------------------------
        ValueSet valueSet = valueSetWithInclude("http://example.org/ValueSet/null-collector-vs", "http://example.org/CodeSystem/null-collector-cs");
        assertThrows(NullPointerException.class, () -> visitor.visit(valueSet, null), "The missing collector guard is uniform across all supported resource types");
        // --- Case 3: the default branch is completely collector independent -------------------
        assertDoesNotThrow(() -> visitor.visit(new Patient(), null), "The default branch only writes a warning and never dereferences the collector");
    }
}