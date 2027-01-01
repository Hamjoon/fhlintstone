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
package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR5_getPath_Test {

    /**
     * Shared (immutable) fixtures available for all tests of this class.
     */
    private static AutoCloseable mocksScope;

    /**
     * The mocked FHIR R5 object which is wrapped by the accessor under test.
     */
    private ElementDefinition wrapped;

    /**
     * The mocked accessor cache (which also acts as accessor factory).
     */
    private IAccessorCache cache;

    /**
     * The instance which is tested.
     */
    private ElementDefinitionAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // Nothing has to be prepared globally for these tests.
        // A scope is opened so that any created mocks can be released afterwards.
        mocksScope = MockitoAnnotations.openMocks(ElementDefinitionAccessorR5_getPath_Test.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: a wrapped ElementDefinition and an accessor cache
        this.wrapped = mock(ElementDefinition.class);
        this.cache = mock(IAccessorCache.class);
        this.accessor = new ElementDefinitionAccessorR5(this.cache, this.wrapped);
        assertNotNull(this.accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        this.accessor = null;
        this.cache = null;
        this.wrapped = null;
    }

    @AfterAll
    static void teardownAfterAll() throws Exception {
        if (mocksScope != null) {
            mocksScope.close();
            mocksScope = null;
        }
    }

    /**
     * Test data for {@link #test_GetPath_WhenWrappedElementDefinitionDeclaresAPath(String, String)}.
     * <ul>
     *   <li>a normally populated path</li>
     *   <li>a deeply nested / qualified FHIR path (dots, brackets, ofType expressions)</li>
     *   <li>the minimal non-empty path (one character)</li>
     *   <li>a whitespace-only path (HAPI's hasPath() only checks null/emptiness)</li>
     * </ul>
     */
    static Stream<Arguments> declaredPathProvider() {
        return Stream.of(arguments("Patient.name", "Patient.name"), arguments("Bundle.entry.resource.ofType(Observation).value[x]", "Bundle.entry.resource.ofType(Observation).value[x]"), arguments("a", "a"), arguments(" ", " "));
    }

    /**
     * Test data for {@link #test_GetPath_WhenWrappedElementDefinitionHasNoPath(ElementDefinition)}:
     * <ul>
     *   <li>a freshly created element definition (path == null)</li>
     *   <li>an element definition whose path was reset to {@code null} after being set</li>
     *   <li>an element definition with an empty-string path (hasPath() == false)</li>
     * </ul>
     */
    static Stream<ElementDefinition> elementDefinitionsWithoutPath() {
        final ElementDefinition cleared = new ElementDefinition();
        cleared.setPath("Questionnaire.item.answerValueSet");
        cleared.setPath(null);
        return Stream.of(new ElementDefinition(), cleared, new ElementDefinition().setPath(""));
    }

    /**
     * Resets the private final field {@code elementDefinition} of the given accessor to
     * {@code null} using reflection (the production code provides no other way to reach it).
     *
     * @param instance the accessor to modify
     * @throws Exception if the field cannot be accessed
     */
    private static void nullifyWrappedElementDefinition(final ElementDefinitionAccessorR5 instance) throws Exception {
        final Field field = ElementDefinitionAccessorR5.class.getDeclaredField("elementDefinition");
        field.setAccessible(true);
        field.set(instance, null);
    }

    @Test
    void test_GetPath_WithoutValue() {
        // given
        when(wrapped.hasPath()).thenReturn(false);
        // when
        final Optional<String> result = accessor.getPath();
        // then
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetPath_WithValue() {
        // given
        when(wrapped.hasPath()).thenReturn(true);
        when(wrapped.getPath()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> result = accessor.getPath();
        // then
        assertThat(result).contains("Lorem ipsum");
    }

    @Test
    void test_GetPath_EmptyValue() {
        // given
        when(wrapped.hasPath()).thenReturn(true);
        when(wrapped.getPath()).thenReturn("");
        // when
        final Optional<String> result = accessor.getPath();
        // then
        assertThat(result).contains("");
    }

    /**
     * Covers the 'true' branch with real (non mocked) model instances. The path string must be
     * returned unchanged, no matter whether it is a simple, a complex, a one-character or a
     * whitespace-only path.
     */
    @ParameterizedTest(name = "[{index}] path = \"{0}\"")
    @MethodSource("declaredPathProvider")
    void test_GetPath_WhenWrappedElementDefinitionDeclaresAPath(final String path, final String expectedPath) {
        // given: a real ElementDefinition carrying the given path
        final ElementDefinition elementDefinition = new ElementDefinition().setPath(path);
        final ElementDefinitionAccessorR5 accessorUnderTest = new ElementDefinitionAccessorR5(this.cache, elementDefinition);
        // sanity check of the fixture itself
        assertThat(elementDefinition.hasPath()).isTrue();
        // when
        final Optional<String> result = accessorUnderTest.getPath();
        // then: the present branch is taken and the value is passed through verbatim
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(expectedPath);
    }

    /**
     * Covers the 'else' branch: a {@code null}, an explicitly cleared or an empty path must
     * result in an empty Optional - and must never raise an exception.
     */
    @ParameterizedTest(name = "[{index}] elementDefinition = {0}")
    @MethodSource("elementDefinitionsWithoutPath")
    void test_GetPath_WhenWrappedElementDefinitionHasNoPath(final ElementDefinition elementDefinition) {
        // given
        final ElementDefinitionAccessorR5 accessorUnderTest = new ElementDefinitionAccessorR5(this.cache, elementDefinition);
        // sanity check of the fixture itself
        assertThat(elementDefinition.hasPath()).isFalse();
        // when / then: no exception, empty Optional
        assertThatCode(() -> accessorUnderTest.getPath()).doesNotThrowAnyException();
        final Optional<String> result = accessorUnderTest.getPath();
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
        assertThat(result.orElse(null)).isNull();
    }

    /**
     * The method is stateless/idempotent: repeated invocations return equivalent results and
     * neither cache nor consume internal state.
     */
    @Test
    void test_GetPath_IsIdempotent() {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition().setPath("Patient.name");
        final ElementDefinitionAccessorR5 accessorUnderTest = new ElementDefinitionAccessorR5(this.cache, elementDefinition);
        // when
        final Optional<String> first = accessorUnderTest.getPath();
        final Optional<String> second = accessorUnderTest.getPath();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(first).contains("Patient.name");
        assertThat(second).contains("Patient.name");
    }

    /**
     * The accessor always delegates to the <b>current</b> state of the wrapped model instead of
     * returning a stale snapshot taken at construction time.
     */
    @Test
    void test_GetPath_ReflectsCurrentStateOfTheWrappedElementDefinition() {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition().setPath("Observation.code");
        final ElementDefinitionAccessorR5 accessorUnderTest = new ElementDefinitionAccessorR5(this.cache, elementDefinition);
        // when: the very first read
        final Optional<String> before = accessorUnderTest.getPath();
        // when: the model is modified afterwards
        elementDefinition.setPath("Observation.code.coding");
        final Optional<String> after = accessorUnderTest.getPath();
        // then
        assertThat(before).contains("Observation.code");
        assertThat(after).contains("Observation.code.coding");
    }

    /**
     * {@code getPath()} is a pure read operation: it must not mutate the underlying model.
     */
    @Test
    void test_GetPath_DoesNotMutateTheWrappedElementDefinition() {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition().setPath("StructureDefinition.frozenSnapshot");
        final ElementDefinitionAccessorR5 accessorUnderTest = new ElementDefinitionAccessorR5(this.cache, elementDefinition);
        // when
        final Optional<String> result = accessorUnderTest.getPath();
        // then: the model is untouched
        assertThat(result).contains("StructureDefinition.frozenSnapshot");
        assertThat(elementDefinition.hasPath()).isTrue();
        assertThat(elementDefinition.getPath()).isEqualTo("StructureDefinition.frozenSnapshot");
    }

    /**
     * A path introduced through {@code setPath()} (instead of a constructor) is reported as
     * present, proving that the accessor reads the value lazily from the wrapped model.
     */
    @Test
    void test_GetPath_ForPathAssignedViaSetter() {
        // given
        final String path = "Observation.subject.where(linkId=\"ref-1\").reference";
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath(path);
        final ElementDefinitionAccessorR5 accessorUnderTest = new ElementDefinitionAccessorR5(this.cache, elementDefinition);
        // when
        final Optional<String> result = accessorUnderTest.getPath();
        // then
        assertThat(result).contains(path);
    }

    /**
     * A detached copy of an element definition carries the identical path, therefore the accessor
     * must not depend on the identity of the original instance.
     */
    @Test
    void test_GetPath_ForCopiedElementDefinition() {
        // given
        final ElementDefinition original = new ElementDefinition().setPath("Questionnaire.item.control.binding.valueSet");
        final ElementDefinition copy = (ElementDefinition) original.copy();
        final ElementDefinitionAccessorR5 accessorUnderTest = new ElementDefinitionAccessorR5(this.cache, copy);
        // when
        final Optional<String> result = accessorUnderTest.getPath();
        // then
        assertThat(result).contains("Questionnaire.item.control.binding.valueSet");
        assertThat(result).isNotSameAs(original.getPath());
    }

    /**
     * Real-world scenario: element definitions recovered from a deserialized
     * {@code StructureDefinition.snapshot} expose their declared path unchanged.
     *
     * <p>The JSON fragment
     * <pre>{@code
     * {"resourceType":"StructureDefinition",
     *  "snapshot":{"element":[{"id":"e1","path":"StructureDefinition.snapshot.element"}]}}
     * }</pre>
     * yields exactly the element definition built below (the parser only fills the very same
     * properties), so the accessor behaviour is identical.
     */
    @Test
    void test_GetPath_ForElementDefinitionFromParsedStructureDefinitionSnapshot() {
        // given: the first snapshot element of the JSON fragment above
        final ElementDefinition snapshotElement = new ElementDefinition();
        snapshotElement.setId("e1");
        snapshotElement.setPath("StructureDefinition.snapshot.element");
        final ElementDefinitionAccessorR5 accessorUnderTest = new ElementDefinitionAccessorR5(this.cache, snapshotElement);
        // when
        final Optional<String> result = accessorUnderTest.getPath();
        // then
        assertThat(result).contains("StructureDefinition.snapshot.element");
    }

    /**
     * Uncovered exception scenario: the method dereferences the wrapped model without any null
     * guard, therefore a {@code null} delegate leads to a {@link NullPointerException} instead of
     * a silently returned empty Optional. Callers cannot rely on {@code getPath()} being null-safe.
     */
    @Test
    void test_GetPath_WithNullWrappedElementDefinition_ThrowsNullPointerException() {
        // given: an accessor without a wrapped model (the superclass performs no null validation)
        final ElementDefinitionAccessorR5 accessorWithNullDelegate = new ElementDefinitionAccessorR5(this.cache, null);
        // when / then
        assertThatThrownBy(() -> accessorWithNullDelegate.getPath()).isInstanceOf(NullPointerException.class);
    }

    /**
     * Simulates a broken/injected state where the (nominally immutable) delegate becomes
     * {@code null} after construction. This proves that the NPE originates from the field
     * dereference inside {@code getPath()} and not from the constructor.
     */
    @Test
    void test_GetPath_AfterDelegateFieldWasResetToNull_ThrowsNullPointerException() throws Exception {
        // given: a properly constructed accessor whose delegate is forcibly removed
        final ElementDefinition elementDefinition = new ElementDefinition().setPath("Patient.name");
        final ElementDefinitionAccessorR5 accessorUnderTest = new ElementDefinitionAccessorR5(this.cache, elementDefinition);
        assertThat(accessorUnderTest.getPath()).contains("Patient.name");
        nullifyWrappedElementDefinition(accessorUnderTest);
        // when / then
        assertThatThrownBy(() -> accessorUnderTest.getPath()).isInstanceOf(NullPointerException.class);
    }
}
