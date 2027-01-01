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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR4_getPath_Test {

    /**
     * Constant used as the expected path value.
     */
    private static final String LOREM_IPSUM = "Lorem ipsum";

    /**
     * Mock of the wrapped FHIR R4 model object.
     */
    private ElementDefinition wrapped;

    /**
     * Mock of the accessor cache (accessor factory).
     */
    private IAccessorCache cache;

    /**
     * The object under test.
     */
    private ElementDefinitionAccessorR4 accessor;

    /**
     * A realistic, deeply nested FHIR path used in several scenarios.
     */
    private static final String DEEP_PATH = "Bundle.entry.resource.ofType.Patient.identifier.system";

    /**
     * Repeating segment used to build a very large path value.
     */
    private static final String LARGE_PATH_SEGMENT = "a.b.c.";

    @BeforeEach
    void setupBeforeEach() {
        // given: the wrapped model object and the accessor cache are dependencies
        // of the target class and therefore have to be provided (mocked) upfront.
        this.wrapped = mock(ElementDefinition.class);
        this.cache = mock(IAccessorCache.class);
        this.accessor = new ElementDefinitionAccessorR4(this.cache, this.wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references so that no state leaks into subsequent tests.
        this.accessor = null;
        this.cache = null;
        this.wrapped = null;
    }

    /**
     * Creates an accessor over the given model, re-using the mocked cache from the fixture.
     *
     * @param model the model to wrap (may be {@code null} for negative tests)
     * @return a new accessor instance
     */
    private ElementDefinitionAccessorR4 accessorOver(final ElementDefinition model) {
        return new ElementDefinitionAccessorR4(this.cache, model);
    }

    /**
     * Path values that HAPI considers "present" (non-null and non-empty).
     */
    private static Stream<Arguments> presentPathArguments() {
        return Stream.of(Arguments.of("Patient.name.given"), Arguments.of("a"), Arguments.of(" "), Arguments.of(DEEP_PATH));
    }

    /**
     * Model states that lead to {@code hasPath() == false}.
     */
    private static Stream<Arguments> absentPathArguments() {
        final ElementDefinition cleared = new ElementDefinition().setPath("Patient.name");
        cleared.setPath((String) null);
        // NOTE: setId(...) is inherited from Element and returns Element, therefore the
        // remaining primitives cannot be chained fluently - they are set individually.
        final ElementDefinition onlySiblings = new ElementDefinition();
        onlySiblings.setId("fhir-0");
        onlySiblings.setMax("1..1");
        onlySiblings.setMin(0);
        return Stream.of(Arguments.of("fresh ElementDefinition without any value", new ElementDefinition()), Arguments.of("explicitly set empty string", new ElementDefinition().setPath("")), Arguments.of("previously set path reset to null", cleared), Arguments.of("only sibling primitives populated", onlySiblings));
    }

    /**
     * Special, malformed and extreme path values that must be returned verbatim.
     */
    private static Stream<Arguments> specialPathArguments() {
        return Stream.of(Arguments.of("non-ASCII/accented characters", "Pätient.nám.given\u00e9"), Arguments.of("very large path value", largePath(10_000)), Arguments.of("leading, trailing and consecutive dots", "..leading.and.trailing.."), Arguments.of("slice names and choice-type tokens", "Observation.component[code].value[x]"), Arguments.of("embedded newline and tab control characters", "Patient.name\n\t.family"));
    }

    /**
     * Builds a path value of at least {@code targetLength} characters.
     */
    private static String largePath(final int targetLength) {
        final StringBuilder builder = new StringBuilder(targetLength + 16);
        while (builder.length() < targetLength) {
            builder.append(LARGE_PATH_SEGMENT);
        }
        return builder.toString();
    }

    @Test
    @DisplayName("getPath() returns an empty Optional if the wrapped ElementDefinition has no path")
    void test_GetPath_WithoutValue() {
        // given
        when(wrapped.hasPath()).thenReturn(false);
        // when
        final Optional<String> result = accessor.getPath();
        // then
        assertThat(result).isEmpty();
        verify(wrapped).hasPath();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getPath() returns the path of the wrapped ElementDefinition if present")
    void test_GetPath_WithValue() {
        // given
        when(wrapped.hasPath()).thenReturn(true);
        when(wrapped.getPath()).thenReturn(LOREM_IPSUM);
        // when
        final Optional<String> result = accessor.getPath();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(LOREM_IPSUM);
        assertThat(result).contains(LOREM_IPSUM);
        verify(wrapped).hasPath();
        verify(wrapped).getPath();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getPath() reflects changes of the wrapped ElementDefinition")
    void test_GetPath_ValueIsReadFromWrappedObject() {
        // given
        when(wrapped.hasPath()).thenReturn(true);
        when(wrapped.getPath()).thenReturn(LOREM_IPSUM);
        // when
        final Optional<String> first = accessor.getPath();
        when(wrapped.getPath()).thenReturn("dolor sit amet");
        final Optional<String> second = accessor.getPath();
        // then
        assertThat(first).contains(LOREM_IPSUM);
        assertThat(second).contains("dolor sit amet");
    }

    /**
     * Happy path and boundary values of the "present" branch: any non-empty primitive value -
     * including a single character or a whitespace-only string - is reported as present.
     */
    @ParameterizedTest(name = "{index}: path \"''{0}\"'' is reported as present")
    @MethodSource("presentPathArguments")
    @DisplayName("getPath() returns a present Optional for every non-empty path value")
    void test_GetPath_PresentPathValues(final String path) {
        // given
        when(wrapped.hasPath()).thenReturn(true);
        when(wrapped.getPath()).thenReturn(path);
        // when
        final Optional<String> result = accessor.getPath();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(path);
        verify(wrapped).hasPath();
        verify(wrapped).getPath();
        verifyNoInteractions(cache);
    }

    /**
     * The focal method must read <em>only</em> the {@code path} primitive; all other populated
     * primitives of the ElementDefinition are irrelevant for the decision.
     */
    @Test
    @DisplayName("getPath() ignores all other populated primitives of the ElementDefinition")
    void test_GetPath_PresentPath_IgnoresOtherPrimitives() {
        // given: a model with a path plus several sibling primitives
        // NOTE: setId(...) returns the base type Element, hence no fluent chaining here.
        final ElementDefinition model = new ElementDefinition();
        model.setPath(DEEP_PATH);
        model.setId("Elem-ID");
        model.setMax("1..1");
        model.setMin(0);
        model.setShort("short text");
        final ElementDefinitionAccessorR4 localAccessor = accessorOver(model);
        // when
        final Optional<String> result = localAccessor.getPath();
        // then: only the configured path is returned
        assertThat(result).isPresent();
        assertThat(result).contains(DEEP_PATH);
        // sanity check that the other primitives really are populated (independence proof)
        assertThat(model.getId()).isEqualTo("Elem-ID");
        assertThat(model.getMax()).isEqualTo("1..1");
        assertThat(model.getMin()).isEqualTo(Integer.valueOf(0));
        verifyNoInteractions(cache);
    }

    /**
     * All variants that lead to {@code hasPath() == false} must take the else branch and yield
     * {@link Optional#empty()}: fresh model, explicitly empty string, cleared/null path and a
     * model that only carries sibling primitives.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("absentPathArguments")
    @DisplayName("getPath() returns an empty Optional whenever the model reports no path")
    void test_GetPath_AbsentPathVariants(final String scenario, final ElementDefinition model) {
        // given
        final ElementDefinitionAccessorR4 localAccessor = accessorOver(model);
        // when
        final Optional<String> result = localAccessor.getPath();
        // then
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
        assertThat(result.orElse(null)).isNull();
        verifyNoInteractions(cache);
    }

    /**
     * The method is stateless/idempotent: repeated invocations deliver equal results.
     */
    @Test
    @DisplayName("getPath() is repeatable and stateless for identical model state")
    void test_GetPath_IsRepeatable() {
        // given
        when(wrapped.hasPath()).thenReturn(true);
        when(wrapped.getPath()).thenReturn(LOREM_IPSUM);
        // when
        final Optional<String> first = accessor.getPath();
        final Optional<String> second = accessor.getPath();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(first).contains(LOREM_IPSUM);
        verify(wrapped, org.mockito.Mockito.times(2)).hasPath();
    }

    /**
     * The accessor must not mutate the wrapped model while reporting the path.
     */
    @Test
    @DisplayName("getPath() does not mutate the wrapped ElementDefinition")
    void test_GetPath_DoesNotMutateWrappedModel() {
        // given
        final ElementDefinition model = new ElementDefinition().setPath("StructureDefinition.snapshot.element[0].path");
        final ElementDefinitionAccessorR4 localAccessor = accessorOver(model);
        // when
        final Optional<String> result = localAccessor.getPath();
        // then
        assertThat(result).contains("StructureDefinition.snapshot.element[0].path");
        assertThat(model.getPath()).isEqualTo("StructureDefinition.snapshot.element[0].path");
        assertThat(model.hasPath()).isTrue();
        verifyNoInteractions(cache);
    }

    /**
     * Negative case: a {@code null} model must fail loudly (either during construction or when
     * dereferenced) and must never be interpreted as "path absent".
     */
    @Test
    @DisplayName("getPath() fails loudly for a null ElementDefinition instead of returning empty")
    void test_GetPath_NullElementDefinitionFailsLoudly() {
        // when / then: the failure may happen at construction time or at first dereference -
        // in both cases a NullPointerException must surface to the caller.
        assertThatThrownBy(() -> {
            final ElementDefinitionAccessorR4 nullModelAccessor = accessorOver(null);
            nullModelAccessor.getPath();
        }).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
    }

    /**
     * Unicode content, huge values, syntactically malformed paths, slicing/choice-type tokens and
     * control characters must all be passed through verbatim (no trimming/validation).
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("specialPathArguments")
    @DisplayName("getPath() returns special/malformed path values unchanged")
    void test_GetPath_SpecialPathValues(final String scenario, final String path) {
        // given
        final ElementDefinition model = new ElementDefinition().setPath(path);
        final ElementDefinitionAccessorR4 localAccessor = accessorOver(model);
        // when
        final Optional<String> result = localAccessor.getPath();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(path);
        assertThat(result.get()).hasSameSizeAs(path);
        verifyNoInteractions(cache);
    }

    /**
     * A derived accessor built over a detached copy of the model keeps working, i.e. getPath()
     * does not depend on the identity of the original model instance.
     */
    @Test
    @DisplayName("getPath() works for an accessor built over a copied ElementDefinition")
    void test_GetPath_CopiedElementDefinitionStillExposesPath() {
        // given
        final ElementDefinition original = new ElementDefinition().setPath("Questionnaire.item.linkId");
        final ElementDefinition copy = original.copy();
        final ElementDefinitionAccessorR4 sourceAccessor = accessorOver(original);
        final ElementDefinitionAccessorR4 derivedAccessor = accessorOver(copy);
        // when
        final Optional<String> fromSource = sourceAccessor.getPath();
        final Optional<String> fromCopy = derivedAccessor.getPath();
        // then
        assertThat(fromSource).contains("Questionnaire.item.linkId");
        assertThat(fromCopy).isEqualTo(fromSource);
        assertThat(fromCopy).contains("Questionnaire.item.linkId");
        verifyNoInteractions(cache);
    }

    /**
     * Integration-style scenario: the model state produced by a real JSON deserialisation
     * ({@code {"resourceType":"ElementDefinition","path":"...","max":"*"}}) is recognised as
     * present. The FHIR parser is intentionally not used here to keep the unit test free of
     * additional runtime dependencies - the resulting model state is identical.
     */
    @Test
    @DisplayName("getPath() recognises a path produced by JSON-like model population")
    void test_GetPath_ModelEquivalentToParsedJsonFragment() {
        // given: equivalent model state to the parsed JSON fragment
        final ElementDefinition model = new ElementDefinition();
        model.setPath("StructureDefinition.differential.element[3].path");
        model.setMax("*");
        final ElementDefinitionAccessorR4 localAccessor = accessorOver(model);
        // when
        final Optional<String> result = localAccessor.getPath();
        // then
        assertThat(result).isPresent();
        assertThat(result).contains("StructureDefinition.differential.element[3].path");
        verifyNoInteractions(cache);
    }

    /**
     * Reference semantics: the accessor stores a live reference, therefore later mutations of the
     * model are reflected by subsequent calls.
     */
    @Test
    @DisplayName("getPath() reflects later mutations of the referenced ElementDefinition")
    void test_GetPath_LiveReferenceIsReflectedAfterMutation() {
        // given
        final ElementDefinition mutable = new ElementDefinition();
        final ElementDefinitionAccessorR4 liveAccessor = accessorOver(mutable);
        // when: before the mutation the path is absent
        final Optional<String> before = liveAccessor.getPath();
        // when: the model is mutated afterwards
        mutable.setPath("Patient.telecom.value");
        final Optional<String> after = liveAccessor.getPath();
        // then
        assertThat(before).isEmpty();
        assertThat(after).contains("Patient.telecom.value");
        verifyNoInteractions(cache);
    }

    /**
     * Because the class uses {@code @EqualsAndHashCode(callSuper = true)}, value equality of the
     * wrapped definition must translate into accessor equality while getPath() stays consistent.
     */
    @Test
    @DisplayName("getPath() stays consistent for accessors wrapping content-equal models")
    void test_GetPath_EqualityOfAccessorsWrappingEqualModels() {
        // given
        final ElementDefinition first = new ElementDefinition().setPath("Device.udi.carrierAuhID");
        final ElementDefinition second = new ElementDefinition().setPath("Device.udi.carrierAuhID");
        final ElementDefinitionAccessorR4 accessorA = accessorOver(first);
        final ElementDefinitionAccessorR4 accessorB = accessorOver(second);
        // when
        final Optional<String> resultA = accessorA.getPath();
        final Optional<String> resultB = accessorB.getPath();
        // then: value level consistency
        assertThat(resultA).isEqualTo(resultB);
        assertThat(resultA).contains("Device.udi.carrierAuhID");
        // reflexivity of the generated equals/hashCode contract
        assertThat(accessorA).isEqualTo(accessorA);
        assertThat(accessorA).hasSameHashCodeAs(accessorA);
        // if the hierarchy (shared cache + content-equal model) considers the accessors equal,
        // their hash codes must agree as well
        if (accessorA.equals(accessorB)) {
            assertThat(accessorA).hasSameHashCodeAs(accessorB);
        }
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getPath() supports map/orElse chaining when a path exists")
    void test_GetPath_OptionalComposition_WhenPresent() {
        // given
        final ElementDefinition model = new ElementDefinition().setPath("ImagingStudy.series.uid");
        // when
        final String uppercased = accessorOver(model).getPath().map(String::toUpperCase).orElse("");
        // then
        assertThat(uppercased).isEqualTo("IMAGINGSTUDY.SERIES.UID");
    }

    @Test
    @DisplayName("getPath() delivers the fallback value when no path exists")
    void test_GetPath_OptionalComposition_WhenAbsent() {
        // given
        final ElementDefinition model = new ElementDefinition();
        // when
        final String value = accessorOver(model).getPath().map(String::toUpperCase).orElse("<none>");
        final boolean filtered = accessorOver(model).getPath().filter(p -> p.startsWith("X")).isPresent();
        // then
        assertThat(value).isEqualTo("<none>");
        assertThat(filtered).isFalse();
    }

    @Test
    @DisplayName("getPath() behaves correctly with ifPresent/ifAbsent terminal operations")
    void test_GetPath_TerminalOperations() {
        // given
        final ElementDefinition model = new ElementDefinition().setPath("List.entry.item");
        final AtomicReference<String> captured = new AtomicReference<>();
        final AtomicBoolean absentInvoked = new AtomicBoolean(false);
        // when
        accessorOver(model).getPath().ifPresent(captured::set);
        // NOTE: java.util.Optional provides no ifAbsent(..) - the "run when empty" behaviour is
        // emulated with map(..).orElseGet(..) which executes the callback only if empty.
        accessorOver(model).getPath().map(path -> Boolean.FALSE).orElseGet(() -> {
            absentInvoked.set(true);
            return Boolean.TRUE;
        });
        // then
        assertThat(captured.get()).isEqualTo("List.entry.item");
        assertThat(absentInvoked.get()).isFalse();
    }

    @Test
    @DisplayName("getPath() allows empty Optionals to be dropped safely in a stream pipeline")
    void test_GetPath_StreamFlatMapDropsEmptyOptionals() {
        // given: three accessors - present, absent, present
        final List<ElementDefinitionAccessorR4> accessors = Arrays.asList(accessorOver(new ElementDefinition().setPath("A.b")), accessorOver(new ElementDefinition()), accessorOver(new ElementDefinition().setPath("C.d")));
        // when
        final List<String> collected = accessors.stream().flatMap(a -> a.getPath().stream()).collect(Collectors.toList());
        // then
        assertThat(collected).containsExactly("A.b", "C.d");
        assertThat(collected).hasSize(2);
    }

    @Test
    @DisplayName("getPath() returns a new Optional instance on every invocation")
    void test_GetPath_ReturnsDistinctOptionalInstances() {
        // given
        final ElementDefinition model = new ElementDefinition().setPath("Goal.lifecycleStatus");
        final ElementDefinitionAccessorR4 localAccessor = accessorOver(model);
        // when
        final Optional<String> first = localAccessor.getPath();
        final Optional<String> second = localAccessor.getPath();
        // then: equal but not shared/cached
        assertThat(first).isEqualTo(second);
        assertThat(first).isNotSameAs(second);
        assertThat(first).contains("Goal.lifecycleStatus");
        assertThat(second).contains("Goal.lifecycleStatus");
    }

    @Test
    @DisplayName("getPath() is order-independent with respect to sibling accessors")
    void test_GetPath_UnaffectedBySiblingAccessors() {
        // given
        // NOTE: setId(...) returns the base type Element, hence no fluent chaining here.
        final ElementDefinition model = new ElementDefinition();
        model.setPath("RiskAssessment.prediction.probability");
        model.setId("ra-1");
        model.setMax("1..1");
        model.setMin(0);
        model.setShort("probability");
        final ElementDefinitionAccessorR4 localAccessor = accessorOver(model);
        // when: touch all sibling accessors first
        localAccessor.getId();
        localAccessor.getMax();
        localAccessor.getMin();
        localAccessor.getShort();
        localAccessor.getDefinition();
        localAccessor.getBinding();
        localAccessor.getType();
        // then: the path is still reported correctly
        final Optional<String> result = localAccessor.getPath();
        assertThat(result).isPresent();
        assertThat(result).contains("RiskAssessment.prediction.probability");
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getPath() is consistent under concurrent reads")
    void test_GetPath_ConcurrentReadsAreConsistent() throws Exception {
        // given
        final int threadCount = 8;
        final ElementDefinition model = new ElementDefinition().setPath("Plan.definition.reference");
        final ElementDefinitionAccessorR4 sharedAccessor = accessorOver(model);
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            final List<Future<Optional<String>>> futures = new ArrayList<>();
            final Callable<Optional<String>> task = sharedAccessor::getPath;
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(task));
            }
            // when / then: every thread observes the same, complete value
            for (final Future<Optional<String>> future : futures) {
                assertThat(future.get()).contains("Plan.definition.reference");
            }
        } finally {
            executor.shutdownNow();
        }
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getPath() returns an empty Optional after clearPath() was invoked")
    void test_GetPath_EmptyAfterClearPath() {
        // given
        final ElementDefinition model = new ElementDefinition().setPath("ImplementationGuide.package.name");
        final ElementDefinitionAccessorR4 localAccessor = accessorOver(model);
        assertThat(localAccessor.getPath()).contains("ImplementationGuide.package.name");
        // when: the value is removed from the model (HAPI offers no dedicated clearPath() for
        // the plain String primitive 'path', resetting it to null is the equivalent operation)
        model.setPath((String) null);
        final Optional<String> result = localAccessor.getPath();
        // then
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getPath() propagates an IllegalStateException raised by hasPath()")
    void test_GetPath_PropagatesIllegalStateExceptionFromDelegate() {
        // given
        final ElementDefinition spyModel = spy(new ElementDefinition());
        final IllegalStateException failure = new IllegalStateException("corrupted model");
        doThrow(failure).when(spyModel).hasPath();
        final ElementDefinitionAccessorR4 spyAccessor = accessorOver(spyModel);
        // when / then: no try/catch shielding exists around the condition
        assertThatThrownBy(spyAccessor::getPath).isInstanceOf(IllegalStateException.class).isSameAs(failure).hasMessage("corrupted model");
        verify(spyModel).hasPath();
        verify(spyModel, never()).getPath();
    }

    @Test
    @DisplayName("getPath() propagates a NullPointerException raised by hasPath()")
    void test_GetPath_PropagatesNullPointerExceptionFromDelegate() {
        // given
        final ElementDefinition spyModel = spy(new ElementDefinition());
        final NullPointerException failure = new NullPointerException("primitive registry broken");
        doThrow(failure).when(spyModel).hasPath();
        final ElementDefinitionAccessorR4 spyAccessor = accessorOver(spyModel);
        // when / then: the broken model is not converted into an empty Optional
        assertThatThrownBy(spyAccessor::getPath).isInstanceOf(NullPointerException.class).isSameAs(failure).hasMessage("primitive registry broken");
        verify(spyModel, never()).getPath();
    }

    @Test
    @DisplayName("getPath() throws when hasPath() is true but getPath() returns null")
    void test_GetPath_HasPathTrueButNullPathThrows() {
        // given: inconsistent model state - Optional.of(...) rejects null
        final ElementDefinition spyModel = spy(new ElementDefinition());
        doReturn(true).when(spyModel).hasPath();
        doReturn(null).when(spyModel).getPath();
        final ElementDefinitionAccessorR4 spyAccessor = accessorOver(spyModel);
        // when / then
        assertThatThrownBy(spyAccessor::getPath).isInstanceOf(NullPointerException.class);
        verify(spyModel).hasPath();
        verify(spyModel).getPath();
    }

    @Test
    @DisplayName("getPath() reports a present Optional holding an empty String for an inconsistent delegate")
    void test_GetPath_HasPathTrueButEmptyPathYieldsPresentEmptyValue() {
        // given: presence relies exclusively on hasPath(); no secondary emptiness check happens
        final ElementDefinition spyModel = spy(new ElementDefinition());
        doReturn(true).when(spyModel).hasPath();
        doReturn("").when(spyModel).getPath();
        final ElementDefinitionAccessorR4 spyAccessor = accessorOver(spyModel);
        // when
        final Optional<String> result = spyAccessor.getPath();
        // then
        assertThat(result).isPresent();
        assertThat(result).contains("");
        assertThat(result.get()).isEmpty();
    }

    @Test
    @DisplayName("getPath() propagates fatal Errors raised by hasPath() untouched")
    void test_GetPath_PropagatesErrorFromDelegate() {
        // given
        final ElementDefinition spyModel = spy(new ElementDefinition());
        final AssertionError failure = new AssertionError("fatal invariant violation");
        doThrow(failure).when(spyModel).hasPath();
        final ElementDefinitionAccessorR4 spyAccessor = accessorOver(spyModel);
        // when / then
        assertThatThrownBy(spyAccessor::getPath).isInstanceOf(Error.class).isSameAs(failure);
        verify(spyModel).hasPath();
        verify(spyModel, never()).getPath();
    }
}
