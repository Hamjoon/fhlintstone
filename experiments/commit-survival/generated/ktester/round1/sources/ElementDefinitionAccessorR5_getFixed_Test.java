package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r5.model.DataType;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR5_getFixed_Test{

    /** Shared collaborators, created once and reset after every single test. */
    private static IAccessorCache cache;
    private static ElementDefinition elementDefinition;

    /** The object under test, freshly built for every single test. */
    private ElementDefinitionAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        cache = mock(IAccessorCache.class);
        elementDefinition = mock(ElementDefinition.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        accessor = new ElementDefinitionAccessorR5(cache, elementDefinition);
    }

    @AfterEach
    void teardownAfterEach() {
        reset(cache, elementDefinition);
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
        elementDefinition = null;
    }

    @Test
    @DisplayName("getFixed() is empty if the wrapped element definition carries no fixed value")
    void test_GetFixed_WithoutValue() {
        // given
        when(elementDefinition.hasFixed()).thenReturn(false);

        // when
        final Optional<ITypeAccessor> result = accessor.getFixed();

        // then
        assertThat(result).isEmpty();
        verify(cache, never()).getAccessor(any(), eq(ITypeAccessor.class));
    }

    @Test
    @DisplayName("getFixed() delivers the cached accessor of the fixed value")
    void test_GetFixed_WithValue() {
        // given
        final DataType fixedValue = mock(DataType.class);
        final ITypeAccessor wrappedValue = mock(ITypeAccessor.class);
        when(elementDefinition.hasFixed()).thenReturn(true);
        doReturn(fixedValue).when(elementDefinition).getFixed();
        when(cache.getAccessor(fixedValue, ITypeAccessor.class)).thenReturn(wrappedValue);

        // when
        final Optional<ITypeAccessor> result = accessor.getFixed();

        // then
        assertThat(result).contains(wrappedValue);
        verify(cache).getAccessor(fixedValue, ITypeAccessor.class);
    }

    @Test
    @DisplayName("getFixed() is stable and keeps delivering the very same accessor")
    void test_GetFixed_IsConsistentAcrossInvocations() {
        // given
        final DataType fixedValue = mock(DataType.class);
        final ITypeAccessor wrappedValue = mock(ITypeAccessor.class);
        when(elementDefinition.hasFixed()).thenReturn(true);
        doReturn(fixedValue).when(elementDefinition).getFixed();
        when(cache.getAccessor(fixedValue, ITypeAccessor.class)).thenReturn(wrappedValue);

        // when
        final Optional<ITypeAccessor> first = accessor.getFixed();
        final Optional<ITypeAccessor> second = accessor.getFixed();

        // then
        assertThat(first).isEqualTo(second);
        assertThat(second).contains(wrappedValue);
    }
}