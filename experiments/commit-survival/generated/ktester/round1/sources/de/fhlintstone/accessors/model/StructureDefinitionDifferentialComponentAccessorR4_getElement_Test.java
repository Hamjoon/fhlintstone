package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionDifferentialComponentAccessorR4_getElement_Test {

    /**
     * Dependency of the target class: access to the accessor cache / factory.
     */
    @Mock
    private IAccessorCache cache;

    /**
     * The wrapped FHIR R4 model object handed over to the target class.
     */
    @Mock
    private StructureDefinitionDifferentialComponent wrappedComponent;

    /**
     * The object under test.
     */
    private StructureDefinitionDifferentialComponentAccessorR4 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: the accessor under test, wired with its mocked dependencies
        this.accessor = new StructureDefinitionDifferentialComponentAccessorR4(cache, wrappedComponent);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the object under test so that no state leaks between tests
        this.accessor = null;
    }

    @Test
    void test_GetElement_NoList() {
        // GIVEN a wrapped component without any elements
        when(wrappedComponent.hasElement()).thenReturn(false);
        // WHEN
        final var result = accessor.getElement();
        // THEN an empty (immutable) list is returned
        assertThat(result).isEmpty();
        // AND the cache is never queried, because there is nothing to map
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetElement_EmptyList() {
        // GIVEN a wrapped component reporting elements, but with an empty element list
        when(wrappedComponent.hasElement()).thenReturn(true);
        when(wrappedComponent.getElement()).thenReturn(List.of());
        // WHEN
        final var result = accessor.getElement();
        // THEN an empty (immutable) list is returned
        assertThat(result).isEmpty();
        // AND no accessor is requested from the cache
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetElement_ListWithContent() {
        // GIVEN a wrapped component with a non-empty element list
        final var value1 = mock(ElementDefinition.class);
        final var value2 = mock(ElementDefinition.class);
        final var value3 = mock(ElementDefinition.class);
        when(wrappedComponent.hasElement()).thenReturn(true);
        when(wrappedComponent.getElement()).thenReturn(List.of(value1, value2, value3));
        // GIVEN the accessors that the cache delivers for the wrapped elements
        final var wrappedValue1 = mock(IElementDefinitionAccessor.class);
        final var wrappedValue2 = mock(IElementDefinitionAccessor.class);
        final var wrappedValue3 = mock(IElementDefinitionAccessor.class);
        when(cache.getAccessor(value1, IElementDefinitionAccessor.class)).thenReturn(wrappedValue1);
        when(cache.getAccessor(value2, IElementDefinitionAccessor.class)).thenReturn(wrappedValue2);
        when(cache.getAccessor(value3, IElementDefinitionAccessor.class)).thenReturn(wrappedValue3);
        // WHEN
        final var result = accessor.getElement();
        // THEN every element is mapped to its accessor in the original order
        assertThat(result).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
    }

    /**
     * Scenario: the wrapped component contains a single element. The accessor must delegate the
     * element to the cache and return the corresponding accessor.
     */
    @Test
    void test_GetElement_SingleElement() {
        // GIVEN a wrapped component with exactly one element
        final var value = mock(ElementDefinition.class);
        when(wrappedComponent.hasElement()).thenReturn(true);
        when(wrappedComponent.getElement()).thenReturn(List.of(value));
        // GIVEN the accessor that the cache delivers for the wrapped element
        final var wrappedValue = mock(IElementDefinitionAccessor.class);
        when(cache.getAccessor(value, IElementDefinitionAccessor.class)).thenReturn(wrappedValue);
        // WHEN
        final var result = accessor.getElement();
        // THEN the single element is mapped to its accessor
        assertThat(result).containsExactly(wrappedValue);
        // AND the cache has been asked exactly once for this element
        verify(cache).getAccessor(value, IElementDefinitionAccessor.class);
    }

    /**
     * Scenario: the returned collection must be an immutable {@code com.google.common.collect.ImmutableList},
     * i.e. any modification attempt has to be rejected.
     */
    @Test
    void test_GetElement_ResultIsImmutable() {
        // GIVEN a wrapped component with a single element and its corresponding accessor
        final var value = mock(ElementDefinition.class);
        when(wrappedComponent.hasElement()).thenReturn(true);
        when(wrappedComponent.getElement()).thenReturn(List.of(value));
        final var wrappedValue = mock(IElementDefinitionAccessor.class);
        when(cache.getAccessor(value, IElementDefinitionAccessor.class)).thenReturn(wrappedValue);
        // WHEN the accessor list is requested
        final var result = accessor.getElement();
        // THEN the result must not be modifiable
        assertThatThrownBy(() -> result.add(mock(IElementDefinitionAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
    }
}
