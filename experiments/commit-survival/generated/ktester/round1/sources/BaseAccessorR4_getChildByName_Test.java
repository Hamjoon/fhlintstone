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

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.Property;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.lang.reflect.Field;
import java.util.NoSuchElementException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.hl7.fhir.exceptions.FHIRException;

@ExtendWith(MockitoExtension.class)
class BaseAccessorR4_getChildByName_Test {

    /**
     * The mocked accessor cache (accessor factory) handed over to the target object.
     */
    private static IAccessorCache cache;

    /**
     * The mocked FHIR base element wrapped by the target object.
     */
    private static Base base;

    /**
     * The test subject under test.
     */
    private static BaseAccessorR4 accessor;

    @BeforeEach
    void setupBeforeEach() {
        cache = mock(IAccessorCache.class);
        base = mock(Base.class);
        accessor = new BaseAccessorR4(cache, base);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        base = null;
        cache = null;
    }

    /**
     * Makes the wrapped {@link Base} resolve {@code name} to a freshly created child element.
     */
    private static Property givenResolvableChild(final String name) {
        final Property property = mock(Property.class);
        when(base.getChildByName(name)).thenReturn(property);
        return property;
    }

    /**
     * Makes the accessor cache hand out {@code propertyAccessor} for the given child element.
     */
    private static IPropertyAccessor givenCachedAccessor(final Base child, final IPropertyAccessor propertyAccessor) {
        when(cache.getAccessor(same(child), same(IPropertyAccessor.class))).thenReturn(propertyAccessor);
        return propertyAccessor;
    }

    /**
     * Locates a declared field of the given type (optionally filtered by name) in the hierarchy.
     */
    private static Field findField(final Object target, final String name, final Class<?> expectedType) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field candidate : type.getDeclaredFields()) {
                if (expectedType.equals(candidate.getType()) && (name == null || name.equals(candidate.getName()))) {
                    return candidate;
                }
            }
        }
        return null;
    }

    /**
     * Writes a value into a (possibly private/final) field - only used to simulate broken state.
     */
    private static void inject(final Field field, final Object target, final Object value) {
        try {
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("unable to inject field '" + field.getName() + "'", e);
        }
    }

    /**
     * Forces the private {@code base} field of the target object to the given value.
     */
    private static void forceBaseField(final BaseAccessorR4 target, final Base value) {
        final Field field = findField(target, "base", Base.class);
        assertNotNull(field, "the wrapped Base field could not be located in the class hierarchy");
        inject(field, target, value);
    }

    /**
     * Forces the inherited accessor cache reference to the given value.
     */
    private static void forceCacheField(final BaseAccessorR4 target, final IAccessorCache value) {
        Field field = findField(target, "cache", IAccessorCache.class);
        if (field == null) {
            // fall back to a purely type based search in case the field carries another name
            field = findField(target, null, IAccessorCache.class);
        }
        assertNotNull(field, "the accessor cache field could not be located in the class hierarchy");
        inject(field, target, value);
    }

    @Test
    void test_getChildByName_returnsPresentOptionalForKnownChild() {
        // given
        final var name = "value";
        final var property = mock(Property.class);
        final var propertyAccessor = mock(IPropertyAccessor.class);
        when(base.getChildByName(name)).thenReturn(property);
        when(cache.getAccessor(same(property), same(IPropertyAccessor.class))).thenReturn(propertyAccessor);
        // when
        final Optional<IPropertyAccessor> result = accessor.getChildByName(name);
        // then
        assertTrue(result.isPresent(), "expected a present optional for an existing child");
        assertSame(propertyAccessor, result.get());
        verify(base).getChildByName(name);
        verify(cache).getAccessor(same(property), same(IPropertyAccessor.class));
    }

    @Test
    void test_getChildByName_returnsEmptyOptionalForUnknownChild() {
        // given
        final var name = "doesNotExist";
        when(base.getChildByName(name)).thenReturn(null);
        // when
        final Optional<IPropertyAccessor> result = accessor.getChildByName(name);
        // then
        assertTrue(result.isEmpty(), "expected an empty optional for a non existing child");
        assertNull(result.orElse(null));
        verify(base).getChildByName(name);
        verifyNoInteractions(cache);
    }

    @Test
    void test_getChildByName_passesTheGivenNameToTheWrappedBase() {
        // given
        final var first = "first";
        final var second = "second";
        final var property = mock(Property.class);
        final var propertyAccessor = mock(IPropertyAccessor.class);
        when(base.getChildByName(first)).thenReturn(property);
        when(base.getChildByName(second)).thenReturn(null);
        when(cache.getAccessor(same(property), same(IPropertyAccessor.class))).thenReturn(propertyAccessor);
        // when
        final Optional<IPropertyAccessor> known = accessor.getChildByName(first);
        final Optional<IPropertyAccessor> unknown = accessor.getChildByName(second);
        // then
        assertSame(propertyAccessor, known.orElse(null));
        assertTrue(unknown.isEmpty());
        verify(base).getChildByName(first);
        verify(base).getChildByName(second);
    }

    @Test
    void test_getChildByName_doesNotThrowOnNullResultLookup() {
        // given
        final var name = "name";
        when(base.getChildByName(name)).thenReturn(null);
        // when / then
        assertDoesNotThrow(() -> accessor.getChildByName(name));
    }

    /**
     * Happy path of the non-null branch: the wrapped Base resolves the requested property, hence
     * the accessor must be looked up in the accessor cache and wrapped into {@code Optional.of(..)}.
     * Covers complex children ("value", "name[0]") as well as primitive-valued children
     * ("birthDate", "id") - both take exactly the same code path.
     */
//     @ParameterizedTest(name = "[{index}] resolvable child \"\"{0}\"\" is wrapped into a present Optional")
//     @ValueSource(strings = { "value", "birthDate", "name[0]", "id" })
//     void parameterized_getChildByName_wrapsResolvedChildInPresentOptional(final String name) {
//         // given
//         final Property property = givenResolvableChild(name);
//         final IPropertyAccessor propertyAccessor = mock(IPropertyAccessor.class);
//         givenCachedAccessor(property, propertyAccessor);
//         // when
//         final Optional<IPropertyAccessor> result = accessor.getChildByName(name);
//         // then
//         assertTrue(result.isPresent(), "expected a present optional for an existing child");
//         assertSame(propertyAccessor, result.get(), "the cached accessor instance must be returned unchanged");
//         assertEquals(Optional.of(propertyAccessor), result);
//         verify(base).getChildByName(name);
//         verify(cache).getAccessor(same(property), same(IPropertyAccessor.class));
//     }

    /**
     * Repeated lookups for the same property must reuse the accessor already held by the cache,
     * i.e. no duplicate accessor creation takes place inside the focal method.
     */
//     @Test
//     void test_getChildByName_reusesCachedAccessorForRepeatedLookups() {
//         // given
//         final var name = "name";
//         final Property property = givenResolvableChild(name);
//         final IPropertyAccessor propertyAccessor = mock(IPropertyAccessor.class);
//         givenCachedAccessor(property, propertyAccessor);
//         // when
//         final Optional<IPropertyAccessor> first = accessor.getChildByName(name);
//         final Optional<IPropertyAccessor> second = accessor.getChildByName(name);
//         // then
//         assertSame(propertyAccessor, first.orElse(null));
//         assertSame(first.get(), second.get(), "the cache must hand out a stable accessor instance");
//         verify(base, times(2)).getChildByName(name);
//         verify(cache, times(2)).getAccessor(same(property), same(IPropertyAccessor.class));
//     }

    /**
     * Covers the {@code child == null} branch of the ternary operator: an unknown property, a
     * declared-but-unset element or a repetition index beyond the current cardinality all resolve
     * to {@code null} and therefore must short-circuit to the canonical {@code Optional.empty()}.
     */
    @ParameterizedTest(name = "[{index}] unresolved child \"\"{0}\"\" yields Optional.empty()")
    @ValueSource(strings = { "nonExistingElement", "gender", "id", "name[1]" })
    void parameterized_getChildByName_returnsCanonicalEmptyOptionalForMissingChildren(final String name) {
        // given
        when(base.getChildByName(name)).thenReturn(null);
        // when
        final Optional<IPropertyAccessor> result = accessor.getChildByName(name);
        // then
        assertFalse(result.isPresent(), "expected no value for a non existing child");
        assertTrue(result.isEmpty());
        assertEquals(Optional.empty(), result);
        assertSame(Optional.empty(), result, "the canonical Optional.empty() singleton must be returned");
        assertNull(result.orElse(null));
        assertThrows(NoSuchElementException.class, result::get);
        // the null branch must not touch the accessor cache at all
        verify(base).getChildByName(name);
        verifyNoInteractions(cache);
    }

    /**
     * Boundary names (empty, blank, tab) are forwarded verbatim: the focal method performs no
     * trimming, normalising or validating of the lookup key.
     */
    @ParameterizedTest(name = "[{index}] boundary name \"{0}\" is forwarded unmodified")
    @ValueSource(strings = { "", "   ", "\t" })
    void parameterized_getChildByName_forwardsUnnormalizedBoundaryNames(final String name) {
        // given
        when(base.getChildByName(name)).thenReturn(null);
        // when
        final Optional<IPropertyAccessor> result = accessor.getChildByName(name);
        // then
        assertTrue(result.isEmpty(), "an unresolvable name must never produce a present Optional");
        // exact, untrimmed argument
        verify(base).getChildByName(name);
        verifyNoInteractions(cache);
    }

    /**
     * Contract documentation: the method only null-checks the <em>result</em>, never the argument.
     * If the underlying model tolerates a {@code null} name the null branch is taken.
     */
    @Test
    void test_getChildByName_delegatesNullNameWithoutNullGuard() {
        // given
        when(base.getChildByName(null)).thenReturn(null);
        // when
        final Optional<IPropertyAccessor> result = accessor.getChildByName(null);
        // then
        assertTrue(result.isEmpty(), "a null lookup key resolving to null must yield an empty Optional");
        verify(base).getChildByName(null);
        verifyNoInteractions(cache);
    }

    /**
     * ... and if the model rejects a {@code null} name the resulting runtime exception propagates
     * to the caller - it is neither swallowed nor converted into an empty Optional.
     */
    @Test
    void test_getChildByName_propagatesExceptionRaisedForNullName() {
        // given
        when(base.getChildByName(null)).thenThrow(new NullPointerException("name must not be null"));
        // when / then
        assertThrows(NullPointerException.class, () -> accessor.getChildByName(null));
        verifyNoInteractions(cache);
    }

    /**
     * Exceptions raised while resolving the child (e.g. an invalid FHIRPath expression) are not masked.
     */
    @Test
    void test_getChildByName_propagatesModelException() {
        // given
        final var name = "someInvalidExpression";
        when(base.getChildByName(name)).thenThrow(new FHIRException("unknown property '" + name + "'"));
        // when
        final FHIRException thrown = assertThrows(FHIRException.class, () -> accessor.getChildByName(name));
        // then
        assertTrue(thrown.getMessage().contains(name), "the original failure information must be preserved");
        verifyNoInteractions(cache);
    }

    /**
     * The implementation deliberately uses {@code Optional.of(..)} instead of
     * {@code Optional.ofNullable(..)}: a cache that hands back {@code null} makes the method
     * fail fast with a {@link NullPointerException} instead of returning an empty Optional.
     */
    @Test
    void test_getChildByName_failsFastWhenCacheReturnsNull() {
        // given
        final var name = "name";
        final Property property = givenResolvableChild(name);
        when(cache.getAccessor(same(property), same(IPropertyAccessor.class))).thenReturn(null);
        // when / then
        assertThrows(NullPointerException.class, () -> accessor.getChildByName(name));
        verify(cache).getAccessor(same(property), same(IPropertyAccessor.class));
    }

    /**
     * Failures of the accessor creation step are surfaced instead of becoming an empty result.
     */
    @Test
    void test_getChildByName_propagatesIllegalStateFromCache() {
        // given
        final var name = "name";
        final Property property = givenResolvableChild(name);
        when(cache.getAccessor(same(property), same(IPropertyAccessor.class))).thenThrow(new IllegalStateException("cannot create accessor for child"));
        // when
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> accessor.getChildByName(name));
        // then
        assertEquals("cannot create accessor for child", thrown.getMessage());
    }

    /**
     * Exact collaboration on the non-null branch: one base lookup and one cache lookup.
     */
//     @Test
//     void test_getChildByName_interactsExactlyOnceWithCollaboratorsOnNonNullBranch() {
//         // given
//         final var name = "name";
//         final Property property = givenResolvableChild(name);
//         final IPropertyAccessor propertyAccessor = mock(IPropertyAccessor.class);
//         givenCachedAccessor(property, propertyAccessor);
//         // when
//         final Optional<IPropertyAccessor> result = accessor.getChildByName(name);
//         // then
//         assertSame(propertyAccessor, result.orElse(null));
//         verify(base, times(1)).getChildByName(name);
//         verify(cache, times(1)).getAccessor(same(property), same(IPropertyAccessor.class));
//         verifyNoMoreInteractions(base, cache);
//     }

    /**
     * On the null branch the accessor cache must not be touched at all (no side effects).
     */
    @Test
    void test_getChildByName_avoidsAnyCacheInteractionOnNullBranch() {
        // given
        final var name = "missing";
        when(base.getChildByName(name)).thenReturn(null);
        // when
        final Optional<IPropertyAccessor> result = accessor.getChildByName(name);
        // then
        assertEquals(Optional.empty(), result);
        verify(base, times(1)).getChildByName(name);
        verifyNoInteractions(cache);
    }

    /**
     * The accessor produced on the non-null branch is itself fully functional, so property chains
     * can be walked step by step - the main usage pattern of the class.
     */
//     @Test
//     void test_getChildByName_allowsWalkingNestedPropertyChains() {
//         // given
//         final Property nameProperty = givenResolvableChild("name");
//         final IPropertyAccessor nameAccessor = mock(IPropertyAccessor.class);
//         givenCachedAccessor(nameProperty, nameAccessor);
//         final Property familyProperty = mock(Property.class);
//         when(base.getChildByName("family")).thenReturn(familyProperty);
//         final IPropertyAccessor familyAccessor = mock(IPropertyAccessor.class);
//         givenCachedAccessor(familyProperty, familyAccessor);
//         // when
//         final Optional<IPropertyAccessor> firstLevel = accessor.getChildByName("name");
//         final Optional<IPropertyAccessor> secondLevel = accessor.getChildByName("family");
//         // then
//         assertTrue(firstLevel.isPresent(), "the first level of the chain must be resolvable");
//         assertTrue(secondLevel.isPresent(), "the second level of the chain must be resolvable");
//         assertSame(nameAccessor, firstLevel.get());
//         assertSame(familyAccessor, secondLevel.get());
//         assertNotSame(firstLevel, secondLevel, "each lookup produces an independent Optional instance");
//         verify(base).getChildByName("name");
//         verify(base).getChildByName("family");
//     }

    /**
     * Composite/indexed expressions are delegated verbatim to the wrapped Base.
     */
//     @ParameterizedTest(name = "[{index}] composite path \"\"{0}\"\" is delegated verbatim")
//     @ValueSource(strings = { "name[0].given[0]", "name.given" })
//     void parameterized_getChildByName_forwardsCompositePathsVerbatim(final String path) {
//         // given
//         final Property property = givenResolvableChild(path);
//         final IPropertyAccessor propertyAccessor = mock(IPropertyAccessor.class);
//         givenCachedAccessor(property, propertyAccessor);
//         // when
//         final Optional<IPropertyAccessor> result = accessor.getChildByName(path);
//         // then
//         assertTrue(result.isPresent());
//         assertSame(propertyAccessor, result.get());
//         // no rewriting of the expression
//         verify(base).getChildByName(path);
//         verifyNoMoreInteractions(base);
//     }

    /**
     * A composite path the model cannot resolve simply takes the null branch.
     */
    @Test
    void test_getChildByName_returnsEmptyOptionalWhenCompositePathCannotBeResolved() {
        // given
        final var path = "name[0].given[0]";
        when(base.getChildByName(path)).thenReturn(null);
        // when
        final Optional<IPropertyAccessor> result = accessor.getChildByName(path);
        // then
        assertEquals(Optional.empty(), result);
        verifyNoInteractions(cache);
    }

    /**
     * The focal method dereferences the private {@code base} field without any null guard, hence an
     * accessor built without a wrapped Base fails fast with a {@link NullPointerException}.
     */
    @Test
    void test_getChildByName_throwsNullPointerWhenWrappedBaseIsMissing() {
        // given - simulate an incompletely initialised accessor
        forceBaseField(accessor, null);
        // when / then
        assertThrows(NullPointerException.class, () -> accessor.getChildByName("name"));
        verifyNoInteractions(cache);
    }

    /**
     * Non-null branch combined with a detached accessor: {@code getCache()} returns {@code null},
     * therefore the resolved child is discarded and the call fails with a {@link NullPointerException}.
     */
    @Test
    void test_getChildByName_throwsNullPointerWhenAccessorCacheIsMissing() {
        // given
        final var name = "name";
        givenResolvableChild(name);
        forceCacheField(accessor, null);
        // when / then
        assertThrows(NullPointerException.class, () -> accessor.getChildByName(name));
    }

    /**
     * Type contract towards the cache: handing out a foreign object instead of an
     * {@link IPropertyAccessor} surfaces as an unchecked failure (a {@link ClassCastException} in
     * production, Mockito's own return value validation while mocking) - never as an empty Optional.
     */
    @Test
    void test_getChildByName_propagatesFailureWhenCacheHandsOutAForeignType() {
        // given
        final var name = "name";
        final Property property = givenResolvableChild(name);
        doAnswer(invocation -> new Object()).when(cache).getAccessor(same(property), same(IPropertyAccessor.class));
        // when / then
        assertThrows(RuntimeException.class, () -> accessor.getChildByName(name));
    }

    /**
     * Argument-validation style failures raised inside the cache lookup are surfaced verbatim.
     */
    @Test
    void test_getChildByName_propagatesIllegalArgumentFromCache() {
        // given
        final var name = "name";
        final Property property = givenResolvableChild(name);
        when(cache.getAccessor(same(property), same(IPropertyAccessor.class))).thenThrow(new IllegalArgumentException("unsupported accessor type"));
        // when
        final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> accessor.getChildByName(name));
        // then
        assertEquals("unsupported accessor type", thrown.getMessage());
    }
}