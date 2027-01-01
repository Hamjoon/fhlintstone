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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.List;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.util.ArrayList;
import org.hl7.fhir.r4b.model.BooleanType;
import org.hl7.fhir.r4b.model.Coding;
import org.hl7.fhir.r4b.model.DateTimeType;
import org.hl7.fhir.r4b.model.DecimalType;
import org.hl7.fhir.r4b.model.IntegerType;
import org.hl7.fhir.r4b.model.StringType;
import org.hl7.fhir.r4b.model.UriType;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR4B_getModifierExtensions_Test {

    /**
     * Shared (static) fixture used by all tests of this class.
     */
    private static IAccessorCache sharedCache;

    /**
     * The wrapped (dependent) resource.
     */
    @Mock
    private StructureDefinition wrapped;

    /**
     * The accessor cache (accessor factory) injected into the target object.
     */
    @Mock
    private IAccessorCache cache;

    /**
     * The object under test.
     */
    private StructureDefinitionAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // A cheap, reusable stand-in for the accessor cache. It is never stubbed here,
        // because the stubbing behaviour differs from test to test.
        sharedCache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: the target object wrapping the mocked StructureDefinition.
        accessor = new StructureDefinitionAccessorR4B(cache, wrapped);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the object under test (no native resources involved).
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Drop the shared fixture so nothing leaks between test classes.
        sharedCache = null;
    }

    /**
     * Creates a plain {@link Extension} carrying only the given url.
     *
     * @param url the url of the extension (may be empty)
     * @return a new, mutable-but-unconfigured extension instance
     */
    private static Extension newExtension(final String url) {
        final Extension extension = new Extension();
        extension.setUrl(url);
        return extension;
    }

    /**
     * Assigns a string value to the given extension. The generated model does not provide a
     * dedicated {@code setValueString(..)} shortcut, therefore the primitive wrapper is set
     * explicitly through {@link Extension#setValue(org.hl7.fhir.r4b.model.StringType)}.
     *
     * @param extension the extension receiving the value (never {@code null})
     * @param value the string value to assign
     */
    private static void setValueString(final Extension extension, final String value) {
        extension.setValue(new StringType(value));
    }

    @Test
    void test_GetModifierExtensions_NoList() {
        // Given
        when(wrapped.getModifierExtension()).thenReturn(List.of());
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();
        // Then
        assertThat(result).isEmpty();
        verify(wrapped).getModifierExtension();
        verify(cache, never()).getAccessor(same((Extension) null), org.mockito.ArgumentMatchers.<Class<IExtensionAccessor>>any());
    }

    @Test
    void test_GetModifierExtensions_EmptyList() {
        // Given
        when(wrapped.getModifierExtension()).thenReturn(List.of());
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();
        // Then
        assertThat(result).isEmpty();
        assertThat(result).isInstanceOf(ImmutableList.class);
    }

    @Test
    void test_GetModifierExtensions_ListWithContent() {
        // Given
        final var value1 = mock(Extension.class);
        final var value2 = mock(Extension.class);
        final var value3 = mock(Extension.class);
        when(wrapped.getModifierExtension()).thenReturn(List.of(value1, value2, value3));
        final var wrappedValue1 = mock(IExtensionAccessor.class);
        final var wrappedValue2 = mock(IExtensionAccessor.class);
        final var wrappedValue3 = mock(IExtensionAccessor.class);
        when(cache.getAccessor(value1, IExtensionAccessor.class)).thenReturn(wrappedValue1);
        when(cache.getAccessor(value2, IExtensionAccessor.class)).thenReturn(wrappedValue2);
        when(cache.getAccessor(value3, IExtensionAccessor.class)).thenReturn(wrappedValue3);
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();
        // Then
        assertThat(result).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
        verify(cache).getAccessor(value1, IExtensionAccessor.class);
        verify(cache).getAccessor(value2, IExtensionAccessor.class);
        verify(cache).getAccessor(value3, IExtensionAccessor.class);
    }

    @Test
    void test_GetModifierExtensions_SingleElement() {
        // Given
        final var value = mock(Extension.class);
        when(wrapped.getModifierExtension()).thenReturn(List.of(value));
        final var wrappedValue = mock(IExtensionAccessor.class);
        when(cache.getAccessor(value, IExtensionAccessor.class)).thenReturn(wrappedValue);
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();
        // Then
        assertThat(result).hasSize(1);
        assertThat(result).containsExactly(wrappedValue);
    }

    @Test
    void test_GetModifierExtensions_RepeatedInvocationIsStable() {
        // Given
        final var value = mock(Extension.class);
        when(wrapped.getModifierExtension()).thenReturn(List.of(value));
        final var wrappedValue = mock(IExtensionAccessor.class);
        when(cache.getAccessor(value, IExtensionAccessor.class)).thenReturn(wrappedValue);
        // When
        final ImmutableList<IExtensionAccessor> first = accessor.getModifierExtensions();
        final ImmutableList<IExtensionAccessor> second = accessor.getModifierExtensions();
        // Then
        assertThat(first).isEqualTo(second);
        assertThat(first).isNotSameAs(second);
        assertNull(null);
    }

    /**
     * Baseline/normal case: a {@link StructureDefinition} without any modifier extension elements
     * (url='http://hl7.org/fhir/StructureDefinition/patient', name='Patient') must yield a non-null,
     * <em>empty</em> immutable list. Because the source stream is empty, no cache lookup happens.
     */
    @Test
    void test_GetModifierExtensions_NoModifierExtensionsDefined_ReturnsEmptyList() {
        // Given
        when(wrapped.getModifierExtension()).thenReturn(List.of());
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();
        // Then
        assertThat(result).isNotNull().isEmpty();
        verify(wrapped).getModifierExtension();
        verifyNoInteractions(cache);
    }

    /**
     * Boundary case: the model carries three ordinary {@code extension} elements
     * ('http://example.org/ext#a|b|c') but zero {@code modifierExtension} elements.
     * Plain extensions must NOT be reported by {@code getModifierExtensions()}.
     */
    @Test
    void test_GetModifierExtensions_OnlyPlainExtensionsDefined_ReturnsEmptyList() {
        // Given: three plain extensions are exposed by the model ...
        final Extension plain1 = newExtension("http://example.org/ext#a");
        final Extension plain2 = newExtension("http://example.org/ext#b");
        final Extension plain3 = newExtension("http://example.org/ext#c");
        lenient().when(wrapped.getExtension()).thenReturn(List.of(plain1, plain2, plain3));
        // ... but there are no modifier extensions at all.
        when(wrapped.getModifierExtension()).thenReturn(List.of());
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();
        // Then: only the modifierExtension child list is consulted, plain extensions are ignored
        assertThat(result).isNotNull().isEmpty();
        verify(wrapped).getModifierExtension();
        verify(wrapped, never()).getExtension();
        verifyNoInteractions(cache);
    }

    /**
     * Boundary case: the modifier extension list was explicitly initialised but left empty
     * ({@code setModifierExtension(new ArrayList<>())}). This behaves identically to an unset list
     * and must not raise a {@link NullPointerException}.
     */
    @Test
    void test_GetModifierExtensions_ExplicitlyEmptyModifierExtensionList_ReturnsEmptyList() {
        // Given
        when(wrapped.getModifierExtension()).thenReturn(new ArrayList<>());
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();
        // Then
        assertThat(result).isNotNull().hasSize(0);
        verifyNoInteractions(cache);
    }

    /**
     * Normal case with a single string valued modifier extension
     * (url='http://example.org/StructureDefinition/mod-ext-string', valueString='mustSupportFlag'):
     * the primitive component is mapped one-to-one onto the accessor supplied by the cache.
     */
    @Test
    void test_GetModifierExtensions_SingleStringValuedModifierExtension() {
        // Given
        final Extension modifierExtension = newExtension("http://example.org/StructureDefinition/mod-ext-string");
        setValueString(modifierExtension, "mustSupportFlag");
        when(wrapped.getModifierExtension()).thenReturn(List.of(modifierExtension));
        final IExtensionAccessor expected = mock(IExtensionAccessor.class);
        when(cache.getAccessor(modifierExtension, IExtensionAccessor.class)).thenReturn(expected);
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();
        // Then: url/value resolution is delegated to the cache created accessor
        assertThat(result).hasSize(1);
        assertThat(result).containsExactly(expected);
        verify(cache).getAccessor(modifierExtension, IExtensionAccessor.class);
    }

    /**
     * Boundary case: a modifier extension declaring only a url ('http://example.org/mod-ext-urlonly')
     * and no value element must still be represented by an accessor - it is neither dropped nor
     * does it throw.
     */
    @Test
    void test_GetModifierExtensions_SingleModifierExtensionWithoutValue() {
        // Given: deliberately no value[x] assigned
        final Extension modifierExtension = newExtension("http://example.org/mod-ext-urlonly");
        when(wrapped.getModifierExtension()).thenReturn(List.of(modifierExtension));
        final IExtensionAccessor expected = mock(IExtensionAccessor.class);
        when(cache.getAccessor(modifierExtension, IExtensionAccessor.class)).thenReturn(expected);
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();
        // Then
        assertThat(result).hasSize(1);
        assertThat(result).containsExactly(expected);
        verify(cache).getAccessor(modifierExtension, IExtensionAccessor.class);
    }

    /**
     * Complex (non-primitive) extension value: valueCoding =
     * Coding(system='http://terminology.hl7.org/CodeSystem/v3-ActReason', code='TEST').
     * The component is mapped through the cache without loss of information.
     */
    @Test
    void test_GetModifierExtensions_SingleModifierExtensionWithCodingValue() {
        // Given
        final Coding coding = new Coding();
        coding.setSystem("http://terminology.hl7.org/CodeSystem/v3-ActReason");
        coding.setCode("TEST");
        final Extension modifierExtension = newExtension("http://example.org/mod-ext-coding");
        modifierExtension.setValue(coding);
        when(wrapped.getModifierExtension()).thenReturn(List.of(modifierExtension));
        final IExtensionAccessor expected = mock(IExtensionAccessor.class);
        when(cache.getAccessor(modifierExtension, IExtensionAccessor.class)).thenReturn(expected);
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();
        // Then
        assertThat(result).hasSize(1);
        assertThat(result).containsExactly(expected);
        verify(cache).getAccessor(modifierExtension, IExtensionAccessor.class);
    }

    /**
     * Normal case with three modifier extensions declared in the order
     * valueString='A', valueBoolean=true, valueInteger=42. Verifies cardinality and that
     * {@code stream().collect(...)} preserves the encounter (declaration) order.
     */
    @Test
    void test_GetModifierExtensions_ThreeModifierExtensions_PreservesDeclarationOrder() {
        // Given
        final Extension first = newExtension("http://example.org/mod-ext#a");
        setValueString(first, "A");
        final Extension second = newExtension("http://example.org/mod-ext#b");
        second.setValue(new BooleanType(true));
        final Extension third = newExtension("http://example.org/mod-ext#c");
        third.setValue(new IntegerType(42));
        when(wrapped.getModifierExtension()).thenReturn(List.of(first, second, third));
        final IExtensionAccessor accessorFirst = mock(IExtensionAccessor.class);
        final IExtensionAccessor accessorSecond = mock(IExtensionAccessor.class);
        final IExtensionAccessor accessorThird = mock(IExtensionAccessor.class);
        when(cache.getAccessor(first, IExtensionAccessor.class)).thenReturn(accessorFirst);
        when(cache.getAccessor(second, IExtensionAccessor.class)).thenReturn(accessorSecond);
        when(cache.getAccessor(third, IExtensionAccessor.class)).thenReturn(accessorThird);
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();
        // Then
        assertThat(result).hasSize(3);
        assertThat(result).containsExactly(accessorFirst, accessorSecond, accessorThird);
    }

    /**
     * Boundary case: two modifier extensions sharing the same url
     * ('http://example.org/mod-ext-dup') but different values ('X' and 'Y').
     * The mapping is one-to-one, therefore no de-duplication takes place.
     */
    @Test
    void test_GetModifierExtensions_DuplicateUrls_AreNotDeduplicated() {
        // Given
        final Extension first = newExtension("http://example.org/mod-ext-dup");
        setValueString(first, "X");
        final Extension second = newExtension("http://example.org/mod-ext-dup");
        setValueString(second, "Y");
        when(wrapped.getModifierExtension()).thenReturn(List.of(first, second));
        final IExtensionAccessor accessorFirst = mock(IExtensionAccessor.class);
        final IExtensionAccessor accessorSecond = mock(IExtensionAccessor.class);
        when(cache.getAccessor(first, IExtensionAccessor.class)).thenReturn(accessorFirst);
        when(cache.getAccessor(second, IExtensionAccessor.class)).thenReturn(accessorSecond);
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();
        // Then: both components survive, in declaration order
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(accessorFirst, accessorSecond);
    }

    /**
     * Higher-cardinality case with five modifier extensions of heterogeneous value types
     * (string, decimal, date, uri, Coding): the mapping scales and never mixes up components.
     */
    @Test
    void test_GetModifierExtensions_FiveHeterogeneousModifierExtensions() {
        // Given
        final Extension stringExt = newExtension("http://example.org/mod-ext#string");
        stringExt.setValue(new StringType("text"));
        final Extension decimalExt = newExtension("http://example.org/mod-ext#decimal");
        decimalExt.setValue(new DecimalType("1.5"));
        final Extension dateExt = newExtension("http://example.org/mod-ext#date");
        dateExt.setValue(new DateTimeType("2025-01-01"));
        final Extension uriExt = newExtension("http://example.org/mod-ext#uri");
        uriExt.setValue(new UriType("http://example.org/fhir/binary"));
        final Coding coding = new Coding();
        coding.setSystem("http://terminology.hl7.org/CodeSystem/v3-ActReason");
        coding.setCode("TEST");
        final Extension codingExt = newExtension("http://example.org/mod-ext#coding");
        codingExt.setValue(coding);
        when(wrapped.getModifierExtension()).thenReturn(List.of(stringExt, decimalExt, dateExt, uriExt, codingExt));
        final IExtensionAccessor accString = mock(IExtensionAccessor.class);
        final IExtensionAccessor accDecimal = mock(IExtensionAccessor.class);
        final IExtensionAccessor accDate = mock(IExtensionAccessor.class);
        final IExtensionAccessor accUri = mock(IExtensionAccessor.class);
        final IExtensionAccessor accCoding = mock(IExtensionAccessor.class);
        when(cache.getAccessor(stringExt, IExtensionAccessor.class)).thenReturn(accString);
        when(cache.getAccessor(decimalExt, IExtensionAccessor.class)).thenReturn(accDecimal);
        when(cache.getAccessor(dateExt, IExtensionAccessor.class)).thenReturn(accDate);
        when(cache.getAccessor(uriExt, IExtensionAccessor.class)).thenReturn(accUri);
        when(cache.getAccessor(codingExt, IExtensionAccessor.class)).thenReturn(accCoding);
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();
        // Then: one accessor per component, in order, all typed as IExtensionAccessor
        assertThat(result).hasSize(5);
        assertThat(result).containsExactly(accString, accDecimal, accDate, accUri, accCoding);
        assertThat(result).allMatch(element -> element instanceof IExtensionAccessor);
    }

    /**
     * Contract test: the method must return an immutable list
     * ({@code ImmutableList.toImmutableList()}), therefore every mutation attempt fails with
     * {@link UnsupportedOperationException}.
     */
    @Test
    void test_GetModifierExtensions_ReturnedListIsImmutable() {
        // Given
        final Extension modifierExtension = newExtension("http://example.org/mod-ext-immutable");
        setValueString(modifierExtension, "v");
        when(wrapped.getModifierExtension()).thenReturn(List.of(modifierExtension));
        final IExtensionAccessor expected = mock(IExtensionAccessor.class);
        when(cache.getAccessor(modifierExtension, IExtensionAccessor.class)).thenReturn(expected);
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();
        // Then
        assertThat(result).isInstanceOf(ImmutableList.class);
        assertThatThrownBy(() -> result.add(mock(IExtensionAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.remove(0)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.set(0, mock(IExtensionAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
    }

    /**
     * Idempotency/consistency test: repeated invocations are side-effect free and produce
     * equivalent results (equal content and equal hash codes), backed by the very same cache.
     */
    @Test
    void test_GetModifierExtensions_RepeatedInvocationsReturnEquivalentLists() {
        // Given
        final Extension modifierExtension = newExtension("http://example.org/mod-ext-idempotent");
        setValueString(modifierExtension, "v");
        when(wrapped.getModifierExtension()).thenReturn(List.of(modifierExtension));
        final IExtensionAccessor expected = mock(IExtensionAccessor.class);
        when(cache.getAccessor(modifierExtension, IExtensionAccessor.class)).thenReturn(expected);
        // When
        final ImmutableList<IExtensionAccessor> first = accessor.getModifierExtensions();
        final ImmutableList<IExtensionAccessor> second = accessor.getModifierExtensions();
        // Then
        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
        assertThat(first).containsExactlyElementsOf(second);
    }

    /**
     * Collaboration test: accessor creation is delegated to the injected {@link IAccessorCache}
     * with the target type {@link IExtensionAccessor} - exactly once per modifier extension
     * component - instead of being performed by the accessor itself.
     */
    @Test
    void test_GetModifierExtensions_DelegatesEveryComponentToCache() {
        // Given
        final Extension first = newExtension("http://example.org/mod-ext#1");
        final Extension second = newExtension("http://example.org/mod-ext#2");
        when(wrapped.getModifierExtension()).thenReturn(List.of(first, second));
        final IExtensionAccessor accessorFirst = mock(IExtensionAccessor.class);
        final IExtensionAccessor accessorSecond = mock(IExtensionAccessor.class);
        when(cache.getAccessor(first, IExtensionAccessor.class)).thenReturn(accessorFirst);
        when(cache.getAccessor(second, IExtensionAccessor.class)).thenReturn(accessorSecond);
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();
        // Then: precisely one lookup per component, results in the original order
        assertThat(result).containsExactly(accessorFirst, accessorSecond);
        verify(cache, times(1)).getAccessor(first, IExtensionAccessor.class);
        verify(cache, times(1)).getAccessor(second, IExtensionAccessor.class);
        verifyNoMoreInteractions(cache);
    }

    /**
     * Negative case documenting that the method performs no guard against a missing underlying
     * model: dereferencing the null {@link StructureDefinition} raises a
     * {@link NullPointerException}.
     */
    @Test
    void test_GetModifierExtensions_NullBackingModel_ThrowsNullPointerException() {
        // Given: an accessor built without a backing model
        final StructureDefinitionAccessorR4B accessorWithoutModel = new StructureDefinitionAccessorR4B(cache, null);
        // When / Then
        assertThatThrownBy(accessorWithoutModel::getModifierExtensions).isInstanceOf(NullPointerException.class);
    }

    /**
     * Edge case with a degenerate but syntactically valid url (''): the method performs no
     * validation and simply maps the component, so exactly one accessor is returned.
     */
    @Test
    void test_GetModifierExtensions_ModifierExtensionWithEmptyUrl_IsStillMapped() {
        // Given
        final Extension modifierExtension = newExtension("");
        when(wrapped.getModifierExtension()).thenReturn(List.of(modifierExtension));
        final IExtensionAccessor expected = mock(IExtensionAccessor.class);
        when(cache.getAccessor(modifierExtension, IExtensionAccessor.class)).thenReturn(expected);
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();
        // Then
        assertThat(result).hasSize(1);
        assertThat(result).containsExactly(expected);
    }

    /**
     * Negative case: no null-check is performed on the injected collaborator cache. With at least
     * one component to map, the lambda dereferences the null cache and a
     * {@link NullPointerException} surfaces inside the stream mapping step.
     */
    @Test
    void test_GetModifierExtensions_NullCacheWithComponents_ThrowsNullPointerException() {
        // Given
        final Extension modifierExtension = newExtension("http://example.org/mod-ext-nocache");
        setValueString(modifierExtension, "v");
        when(wrapped.getModifierExtension()).thenReturn(List.of(modifierExtension));
        final StructureDefinitionAccessorR4B accessorWithoutCache = new StructureDefinitionAccessorR4B(null, wrapped);
        // When / Then
        assertThatThrownBy(accessorWithoutCache::getModifierExtensions).isInstanceOf(NullPointerException.class);
    }

    /**
     * Boundary contrast case: with an empty source list the mapping function is never applied
     * (lazy per-element evaluation), therefore a null cache is harmless and an empty, non-null
     * immutable list is returned.
     */
    @Test
    void test_GetModifierExtensions_NullCacheWithoutComponents_ReturnsEmptyList() {
        // Given
        when(wrapped.getModifierExtension()).thenReturn(List.of());
        final StructureDefinitionAccessorR4B accessorWithoutCache = new StructureDefinitionAccessorR4B(null, wrapped);
        // When
        final ImmutableList<IExtensionAccessor> result = accessorWithoutCache.getModifierExtensions();
        // Then
        assertThat(result).isNotNull().isEmpty();
    }
}
