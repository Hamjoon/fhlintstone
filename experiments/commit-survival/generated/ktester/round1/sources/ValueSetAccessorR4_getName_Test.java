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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ValueSetAccessorR4_getName_Test {

    /**
     * Shared (stateless) dependency of the accessor under test.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped FHIR R4 resource.
     */
    private ValueSet valueSet;

    /**
     * The accessor under test.
     */
    private ValueSetAccessorR4 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only handed over to the accessor, therefore a plain mock is sufficient.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN
        valueSet = mock(ValueSet.class);
        accessor = new ValueSetAccessorR4(cache, valueSet);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        valueSet = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Supplies the FALSE branch fixtures: a completely empty resource, a resource that only carries
     * other elements (e.g. the url) and a resource whose name element was explicitly cleared.
     */
    static Stream<Arguments> provideValueSetsWithoutName() {
        return Stream.of(Arguments.of("empty ValueSet", new ValueSet()), Arguments.of("ValueSet carrying only a url", new ValueSet().setUrl("http://hl7.org/fhir/ValueSet/administrative-gender")), Arguments.of("explicitly cleared name", new ValueSet().setName("temporary").setName(null)));
    }

    @Test
    void test_GetName_WithoutValue() {
        // GIVEN
        when(valueSet.hasName()).thenReturn(false);
        // WHEN
        final Optional<String> result = accessor.getName();
        // THEN
        assertThat(result).isEmpty();
        verify(valueSet).hasName();
        verify(valueSet, never()).getName();
    }

    @Test
    void test_GetName_WithValue() {
        // GIVEN
        when(valueSet.hasName()).thenReturn(true);
        when(valueSet.getName()).thenReturn("Lorem ipsum");
        // WHEN
        final Optional<String> result = accessor.getName();
        // THEN
        assertThat(result).contains("Lorem ipsum");
        verify(valueSet).hasName();
        verify(valueSet).getName();
    }

    /**
     * Covers the TRUE branch with several realistic and boundary values:
     * <ul>
     *   <li>a typical human readable name ({@code "LOINC Codes"}),</li>
     *   <li>a longer descriptive name,</li>
     *   <li>a name containing spaces, punctuation and non ASCII characters (no encoding / sanitising),</li>
     *   <li>an explicitly set but empty name - the element still exists, hence {@code Optional.of("")}.</li>
     * </ul>
     * In every case the plain string must be propagated unchanged.
     */
    @ParameterizedTest(name = "[{index}] name = \"{0}\"")
    @ValueSource(strings = { "LOINC Codes", "Vital Signs Observation Value Set", "Unicode-Nähre – 漢字 & <special> \"quoted\"", "" })
    void test_GetName_WithNamePresent_ReturnsUnchangedName(final String name) {
        // GIVEN - a real (non mocked) FHIR R4 resource carrying the given name
        final ValueSet namedValueSet = new ValueSet().setName(name);
        final ValueSetAccessorR4 localAccessor = new ValueSetAccessorR4(cache, namedValueSet);
        // sanity check of the fixture itself
        assertThat(namedValueSet.hasName()).isTrue();
        // WHEN
        final Optional<String> result = localAccessor.getName();
        // THEN - a present Optional holding exactly the configured name (including "")
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(name);
    }

    /**
     * Verifies the {@code else} branch: whenever {@code hasName()} is {@code false} - regardless of
     * other populated elements or of a nulled name - an empty {@link Optional} (never {@code null})
     * is returned without throwing.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideValueSetsWithoutName")
    void test_GetName_WithNameAbsent_ReturnsEmptyOptional(final String scenario, final ValueSet source) {
        // GIVEN
        final ValueSetAccessorR4 localAccessor = new ValueSetAccessorR4(cache, source);
        assertThat(source.hasName()).as("fixture '%s' must not carry a name", scenario).isFalse();
        // WHEN
        final Optional<String> result = localAccessor.getName();
        // THEN
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        assertThat(result).isEqualTo(Optional.empty());
    }

    /**
     * Contract level checks on a live (non mocked) resource:
     * <ol>
     *   <li>two consecutive calls return equal (but freshly allocated) {@link Optional} instances,</li>
     *   <li>the method is a pure read - the wrapped resource stays untouched,</li>
     *   <li>a mutation of the wrapped resource is immediately visible (live delegation, no snapshot).</li>
     * </ol>
     */
    @Test
    void test_GetName_IsIdempotent_Pure_And_ReflectsLiveState() {
        // GIVEN - an accessor wrapping a mutable, real FHIR resource
        final ValueSet liveValueSet = new ValueSet().setName("Before");
        final ValueSetAccessorR4 liveAccessor = new ValueSetAccessorR4(cache, liveValueSet);
        // WHEN - the accessor method is invoked twice in a row
        final Optional<String> firstCall = liveAccessor.getName();
        final Optional<String> secondCall = liveAccessor.getName();
        // THEN - stateless / idempotent behaviour: same content, fresh Optional instance per call
        assertThat(firstCall).contains("Before");
        assertThat(secondCall).contains("Before");
        assertThat(firstCall).isEqualTo(secondCall);
        assertThat(firstCall).isNotSameAs(secondCall);
        // AND - pure read operation: the underlying resource has not been mutated
        assertThat(liveValueSet.hasName()).isTrue();
        assertThat(liveValueSet.getName()).isEqualTo("Before");
        // WHEN - the underlying resource is modified after the accessor has been built
        liveValueSet.setName("Changed again");
        // THEN - the accessor delegates to the live resource instead of a stale snapshot
        assertThat(liveAccessor.getName()).contains("Changed again");
    }

    /**
     * Robustness scenario: building an accessor without a backing {@link ValueSet} must fail loudly
     * (at construction time or on invocation) and must never silently report an empty {@link Optional}.
     */
    @Test
    void test_GetName_WithoutBackingValueSet_FailsExplicitly() {
        // GIVEN / WHEN / THEN - an explicit failure is expected, no misleading Optional.empty()
        assertThatThrownBy(() -> {
            final ValueSetAccessorR4 brokenAccessor = new ValueSetAccessorR4(cache, (ValueSet) null);
            brokenAccessor.getName();
        }).isInstanceOfAny(NullPointerException.class, IllegalArgumentException.class);
    }
}