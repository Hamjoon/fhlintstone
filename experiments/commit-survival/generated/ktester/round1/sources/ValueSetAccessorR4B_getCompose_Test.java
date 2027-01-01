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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ValueSet;
import org.hl7.fhir.r4b.model.ValueSet.ValueSetComposeComponent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.StringType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ValueSetAccessorR4B_getCompose_Test {

    /**
     * Dependency (accessor factory / cache) required by the target class.
     */
    @Mock
    private IAccessorCache cache;

    /**
     * The wrapped FHIR R4B resource.
     */
    @Mock
    private ValueSet valueSet;

    /**
     * The object under test.
     */
    private ValueSetAccessorR4B accessor;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a fresh accessor wrapping the mocked ValueSet and using the mocked cache
        accessor = new ValueSetAccessorR4B(cache, valueSet);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset all mocks so that no stubbing/invocation state leaks into other tests
        reset(cache, valueSet);
        accessor = null;
    }

    /**
     * Supplies the different compose content variations used by
     * {@link #test_GetCompose_ComposeContentVariations(String, ValueSetComposeComponent)}.
     *
     * <p>Note: the focal method never inspects the children of the compose element (includes, excludes,
     * concepts, designations, nesting depth, extensions), therefore all variations must lead to the very
     * same result - a present {@link Optional} holding the cached compose component accessor.
     */
    static Stream<Arguments> composeContentVariations() {
        return Stream.of(Arguments.of("empty compose container (no include/exclude children)", new ValueSetComposeComponent()), Arguments.of("compose carrying include oriented metadata", composeWithExtension("http://fhlintstone.de/fhir/StructureDefinition/compose-include")), Arguments.of("compose carrying exclusion oriented metadata only", composeWithExtension("http://fhlintstone.de/fhir/StructureDefinition/compose-exclude")), Arguments.of("deeply annotated compose (several nested extensions)", deeplyAnnotatedCompose()));
    }

    /**
     * Creates a compose element enriched with a single extension.
     */
    private static ValueSetComposeComponent composeWithExtension(final String url) {
        final ValueSetComposeComponent compose = new ValueSetComposeComponent();
        compose.addExtension(newExtension(url));
        return compose;
    }

    /**
     * Creates a compose element with multiple (partly nested) extensions to simulate rich content.
     */
    private static ValueSetComposeComponent deeplyAnnotatedCompose() {
        final ValueSetComposeComponent compose = new ValueSetComposeComponent();
        compose.addExtension(newExtension("http://fhlintstone.de/fhir/StructureDefinition/nested-1"));
        compose.addExtension(newExtension("http://fhlintstone.de/fhir/StructureDefinition/nested-2"));
        final Extension nested = newExtension("http://fhlintstone.de/fhir/StructureDefinition/nested-3");
        nested.addExtension(newExtension("http://fhlintstone.de/fhir/StructureDefinition/nested-4"));
        compose.addExtension(nested);
        return compose;
    }

    /**
     * Small factory for FHIR extensions.
     */
    private static Extension newExtension(final String url) {
        final Extension extension = new Extension();
        extension.setUrl(url);
        extension.setValue(new StringType(url));
        return extension;
    }

    @Test
    @DisplayName("getCompose() returns an empty Optional if the wrapped ValueSet has no compose element")
    void test_GetCompose_WithoutValue() {
        // GIVEN
        when(valueSet.hasCompose()).thenReturn(false);
        // WHEN
        final Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();
        // THEN
        assertThat(result).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getCompose() returns the cached compose component accessor if a compose element exists")
    void test_GetCompose_WithValue() {
        // GIVEN
        final ValueSetComposeComponent compose = mock(ValueSetComposeComponent.class);
        final IValueSetComposeComponentAccessor composeAccessor = mock(IValueSetComposeComponentAccessor.class);
        when(valueSet.hasCompose()).thenReturn(true);
        when(valueSet.getCompose()).thenReturn(compose);
        when(cache.getAccessor(compose, IValueSetComposeComponentAccessor.class)).thenReturn(composeAccessor);
        // WHEN
        final Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();
        // THEN
        assertThat(result).isPresent();
        assertThat(result).contains(composeAccessor);
        verify(cache).getAccessor(compose, IValueSetComposeComponentAccessor.class);
    }

    @Test
    @DisplayName("getCompose() delivers a stable result on repeated invocations")
    void test_GetCompose_IsIdempotent() {
        // GIVEN
        final ValueSetComposeComponent compose = mock(ValueSetComposeComponent.class);
        final IValueSetComposeComponentAccessor composeAccessor = mock(IValueSetComposeComponentAccessor.class);
        when(valueSet.hasCompose()).thenReturn(true);
        when(valueSet.getCompose()).thenReturn(compose);
        when(cache.getAccessor(compose, IValueSetComposeComponentAccessor.class)).thenReturn(composeAccessor);
        // WHEN
        final Optional<IValueSetComposeComponentAccessor> first = accessor.getCompose();
        final Optional<IValueSetComposeComponentAccessor> second = accessor.getCompose();
        // THEN
        assertThat(first).contains(composeAccessor);
        assertThat(second).contains(composeAccessor);
        assertSame(first.orElse(null), second.orElse(null));
    }

    @Test
    @DisplayName("getCompose() - a ValueSet without a compose element always yields Optional.empty()")
    void test_GetCompose_WithoutComposeElement() {
        // CASE 1: 'compose' was never set on the wrapped ValueSet -> else branch is taken
        when(valueSet.hasCompose()).thenReturn(false);
        final Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();
        // contract: the Optional itself is never null
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
        assertThatThrownBy(result::get).isInstanceOf(NoSuchElementException.class);
        // no cache lookup is performed
        verifyNoInteractions(cache);
        // CASE 2: all other canonical resource properties are populated, but 'compose' stays unset
        final ValueSet populatedValueSet = new ValueSet();
        populatedValueSet.setUrl("http://fhlintstone.de/fhir/ValueSet/example");
        populatedValueSet.setName("ExampleValueSet");
        populatedValueSet.setVersion("1.0.0");
        // explicit removal keeps hasCompose() == false
        populatedValueSet.setCompose(null);
        final ValueSetAccessorR4B populatedAccessor = new ValueSetAccessorR4B(cache, populatedValueSet);
        assertThat(populatedAccessor.getCompose()).isEmpty();
        verifyNoInteractions(cache);
        // CASE 3: repeated invocations stay stable and never trigger a cache lookup
        assertThat(accessor.getCompose()).isEmpty();
        assertThat(accessor.getCompose()).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getCompose() - a ValueSet with a compose element returns the accessor delivered by the cache")
    void test_GetCompose_WithComposeElement() {
        // CASE 1, 2 and 4: a compose element exists -> if branch, delegating to the accessor cache
        final ValueSetComposeComponent compose = new ValueSetComposeComponent();
        final IValueSetComposeComponentAccessor composeAccessor = mock(IValueSetComposeComponentAccessor.class);
        when(valueSet.hasCompose()).thenReturn(true);
        when(valueSet.getCompose()).thenReturn(compose);
        when(cache.getAccessor(same(compose), eq(IValueSetComposeComponentAccessor.class))).thenReturn(composeAccessor);
        final Optional<IValueSetComposeComponentAccessor> first = accessor.getCompose();
        assertThat(first).isPresent();
        assertThat(first.orElse(null)).isNotNull();
        assertSame(composeAccessor, first.orElse(null));
        // the cache is queried with exactly the compose instance held by the wrapped ValueSet
        verify(cache).getAccessor(same(compose), eq(IValueSetComposeComponentAccessor.class));
        verifyNoMoreInteractions(cache);
        // CASE 4 (second part): repeated invocations are stable and reuse the very same compose reference
        final Optional<IValueSetComposeComponentAccessor> second = accessor.getCompose();
        assertThat(second).contains(composeAccessor);
        assertSame(first.orElse(null), second.orElse(null));
        verify(cache, times(2)).getAccessor(same(compose), eq(IValueSetComposeComponentAccessor.class));
        // CASE 3: an *empty* compose instance (no children at all) still leads to a present Optional
        reset(valueSet);
        final ValueSetComposeComponent emptyCompose = new ValueSetComposeComponent();
        when(valueSet.hasCompose()).thenReturn(true);
        when(valueSet.getCompose()).thenReturn(emptyCompose);
        when(cache.getAccessor(same(emptyCompose), eq(IValueSetComposeComponentAccessor.class))).thenReturn(composeAccessor);
        assertThat(accessor.getCompose()).contains(composeAccessor);
        verify(cache).getAccessor(same(emptyCompose), eq(IValueSetComposeComponentAccessor.class));
    }

    @Test
    @DisplayName("getCompose() - contract, purity of the wrapped model and reaction to model changes")
    void test_GetCompose_ContractAndSideEffects() {
        // CASE 1: the returned Optional is never null - neither with nor without a compose element
        when(valueSet.hasCompose()).thenReturn(false);
        assertThat(accessor.getCompose()).isNotNull();
        assertThat(accessor.getCompose()).isEmpty();
        verifyNoInteractions(cache);
        // CASE 2: with a compose element the accessor delivered by the cache is returned
        reset(valueSet);
        final ValueSetComposeComponent compose = new ValueSetComposeComponent();
        compose.addExtension(newExtension("http://fhlintstone.de/fhir/StructureDefinition/compose"));
        final IValueSetComposeComponentAccessor composeAccessor = mock(IValueSetComposeComponentAccessor.class);
        when(valueSet.hasCompose()).thenReturn(true);
        when(valueSet.getCompose()).thenReturn(compose);
        when(cache.getAccessor(same(compose), eq(IValueSetComposeComponentAccessor.class))).thenReturn(composeAccessor);
        assertThat(accessor.getCompose()).isNotNull();
        assertThat(accessor.getCompose()).contains(composeAccessor);
        // CASE 3: the decision is re-evaluated on every invocation and the cache is queried exactly once per call
        assertThat(accessor.getCompose()).contains(composeAccessor);
        verify(cache, times(2)).getAccessor(same(compose), eq(IValueSetComposeComponentAccessor.class));
        verifyNoMoreInteractions(cache);
        // CASE 4: a resource without a compose element stays untouched and yields an empty Optional
        reset(cache, valueSet);
        final ValueSet model = new ValueSet();
        model.setUrl("http://fhlintstone.de/fhir/ValueSet/purity");
        model.setName("PurityValueSet");
        model.setVersion("0.0.1");
        model.setCompose(null);
        final ValueSetAccessorR4B purityAccessor = new ValueSetAccessorR4B(cache, model);
        assertThat(purityAccessor.getCompose()).isEmpty();
        // state assertions prove that only read operations happened
        assertThat(model.getUrl()).isEqualTo("http://fhlintstone.de/fhir/ValueSet/purity");
        assertThat(model.getName()).isEqualTo("PurityValueSet");
        assertThat(model.getVersion()).isEqualTo("0.0.1");
        assertThat(model.hasCompose()).isFalse();
        verifyNoInteractions(cache);
        // CASE 5: dropping the compose element switches the result back to Optional.empty()
        reset(cache, valueSet);
        when(valueSet.hasCompose()).thenReturn(false);
        assertThat(accessor.getCompose()).isEmpty();
        verifyNoInteractions(cache);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("composeContentVariations")
    @DisplayName("getCompose() - the content of the compose element does not influence the branching logic")
    void test_GetCompose_ComposeContentVariations(final String scenario, final ValueSetComposeComponent compose) {
        // GIVEN: the wrapped ValueSet provides the pre-configured compose element
        final IValueSetComposeComponentAccessor expectedAccessor = mock(IValueSetComposeComponentAccessor.class);
        when(valueSet.hasCompose()).thenReturn(true);
        when(valueSet.getCompose()).thenReturn(compose);
        when(cache.getAccessor(same(compose), eq(IValueSetComposeComponentAccessor.class))).thenReturn(expectedAccessor);
        // WHEN
        final Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();
        // THEN: presence is decided purely by the existence of the compose container ...
        assertThat(result).isNotNull();
        assertThat(result).contains(expectedAccessor);
        verify(cache).getAccessor(same(compose), eq(IValueSetComposeComponentAccessor.class));
        // ... and the focal method performs no further lookup, i.e. it does not traverse the compose subtree
        verifyNoMoreInteractions(cache);
    }

    @Test
    @DisplayName("getCompose() - a null wrapped ValueSet causes a NullPointerException and never touches the cache")
    void test_GetCompose_NullWrappedValueSet() {
        // CASE 1: the focal method dereferences the private 'valueSet' field unconditionally,
        //         hence a null model must fail with a NullPointerException instead of returning
        //         Optional.empty() silently (failure occurs either in the super constructor or lazily).
        final Throwable failure = catchThrowable(() -> new ValueSetAccessorR4B(cache, null).getCompose());
        assertThat(failure).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
        // CASE 2: the failure is deterministic/repeatable and originates from the model dereference,
        //         not from the cache interaction.
        reset(cache);
        final Throwable secondFailure = catchThrowable(() -> new ValueSetAccessorR4B(cache, null).getCompose());
        assertThat(secondFailure).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
    }
}
