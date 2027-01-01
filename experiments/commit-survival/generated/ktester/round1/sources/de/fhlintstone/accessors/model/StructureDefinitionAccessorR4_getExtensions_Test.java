package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import java.util.ArrayList;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR4_getExtensions_Test {

    /**
     * Wrapped (mocked) FHIR resource.
     */
    @Mock
    private StructureDefinition wrapped;

    /**
     * Dependency: accessor cache / factory.
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Test subject.
     */
    private StructureDefinitionAccessorR4 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // given: the accessor under test, built from the mocked dependencies
        accessor = new StructureDefinitionAccessorR4(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        // release references so that no fixture leaks into the next test
        accessor = null;
        wrapped = null;
        cache = null;
    }

    @Test
    @DisplayName("getExtensions() returns an empty list if the wrapped resource has no extensions")
    void test_GetExtensions_NoExtensions() {
        // given
        when(wrapped.getExtension()).thenReturn(Collections.emptyList());
        // when
        final ImmutableList<IExtensionAccessor> result = accessor.getExtensions();
        // then
        assertThat(result).isNotNull().isEmpty();
        verify(wrapped).getExtension();
        verifyNoMoreInteractions(wrapped);
        // no component exists => the cache must never be consulted
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getExtensions() returns exactly one accessor for a single extension")
    void test_GetExtensions_SingleExtension() {
        // given
        final Extension extension = mock(Extension.class);
        final IExtensionAccessor expected = mock(IExtensionAccessor.class);
        when(wrapped.getExtension()).thenReturn(List.of(extension));
        when(cache.getAccessor(extension, IExtensionAccessor.class)).thenReturn(expected);
        // when
        final ImmutableList<IExtensionAccessor> result = accessor.getExtensions();
        // then
        assertThat(result).containsExactly(expected);
        verify(cache, times(1)).getAccessor(extension, IExtensionAccessor.class);
        verify(cache, never()).getAccessor(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(Class.class));
    }

    @Test
    @DisplayName("getExtensions() keeps the order of the wrapped extensions")
    void test_GetExtensions_MultipleExtensionsInOriginalOrder() {
        // given
        final Extension extension1 = mock(Extension.class);
        final Extension extension2 = mock(Extension.class);
        final Extension extension3 = mock(Extension.class);
        final IExtensionAccessor accessor1 = mock(IExtensionAccessor.class);
        final IExtensionAccessor accessor2 = mock(IExtensionAccessor.class);
        final IExtensionAccessor accessor3 = mock(IExtensionAccessor.class);
        when(wrapped.getExtension()).thenReturn(List.of(extension1, extension2, extension3));
        when(cache.getAccessor(extension1, IExtensionAccessor.class)).thenReturn(accessor1);
        when(cache.getAccessor(extension2, IExtensionAccessor.class)).thenReturn(accessor2);
        when(cache.getAccessor(extension3, IExtensionAccessor.class)).thenReturn(accessor3);
        // when
        final ImmutableList<IExtensionAccessor> result = accessor.getExtensions();
        // then
        assertThat(result).containsExactly(accessor1, accessor2, accessor3);
        assertThat(result).hasSize(3);
        verify(cache).getAccessor(extension1, IExtensionAccessor.class);
        verify(cache).getAccessor(extension2, IExtensionAccessor.class);
        verify(cache).getAccessor(extension3, IExtensionAccessor.class);
        verifyNoMoreInteractions(cache);
    }

    @Test
    @DisplayName("getExtensions() delegates every extension component to the accessor cache")
    void test_GetExtensions_DelegatesEveryComponentToCache() {
        // given
        final Extension extension1 = mock(Extension.class);
        final Extension extension2 = mock(Extension.class);
        when(wrapped.getExtension()).thenReturn(List.of(extension1, extension2));
        when(cache.getAccessor(extension1, IExtensionAccessor.class)).thenReturn(mock(IExtensionAccessor.class));
        when(cache.getAccessor(extension2, IExtensionAccessor.class)).thenReturn(mock(IExtensionAccessor.class));
        // when
        accessor.getExtensions();
        // then: exactly one cache lookup per component, always requesting IExtensionAccessor
        verify(cache, times(2)).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
        verify(cache).getAccessor(eq(extension1), eq(IExtensionAccessor.class));
        verify(cache).getAccessor(eq(extension2), eq(IExtensionAccessor.class));
        verifyNoMoreInteractions(cache);
    }

    @Test
    @DisplayName("getExtensions() preserves duplicate entries")
    void test_GetExtensions_DuplicateEntries() {
        // given
        final Extension extension = mock(Extension.class);
        final IExtensionAccessor first = mock(IExtensionAccessor.class);
        final IExtensionAccessor second = mock(IExtensionAccessor.class);
        when(wrapped.getExtension()).thenReturn(List.of(extension, extension));
        when(cache.getAccessor(extension, IExtensionAccessor.class)).thenReturn(first, second);
        // when
        final ImmutableList<IExtensionAccessor> result = accessor.getExtensions();
        // then: duplicates are neither merged nor removed
        assertThat(result).hasSize(2).containsExactly(first, second);
        verify(cache, times(2)).getAccessor(extension, IExtensionAccessor.class);
    }

    @Test
    @DisplayName("getExtensions() returns an unmodifiable list")
    void test_GetExtensions_ResultIsImmutable() {
        // given
        final Extension extension = mock(Extension.class);
        final IExtensionAccessor expected = mock(IExtensionAccessor.class);
        when(wrapped.getExtension()).thenReturn(List.of(extension));
        when(cache.getAccessor(extension, IExtensionAccessor.class)).thenReturn(expected);
        // when
        final ImmutableList<IExtensionAccessor> result = accessor.getExtensions();
        // then
        assertThat(result).isInstanceOf(ImmutableList.class);
        assertThatThrownBy(() -> result.add(mock(IExtensionAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("getExtensions() re-reads the wrapped resource on every invocation (no internal caching)")
    void test_GetExtensions_RepeatedInvocationsReadResourceAgain() {
        // given
        final Extension extension = mock(Extension.class);
        final IExtensionAccessor expected = mock(IExtensionAccessor.class);
        when(wrapped.getExtension()).thenReturn(List.of(extension));
        when(cache.getAccessor(extension, IExtensionAccessor.class)).thenReturn(expected);
        // when
        final ImmutableList<IExtensionAccessor> first = accessor.getExtensions();
        final ImmutableList<IExtensionAccessor> second = accessor.getExtensions();
        // then
        assertThat(first).isEqualTo(second);
        verify(wrapped, times(2)).getExtension();
        verify(cache, times(2)).getAccessor(extension, IExtensionAccessor.class);
    }

    @Test
    @DisplayName("getExtensions() propagates exceptions thrown by the accessor cache")
    void test_GetExtensions_PropagatesCacheException() {
        // given
        final Extension extension = mock(Extension.class);
        when(wrapped.getExtension()).thenReturn(List.of(extension));
        when(cache.getAccessor(extension, IExtensionAccessor.class)).thenThrow(new IllegalStateException("cannot create accessor"));
        // when / then
        assertThatThrownBy(() -> accessor.getExtensions()).isInstanceOf(IllegalStateException.class).hasMessage("cannot create accessor");
    }

//     @ParameterizedTest(name = "with {0} extension component(s)")
//     @ValueSource(ints = { 0, 1, 2, 3, 5, 10 })
//     @DisplayName("getExtensions() maps every component 1:1 and in order, whatever their number")
//     void test_GetExtensions_Parameterized_SizeAndMapping(final int componentCount) {
//         // given
//         final List<Extension> components = new ArrayList<>(componentCount);
//         final List<IExtensionAccessor> expectedAccessors = new ArrayList<>(componentCount);
//         for (int i = 0; i < componentCount; i++) {
//             components.add(mock(Extension.class));
//             expectedAccessors.add(mock(IExtensionAccessor.class));
//         }
//         when(wrapped.getExtension()).thenReturn(components);
//         if (componentCount > 0) {
//             // hand out the pre-created accessors in invocation order
//             final AtomicInteger cursor = new AtomicInteger(0);
//             when(cache.getAccessor(any(Extension.class), eq(IExtensionAccessor.class))).thenAnswer(invocation -> expectedAccessors.get(cursor.getAndIncrement()));
//         }
//         // when
//         final ImmutableList<IExtensionAccessor> result = accessor.getExtensions();
//         // then
//         assertThat(result).hasSize(componentCount);
//         assertThat(result).containsExactlyElementsOf(expectedAccessors);
//         verify(cache, times(componentCount)).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
//         verify(cache, never()).getAccessor(any(Extension.class), eq(String.class));
//         verifyNoMoreInteractions(cache);
//     }

    @Test
    @DisplayName("getExtensions() forwards the very same Extension components to the cache (real resource)")
    void test_GetExtensions_ForwardsRealComponentsInOrder() {
        // given: a genuine StructureDefinition instead of a mock, to make sure the real
        //        HAPI getters are used by the focal method
        final StructureDefinition realResource = new StructureDefinition();
        realResource.setUrl("http://example.org/StructureDefinition/example");
        realResource.addExtension(new Extension("http://example.org/fhir/StructureDefinition/first"));
        realResource.addExtension(new Extension("http://example.org/fhir/StructureDefinition/second"));
        final StructureDefinitionAccessorR4 subject = new StructureDefinitionAccessorR4(cache, realResource);
        when(cache.getAccessor(any(Extension.class), eq(IExtensionAccessor.class))).thenAnswer(invocation -> mock(IExtensionAccessor.class));
        // when
        final ImmutableList<IExtensionAccessor> result = subject.getExtensions();
        // then
        assertThat(result).hasSize(2);
        final ArgumentCaptor<Extension> captor = ArgumentCaptor.forClass(Extension.class);
        verify(cache, times(2)).getAccessor(captor.capture(), eq(IExtensionAccessor.class));
        assertThat(captor.getAllValues()).extracting(Extension::getUrl).containsExactly("http://example.org/fhir/StructureDefinition/first", "http://example.org/fhir/StructureDefinition/second");
    }
}