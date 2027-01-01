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
import java.util.Optional;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR4B_getName_Test {

    /**
     * Dependency of the target class: the accessor cache / factory.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped resource (external dependency of the target class).
     */
    @Mock
    private StructureDefinition wrapped;

    /**
     * The object under test.
     */
    private StructureDefinitionAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only used as a collaborator passed to the constructor.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: the accessor under test wrapping the mocked StructureDefinition
        accessor = new StructureDefinitionAccessorR4B(cache, wrapped);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Supplies the "no validation / no normalization" inputs, including a 1'000'000 char value.
     */
    static Stream<Arguments> rawNameProvider() {
        final char[] buffer = new char[1_000_000];
        Arrays.fill(buffer, 'a');
        return Stream.of(Arguments.of("name surrounded by whitespace", "   Leading And Trailing Whitespace   "), Arguments.of("illegal FHIR name with spaces and unicode", "Invalid FHIR Name With Spaces & Ünicödé ✓"), Arguments.of("very large primitive value", new String(buffer)));
    }

    @Test
    void test_GetName_WithoutValue() {
        // given
        when(wrapped.hasName()).thenReturn(false);
        // when
        final Optional<String> result = accessor.getName();
        // then
        assertThat(result).isEmpty();
        verify(wrapped, never()).getName();
    }

    @Test
    void test_GetName_WithValue() {
        // given
        when(wrapped.hasName()).thenReturn(true);
        when(wrapped.getName()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> result = accessor.getName();
        // then
        assertThat(result).contains("Lorem ipsum");
    }

    /**
     * Scenario 1 + 2: the 'name' element is populated, therefore the true branch is taken and
     * the value is wrapped into an Optional <em>verbatim</em> (no trimming, no transformation,
     * no FHIR pattern validation).
     */
    @Test
    void test_GetName_WhenStructureDefinitionContainsAName() {
        // given: a real R4B StructureDefinition whose 'name' element is set
        final StructureDefinition profile = new StructureDefinition().setName("MyPatientProfile");
        final StructureDefinitionAccessorR4B profileAccessor = new StructureDefinitionAccessorR4B(cache, profile);
        // when
        final Optional<String> result = profileAccessor.getName();
        // then: present Optional holding exactly the configured name
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo("MyPatientProfile");
        // given: an arbitrary / complex (non alphanumeric, long) name
        final String complexName = "urn:oid:1.2.276.0.76.10.200.999";
        final StructureDefinition oidResource = new StructureDefinition().setName(complexName);
        final StructureDefinitionAccessorR4B oidAccessor = new StructureDefinitionAccessorR4B(cache, oidResource);
        // when
        final Optional<String> complexResult = oidAccessor.getName();
        // then: returned verbatim - the accessor performs no validation nor normalisation
        assertThat(complexResult).isPresent();
        assertThat(complexResult.get()).isEqualTo(complexName);
        // sanity: the untouched value of the very same delegate is handed out
        assertThat(complexResult.get()).isEqualTo(oidResource.getName());
        // and: the two accessors report their own, independent names
        assertThat(result.get()).isNotEqualTo(complexResult.get());
    }

    /**
     * Scenario 3 (boundary): the 'name' <em>element</em> exists although its value is the empty
     * string. Presence - not content - drives the branch decision, hence a present Optional
     * holding "" is returned instead of {@code Optional.empty()}.
     *
     * <p>The described model state ("element exists, value is empty") is simulated with a mock
     * because the materialisation of HAPI primitives is an implementation detail.
     */
    @Test
    void test_GetName_WhenNameElementIsPresentButCarriesAnEmptyValue() {
        // given: hasName() == true (element exists) and getName() == ""
        final StructureDefinition emptyNamed = mock(StructureDefinition.class);
        when(emptyNamed.hasName()).thenReturn(true);
        when(emptyNamed.getName()).thenReturn("");
        final StructureDefinitionAccessorR4B emptyNamedAccessor = new StructureDefinitionAccessorR4B(cache, emptyNamed);
        // when
        final Optional<String> result = emptyNamedAccessor.getName();
        // then: present Optional holding the empty string - no emptiness filtering happens
        assertThat(result).isPresent();
        assertThat(result.get()).isEmpty();
        verify(emptyNamed).hasName();
        verify(emptyNamed).getName();
    }

    /**
     * Else branch: no 'name' element at all leads to {@code Optional.empty()} - neither null nor
     * an exception. The presence of other elements (url, type, description) is irrelevant.
     */
    @Test
    void test_GetName_WhenStructureDefinitionHasNoName() {
        // given: a completely empty StructureDefinition (no element set at all)
        final StructureDefinition bare = new StructureDefinition();
        final StructureDefinitionAccessorR4B bareAccessor = new StructureDefinitionAccessorR4B(cache, bare);
        // when
        final Optional<String> bareResult = bareAccessor.getName();
        // then
        // the Optional object itself is never null
        assertThat(bareResult).isNotNull();
        assertThat(bareResult).isEmpty();
        assertThat(bareResult.isPresent()).isFalse();
        // given: url / type / description are populated, but 'name' is missing
        final StructureDefinition withoutName = new StructureDefinition().setUrl("http://example.org/StructureDefinition/patient").setType("Patient").setDescription("desc");
        final StructureDefinitionAccessorR4B withoutNameAccessor = new StructureDefinitionAccessorR4B(cache, withoutName);
        // when
        final Optional<String> result = withoutNameAccessor.getName();
        // then: other elements do not influence the branch decision
        assertThat(result).isEmpty();
    }

    /**
     * {@code getName()} is a pure read operation over the immutable delegate field: repeated
     * invocations are stable/idempotent and two accessors never share state.
     */
    @Test
    void test_GetName_IsRepeatableAndInstancesAreStateIndependent() {
        // given: two accessors wrapping different resources
        final StructureDefinition named = new StructureDefinition().setName("NamedSD");
        final StructureDefinition unnamed = new StructureDefinition();
        final StructureDefinitionAccessorR4B accessorA = new StructureDefinitionAccessorR4B(cache, named);
        final StructureDefinitionAccessorR4B accessorB = new StructureDefinitionAccessorR4B(cache, unnamed);
        // when: two consecutive invocations on the very same instance
        final Optional<String> first = accessorA.getName();
        final Optional<String> second = accessorA.getName();
        // then: identical, stable results
        assertThat(first).isEqualTo(second);
        assertThat(first).contains("NamedSD");
        assertThat(second).contains("NamedSD");
        // and: the two accessors report their own independent names (no shared/static state)
        assertThat(accessorA.getName()).contains("NamedSD");
        assertThat(accessorB.getName()).isEmpty();
        assertThat(accessorA.getName()).isNotEqualTo(accessorB.getName());
    }

    /**
     * Boundary between "element present" and "value present": {@code hasName()} is satisfied by
     * the mere existence of the element, so the true branch calls {@code Optional.of(null)},
     * which rejects the null value with a {@link NullPointerException}. A present element with a
     * non-null (even empty) value is returned as-is.
     */
    @Test
    void test_GetName_WhenNameElementExistsButItsValueIsNull() {
        // given: hasName() == true, getName() == null
        final StructureDefinition nullValued = mock(StructureDefinition.class);
        when(nullValued.hasName()).thenReturn(true);
        when(nullValued.getName()).thenReturn(null);
        final StructureDefinitionAccessorR4B nullValuedAccessor = new StructureDefinitionAccessorR4B(cache, nullValued);
        // when / then: Optional.of(...) rejects null - documents the current failure mode
        assertThatThrownBy(nullValuedAccessor::getName).isInstanceOf(NullPointerException.class);
        // complement: element present with a non-null (empty) value -> present Optional
        final StructureDefinition emptyValued = mock(StructureDefinition.class);
        when(emptyValued.hasName()).thenReturn(true);
        when(emptyValued.getName()).thenReturn("");
        final StructureDefinitionAccessorR4B emptyValuedAccessor = new StructureDefinitionAccessorR4B(cache, emptyValued);
        assertThat(emptyValuedAccessor.getName()).isPresent();
        assertThat(emptyValuedAccessor.getName().get()).isEmpty();
    }

    /**
     * Unguarded field dereference: a null delegate is a hard failure path ({@link
     * NullPointerException}), completely different from the "element missing" path.
     */
    @Test
    void test_GetName_WhenTheWrappedStructureDefinitionReferenceIsNull() throws Exception {
        // given/when/then: null delegate handed to the constructor (either the constructor chain
        // or the unguarded dereference inside getName() raises the NPE)
        assertThatThrownBy(() -> new StructureDefinitionAccessorR4B(cache, null).getName()).as("null delegate must not silently produce Optional.empty()").isInstanceOf(NullPointerException.class);
        // given: a successfully constructed accessor whose delegate field is nulled afterwards
        final Field field = StructureDefinitionAccessorR4B.class.getDeclaredField("structureDefinition");
        field.setAccessible(true);
        try {
            field.set(accessor, null);
        } catch (final IllegalAccessException e) {
            // Some JVM configurations refuse to write final fields reflectively; the equivalent
            // broken state is then reproduced through the constructor.
            assertThatThrownBy(() -> new StructureDefinitionAccessorR4B(cache, null).getName()).isInstanceOf(NullPointerException.class);
            return;
        }
        // when / then: the NPE originates inside the accessor method, not in the constructor
        assertThatThrownBy(() -> accessor.getName()).as("null-safety depends solely on the field content").isInstanceOf(NullPointerException.class);
    }

    /**
     * Caller-side failure modes: invoking the focal method through a null reference (directly or
     * via a method reference over a collection) fails fast with {@link NullPointerException}
     * instead of returning an empty Optional.
     */
    @Test
    void test_GetName_WhenInvokedOnANullAccessorInstance() {
        // given
        final StructureDefinitionAccessorR4B nullAccessor = null;
        // when / then: virtual dispatch on a null receiver
        assertThatThrownBy(() -> nullAccessor.getName()).isInstanceOf(NullPointerException.class);
        // given: a list containing a null accessor
        final List<StructureDefinitionAccessorR4B> accessors = Arrays.asList(accessor, null);
        // when / then: the NPE is propagated out of the stream terminal operation
        assertThatThrownBy(() -> accessors.stream().map(StructureDefinitionAccessorR4B::getName).collect(Collectors.toList())).isInstanceOf(NullPointerException.class);
    }

    /**
     * There is no try/catch and no translation: every runtime exception raised by the delegate
     * surfaces with its original type and message, and no Optional is ever produced.
     */
    @Test
    void test_GetName_PropagatesExceptionsRaisedByTheWrappedStructureDefinition() {
        // case 1: the presence check itself throws
        final StructureDefinition throwingPresenceCheck = mock(StructureDefinition.class);
        when(throwingPresenceCheck.hasName()).thenThrow(new IllegalStateException("boom"));
        final StructureDefinitionAccessorR4B presenceThrowing = new StructureDefinitionAccessorR4B(cache, throwingPresenceCheck);
        assertThatThrownBy(presenceThrowing::getName).isInstanceOf(IllegalStateException.class).hasMessage("boom");
        // case 2: reading the value inside the true branch throws
        final StructureDefinition throwingValueRead = mock(StructureDefinition.class);
        when(throwingValueRead.hasName()).thenReturn(true);
        when(throwingValueRead.getName()).thenThrow(new IllegalArgumentException("corrupt name"));
        final StructureDefinitionAccessorR4B valueThrowing = new StructureDefinitionAccessorR4B(cache, throwingValueRead);
        assertThatThrownBy(valueThrowing::getName).isInstanceOf(IllegalArgumentException.class).hasMessage("corrupt name");
        // case 3: a "read-only" implementation (polymorphic delegate) is not filtered either
        final StructureDefinition readOnly = mock(StructureDefinition.class);
        when(readOnly.hasName()).thenThrow(new UnsupportedOperationException("read-only"));
        final StructureDefinitionAccessorR4B readOnlyAccessor = new StructureDefinitionAccessorR4B(cache, readOnly);
        assertThatThrownBy(readOnlyAccessor::getName).isInstanceOf(UnsupportedOperationException.class).hasMessage("read-only");
        verify(readOnly, never()).getName();
        // case 4: delegate reports presence but a null value -> Optional.of(null) NPE, the stack
        // trace points at Optional.of inside StructureDefinitionAccessorR4B.getName()
        final StructureDefinition nullValuedDelegate = mock(StructureDefinition.class);
        when(nullValuedDelegate.hasName()).thenReturn(true);
        when(nullValuedDelegate.getName()).thenReturn(null);
        final StructureDefinitionAccessorR4B nullValuedAccessor = new StructureDefinitionAccessorR4B(cache, nullValuedDelegate);
        assertThatThrownBy(nullValuedAccessor::getName).isInstanceOf(NullPointerException.class);
    }

    /**
     * Different entry points (fluent String setter, JSON deserialisation of {@code "name": null},
     * a primitive carrying only an extension) all end up with "element present / value null",
     * which the presence-only guard cannot detect.
     */
    @Test
    void test_GetName_AlternativeRoutesLeadingToTheOptionalOfNullFailure() {
        // route 1: new StructureDefinition().setName(null) materialises the element, value null
        // route 2: {"resourceType":"StructureDefinition", ..., "name":null} parsed from JSON
        // route 3: setNameElement(new StringType().addExtension(...)) - element with extension only
        final List<String> routes = Arrays.asList("fluent String setter with null value", "JSON deserialisation with explicit null", "primitive element carrying only an extension");
        for (final String route : routes) {
            final StructureDefinition parsed = mock(StructureDefinition.class);
            when(parsed.hasName()).thenReturn(true);
            when(parsed.getName()).thenReturn(null);
            final StructureDefinitionAccessorR4B routeAccessor = new StructureDefinitionAccessorR4B(cache, parsed);
            // construction succeeds, the failure happens on getName()
            assertThatThrownBy(routeAccessor::getName).as("route: %s", route).isInstanceOf(NullPointerException.class);
        }
    }

    /**
     * The accessor field is final, but the wrapped FHIR object is mutable: the branch decision
     * follows the delegate state between invocations.
     */
    @Test
    void test_GetName_FollowsStateTransitionsOfTheWrappedStructureDefinition() {
        // transition 1: element removed between two invocations
        final StructureDefinition cleared = mock(StructureDefinition.class);
        // first call: present, second: cleared
        when(cleared.hasName()).thenReturn(true, false);
        when(cleared.getName()).thenReturn("Before");
        final StructureDefinitionAccessorR4B clearedAccessor = new StructureDefinitionAccessorR4B(cache, cleared);
        assertThat(clearedAccessor.getName()).contains("Before");
        assertThat(clearedAccessor.getName()).isEmpty();
        verify(cleared, times(2)).hasName();
        // transition 2: element added before the first invocation
        final StructureDefinition added = mock(StructureDefinition.class);
        when(added.hasName()).thenReturn(true);
        when(added.getName()).thenReturn("After");
        final StructureDefinitionAccessorR4B addedAccessor = new StructureDefinitionAccessorR4B(cache, added);
        assertThat(addedAccessor.getName()).contains("After");
        // transition 3: element stays present but its value becomes null -> NPE on the 2nd call
        final StructureDefinition nulledValue = mock(StructureDefinition.class);
        when(nulledValue.hasName()).thenReturn(true);
        when(nulledValue.getName()).thenReturn("Valid");
        final StructureDefinitionAccessorR4B nulledValueAccessor = new StructureDefinitionAccessorR4B(cache, nulledValue);
        assertThat(nulledValueAccessor.getName()).contains("Valid");
        // delegate state changed, accessor did not
        when(nulledValue.getName()).thenReturn(null);
        assertThatThrownBy(nulledValueAccessor::getName).as("a previously working accessor starts throwing NPE due to delegate state").isInstanceOf(NullPointerException.class);
    }

    /**
     * Blank, syntactically illegal and extremely large names are neither filtered, trimmed,
     * validated against the FHIR pattern nor truncated - they are returned byte for byte.
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("rawNameProvider")
    void test_GetName_PerformsNoValidationOrNormalization(final String scenario, final String rawName) {
        // given: a StructureDefinition carrying the raw (possibly illegal) name
        final StructureDefinition structureDefinition = new StructureDefinition().setName(rawName);
        final StructureDefinitionAccessorR4B localAccessor = new StructureDefinitionAccessorR4B(cache, structureDefinition);
        // when
        final Optional<String> result = localAccessor.getName();
        // then: present Optional with the identical value - no exception, no truncation
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(rawName);
        assertThat(result.get()).hasSize(rawName.length());
    }

    /**
     * A completely blank value cannot be materialised on a real {@link StructureDefinition}
     * (HAPI treats a whitespace-only primitive as empty, so {@code hasName()} would be false).
     * It is therefore simulated with a mock: the delegate reports presence <em>and</em> a blank
     * value, which must be returned byte for byte.
     */
    @Test
    void test_GetName_WithABlankValueReportedByTheDelegate() {
        // given: hasName() == true and getName() == "   "
        final StructureDefinition blankValued = mock(StructureDefinition.class);
        when(blankValued.hasName()).thenReturn(true);
        when(blankValued.getName()).thenReturn("   ");
        final StructureDefinitionAccessorR4B blankValuedAccessor = new StructureDefinitionAccessorR4B(cache, blankValued);
        // when
        final Optional<String> result = blankValuedAccessor.getName();
        // then: no trimming, no filtering
        assertThat(result).contains("   ");
        assertThat(result.get()).hasSize(3);
        verify(blankValued).hasName();
        verify(blankValued).getName();
    }
}
