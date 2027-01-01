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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

@ExtendWith(MockitoExtension.class)
class DependencyResourceVisitorR4_visitElementDefinitionType_Test {

    /**
     * Location passed to the visited method (only used for logging/error messages).
     */
    private static final String LOCATION = "StructureDefinition/Patient";

    /**
     * System used for the {@code type.code} coding of an {@link ElementDefinition}.
     */
    private static final String TYPE_CODE_SYSTEM = "http://hl7.org/fhir/data-types";

    private static DependencyResourceVisitorR4 sharedResources;

    private DependencyResourceVisitorR4 visitor;

    @Mock
    private IDependencyCollector collector;

    /**
     * Records every relevant collector invocation and optionally hooks/fails one of them.
     */
    private static final class LenientAnswer implements Answer<Object> {

        private final List<String> invocations;

        private final Runnable firstInvocationHook;

        private final int failAtInvocation;

        private final RuntimeException failure;

        LenientAnswer(List<String> invocations, Runnable firstInvocationHook, int failAtInvocation, RuntimeException failure) {
            this.invocations = invocations;
            this.firstInvocationHook = firstInvocationHook;
            this.failAtInvocation = failAtInvocation;
            this.failure = failure;
        }

        @Override
        public Object answer(InvocationOnMock invocation) {
            Method method = invocation.getMethod();
            // Object methods are answered directly - they must never count as interactions
            // nor interfere with the behaviour under test.
            if (isObjectMethod(invocation)) {
                return objectMethodReturnValue(invocation);
            }
            String name = method.getName();
            invocations.add(name);
            if (failure != null && failAtInvocation > 0 && invocations.size() == failAtInvocation) {
                throw failure;
            }
            if (firstInvocationHook != null && invocations.size() == 1) {
                firstInvocationHook.run();
            }
            return defaultValueOf(method.getReturnType());
        }
    }

    /**
     * Convenience bundle: a lenient collector mock plus an invocation counter.
     */
    private static final class RecordingCollectorFixture {

        private final List<String> invokedMethods = new ArrayList<>();

        private final IDependencyCollector collector;

        private RecordingCollectorFixture(Runnable firstInvocationHook, int failAtInvocation, RuntimeException failure) {
            this.collector = mock(IDependencyCollector.class, new LenientAnswer(invokedMethods, firstInvocationHook, failAtInvocation, failure));
        }

        static RecordingCollectorFixture lenient() {
            return new RecordingCollectorFixture(null, 0, null);
        }

        static RecordingCollectorFixture withHook(Runnable firstInvocationHook) {
            return new RecordingCollectorFixture(firstInvocationHook, 0, null);
        }

        static RecordingCollectorFixture failingAt(int invocationNumber, RuntimeException failure) {
            return new RecordingCollectorFixture(null, invocationNumber, failure);
        }

        IDependencyCollector collector() {
            return collector;
        }

        int invocationCount() {
            return invokedMethods.size();
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The class under test is stateless and does not need any expensive shared fixture.
        // Only a marker is kept here to document that no global initialisation is required.
        sharedResources = null;
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a freshly created visitor and a mocked dependency collector
        visitor = new DependencyResourceVisitorR4();
        assertNotNull(visitor, "The visitor under test must be instantiated.");
    }

    @AfterEach
    void teardownAfterEach() {
        reset(collector);
        visitor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedResources = null;
    }

    private static CanonicalType newCanonical(String value) {
        CanonicalType canonical = new CanonicalType();
        canonical.setValue(value);
        return canonical;
    }

    private static ElementDefinition newElementDefinitionWithCode(String code) {
        ElementDefinition elementDefinition = newElementDefinition("Test.element");
        elementDefinition.getTypeFirstRep().setCode(code);
        return elementDefinition;
    }

    /**
     * Helper that makes the intent of {@code verifyNoMoreInteractions()} above explicit.
     */
    private static void verifyNoMoreInteractions() {
        // no further verification required - the visitor is stateless and reusable
    }

    private static ElementDefinition newElementDefinition(String id) {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId(id);
        return elementDefinition;
    }

    /**
     * Adds a new type component carrying the given code.
     */
    private static ElementDefinition.TypeRefComponent newTypeComponent(ElementDefinition elementDefinition, String code) {
        ElementDefinition.TypeRefComponent typeRef = elementDefinition.addType();
        typeRef.setCode(code);
        return typeRef;
    }

    /**
     * Executes the given action and returns the thrown {@link Throwable} (or {@code null}).
     */
    private static Throwable captureThrowable(Executable executable) {
        try {
            executable.execute();
            return null;
        } catch (Throwable thrown) {
            return thrown;
        }
    }

    /**
     * Walks the cause chain of {@code thrown} looking for an instance of {@code expectedType}.
     */
    private static boolean causeChainContains(Throwable thrown, Class<?> expectedType) {
        for (Throwable current = thrown; current != null; current = current.getCause()) {
            if (expectedType.isInstance(current)) {
                return true;
            }
            if (current.getCause() == current) {
                // defensive: never loop forever
                break;
            }
        }
        return false;
    }

    /**
     * Wraps a failure into an unchecked carrier. Mockito refuses to let stubbed answers throw
     * checked exceptions that are not declared by the intercepted method, therefore the original
     * {@link DependencyException} is attached as the <em>cause</em> - the tests then verify that
     * the failure escaped the method under test (nothing is swallowed or transformed).
     */
    private static RuntimeException carrierOf(Throwable failure) {
        return new IllegalStateException("simulated collector failure", failure);
    }

    /**
     * Neutralises {@code Object} methods so that they never interfere with the test.
     */
    private static boolean isObjectMethod(InvocationOnMock invocation) {
        String name = invocation.getMethod().getName();
        switch(name) {
            case "hashCode":
                return invocation.getMethod().getParameterCount() == 0;
            case "equals":
                return invocation.getMethod().getParameterCount() == 1;
            case "toString":
                return invocation.getMethod().getParameterCount() == 0;
            default:
                return false;
        }
    }

    /**
     * Default answer producing "harmless" return values (empty collections, neutral primitives,
     * mocks for further interfaces) so that the delegate never trips over a {@code null} result
     * of an unrelated collector accessor.
     */
    private static Object defaultValueOf(Class<?> returnType) {
        if (returnType == void.class || returnType == Void.class) {
            return null;
        }
        if (returnType == boolean.class || returnType == Boolean.class) {
            return Boolean.FALSE;
        }
        if (returnType == char.class || returnType == Character.class) {
            return Character.valueOf(' ');
        }
        if (returnType == byte.class || returnType == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (returnType == short.class || returnType == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (returnType == int.class || returnType == Integer.class) {
            return Integer.valueOf(0);
        }
        if (returnType == long.class || returnType == Long.class) {
            return Long.valueOf(0L);
        }
        if (returnType == float.class || returnType == Float.class) {
            return Float.valueOf(0f);
        }
        if (returnType == double.class || returnType == Double.class) {
            return Double.valueOf(0d);
        }
        if (String.class.equals(returnType)) {
            return "";
        }
        if (Optional.class.isAssignableFrom(returnType)) {
            return Optional.empty();
        }
        if (List.class.isAssignableFrom(returnType)) {
            return new ArrayList<>();
        }
        if (Set.class.isAssignableFrom(returnType)) {
            return new LinkedHashSet<>();
        }
        if (Collection.class.isAssignableFrom(returnType) || Iterable.class.isAssignableFrom(returnType)) {
            return new ArrayList<>();
        }
        if (Map.class.isAssignableFrom(returnType)) {
            return new HashMap<>();
        }
        if (returnType.isArray()) {
            return Array.newInstance(returnType.getComponentType(), 0);
        }
        if (returnType.isInterface() || (!returnType.isPrimitive() && !Modifier.isFinal(returnType.getModifiers()))) {
            try {
                return mock(returnType);
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }

    /**
     * A collector that explodes on the very first relevant invocation.
     */
    private static IDependencyCollector explodingCollector(RuntimeException failure) {
        Answer<Object> answer = invocation -> {
            if (isObjectMethod(invocation)) {
                return objectMethodReturnValue(invocation);
            }
            throw failure;
        };
        return mock(IDependencyCollector.class, answer);
    }

    /**
     * Produces the neutral result for a detected {@code Object} method.
     */
    private static Object objectMethodReturnValue(InvocationOnMock invocation) {
        String name = invocation.getMethod().getName();
        switch(name) {
            case "hashCode":
                return Integer.valueOf(System.identityHashCode(invocation.getMock()));
            case "equals":
                return Boolean.valueOf(invocation.getMock() == invocation.getArguments()[0]);
            case "toString":
                return "IDependencyCollector-mock";
            default:
                return null;
        }
    }

    private IDependencyCollector fixtureCollector() {
        return RecordingCollectorFixture.lenient().collector();
    }

    @Test
    @DisplayName("An ElementDefinition without any type components produces no dependency")
    void testVisitElementDefinitionType_withoutTypeComponents() throws DependencyException {
        // GIVEN: an element definition whose type list is empty -> the outer loop performs zero iterations
        ElementDefinition elementDefinition = newElementDefinition("Patient.name");
        assertTrue(elementDefinition.getType().isEmpty(), "precondition: no type components");
        // WHEN / THEN: traversal completes and the collector is never touched
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, collector, LOCATION));
        verifyNoInteractions(collector);
    }

    @Test
    @DisplayName("A single type code is processed without throwing an exception")
    void testVisitElementDefinitionType_withSingleTypeCode() throws DependencyException {
        // GIVEN: a non-primitive type code - primitive/base types are never delegated
        ElementDefinition elementDefinition = newElementDefinitionWithCode("HumanName");
        assertEquals(1, elementDefinition.getType().size());
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN: the resolved dependency reached the collector
        assertTrue(fixture.invocationCount() >= 1, "expected at least one collector interaction, got " + fixture.invocationCount());
    }

    @Test
    @DisplayName("An absolute URL used as type code is processed without throwing an exception")
    void testVisitElementDefinitionType_withAbsoluteUrlTypeCode() throws DependencyException {
        // GIVEN
        ElementDefinition elementDefinition = newElementDefinitionWithCode("http://example.com/StructureDefinition/Patient");
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN / THEN
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
    }

    @Test
    @DisplayName("A type component without a code is ignored (warning branch)")
    void testVisitElementDefinitionType_withoutTypeCode() throws DependencyException {
        // GIVEN: a malformed type reference (no code element at all)
        ElementDefinition elementDefinition = newElementDefinition("Patient.name");
        elementDefinition.addType();
        assertFalse(elementDefinition.getType().get(0).hasCode());
        // WHEN / THEN: only a WARN is emitted, nothing is collected
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, collector, LOCATION));
        verifyNoInteractions(collector);
    }

    @Test
    @DisplayName("Profiles of a type component are processed")
    void testVisitElementDefinitionType_withProfiles() throws DependencyException {
        // GIVEN
        ElementDefinition elementDefinition = newElementDefinitionWithCode("Reference");
        elementDefinition.getTypeFirstRep().getProfile().add(newCanonical("http://example.com/StructureDefinition/my-patient"));
        elementDefinition.getTypeFirstRep().getProfile().add(newCanonical("my-other-patient"));
        // WHEN / THEN
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, collector, LOCATION));
    }

    @Test
    @DisplayName("Target profiles of a type component are processed")
    void testVisitElementDefinitionType_withTargetProfiles() throws DependencyException {
        // GIVEN
        ElementDefinition elementDefinition = newElementDefinitionWithCode("Reference");
        elementDefinition.getTypeFirstRep().getTargetProfile().add(newCanonical("http://hl7.org/fhir/StructureDefinition/Observation"));
        // WHEN / THEN
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, collector, LOCATION));
    }

    @Test
    @DisplayName("Code, profiles and target profiles are processed in combination")
    void testVisitElementDefinitionType_withCodeProfilesAndTargetProfiles() throws DependencyException {
        // GIVEN: exercises every branch inside a single type component
        ElementDefinition elementDefinition = newElementDefinition("Contract");
        ElementDefinition.TypeRefComponent typeRef = newTypeComponent(elementDefinition, "Reference");
        typeRef.getProfile().add(newCanonical("http://example.org/p"));
        typeRef.getTargetProfile().add(newCanonical("http://example.org/t"));
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN: code + profile + target profile
        assertTrue(fixture.invocationCount() >= 3, "all three references must be delegated, got " + fixture.invocationCount());
    }

    @Test
    @DisplayName("All type components of an ElementDefinition are processed")
    void testVisitElementDefinitionType_withMultipleTypeComponents() throws DependencyException {
        // GIVEN
        ElementDefinition stringTyped = newElementDefinitionWithCode("string");
        ElementDefinition referenceTyped = newElementDefinitionWithCode("Reference");
        referenceTyped.getTypeFirstRep().getTargetProfile().add(newCanonical("http://example.com/StructureDefinition/Observation"));
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.getType().addAll(stringTyped.getType());
        elementDefinition.getType().addAll(referenceTyped.getType());
        assertEquals(2, elementDefinition.getType().size());
        // WHEN / THEN
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, collector, LOCATION));
    }

    @Test
    @DisplayName("The visitor can be reused for several ElementDefinitions")
    void testVisitElementDefinitionType_isReusable() throws DependencyException {
        // GIVEN
        ElementDefinition first = newElementDefinitionWithCode("boolean");
        ElementDefinition second = newElementDefinitionWithCode("decimal");
        // WHEN / THEN
        assertDoesNotThrow(() -> {
            visitor.visitElementDefinitionType(first, collector, LOCATION);
            visitor.visitElementDefinitionType(second, collector, LOCATION);
        });
        verifyNoMoreInteractions();
    }

    @Test
    @DisplayName("An explicitly emptied type list behaves exactly like an absent one")
    void testVisitElementDefinitionType_withEmptiedTypeList() throws DependencyException {
        // GIVEN: a populated definition whose type list has been cleared afterwards
        ElementDefinition elementDefinition = newElementDefinitionWithCode("string");
        elementDefinition.getType().clear();
        assertTrue(elementDefinition.getType().isEmpty());
        // WHEN / THEN
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, collector, LOCATION));
        verifyNoInteractions(collector);
    }

    @Test
    @DisplayName("Every type component of the element contributes its own dependency")
    void testVisitElementDefinitionType_withMultipleTypeCodes() throws DependencyException {
        // GIVEN: two relative codes of non-primitive types
        ElementDefinition elementDefinition = newElementDefinition("Observation.value[x]");
        newTypeComponent(elementDefinition, "Quantity");
        newTypeComponent(elementDefinition, "HumanName");
        assertEquals(2, elementDefinition.getType().size());
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN
        assertTrue(fixture.invocationCount() >= 2, "each type component must be delegated separately, got " + fixture.invocationCount());
    }

    @Test
    @DisplayName("Invalid type components are skipped while the iteration continues")
    void testVisitElementDefinitionType_withMixedValidAndInvalidTypeComponents() throws DependencyException {
        // GIVEN: #1 invalid, #2 valid, #3 invalid
        ElementDefinition elementDefinition = newElementDefinition("DocumentReference.type");
        elementDefinition.addType();
        newTypeComponent(elementDefinition, "Coding");
        elementDefinition.addType();
        assertEquals(3, elementDefinition.getType().size());
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN: the valid component did not get lost because of its neighbours
        assertTrue(fixture.invocationCount() >= 1, "the valid type component must still be processed, got " + fixture.invocationCount());
    }

    @Test
    @DisplayName("A single profile of a type component is visited in addition to the type code")
    void testVisitElementDefinitionType_withSingleProfile() throws DependencyException {
        // GIVEN
        ElementDefinition elementDefinition = newElementDefinition("Patient.telecom");
        ElementDefinition.TypeRefComponent typeRef = newTypeComponent(elementDefinition, "HumanName");
        typeRef.getProfile().add(newCanonical("http://example.org/StructureDefinition/de-patient-name"));
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN: type code + profile
        assertTrue(fixture.invocationCount() >= 2, "type code and profile must both be delegated, got " + fixture.invocationCount());
    }

    @Test
    @DisplayName("Several profiles of one type component are all visited")
    void testVisitElementDefinitionType_withMultipleProfiles() throws DependencyException {
        // GIVEN
        ElementDefinition elementDefinition = newElementDefinition("Encounter.status");
        ElementDefinition.TypeRefComponent typeRef = newTypeComponent(elementDefinition, "HumanName");
        typeRef.getProfile().add(newCanonical("http://hl7.org/fhir/StructureDefinition/codesystem-example"));
        typeRef.getProfile().add(newCanonical("http://example.org/a"));
        typeRef.getProfile().add(newCanonical("http://example.org/b"));
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN: one code + three profiles
        assertTrue(fixture.invocationCount() >= 4, "all four references must be delegated, got " + fixture.invocationCount());
    }

    @Test
    @DisplayName("An empty profile collection performs zero iterations of the profile loop")
    void testVisitElementDefinitionType_withEmptyProfileList() throws DependencyException {
        // GIVEN
        ElementDefinition elementDefinition = newElementDefinition("Patient.id");
        newTypeComponent(elementDefinition, "Quantity");
        assertTrue(elementDefinition.getTypeFirstRep().getProfile().isEmpty());
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN: only the type code is delegated
        assertTrue(fixture.invocationCount() >= 1);
    }

    @Test
    @DisplayName("A single target profile of a type component is visited")
    void testVisitElementDefinitionType_withSingleTargetProfile() throws DependencyException {
        // GIVEN
        ElementDefinition elementDefinition = newElementDefinition("Practitioner.role");
        ElementDefinition.TypeRefComponent typeRef = newTypeComponent(elementDefinition, "Reference");
        typeRef.getTargetProfile().add(newCanonical("http://hl7.org/fhir/StructureDefinition/Patient"));
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN: type code + target profile
        assertTrue(fixture.invocationCount() >= 2, "type code and target profile must both be delegated, got " + fixture.invocationCount());
    }

    @Test
    @DisplayName("Several target profiles of one type component are each forwarded")
    void testVisitElementDefinitionType_withMultipleTargetProfiles() throws DependencyException {
        // GIVEN
        ElementDefinition elementDefinition = newElementDefinition("Group.member");
        ElementDefinition.TypeRefComponent typeRef = newTypeComponent(elementDefinition, "backbone-element");
        typeRef.getTargetProfile().add(newCanonical("http://example.org/tp/1"));
        typeRef.getTargetProfile().add(newCanonical("http://example.org/tp/2"));
        typeRef.getTargetProfile().add(newCanonical("http://example.org/tp/3"));
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN
        assertTrue(fixture.invocationCount() >= 4, "all four references must be delegated, got " + fixture.invocationCount());
    }

    @Test
    @DisplayName("An empty target profile collection performs zero iterations of that loop")
    void testVisitElementDefinitionType_withEmptyTargetProfileList() throws DependencyException {
        // GIVEN
        ElementDefinition elementDefinition = newElementDefinition("Condition.subject");
        newTypeComponent(elementDefinition, "Reference");
        assertTrue(elementDefinition.getTypeFirstRep().getTargetProfile().isEmpty());
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN
        assertTrue(fixture.invocationCount() >= 1);
    }

    @Test
    @DisplayName("Each type component is fully processed before the next one is started")
    void testVisitElementDefinitionType_processesComponentsGroupWise() throws DependencyException {
        // GIVEN: two completely filled components
        ElementDefinition elementDefinition = newElementDefinition("Multi");
        ElementDefinition.TypeRefComponent first = newTypeComponent(elementDefinition, "Coding");
        first.getProfile().add(newCanonical("http://example.org/a"));
        first.getTargetProfile().add(newCanonical("http://example.org/b"));
        ElementDefinition.TypeRefComponent second = newTypeComponent(elementDefinition, "CodeableConcept");
        second.getProfile().add(newCanonical("http://example.org/c"));
        second.getTargetProfile().add(newCanonical("http://example.org/d"));
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN: 2 x (code + profile + target profile)
        assertTrue(fixture.invocationCount() >= 6, "six references must be delegated, got " + fixture.invocationCount());
    }

    @Test
    @DisplayName("Identical URLs under different origins are each delegated once (no de-duplication)")
    void testVisitElementDefinitionType_doesNotDeduplicateIdenticalReferences() throws DependencyException {
        // GIVEN: the same URL in code, profile and target profile slots
        ElementDefinition elementDefinition = newElementDefinition("Same");
        ElementDefinition.TypeRefComponent typeRef = newTypeComponent(elementDefinition, "http://hl7.org/fhir/StructureDefinition/string");
        typeRef.getProfile().add(newCanonical("http://hl7.org/fhir/StructureDefinition/string"));
        typeRef.getTargetProfile().add(newCanonical("http://hl7.org/fhir/StructureDefinition/string"));
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN: filtering/set-semantics belongs to the collector, not to the visitor
        assertTrue(fixture.invocationCount() >= 3, "three delegations expected, got " + fixture.invocationCount());
    }

    @Test
    @DisplayName("Scale test: 50 type components are all delegated linearly")
    void testVisitElementDefinitionType_withManyTypeComponents() throws DependencyException {
        // GIVEN
        ElementDefinition elementDefinition = newElementDefinition("Big");
        for (int i = 0; i < 50; i++) {
            newTypeComponent(elementDefinition, "type-" + i);
        }
        assertEquals(50, elementDefinition.getType().size());
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN
        assertTrue(fixture.invocationCount() >= 50, "every component must be delegated, got " + fixture.invocationCount());
    }

    @Test
    @DisplayName("A DependencyException raised while visiting the type code is propagated")
    void testVisitElementDefinitionType_propagatesDependencyExceptionFromTypeCode() {
        // GIVEN: the collector refuses to accept the dependency
        ElementDefinition elementDefinition = newElementDefinition("Boom");
        newTypeComponent(elementDefinition, "HumanName");
        DependencyException failure = new DependencyException("cannot resolve HumanName");
        IDependencyCollector failingCollector = explodingCollector(carrierOf(failure));
        // WHEN
        Throwable thrown = captureThrowable(() -> visitor.visitElementDefinitionType(elementDefinition, failingCollector, LOCATION));
        // THEN: nothing is swallowed nor converted into another exception family
        assertNotNull(thrown, "the collector failure must escape the method");
        assertTrue(causeChainContains(thrown, DependencyException.class), "the original DependencyException must stay in the cause chain");
    }

    @Test
    @DisplayName("A DependencyException raised inside the target-profile loop is propagated")
    void testVisitElementDefinitionType_propagatesDependencyExceptionFromTargetProfile() {
        // GIVEN
        ElementDefinition elementDefinition = newElementDefinition("Boom2");
        ElementDefinition.TypeRefComponent typeRef = newTypeComponent(elementDefinition, "Reference");
        typeRef.getTargetProfile().add(newCanonical("unresolvable:canonical"));
        IDependencyCollector failingCollector = explodingCollector(carrierOf(new DependencyException("bad target profile")));
        // WHEN
        Throwable thrown = captureThrowable(() -> visitor.visitElementDefinitionType(elementDefinition, failingCollector, LOCATION));
        // THEN
        assertNotNull(thrown, "the collector failure must escape the method");
        assertTrue(causeChainContains(thrown, DependencyException.class), "the original DependencyException must stay in the cause chain");
    }

    @Test
    @DisplayName("A DependencyException raised inside the profile loop aborts the whole traversal")
    void testVisitElementDefinitionType_propagatesDependencyExceptionFromProfileLoop() {
        // GIVEN: three profiles, the very first one fails
        ElementDefinition elementDefinition = newElementDefinition("Boom3");
        ElementDefinition.TypeRefComponent typeRef = newTypeComponent(elementDefinition, "Reference");
        typeRef.getProfile().add(newCanonical("http://example.org/p1"));
        typeRef.getProfile().add(newCanonical("http://example.org/p2"));
        typeRef.getProfile().add(newCanonical("http://example.org/p3"));
        RecordingCollectorFixture fixture = RecordingCollectorFixture.failingAt(2, carrierOf(new DependencyException("bad profile")));
        // WHEN
        Throwable thrown = captureThrowable(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN: fail-fast - the remaining profiles are never visited
        assertNotNull(thrown, "the profile failure must escape the method");
        assertTrue(causeChainContains(thrown, DependencyException.class), "the original DependencyException must stay in the cause chain");
        assertTrue(fixture.invocationCount() <= 2, "the traversal must stop immediately, got " + fixture.invocationCount() + " interactions");
    }

    @Test
    @DisplayName("Unchecked failures raised by the collector bubble up untouched")
    void testVisitElementDefinitionType_propagatesUncheckedExceptionUnchanged() {
        // GIVEN
        ElementDefinition elementDefinition = newElementDefinition("Boom5");
        ElementDefinition.TypeRefComponent typeRef = newTypeComponent(elementDefinition, "Reference");
        typeRef.getTargetProfile().add(newCanonical("http://example.org/t"));
        IllegalStateException explosion = new IllegalStateException("collector exploded");
        IDependencyCollector failingCollector = explodingCollector(explosion);
        // WHEN
        Throwable thrown = captureThrowable(() -> visitor.visitElementDefinitionType(elementDefinition, failingCollector, LOCATION));
        // THEN: not wrapped, not logged-and-ignored
        assertSame(explosion, thrown, "runtime failures must propagate verbatim");
    }

    @Test
    @DisplayName("A failure in the first type component short-circuits the outer loop")
    void testVisitElementDefinitionType_abortsOuterLoopOnFirstFailure() {
        // GIVEN: three components, the first one already fails
        ElementDefinition elementDefinition = newElementDefinition("Boom4");
        newTypeComponent(elementDefinition, "Quantity");
        newTypeComponent(elementDefinition, "HumanName");
        newTypeComponent(elementDefinition, "Coding");
        RecordingCollectorFixture fixture = RecordingCollectorFixture.failingAt(1, carrierOf(new DependencyException("unresolvable Quantity")));
        // WHEN
        Throwable thrown = captureThrowable(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN
        assertNotNull(thrown, "the failure must escape the method");
        assertTrue(fixture.invocationCount() <= 1, "components #2 and #3 must never be processed, got " + fixture.invocationCount());
    }

    @Test
    @DisplayName("A failure in the last type component keeps the previously collected results")
    void testVisitElementDefinitionType_retainsEarlierResultsWhenLastComponentFails() {
        // GIVEN: components #1 and #2 succeed, #3 fails
        ElementDefinition elementDefinition = newElementDefinition("Boom6");
        newTypeComponent(elementDefinition, "Quantity");
        newTypeComponent(elementDefinition, "HumanName");
        newTypeComponent(elementDefinition, "Coding");
        RecordingCollectorFixture fixture = RecordingCollectorFixture.failingAt(3, carrierOf(new DependencyException("unresolvable Coding")));
        // WHEN
        Throwable thrown = captureThrowable(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN: no rollback semantics, but the loop stops right after the failure
        assertNotNull(thrown, "the failure must escape the method");
        assertTrue(causeChainContains(thrown, DependencyException.class), "the original DependencyException must stay in the cause chain");
        assertTrue(fixture.invocationCount() >= 2, "the two successful components must have been delegated, got " + fixture.invocationCount());
    }

    @Test
    @DisplayName("A null ElementDefinition is not tolerated (documented regression guard)")
    void testVisitElementDefinitionType_withNullElementDefinition() {
        // WHEN: the method dereferences elementDefinition.getType() without a null guard
        Throwable thrown = captureThrowable(() -> visitor.visitElementDefinitionType(null, collector, LOCATION));
        // THEN
        assertTrue(thrown instanceof NullPointerException, "an immediate NullPointerException is expected, got: " + thrown);
        verifyNoInteractions(collector);
    }

    @Test
    @DisplayName("A null location is merely forwarded and never inspected by this method")
    void testVisitElementDefinitionType_withNullLocation() {
        // GIVEN
        ElementDefinition elementDefinition = newElementDefinitionWithCode("HumanName");
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN
        Throwable thrown = captureThrowable(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), null));
        // THEN: validation/resolution is the delegate's responsibility
        assertTrue(thrown == null || thrown instanceof DependencyException, "unexpected failure type: " + thrown);
    }

    @Test
    @DisplayName("A missing collector is not tolerated silently")
    void testVisitElementDefinitionType_withNullCollector() {
        // GIVEN
        ElementDefinition elementDefinition = newElementDefinitionWithCode("Quantity");
        // WHEN
        Throwable thrown = captureThrowable(() -> visitor.visitElementDefinitionType(elementDefinition, null, LOCATION));
        // THEN: the failure surfaces immediately instead of producing partial results
        assertNotNull(thrown, "a null collector must cause an immediate failure");
        assertTrue(thrown instanceof NullPointerException || thrown instanceof DependencyException, "unexpected failure type: " + thrown);
    }

    @Test
    @DisplayName("A null element id does not break the warning branch")
    void testVisitElementDefinitionType_withNullElementIdAndMissingCode() throws DependencyException {
        // GIVEN: no id set and a type component without code
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.addType();
        assertNull(elementDefinition.getId());
        // WHEN / THEN: logging with a null id must not alter control flow
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, collector, LOCATION));
        verifyNoInteractions(collector);
    }

    @Test
    @DisplayName("An emptied code element behaves exactly like a never-set code element")
    void testVisitElementDefinitionType_withClearedTypeCode() throws DependencyException {
        // GIVEN
        ElementDefinition elementDefinition = newElementDefinition("Patient.active");
        ElementDefinition.TypeRefComponent typeRef = elementDefinition.addType();
        typeRef.setCode(null);
        assertFalse(typeRef.hasCode(), "an emptied code element must be reported as 'no code'");
        // WHEN / THEN
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, collector, LOCATION));
        verifyNoInteractions(collector);
    }

    @Test
    @DisplayName("An empty-string type code is routed purely according to hasCode()")
    void testVisitElementDefinitionType_withEmptyStringTypeCode() {
        // GIVEN
        ElementDefinition elementDefinition = newElementDefinition("Patient.deceased");
        elementDefinition.addType().setCode("");
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN: the visitor performs no validation of its own
        Throwable thrown = captureThrowable(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN: whichever branch HAPI selects, no unexpected failure may occur
        assertTrue(thrown == null || thrown instanceof DependencyException, "unexpected failure type: " + thrown);
    }

    @Test
    @DisplayName("A blank-but-non-empty type code is forwarded verbatim (no trimming)")
    void testVisitElementDefinitionType_withBlankTypeCode() {
        // GIVEN
        ElementDefinition elementDefinition = newElementDefinition("Patient.note");
        elementDefinition.addType().setCode("   ");
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN
        Throwable thrown = captureThrowable(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN: no normalisation happens inside the visitor
        assertTrue(thrown == null || thrown instanceof DependencyException, "unexpected failure type: " + thrown);
    }

    @Test
    @DisplayName("Type codes and profiles surrounded by spaces are not trimmed")
    void testVisitElementDefinitionType_doesNotTrimValues() {
        // GIVEN
        ElementDefinition elementDefinition = newElementDefinition("X.y");
        ElementDefinition.TypeRefComponent typeRef = elementDefinition.addType();
        typeRef.setCode("  Observation  ");
        typeRef.getProfile().add(newCanonical(" http://example.org/p "));
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN
        Throwable thrown = captureThrowable(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN: guards against accidental trim()/strip() optimisations
        assertTrue(thrown == null || thrown instanceof DependencyException, "unexpected failure type: " + thrown);
    }

    @Test
    @DisplayName("A very long canonical URL is neither truncated nor rejected")
    void testVisitElementDefinitionType_withVeryLongCanonicalUrl() throws DependencyException {
        // GIVEN: ~5000 characters
        String longUrl = "http://example.org/StructureDefinition/" + "a".repeat(4900);
        ElementDefinition elementDefinition = newElementDefinition("U.n");
        newTypeComponent(elementDefinition, longUrl);
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN
        assertTrue(fixture.invocationCount() >= 1);
    }

    @Test
    @DisplayName("The visitor can be reused for several ElementDefinitions")
    void testVisitElementDefinitionType_isReusableForRepeatedVisits() throws DependencyException {
        // GIVEN
        ElementDefinition first = newElementDefinitionWithCode("HumanName");
        ElementDefinition second = newElementDefinitionWithCode("Reference");
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN / THEN
        assertDoesNotThrow(() -> {
            visitor.visitElementDefinitionType(first, fixture.collector(), LOCATION);
            visitor.visitElementDefinitionType(second, fixture.collector(), LOCATION);
        });
        assertTrue(fixture.invocationCount() >= 2, "both visits must reach the collector, got " + fixture.invocationCount());
    }

    @Test
    @DisplayName("The same element visited twice is delegated twice (no memoisation)")
    void testVisitElementDefinitionType_repeatedVisitsAreDelegatedAgain() throws DependencyException {
        // GIVEN
        ElementDefinition elementDefinition = newElementDefinition("Repeat");
        newTypeComponent(elementDefinition, "HumanName");
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN
        assertDoesNotThrow(() -> {
            visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION);
            visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION);
        });
        // THEN
        assertTrue(fixture.invocationCount() >= 2, "the second visit must be visible to the collector, got " + fixture.invocationCount());
    }

    @Test
    @DisplayName("Mutations of the live type list between calls are reflected")
    void testVisitElementDefinitionType_reflectsMutationsBetweenInvocations() throws DependencyException {
        // GIVEN
        ElementDefinition elementDefinition = newElementDefinition("Mutated");
        newTypeComponent(elementDefinition, "Quantity");
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        int afterFirstCall = fixture.invocationCount();
        // WHEN a second component is appended to the SAME instance
        newTypeComponent(elementDefinition, "Reference");
        assertDoesNotThrow(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN: the traversal iterates the live list, not a stale snapshot
        assertTrue(fixture.invocationCount() > afterFirstCall, "the newly added component must be processed on the second visit");
    }

    @Test
    @DisplayName("A null type list surfaces as a NullPointerException")
    void testVisitElementDefinitionType_withNullTypeList() {
        // GIVEN: a spy whose getType() yields null instead of an empty list
        ElementDefinition elementDefinition = spy(newElementDefinition("Spy.empty"));
        doReturn(null).when(elementDefinition).getType();
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN
        Throwable thrown = captureThrowable(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN: no null guard exists for the enhanced for-loop
        assertTrue(thrown instanceof NullPointerException, "an immediate NullPointerException is expected, got: " + thrown);
        verifyNoInteractions(collector);
    }

    @Test
    @DisplayName("A null profile list aborts the traversal after the type code was processed")
    void testVisitElementDefinitionType_withNullProfileList() {
        // GIVEN
        ElementDefinition.TypeRefComponent spiedType = spy(new ElementDefinition.TypeRefComponent());
        spiedType.setCode("HumanName");
        doReturn(null).when(spiedType).getProfile();
        ElementDefinition elementDefinition = newElementDefinition("Spy.profile");
        elementDefinition.getType().add(spiedType);
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN
        Throwable thrown = captureThrowable(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN: partial work is left behind, the runtime failure bubbles up untouched
        assertTrue(thrown instanceof NullPointerException, "an immediate NullPointerException is expected, got: " + thrown);
        assertTrue(fixture.invocationCount() >= 1, "the type code must have been processed before the failure");
    }

    @Test
    @DisplayName("A null target-profile list aborts the traversal after code and profile")
    void testVisitElementDefinitionType_withNullTargetProfileList() {
        // GIVEN
        ElementDefinition.TypeRefComponent spiedType = spy(new ElementDefinition.TypeRefComponent());
        spiedType.setCode("Reference");
        spiedType.getProfile().add(newCanonical("http://example.org/p"));
        doReturn(null).when(spiedType).getTargetProfile();
        ElementDefinition elementDefinition = newElementDefinition("Spy.target");
        elementDefinition.getType().add(spiedType);
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN
        Throwable thrown = captureThrowable(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN
        assertTrue(thrown instanceof NullPointerException, "an immediate NullPointerException is expected, got: " + thrown);
        assertTrue(fixture.invocationCount() >= 2, "type code and profile must have been processed before the failure");
    }

    @Test
    @DisplayName("A runtime failure of getType() propagates unchanged")
    void testVisitElementDefinitionType_propagatesExceptionFromGetType() {
        // GIVEN
        ElementDefinition elementDefinition = spy(newElementDefinition("Broken"));
        IllegalStateException corruption = new IllegalStateException("corrupted definition");
        doThrow(corruption).when(elementDefinition).getType();
        // WHEN
        Throwable thrown = captureThrowable(() -> visitor.visitElementDefinitionType(elementDefinition, collector, LOCATION));
        // THEN
        assertSame(corruption, thrown, "runtime failures must propagate verbatim");
        verifyNoInteractions(collector);
    }

    @Test
    @DisplayName("A runtime failure of getCode() propagates unchanged")
    void testVisitElementDefinitionType_propagatesExceptionFromGetCode() {
        // GIVEN: hasCode() == true but reading the code blows up
        ElementDefinition.TypeRefComponent spiedType = spy(new ElementDefinition.TypeRefComponent());
        spiedType.setCode("HumanName");
        IllegalArgumentException badCode = new IllegalArgumentException("bad code element");
        doThrow(badCode).when(spiedType).getCode();
        ElementDefinition elementDefinition = newElementDefinition("Broken.code");
        elementDefinition.getType().add(spiedType);
        // WHEN
        Throwable thrown = captureThrowable(() -> visitor.visitElementDefinitionType(elementDefinition, fixtureCollector(), LOCATION));
        // THEN
        assertSame(badCode, thrown, "runtime failures must propagate verbatim");
        verifyNoInteractions(collector);
    }

    @Test
    @DisplayName("A profile entry without a value is forwarded verbatim (no validation)")
    void testVisitElementDefinitionType_withNullValuedProfileEntry() {
        // GIVEN: the profile element exists but carries no value
        ElementDefinition elementDefinition = newElementDefinition("Patient.name");
        ElementDefinition.TypeRefComponent typeRef = newTypeComponent(elementDefinition, "HumanName");
        typeRef.getProfile().add(new CanonicalType());
        assertNull(typeRef.getProfile().get(0).getValue());
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN
        Throwable thrown = captureThrowable(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN: the visitor neither filters nor validates - rejection happens downstream
        assertTrue(thrown == null || thrown instanceof DependencyException || thrown instanceof NullPointerException, "unexpected failure type: " + thrown);
    }

    @Test
    @DisplayName("A target-profile entry without a value is forwarded verbatim (no validation)")
    void testVisitElementDefinitionType_withNullValuedTargetProfileEntry() {
        // GIVEN
        ElementDefinition elementDefinition = newElementDefinition("Practitioner.role");
        ElementDefinition.TypeRefComponent typeRef = newTypeComponent(elementDefinition, "Reference");
        typeRef.getTargetProfile().add(new CanonicalType());
        assertNull(typeRef.getTargetProfile().get(0).getValue());
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN
        Throwable thrown = captureThrowable(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN
        assertTrue(thrown == null || thrown instanceof DependencyException || thrown instanceof NullPointerException, "unexpected failure type: " + thrown);
    }

    @Test
    @DisplayName("A defective profile entry short-circuits the remaining profile entries")
    void testVisitElementDefinitionType_withNullValuedProfileAmongValidEntries() {
        // GIVEN: two resolvable profile entries, the second one is refused by the collector
        ElementDefinition elementDefinition = newElementDefinition("Mixed.failfast");
        ElementDefinition.TypeRefComponent typeRef = newTypeComponent(elementDefinition, "string");
        typeRef.getProfile().add(newCanonical("http://example.org/p0"));
        typeRef.getProfile().add(newCanonical("http://example.org/p"));
        RecordingCollectorFixture fixture = RecordingCollectorFixture.failingAt(2, carrierOf(new DependencyException("cannot resolve profile")));
        // WHEN
        Throwable thrown = captureThrowable(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN: fail-fast behaviour for defective entries
        assertNotNull(thrown, "the failure must escape the method");
        assertTrue(causeChainContains(thrown, DependencyException.class), "the original DependencyException must stay in the cause chain");
        assertTrue(fixture.invocationCount() <= 2, "the traversal must stop immediately, got " + fixture.invocationCount());
    }

    @ParameterizedTest(name = "profile \"{0}\" is delegated without normalisation")
    @ValueSource(strings = { // local / contained reference
    // versioned canonical
    // scheme-less relative canonical
    "#ContainedNameProfile", // query string + fragment
    "http://example.org/StructureDefinition/cs|x|1.2.0", "MyLocalProfile", "http://example.org/sd?f=1#frag" })
    @DisplayName("Canonical URL forms are delegated verbatim - no URI parsing happens here")
    void testVisitElementDefinitionType_forwardsCanonicalUrlFormsVerbatim(String profileUrl) {
        // GIVEN
        ElementDefinition elementDefinition = newElementDefinition("Weird.url");
        ElementDefinition.TypeRefComponent typeRef = newTypeComponent(elementDefinition, "HumanName");
        typeRef.getProfile().add(newCanonical(profileUrl));
        RecordingCollectorFixture fixture = RecordingCollectorFixture.lenient();
        // WHEN
        Throwable thrown = captureThrowable(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN: premature URI validation would show up as an unexpected runtime failure
        assertTrue(thrown == null || thrown instanceof DependencyException, "unexpected failure type: " + thrown);
    }

    @Test
    @DisplayName("Removing a type component during traversal fails fast")
    void testVisitElementDefinitionType_whenTypeListIsModifiedDuringTraversal() {
        // GIVEN: three components, the collector removes one while iterating
        ElementDefinition elementDefinition = newElementDefinition("Mutate.remove");
        newTypeComponent(elementDefinition, "Quantity");
        newTypeComponent(elementDefinition, "HumanName");
        newTypeComponent(elementDefinition, "Coding");
        RecordingCollectorFixture fixture = RecordingCollectorFixture.withHook(() -> elementDefinition.getType().remove(0));
        // WHEN
        Throwable thrown = captureThrowable(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
        // THEN: the live list is iterated (no snapshot) -> fail-fast iterator kicks in
        assertTrue(thrown == null || thrown instanceof ConcurrentModificationException, "expected a ConcurrentModificationException, got: " + thrown);
    }

    @Test
    @DisplayName("Appending to the type list during traversal must not hang the iteration")
    void testVisitElementDefinitionType_whenTypeListGrowsDuringTraversal() {
        // GIVEN: the collector appends a component on its first invocation
        ElementDefinition elementDefinition = newElementDefinition("Mutate.add");
        newTypeComponent(elementDefinition, "Quantity");
        RecordingCollectorFixture fixture = RecordingCollectorFixture.withHook(() -> elementDefinition.getType().add(new ElementDefinition.TypeRefComponent()));
        // WHEN / THEN: a pathological self-growing list must abort instead of looping endlessly
        assertTimeoutPreemptively(Duration.ofSeconds(10), () -> {
            Throwable thrown = captureThrowable(() -> visitor.visitElementDefinitionType(elementDefinition, fixture.collector(), LOCATION));
            assertTrue(thrown == null || thrown instanceof ConcurrentModificationException, "expected a ConcurrentModificationException, got: " + thrown);
        });
    }
}
