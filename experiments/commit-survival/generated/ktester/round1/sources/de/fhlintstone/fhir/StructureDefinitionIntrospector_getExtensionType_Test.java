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
package de.fhlintstone.fhir;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.packages.IPackageRegistry;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Answers;
import com.google.common.cache.LoadingCache;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import com.google.common.collect.ImmutableList;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionIntrospector_getExtensionType_Test {

    private static final String EXTENSION_URL = "http://example.org/fhir/StructureDefinition/example-extension";

    private static final String RESOURCE_URL = "http://example.org/fhir/StructureDefinition/example-resource";

    @Mock
    IAccessorProvider accessorProvider;

    @Mock
    IPackageRegistry packageRegistry;

    @Mock
    IFrameworkTypeLocator frameworkTypeLocator;

    StructureDefinitionIntrospector introspector;

    /**
     * id of the {@code Extension.extension} element.
     */
    private static final String ELEMENT_EXTENSION = "Extension.extension";

    /**
     * id of the {@code Extension.value[x]} element.
     */
    private static final String ELEMENT_VALUE = "Extension.value[x]";

    /**
     * id of an element that is irrelevant for the classification.
     */
    private static final String ELEMENT_URL = "Extension.url";

    private static final int CONCURRENT_CALLERS = 8;

    @BeforeEach
    void setupBeforeEach() {
        this.introspector = new StructureDefinitionIntrospector(this.accessorProvider, this.packageRegistry, this.frameworkTypeLocator);
    }

    @AfterEach
    void teardownAfterEach() {
        this.introspector = null;
    }

    private IStructureDefinitionAccessor givenStructureDefinition(final String url, final String type) {
        final var accessor = mock(IStructureDefinitionAccessor.class);
        lenient().when(accessor.getUrl()).thenReturn(Optional.ofNullable(url));
        lenient().when(accessor.getType()).thenReturn(Optional.ofNullable(type));
        return accessor;
    }

    /**
     * Builds an accessor of type {@code Extension} with the given url.
     */
    private IStructureDefinitionAccessor givenExtension(final String url) {
        return givenStructureDefinition(url, "Extension");
    }

    /**
     * Builds a single element of a structure definition view.
     */
    private static IElementDefinitionAccessor givenElement(final String id, final String max) {
        final var element = mock(IElementDefinitionAccessor.class);
        lenient().when(element.getId()).thenReturn(Optional.ofNullable(id));
        lenient().when(element.getMax()).thenReturn(Optional.ofNullable(max));
        return element;
    }

    /**
     * A snapshot constellation describing a simple extension.
     */
    private static List<IElementDefinitionAccessor> simpleExtensionElements() {
        return List.of(givenElement(ELEMENT_EXTENSION, "0"), givenElement(ELEMENT_VALUE, "1"));
    }

    /**
     * A snapshot / differential constellation describing a complex extension.
     */
    private static List<IElementDefinitionAccessor> complexExtensionElements() {
        return List.of(givenElement(ELEMENT_EXTENSION, "*"), givenElement(ELEMENT_VALUE, "0"));
    }

    /**
     * Resolves the type behind the {@code Optional<T>} returned by the given getter of
     * {@link IStructureDefinitionAccessor} (e.g. {@code getSnapshot}).
     */
    private static Class<?> resolveViewModelType(final String optionalGetterName) {
        return Arrays.stream(IStructureDefinitionAccessor.class.getMethods()).filter(method -> method.getName().equals(optionalGetterName)).map(Method::getGenericReturnType).filter(ParameterizedType.class::isInstance).map(type -> (ParameterizedType) type).flatMap(type -> Arrays.stream(type.getActualTypeArguments())).map(type -> (Class<?>) type).findFirst().orElseThrow(() -> new IllegalStateException("Unable to resolve the view type of " + optionalGetterName + "()"));
    }

    /**
     * Creates a mock of the snapshot / differential view whose {@code getElement()} returns the
     * given elements ({@code null} simulates a view without any element collection at all).
     */
    private static Object mockView(final String optionalGetterName, final List<IElementDefinitionAccessor> elements) {
        final Class<?> viewClass = resolveViewModelType(optionalGetterName);
        return mock(viewClass, invocation -> {
            switch(invocation.getMethod().getName()) {
                case "getElement":
                    return elements == null ? null : ImmutableList.copyOf(elements);
                case "toString":
                    return "Mock<" + invocation.getMethod().getDeclaringClass().getSimpleName() + ">";
                default:
                    return Answers.RETURNS_DEFAULTS.answer(invocation);
            }
        });
    }

    /**
     * Stubs {@code accessor.getSnapshot()} to return a populated snapshot.
     */
    private static void givenSnapshot(final IStructureDefinitionAccessor accessor, final List<IElementDefinitionAccessor> elements) {
        lenient().doReturn(Optional.of(mockView("getSnapshot", elements))).when(accessor).getSnapshot();
    }

    /**
     * Stubs {@code accessor.getDifferential()} to return a populated differential.
     */
    private static void givenDifferential(final IStructureDefinitionAccessor accessor, final List<IElementDefinitionAccessor> elements) {
        lenient().doReturn(Optional.of(mockView("getDifferential", elements))).when(accessor).getDifferential();
    }

    private static Field cacheField() throws Exception {
        final var field = StructureDefinitionIntrospector.class.getDeclaredField("extensionTypeCache");
        field.setAccessible(true);
        return field;
    }

    @Test
    @DisplayName("A StructureDefinition that is no extension yields ExtensionType.NONE")
    void test_getExtensionType_ForNonExtensionType_ReturnsNone() throws GeneratorException {
        // given
        final var accessor = givenStructureDefinition(RESOURCE_URL, "Observation");
        // when
        final var extensionType = this.introspector.getExtensionType(accessor);
        // then
        assertThat(extensionType).isEqualTo(ExtensionType.NONE);
        verifyNoInteractions(this.accessorProvider, this.packageRegistry, this.frameworkTypeLocator);
    }

    @Test
    @DisplayName("A StructureDefinition without URL causes an IllegalArgumentException")
    void test_getExtensionType_WithoutUrl_ThrowsIllegalArgumentException() {
        // given
        final var accessor = mock(IStructureDefinitionAccessor.class);
        when(accessor.getUrl()).thenReturn(Optional.empty());
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).rootCause().isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Unable to determine URL of StructureDefinition");
    }

    @Test
    @DisplayName("A StructureDefinition without type causes an IllegalArgumentException")
    void test_getExtensionType_WithoutType_ThrowsIllegalArgumentException() {
        // given
        final var accessor = givenStructureDefinition(EXTENSION_URL, null);
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).rootCause().isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Unable to determine type of StructureDefinition");
    }

    @Test
    @DisplayName("An extension without snapshot and differential causes an IllegalArgumentException")
    void test_getExtensionType_ForExtensionWithoutSnapshotOrDifferential_ThrowsIllegalArgumentException() {
        // given
        final var accessor = givenStructureDefinition(EXTENSION_URL, "Extension");
        when(accessor.getSnapshot()).thenReturn(Optional.empty());
        when(accessor.getDifferential()).thenReturn(Optional.empty());
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).rootCause().isInstanceOf(IllegalArgumentException.class).hasMessageContaining("does not have snapshot or differential view").hasMessageContaining(EXTENSION_URL);
    }

    @Test
    @DisplayName("Failures of the underlying accessor are propagated")
    void test_getExtensionType_ForFailingAccessor_PropagatesFailure() {
        // given
        final var accessor = mock(IStructureDefinitionAccessor.class);
        when(accessor.getUrl()).thenThrow(new IllegalStateException("unable to read the url"));
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).isNotInstanceOf(GeneratorException.class).rootCause().isInstanceOf(IllegalStateException.class).hasMessageContaining("unable to read the url");
    }

    @Test
    @DisplayName("The extension type is cached per StructureDefinition")
    void test_getExtensionType_ForSameAccessor_LoadsOnlyOnce() throws GeneratorException {
        // given
        final var accessor = givenStructureDefinition(RESOURCE_URL, "Observation");
        // when
        final var first = this.introspector.getExtensionType(accessor);
        final var second = this.introspector.getExtensionType(accessor);
        // then
        assertThat(first).isEqualTo(ExtensionType.NONE);
        assertThat(second).isEqualTo(ExtensionType.NONE);
        verify(accessor, times(1)).getUrl();
        verify(accessor, times(1)).getType();
    }

    @Test
    @DisplayName("Different StructureDefinitions are cached independently")
    void test_getExtensionType_ForDifferentAccessors_LoadsEachOnce() throws GeneratorException {
        // given
        final var first = givenStructureDefinition(RESOURCE_URL, "Observation");
        final var second = givenStructureDefinition(EXTENSION_URL, "Patient");
        // when
        final var firstResult = this.introspector.getExtensionType(first);
        final var secondResult = this.introspector.getExtensionType(second);
        final var firstAgain = this.introspector.getExtensionType(first);
        // then
        assertThat(firstResult).isEqualTo(ExtensionType.NONE);
        assertThat(secondResult).isEqualTo(ExtensionType.NONE);
        assertThat(firstAgain).isEqualTo(ExtensionType.NONE);
        verify(first, times(1)).getType();
        verify(second, times(1)).getType();
    }

    /**
     * Replaces the private memoization cache of the introspector with a stub.
     */
    @SuppressWarnings("unchecked")
    private LoadingCache<IStructureDefinitionAccessor, ExtensionType> installStubbedCache() throws Exception {
        final var cache = mock(LoadingCache.class);
        cacheField().set(this.introspector, cache);
        return cache;
    }

    /**
     * Reads the private memoization cache of the introspector.
     */
    @SuppressWarnings("unchecked")
    private LoadingCache<IStructureDefinitionAccessor, ExtensionType> currentCache() throws Exception {
        return (LoadingCache<IStructureDefinitionAccessor, ExtensionType>) cacheField().get(this.introspector);
    }

    @Test
    @DisplayName("A StructureDefinition that is no extension never inspects snapshot or differential")
    void test_getExtensionType_ForNonExtensionType_DoesNotInspectViews() throws GeneratorException {
        // given
        final var accessor = givenStructureDefinition(RESOURCE_URL, "Observation");
        // when
        final var extensionType = this.introspector.getExtensionType(accessor);
        // then
        assertThat(extensionType).isEqualTo(ExtensionType.NONE);
        verify(accessor, never()).getSnapshot();
        verify(accessor, never()).getDifferential();
    }

    @Test
    @DisplayName("An Extension with a snapshot restricting Extension.extension to 0..0 is SIMPLE")
    void test_getExtensionType_ForSimpleExtensionSnapshot_ReturnsSimple() throws GeneratorException {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        givenSnapshot(accessor, simpleExtensionElements());
        // when
        final var extensionType = this.introspector.getExtensionType(accessor);
        // then
        assertThat(extensionType).isEqualTo(ExtensionType.SIMPLE);
    }

    @Test
    @DisplayName("An Extension with a snapshot restricting Extension.value[x] to 0..0 is COMPLEX")
    void test_getExtensionType_ForComplexExtensionSnapshot_ReturnsComplex() throws GeneratorException {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        givenSnapshot(accessor, complexExtensionElements());
        // when
        final var extensionType = this.introspector.getExtensionType(accessor);
        // then
        assertThat(extensionType).isEqualTo(ExtensionType.COMPLEX);
    }

    @Test
    @DisplayName("A numeric cardinality different from \"0\" counts as unrestricted (COMPLEX)")
    void test_getExtensionType_ForNumericExtensionCardinality_ReturnsComplex() throws GeneratorException {
        // given - "2" is neither "0" nor "*" but still means "unrestricted" for the mapping rule
        final var accessor = givenExtension(EXTENSION_URL);
        givenSnapshot(accessor, List.of(givenElement(ELEMENT_EXTENSION, "2"), givenElement(ELEMENT_VALUE, "0")));
        // when / then
        assertThat(this.introspector.getExtensionType(accessor)).isEqualTo(ExtensionType.COMPLEX);
    }

    @Test
    @DisplayName("Unrelated snapshot elements are filtered out and do not influence the result")
    void test_getExtensionType_ForSnapshotWithUnrelatedElements_ReturnsSimple() throws GeneratorException {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        givenSnapshot(accessor, List.of(givenElement(ELEMENT_URL, "1"), givenElement("Extension.id", "1"), givenElement(ELEMENT_EXTENSION, "0"), givenElement(ELEMENT_VALUE, "1")));
        // when / then
        assertThat(this.introspector.getExtensionType(accessor)).isEqualTo(ExtensionType.SIMPLE);
    }

    @Test
    @DisplayName("With duplicated element ids the FIRST matching element wins")
    void test_getExtensionType_ForDuplicatedElementIds_UsesFirstMatch() throws GeneratorException {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        givenSnapshot(accessor, List.of(givenElement(ELEMENT_EXTENSION, "0"), givenElement(ELEMENT_EXTENSION, "*"), givenElement(ELEMENT_VALUE, "1")));
        // when / then - the duplicate with max="*" is ignored, therefore SIMPLE
        assertThat(this.introspector.getExtensionType(accessor)).isEqualTo(ExtensionType.SIMPLE);
    }

    @Test
    @DisplayName("The snapshot view takes precedence over the differential view")
    void test_getExtensionType_ForSnapshotAndDifferential_PrefersSnapshot() throws GeneratorException {
        // given - the snapshot describes SIMPLE, the differential describes COMPLEX
        final var accessor = givenExtension(EXTENSION_URL);
        givenSnapshot(accessor, simpleExtensionElements());
        givenDifferential(accessor, complexExtensionElements());
        // when / then
        assertThat(this.introspector.getExtensionType(accessor)).isEqualTo(ExtensionType.SIMPLE);
    }

    @Test
    @DisplayName("An Extension without snapshot but with a differential is classified from the differential")
    void test_getExtensionType_ForComplexExtensionDifferential_ReturnsComplex() throws GeneratorException {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        when(accessor.getSnapshot()).thenReturn(Optional.empty());
        givenDifferential(accessor, complexExtensionElements());
        // when / then
        assertThat(this.introspector.getExtensionType(accessor)).isEqualTo(ExtensionType.COMPLEX);
    }

    @Test
    @DisplayName("A simple extension is recognized from the differential view")
    void test_getExtensionType_ForSimpleExtensionDifferential_ReturnsSimple() throws GeneratorException {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        when(accessor.getSnapshot()).thenReturn(Optional.empty());
        givenDifferential(accessor, simpleExtensionElements());
        // when / then
        assertThat(this.introspector.getExtensionType(accessor)).isEqualTo(ExtensionType.SIMPLE);
    }

    @Test
    @DisplayName("Missing extension/value elements in the differential fall back to the defaults '*' and '1'")
    void test_getExtensionType_ForDifferentialWithoutInterestingElements_UsesDefaults() throws GeneratorException {
        // given - only an unrelated element is declared
        final var accessor = givenExtension(EXTENSION_URL);
        when(accessor.getSnapshot()).thenReturn(Optional.empty());
        givenDifferential(accessor, List.of(givenElement(ELEMENT_URL, "1")));
        // when / then - defaults maxExtensions="*" and maxValues="1" yield SIMPLE
        assertThat(this.introspector.getExtensionType(accessor)).isEqualTo(ExtensionType.SIMPLE);
    }

    @Test
    @DisplayName("Elements without cardinality in the differential fall back to the defaults")
    void test_getExtensionType_ForDifferentialElementsWithoutMax_UsesDefaults() throws GeneratorException {
        // given - both interesting elements exist but carry no max cardinality
        final var accessor = givenExtension(EXTENSION_URL);
        when(accessor.getSnapshot()).thenReturn(Optional.empty());
        givenDifferential(accessor, List.of(givenElement(ELEMENT_EXTENSION, null), givenElement(ELEMENT_VALUE, null)));
        // when / then
        assertThat(this.introspector.getExtensionType(accessor)).isEqualTo(ExtensionType.SIMPLE);
    }

    @Test
    @DisplayName("Only Extension.value[x] (max=0) in the differential yields COMPLEX")
    void test_getExtensionType_ForDifferentialWithValueElementOnly_ReturnsComplex() throws GeneratorException {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        when(accessor.getSnapshot()).thenReturn(Optional.empty());
        givenDifferential(accessor, List.of(givenElement(ELEMENT_VALUE, "0")));
        // when / then - maxExtensions falls back to "*"
        assertThat(this.introspector.getExtensionType(accessor)).isEqualTo(ExtensionType.COMPLEX);
    }

    @Test
    @DisplayName("Only Extension.extension (max=0) in the differential yields SIMPLE")
    void test_getExtensionType_ForDifferentialWithExtensionElementOnly_ReturnsSimple() throws GeneratorException {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        when(accessor.getSnapshot()).thenReturn(Optional.empty());
        givenDifferential(accessor, List.of(givenElement(ELEMENT_EXTENSION, "0")));
        // when / then - maxValues falls back to "1"
        assertThat(this.introspector.getExtensionType(accessor)).isEqualTo(ExtensionType.SIMPLE);
    }

    @Test
    @DisplayName("Invalid constellations reached through the differential are rejected as well")
    @CsvSource(delimiter = '|', value = { "'*' | '*' | UNABLE", "'0' | '0' | UNABLE" })
    void test_getExtensionType_ForInvalidDifferentialConstellation_ThrowsIllegalState(final String maxExtensions, final String maxValues, final String expected) {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        when(accessor.getSnapshot()).thenReturn(Optional.empty());
        givenDifferential(accessor, List.of(givenElement(ELEMENT_EXTENSION, maxExtensions), givenElement(ELEMENT_VALUE, maxValues)));
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).rootCause().isInstanceOf(IllegalStateException.class).hasMessageContaining("Unable to determine whether extension " + EXTENSION_URL + " is simple or complex");
        assertThat(expected).isEqualTo("UNABLE");
    }

    @ParameterizedTest(name = "maxExtensions=\"{0}\", maxValues=\"{1}\" => {2}")
    @CsvSource(delimiter = '|', value = { "'0..0' | '1' | UNABLE", "'0' | '0..0' | SIMPLE", "'0' | '' | SIMPLE", "'0' | ' 0' | SIMPLE" })
    @DisplayName("Cardinality tokens are compared as raw strings (never parsed as ranges)")
    void test_getExtensionType_ForMalformedCardinalityTokens(final String maxExtensions, final String maxValues, final String expected) throws GeneratorException {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        givenSnapshot(accessor, List.of(givenElement(ELEMENT_EXTENSION, maxExtensions), givenElement(ELEMENT_VALUE, maxValues)));
        // when / then
        if ("UNABLE".equals(expected)) {
            assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).rootCause().isInstanceOf(IllegalStateException.class).hasMessageContaining("Unable to determine whether extension " + EXTENSION_URL + " is simple or complex");
        } else {
            // "0..0" and " 0" are NOT equal to "0" and therefore count as "unrestricted"
            assertThat(this.introspector.getExtensionType(accessor)).isEqualTo(ExtensionType.valueOf(expected));
        }
    }

    @ParameterizedTest(name = "maxExtensions={0}, maxValues={1}")
    @CsvSource({ "'0', '0'", "'1', '1'", "'*', '*'" })
    @DisplayName("Constellations that are neither simple nor complex raise an IllegalStateException")
    void test_getExtensionType_ForUnsupportedConstellation_ThrowsIllegalState(final String maxExtensions, final String maxValues) {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        givenSnapshot(accessor, List.of(givenElement(ELEMENT_EXTENSION, maxExtensions), givenElement(ELEMENT_VALUE, maxValues)));
        // when / then - unchecked loader failures escape the cache lookup unwrapped by the focal method
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).isNotInstanceOf(GeneratorException.class).rootCause().isInstanceOf(IllegalStateException.class).hasMessageContaining("Unable to determine whether extension " + EXTENSION_URL + " is simple or complex");
    }

    @Test
    @DisplayName("The URL is validated before the Extension branch is evaluated")
    void test_getExtensionType_ForNonExtensionWithoutUrl_StillValidatesUrl() {
        // given - a non Extension resource without URL would yield NONE ...
        final var accessor = mock(IStructureDefinitionAccessor.class);
        when(accessor.getUrl()).thenReturn(Optional.empty());
        lenient().when(accessor.getType()).thenReturn(Optional.of("Patient"));
        // when / then ... but the URL guard fires first
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).rootCause().isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Unable to determine URL of StructureDefinition");
    }

    @Test
    @DisplayName("The URL error wins over a missing type")
    void test_getExtensionType_ForMissingUrlAndType_ReportsUrlProblem() {
        // given
        final var accessor = mock(IStructureDefinitionAccessor.class);
        when(accessor.getUrl()).thenReturn(Optional.empty());
        lenient().when(accessor.getType()).thenReturn(Optional.empty());
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).rootCause().isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Unable to determine URL of StructureDefinition");
    }

    @Test
    @DisplayName("An extension with an empty snapshot raises an IllegalStateException")
    void test_getExtensionType_ForEmptySnapshot_ThrowsIllegalState() {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        givenSnapshot(accessor, List.of());
        lenient().when(accessor.getDifferential()).thenReturn(Optional.empty());
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).rootCause().isInstanceOf(IllegalStateException.class).hasMessageContaining("has empty snapshot").hasMessageContaining(EXTENSION_URL);
    }

    @Test
    @DisplayName("An extension with an empty differential raises an IllegalStateException")
    void test_getExtensionType_ForEmptyDifferential_ThrowsIllegalState() {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        when(accessor.getSnapshot()).thenReturn(Optional.empty());
        givenDifferential(accessor, List.of());
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).rootCause().isInstanceOf(IllegalStateException.class).hasMessageContaining("has empty differential").hasMessageContaining(EXTENSION_URL);
    }

    @Test
    @DisplayName("A snapshot without Extension.extension is rejected")
    void test_getExtensionType_ForSnapshotWithoutExtensionElement_ThrowsIllegalArgument() {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        givenSnapshot(accessor, List.of(givenElement(ELEMENT_VALUE, "1")));
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).rootCause().isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Extension.extension is missing in StructureDefinition " + EXTENSION_URL);
    }

    @Test
    @DisplayName("A snapshot without Extension.value[x] is rejected")
    void test_getExtensionType_ForSnapshotWithoutValueElement_ThrowsIllegalArgument() {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        givenSnapshot(accessor, List.of(givenElement(ELEMENT_EXTENSION, "0")));
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).rootCause().isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Extension.value[x] is missing in StructureDefinition " + EXTENSION_URL);
    }

    @Test
    @DisplayName("A mandatory cardinality in the snapshot must be present")
    void test_getExtensionType_ForSnapshotElementWithoutMax_ThrowsNoSuchElement() {
        // given - "In StructureDefinition.snapshot: min and max are always required"
        final var accessor = givenExtension(EXTENSION_URL);
        givenSnapshot(accessor, List.of(givenElement(ELEMENT_EXTENSION, null), givenElement(ELEMENT_VALUE, "1")));
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).rootCause().isInstanceOf(NoSuchElementException.class);
    }

    @Test
    @DisplayName("A snapshot element without id aborts the introspection")
    void test_getExtensionType_ForSnapshotElementWithoutId_ThrowsNoSuchElement() {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        givenSnapshot(accessor, List.of(givenElement(null, "1"), givenElement(ELEMENT_EXTENSION, "0"), givenElement(ELEMENT_VALUE, "1")));
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).rootCause().isInstanceOf(NoSuchElementException.class);
    }

    @Test
    @DisplayName("A differential element without id aborts the introspection")
    void test_getExtensionType_ForDifferentialElementWithoutId_ThrowsNoSuchElement() {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        when(accessor.getSnapshot()).thenReturn(Optional.empty());
        givenDifferential(accessor, List.of(givenElement(null, "1"), givenElement(ELEMENT_EXTENSION, "*"), givenElement(ELEMENT_VALUE, "0")));
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).rootCause().isInstanceOf(NoSuchElementException.class);
    }

    @Test
    @DisplayName("A null entry inside the snapshot element list aborts the introspection")
    void test_getExtensionType_ForNullSnapshotEntry_ThrowsNullPointer() {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        givenSnapshot(accessor, Arrays.asList(null, givenElement(ELEMENT_EXTENSION, "0"), givenElement(ELEMENT_VALUE, "1")));
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).rootCause().isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("A null entry inside the differential element list aborts the introspection")
    void test_getExtensionType_ForNullDifferentialEntry_ThrowsNullPointer() {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        when(accessor.getSnapshot()).thenReturn(Optional.empty());
        givenDifferential(accessor, Arrays.asList(null, givenElement(ELEMENT_EXTENSION, "0"), givenElement(ELEMENT_VALUE, "1")));
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).rootCause().isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("A snapshot exposing a null element collection raises a NullPointerException")
    void test_getExtensionType_ForNullSnapshotElementCollection_ThrowsNullPointer() {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        givenSnapshot(accessor, null);
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).rootCause().isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("A differential exposing a null element collection raises a NullPointerException")
    void test_getExtensionType_ForNullDifferentialElementCollection_ThrowsNullPointer() {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        when(accessor.getSnapshot()).thenReturn(Optional.empty());
        givenDifferential(accessor, null);
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).rootCause().isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("A RuntimeException of getUrl() is not translated into a GeneratorException")
    void test_getExtensionType_ForRuntimeExceptionOfUrl_NotTranslated() {
        // given
        final var accessor = mock(IStructureDefinitionAccessor.class);
        when(accessor.getUrl()).thenThrow(new RuntimeException("url lookup failed"));
        lenient().when(accessor.getType()).thenReturn(Optional.of("Extension"));
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).isNotInstanceOf(GeneratorException.class).rootCause().isInstanceOf(RuntimeException.class).hasMessageContaining("url lookup failed");
        verify(accessor, never()).getSnapshot();
        verify(accessor, never()).getDifferential();
    }

    @Test
    @DisplayName("A failure of getType() is propagated unwrapped by the focal method")
    void test_getExtensionType_ForFailureOfType_NotTranslated() {
        // given
        final var accessor = mock(IStructureDefinitionAccessor.class);
        when(accessor.getUrl()).thenReturn(Optional.of(EXTENSION_URL));
        when(accessor.getType()).thenThrow(new IllegalStateException("cannot resolve type"));
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).isNotInstanceOf(GeneratorException.class).rootCause().isInstanceOf(IllegalStateException.class).hasMessageContaining("cannot resolve type");
    }

    @Test
    @DisplayName("A failure of getSnapshot() is propagated unwrapped by the focal method")
    void test_getExtensionType_ForFailureOfSnapshot_NotTranslated() {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        when(accessor.getSnapshot()).thenThrow(new UnsupportedOperationException("snapshot not available"));
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).isNotInstanceOf(GeneratorException.class).rootCause().isInstanceOf(UnsupportedOperationException.class).hasMessageContaining("snapshot not available");
    }

    @Test
    @DisplayName("A failure of getDifferential() is propagated unwrapped by the focal method")
    void test_getExtensionType_ForFailureOfDifferential_NotTranslated() {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        when(accessor.getSnapshot()).thenReturn(Optional.empty());
        when(accessor.getDifferential()).thenThrow(new RuntimeException("differential broken"));
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).isNotInstanceOf(GeneratorException.class).rootCause().isInstanceOf(RuntimeException.class).hasMessageContaining("differential broken");
    }

    @Test
    @DisplayName("An Error raised inside the loader bypasses the ExecutionException handling")
    void test_getExtensionType_ForErrorInsideLoader_BypassesTranslation() {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        when(accessor.getSnapshot()).thenThrow(new AssertionError("invariant violated"));
        // when / then - Errors are either rethrown as-is or wrapped, but never turned into a
        // GeneratorException
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).isNotInstanceOf(GeneratorException.class).satisfiesAnyOf(thrown -> assertThat(thrown).isInstanceOf(AssertionError.class), thrown -> assertThat(thrown).hasRootCauseInstanceOf(AssertionError.class));
    }

    @Test
    @DisplayName("A URL disappearing between the guards and the snapshot helper is not tolerated")
    void test_getExtensionType_ForUrlDisappearingBetweenCalls_ThrowsNoSuchElement() {
        // given - the loader resolves the URL, the helper resolves it a second time
        final var accessor = mock(IStructureDefinitionAccessor.class);
        lenient().when(accessor.getUrl()).thenReturn(Optional.of(EXTENSION_URL), Optional.empty());
        when(accessor.getType()).thenReturn(Optional.of("Extension"));
        givenSnapshot(accessor, simpleExtensionElements());
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).rootCause().isInstanceOf(NoSuchElementException.class);
    }

    @Test
    @DisplayName("A snapshot disappearing between the presence check and the helper is not tolerated")
    void test_getExtensionType_ForSnapshotDisappearingBetweenCalls_ThrowsNoSuchElement() {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        final var snapshot = mockView("getSnapshot", simpleExtensionElements());
        lenient().doReturn(Optional.of(snapshot), Optional.empty()).when(accessor).getSnapshot();
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).rootCause().isInstanceOf(NoSuchElementException.class);
    }

    @Test
    @DisplayName("A differential disappearing between the presence check and the helper is not tolerated")
    void test_getExtensionType_ForDifferentialDisappearingBetweenCalls_ThrowsNoSuchElement() {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        final var differential = mockView("getDifferential", simpleExtensionElements());
        when(accessor.getSnapshot()).thenReturn(Optional.empty());
        lenient().doReturn(Optional.of(differential), Optional.empty()).when(accessor).getDifferential();
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).rootCause().isInstanceOf(NoSuchElementException.class);
    }

    @Test
    @DisplayName("Passing a null accessor fails fast at the cache lookup")
    void test_getExtensionType_ForNullAccessor_ThrowsNullPointer() {
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(null)).isInstanceOf(NullPointerException.class).isNotInstanceOf(GeneratorException.class);
        verifyNoInteractions(this.accessorProvider, this.packageRegistry, this.frameworkTypeLocator);
    }

    @Test
    @DisplayName("The type comparison is case sensitive: 'extension' is not an Extension")
    void test_getExtensionType_ForLowerCaseType_ReturnsNone() throws GeneratorException {
        // given
        final var accessor = givenStructureDefinition(EXTENSION_URL, "extension");
        // when / then
        assertThat(this.introspector.getExtensionType(accessor)).isEqualTo(ExtensionType.NONE);
        verify(accessor, never()).getSnapshot();
        verify(accessor, never()).getDifferential();
    }

    @Test
    @DisplayName("An empty but present type yields ExtensionType.NONE")
    void test_getExtensionType_ForEmptyType_ReturnsNone() throws GeneratorException {
        // given
        final var accessor = givenStructureDefinition(EXTENSION_URL, "");
        // when / then
        assertThat(this.introspector.getExtensionType(accessor)).isEqualTo(ExtensionType.NONE);
    }

    @Test
    @DisplayName("A cached result survives changes of the accessor state")
    void test_getExtensionType_ForMutatedAccessor_ServesCachedResult() throws GeneratorException {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        givenSnapshot(accessor, simpleExtensionElements());
        assertThat(this.introspector.getExtensionType(accessor)).isEqualTo(ExtensionType.SIMPLE);
        // when - the accessor now claims to be something else ...
        lenient().when(accessor.getType()).thenReturn(Optional.of("Observation"));
        final var second = this.introspector.getExtensionType(accessor);
        // then ... but the memoized result is served
        assertThat(second).isEqualTo(ExtensionType.SIMPLE);
        verify(accessor, times(1)).getType();
    }

    @Test
    @DisplayName("Cache invalidation forces a reload")
    void test_getExtensionType_ForInvalidatedCache_Reloads() throws Exception {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        givenSnapshot(accessor, simpleExtensionElements());
        assertThat(this.introspector.getExtensionType(accessor)).isEqualTo(ExtensionType.SIMPLE);
        // when - the entry is removed from the private cache
        this.currentCache().invalidate(accessor);
        final var second = this.introspector.getExtensionType(accessor);
        // then
        assertThat(second).isEqualTo(ExtensionType.SIMPLE);
        verify(accessor, times(2)).getType();
    }

    @Test
    @DisplayName("Concurrent callers share a single loader execution")
    void test_getExtensionType_ForConcurrentCallers_LoadsOnce() throws Exception {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        givenSnapshot(accessor, simpleExtensionElements());
        final var executor = Executors.newFixedThreadPool(CONCURRENT_CALLERS);
        try {
            final var startSignal = new java.util.concurrent.CountDownLatch(1);
            final var futures = new ArrayList<Future<ExtensionType>>();
            for (int i = 0; i < CONCURRENT_CALLERS; i++) {
                futures.add(executor.submit(() -> {
                    startSignal.await();
                    return this.introspector.getExtensionType(accessor);
                }));
            }
            startSignal.countDown();
            // when / then - every caller sees the very same result ...
            for (final Future<ExtensionType> future : futures) {
                assertThat(future.get(10, TimeUnit.SECONDS)).isEqualTo(ExtensionType.SIMPLE);
            }
        } finally {
            executor.shutdownNow();
        }
        // ... and the expensive introspection happened exactly once
        verify(accessor, times(1)).getType();
    }

    @Test
    @DisplayName("The resource name is only read while building the error message")
    void test_getExtensionType_ForSuccessfulLookup_DoesNotReadName() throws GeneratorException {
        // given
        final var accessor = givenExtension(EXTENSION_URL);
        givenSnapshot(accessor, simpleExtensionElements());
        // when
        final var extensionType = this.introspector.getExtensionType(accessor);
        // then
        assertThat(extensionType).isEqualTo(ExtensionType.SIMPLE);
        verify(accessor, never()).getName();
    }

    @Test
    @DisplayName("An ExecutionException of the cache lookup is translated into a GeneratorException")
    void test_getExtensionType_ForExecutionException_ThrowsGeneratorException() throws Exception {
        // given
        final var accessor = mock(IStructureDefinitionAccessor.class);
        when(accessor.getName()).thenReturn(Optional.of("FailingExt"));
        final var loaderFailure = new RuntimeException("loader failed");
        final var executionException = new ExecutionException(loaderFailure);
        final var cache = this.installStubbedCache();
        when(cache.get(accessor)).thenThrow(executionException);
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).isInstanceOf(GeneratorException.class).hasMessage("Unable to determine extension type of StructureDefinition FailingExt").hasCause(executionException).hasRootCause(loaderFailure);
    }

    @Test
    @DisplayName("The full cause chain of the ExecutionException is preserved")
    void test_getExtensionType_ForExecutionException_PreservesCauseChain() throws Exception {
        // given
        final var accessor = mock(IStructureDefinitionAccessor.class);
        when(accessor.getName()).thenReturn(Optional.of("ChainExt"));
        final var inner = new IllegalArgumentException("no snapshot");
        final var executionException = new ExecutionException(inner);
        final var cache = this.installStubbedCache();
        when(cache.get(accessor)).thenThrow(executionException);
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).isInstanceOf(GeneratorException.class).satisfies(thrown -> {
            assertThat(thrown.getCause()).isSameAs(executionException);
            assertThat(thrown.getCause().getCause()).isSameAs(inner);
        });
    }

    @Test
    @DisplayName("Suppressed exceptions of the ExecutionException are not lost")
    void test_getExtensionType_ForExecutionExceptionWithSuppressed_PreservesSuppressed() throws Exception {
        // given
        final var accessor = mock(IStructureDefinitionAccessor.class);
        when(accessor.getName()).thenReturn(Optional.of("SuppressedExt"));
        final var executionException = new ExecutionException(new RuntimeException("loader failed"));
        final var suppressed = new IllegalStateException("suppressed");
        executionException.addSuppressed(suppressed);
        final var cache = this.installStubbedCache();
        when(cache.get(accessor)).thenThrow(executionException);
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).isInstanceOf(GeneratorException.class).satisfies(thrown -> {
            assertThat(thrown.getCause()).isSameAs(executionException);
            assertThat(thrown.getCause().getSuppressed()).containsExactly(suppressed);
        });
    }

    @Test
    @DisplayName("An already nested GeneratorException is wrapped again instead of short-circuiting")
    void test_getExtensionType_ForNestedGeneratorException_WrapsAgain() throws Exception {
        // given
        final var accessor = mock(IStructureDefinitionAccessor.class);
        when(accessor.getName()).thenReturn(Optional.of("NestedExt"));
        final var inner = new GeneratorException("inner generator failure", new IllegalStateException("root"));
        final var cache = this.installStubbedCache();
        when(cache.get(accessor)).thenThrow(new ExecutionException(inner));
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).isInstanceOf(GeneratorException.class).hasMessageContaining("NestedExt").satisfies(thrown -> {
            assertThat(thrown.getCause()).isInstanceOf(ExecutionException.class);
            assertThat(thrown.getCause().getCause()).isSameAs(inner);
        });
    }

    @Test
    @DisplayName("The error message interpolates the resource name verbatim")
    void test_getExtensionType_ForSpecialCharactersInName_InterpolatesMessage() throws Exception {
        // given
        final var accessor = mock(IStructureDefinitionAccessor.class);
        final var name = "Name With Spaces & Ümlaut";
        when(accessor.getName()).thenReturn(Optional.of(name));
        final var executionException = new ExecutionException(new RuntimeException("loader failed"));
        final var cache = this.installStubbedCache();
        when(cache.get(accessor)).thenThrow(executionException);
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).isInstanceOf(GeneratorException.class).hasMessage("Unable to determine extension type of StructureDefinition " + name).hasCause(executionException);
    }

    @Test
    @DisplayName("The resource name is read exactly once on the error path")
    void test_getExtensionType_OnErrorPath_ReadsNameExactlyOnce() throws Exception {
        // given
        final var accessor = mock(IStructureDefinitionAccessor.class);
        when(accessor.getName()).thenReturn(Optional.of("CountedExt"));
        final var cache = this.installStubbedCache();
        when(cache.get(accessor)).thenThrow(new ExecutionException(new RuntimeException("loader failed")));
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).isInstanceOf(GeneratorException.class).hasMessageContaining("CountedExt");
        verify(accessor, times(1)).getName();
    }

    @Test
    @DisplayName("A failing getName() becomes the originating failure")
    void test_getExtensionType_ForThrowingGetName_PropagatesItsFailure() throws Exception {
        // given
        final var accessor = mock(IStructureDefinitionAccessor.class);
        when(accessor.getName()).thenThrow(new RuntimeException("name unavailable"));
        final var cache = this.installStubbedCache();
        when(cache.get(accessor)).thenThrow(new ExecutionException(new RuntimeException("loader failed")));
        // when / then - no GeneratorException can be built at all
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).isInstanceOf(RuntimeException.class).hasMessage("name unavailable");
    }

    @Test
    @DisplayName("Failures are not cached: every call retries the lookup")
    void test_getExtensionType_ForRepeatedFailures_RetriesLookup() throws Exception {
        // given
        final var accessor = mock(IStructureDefinitionAccessor.class);
        when(accessor.getName()).thenReturn(Optional.of("FailingExt"));
        final var cache = this.installStubbedCache();
        when(cache.get(accessor)).thenThrow(new ExecutionException(new IllegalStateException("boom")));
        // when / then
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).isInstanceOf(GeneratorException.class).hasMessageContaining("FailingExt");
        assertThatThrownBy(() -> this.introspector.getExtensionType(accessor)).isInstanceOf(GeneratorException.class).hasMessageContaining("FailingExt");
        verify(cache, times(2)).get(accessor);
    }
}
