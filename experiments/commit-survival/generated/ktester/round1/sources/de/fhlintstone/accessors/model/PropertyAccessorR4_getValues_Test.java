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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Collections;
import java.util.List;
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.util.ArrayList;
import java.util.Arrays;
import org.hl7.fhir.r4.model.StringType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class PropertyAccessorR4_getValues_Test {

    /**
     * Shared (mocked) accessor cache / factory used by the target class.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped FHIR R4 {@link Property}.
     */
    private Property property;

    /**
     * The object under test.
     */
    private PropertyAccessorR4 accessor;

    @Mock
    private IAccessorCache // keeps the extension happy, not used explicitly
    unusedInjectedCache;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only used as a collaborator, therefore it is mocked once
        // for the whole test class and re-used by every single test case.
        cache = mock(IAccessorCache.class, "accessor cache");
        assertNotNull(cache);
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: a fresh wrapped property and a fresh instance of the class under test
        property = mock(Property.class, "property");
        accessor = new PropertyAccessorR4(cache, property);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        property = null;
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    @Test
    void testGetValuesMapsEveryWrappedValueToAnAccessor() {
        // given
        final var value1 = mock(Base.class, "value 1");
        final var value2 = mock(Base.class, "value 2");
        final var value3 = mock(Base.class, "value 3");
        when(property.getValues()).thenReturn(List.of(value1, value2, value3));
        final var valueAccessor1 = mock(IBaseAccessor.class, "accessor 1");
        final var valueAccessor2 = mock(IBaseAccessor.class, "accessor 2");
        final var valueAccessor3 = mock(IBaseAccessor.class, "accessor 3");
        when(cache.getAccessor(value1, IBaseAccessor.class)).thenReturn(valueAccessor1);
        when(cache.getAccessor(value2, IBaseAccessor.class)).thenReturn(valueAccessor2);
        when(cache.getAccessor(value3, IBaseAccessor.class)).thenReturn(valueAccessor3);
        // when
        final ImmutableList<IBaseAccessor> values = accessor.getValues();
        // then
        assertThat(values).isNotNull().hasSize(3).containsExactly(valueAccessor1, valueAccessor2, valueAccessor3);
        verify(cache).getAccessor(value1, IBaseAccessor.class);
        verify(cache).getAccessor(value2, IBaseAccessor.class);
        verify(cache).getAccessor(value3, IBaseAccessor.class);
    }

    @Test
    void testGetValuesWithoutAnyValueReturnsEmptyImmutableList() {
        // given
        when(property.getValues()).thenReturn(Collections.emptyList());
        // when
        final ImmutableList<IBaseAccessor> values = accessor.getValues();
        // then
        assertThat(values).isNotNull().isEmpty();
        verify(property).getValues();
    }

    @Test
    void testGetValuesPreservesOrderOfSingleValue() {
        // given
        final var value = mock(Base.class, "only value");
        when(property.getValues()).thenReturn(List.of(value));
        final var valueAccessor = mock(IBaseAccessor.class, "only accessor");
        when(cache.getAccessor(value, IBaseAccessor.class)).thenReturn(valueAccessor);
        // when
        final ImmutableList<IBaseAccessor> values = accessor.getValues();
        // then
        assertThat(values).containsExactly(valueAccessor);
        verify(cache).getAccessor(value, IBaseAccessor.class);
    }

    /**
     * Parameterised cardinality check: for 0, 1, 2 or 5 raw values exactly the same number of accessors
     * is returned, always in source order and always requested from the cache with
     * {@code IBaseAccessor.class}.
     */
    @ParameterizedTest(name = "property with {0} value(s)")
    @ValueSource(ints = { 0, 1, 2, 5 })
    void testGetValuesMapsTheExpectedNumberOfAccessors(final int numberOfValues) {
        // given
        final IAccessorCache localCache = mock(IAccessorCache.class, "parameterised cache");
        final List<Base> rawValues = new ArrayList<>();
        final List<IBaseAccessor> expectedAccessors = new ArrayList<>();
        for (int index = 0; index < numberOfValues; index++) {
            final Base rawValue = new StringType("value-" + index);
            final IBaseAccessor expectedAccessor = mock(IBaseAccessor.class, "accessor-" + index);
            rawValues.add(rawValue);
            expectedAccessors.add(expectedAccessor);
            when(localCache.getAccessor(rawValue, IBaseAccessor.class)).thenReturn(expectedAccessor);
        }
        final Property parameterisedProperty = mock(Property.class, "parameterised property");
        when(parameterisedProperty.getValues()).thenReturn(rawValues);
        final PropertyAccessorR4 parameterisedAccessor = new PropertyAccessorR4(localCache, parameterisedProperty);
        // when
        final ImmutableList<IBaseAccessor> values = parameterisedAccessor.getValues();
        // then
        assertThat(values).isNotNull().hasSize(numberOfValues).containsExactlyElementsOf(expectedAccessors);
        verify(localCache, times(numberOfValues)).getAccessor(any(Base.class), eq(IBaseAccessor.class));
    }

    /**
     * The accessor is created without a backing {@link Property}; calling {@code getValues()} must fail
     * with a {@link NullPointerException} instead of returning silently.
     */
    @Test
    void testGetValuesWithNullProperty() {
        // given: an accessor whose wrapped property is null
        final PropertyAccessorR4 accessorWithoutProperty = new PropertyAccessorR4(cache, null);
        assertNotNull(accessorWithoutProperty);
        // when / then: 'this.property.getValues()' dereferences null
        assertThatThrownBy(accessorWithoutProperty::getValues).isInstanceOf(NullPointerException.class);
    }

    /**
     * A property whose value list was never initialised returns {@code null} from {@code getValues()};
     * the unguarded {@code .stream()} call surfaces as a {@link NullPointerException} and the cache is
     * never consulted.
     */
    @Test
    void testGetValuesWhenPropertyValueListIsNull() {
        // given: a property without any (initialised) value list
        final IAccessorCache localCache = mock(IAccessorCache.class, "cache of null value list case");
        final Property propertyWithoutValues = mock(Property.class, "property with null value list");
        when(propertyWithoutValues.getValues()).thenReturn((List<Base>) null);
        final PropertyAccessorR4 accessorWithoutValues = new PropertyAccessorR4(localCache, propertyWithoutValues);
        // when / then
        assertThatThrownBy(accessorWithoutValues::getValues).isInstanceOf(NullPointerException.class);
        verify(propertyWithoutValues).getValues();
        verifyNoInteractions(localCache);
    }

    /**
     * The accessor holds no cache reference ({@code getCache()} returns {@code null}); mapping the first
     * value raises a {@link NullPointerException}.
     */
    @Test
    void testGetValuesWhenCacheIsNull() {
        // given: a property holding exactly one value and an accessor without any cache
        final Property propertyWithValue = mock(Property.class, "property with one value");
        final Base value = new StringType("http://example.com");
        when(propertyWithValue.getValues()).thenReturn(List.of(value));
        final PropertyAccessorR4 accessorWithoutCache = new PropertyAccessorR4(null, propertyWithValue);
        // when / then: 'getCache().getAccessor(...)' dereferences null
        assertThatThrownBy(accessorWithoutCache::getValues).isInstanceOf(NullPointerException.class);
    }

    /**
     * An unmappable value yields a {@code null} accessor; the immutable list collector rejects it rather
     * than producing a list containing {@code null}.
     */
    @Test
    void testGetValuesWhenCacheReturnsNullForValue() {
        // given: a cache which cannot map the given value
        final IAccessorCache nullReturningCache = mock(IAccessorCache.class, "null returning cache");
        final Property propertyWithValue = mock(Property.class, "property with unmappable value");
        final Base unmappableValue = mock(Base.class, "unmappable value");
        when(propertyWithValue.getValues()).thenReturn(List.of(unmappableValue));
        when(nullReturningCache.getAccessor(unmappableValue, IBaseAccessor.class)).thenReturn(null);
        final PropertyAccessorR4 accessorWithNullMapping = new PropertyAccessorR4(nullReturningCache, propertyWithValue);
        // when / then: ImmutableList.toImmutableList() forbids null elements
        assertThatThrownBy(accessorWithNullMapping::getValues).isInstanceOf(NullPointerException.class);
    }

    /**
     * Exceptions raised inside the stream pipeline are propagated unchanged (no wrapping, no swallowing):
     * <ul>
     *     <li>scenario 1: the cache lookup throws {@link IllegalArgumentException},</li>
     *     <li>scenario 2: the cache lookup throws {@link IllegalStateException} while resolving a later
     *         value.</li>
     * </ul>
     */
    @Test
    void testGetValuesPropagatesCacheFailure() {
        // === scenario 1: IllegalArgumentException from the cache lookup =========================
        final IAccessorCache failingCache = mock(IAccessorCache.class, "failing cache");
        final Property failingProperty = mock(Property.class, "failing property");
        final Base failingValue = new StringType("test");
        when(failingProperty.getValues()).thenReturn(List.of(failingValue));
        when(failingCache.getAccessor(failingValue, IBaseAccessor.class)).thenThrow(new IllegalArgumentException("Unsupported type"));
        final PropertyAccessorR4 failingAccessor = new PropertyAccessorR4(failingCache, failingProperty);
        assertThatThrownBy(failingAccessor::getValues).isInstanceOf(IllegalArgumentException.class).hasMessage("Unsupported type");
        // === scenario 2: IllegalStateException raised while mapping a later value ===============
        final IAccessorCache failingLaterCache = mock(IAccessorCache.class, "failing later cache");
        final Property multiValueProperty = mock(Property.class, "multi value property");
        final Base firstValue = new StringType("first");
        final Base secondValue = new StringType("second");
        final IBaseAccessor firstAccessor = mock(IBaseAccessor.class, "first accessor");
        when(multiValueProperty.getValues()).thenReturn(List.of(firstValue, secondValue));
        when(failingLaterCache.getAccessor(firstValue, IBaseAccessor.class)).thenReturn(firstAccessor);
        when(failingLaterCache.getAccessor(secondValue, IBaseAccessor.class)).thenThrow(new IllegalStateException("cache unavailable"));
        final PropertyAccessorR4 failingLaterAccessor = new PropertyAccessorR4(failingLaterCache, multiValueProperty);
        assertThatThrownBy(failingLaterAccessor::getValues).isInstanceOf(IllegalStateException.class).hasMessage("cache unavailable");
        verify(failingLaterCache).getAccessor(firstValue, IBaseAccessor.class);
    }

    /**
     * Malformed property data containing a {@code null} entry must not silently produce a valid accessor
     * list - either the cache lookup or the immutable collector rejects the {@code null}.
     */
    @Test
    void testGetValuesWithNullElementInValueList() {
        // given: a value list holding a single null element
        final IAccessorCache localCache = mock(IAccessorCache.class, "cache of null element case");
        final Property malformedProperty = mock(Property.class, "malformed property");
        when(malformedProperty.getValues()).thenReturn(Arrays.asList((Base) null));
        final PropertyAccessorR4 malformedAccessor = new PropertyAccessorR4(localCache, malformedProperty);
        // when / then: no list containing null is ever returned
        assertThatThrownBy(malformedAccessor::getValues).isInstanceOf(NullPointerException.class);
    }

    /**
     * Combination of the documented happy path cases:
     * <ol>
     *     <li>two values are mapped in order, the cache is queried exactly twice with the original value
     *         instances and {@link IBaseAccessor},</li>
     *     <li>the returned collection is guaranteed immutable,</li>
     *     <li>an initialised but empty value list yields an empty immutable result without touching the
     *         cache.</li>
     * </ol>
     */
    @Test
    void testGetValuesHappyPathAndResultImmutability() {
        // === case 1: two values, order preserved, cache used exactly twice =====================
        final IAccessorCache localCache = mock(IAccessorCache.class, "happy path cache");
        final Base firstValue = new StringType("a");
        final Base secondValue = new StringType("b");
        final Property twoValueProperty = mock(Property.class, "property with two values");
        when(twoValueProperty.getValues()).thenReturn(List.of(firstValue, secondValue));
        final IBaseAccessor firstValueAccessor = mock(IBaseAccessor.class, "accessor a");
        final IBaseAccessor secondValueAccessor = mock(IBaseAccessor.class, "accessor b");
        when(localCache.getAccessor(firstValue, IBaseAccessor.class)).thenReturn(firstValueAccessor);
        when(localCache.getAccessor(secondValue, IBaseAccessor.class)).thenReturn(secondValueAccessor);
        final PropertyAccessorR4 twoValueAccessor = new PropertyAccessorR4(localCache, twoValueProperty);
        final ImmutableList<IBaseAccessor> values = twoValueAccessor.getValues();
        assertThat(values).isNotNull().hasSize(2).containsExactly(firstValueAccessor, secondValueAccessor);
        verify(localCache).getAccessor(firstValue, IBaseAccessor.class);
        verify(localCache).getAccessor(secondValue, IBaseAccessor.class);
        verifyNoMoreInteractions(localCache);
        // === case 2: the returned collection is strictly immutable =============================
        assertThatThrownBy(() -> values.add(mock(IBaseAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> values.set(0, mock(IBaseAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
        // === case 3: initialised but empty value list ==========================================
        final IAccessorCache emptyCaseCache = mock(IAccessorCache.class, "empty case cache");
        final Property emptyProperty = mock(Property.class, "property with empty value list");
        when(emptyProperty.getValues()).thenReturn(Collections.emptyList());
        final PropertyAccessorR4 emptyValueAccessor = new PropertyAccessorR4(emptyCaseCache, emptyProperty);
        final ImmutableList<IBaseAccessor> emptyValues = emptyValueAccessor.getValues();
        assertThat(emptyValues).isNotNull().isEmpty();
        verifyNoInteractions(emptyCaseCache);
    }
}
