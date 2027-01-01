package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
import org.hl7.fhir.r5.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r5.model.ValueSet.ValueSetComposeComponent;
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
import static org.mockito.Mockito.doReturn;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ValueSetComposeComponentAccessorR5_getInclude_Test {

    /**
     * Cache which is created once for the whole test class (shared, stateless mock).
     */
    private static IAccessorCache sharedCache;

    /**
     * The wrapped FHIR element (dependency of the class under test).
     */
    @Mock
    private ValueSetComposeComponent wrappedComposeComponent;

    /**
     * The accessor cache / factory used by the class under test.
     */
    @Mock
    private IAccessorCache accessorCache;

    /**
     * The class under test.
     */
    private ValueSetComposeComponentAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // A cache is the only "external resource" the class under test needs.
        sharedCache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        accessor = new ValueSetComposeComponentAccessorR5(accessorCache, wrappedComposeComponent);
        assertNotNull(accessor, "the accessor under test must be created");
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedCache = null;
    }

    /**
     * Applies one of the supported list mutations to the given target list.
     */
    private static void applyMutation(String mutation, List<IConceptSetComponentAccessor> target, IConceptSetComponentAccessor element) {
        switch(mutation) {
            case "add":
                target.add(element);
                break;
            case "set":
                target.set(0, element);
                break;
            case "remove":
                target.remove(0);
                break;
            case "clear":
                target.clear();
                break;
            case "addAll":
                target.addAll(List.of(element));
                break;
            default:
                throw new IllegalArgumentException("unsupported mutation: " + mutation);
        }
    }

    /**
     * Builds an accessor whose private final {@code composeComponent} field is {@code null}.
     * First a plain construction with {@code null} is attempted; if the constructor refuses it,
     * reflection is used to clear the field afterwards.
     */
    private ValueSetComposeComponentAccessorR5 createAccessorWithoutComposeComponent() {
        try {
            return new ValueSetComposeComponentAccessorR5(accessorCache, null);
        } catch (RuntimeException constructorRejectsNull) {
            try {
                final ValueSetComposeComponentAccessorR5 instance = new ValueSetComposeComponentAccessorR5(accessorCache, wrappedComposeComponent);
                final Field composeComponentField = ValueSetComposeComponentAccessorR5.class.getDeclaredField("composeComponent");
                composeComponentField.setAccessible(true);
                composeComponentField.set(instance, null);
                return instance;
            } catch (ReflectiveOperationException reflectiveFailure) {
                throw new IllegalStateException("unable to create an accessor without a compose component", reflectiveFailure);
            }
        }
    }

    @Test
    @DisplayName("getInclude() returns an empty list when the wrapped component has no include")
    void testGetInclude_NoInclude() {
        // given
        when(wrappedComposeComponent.getInclude()).thenReturn(List.of());
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then
        assertThat(result).isEmpty();
        verifyNoInteractions(accessorCache);
    }

    @Test
    @DisplayName("getInclude() returns an empty list when the wrapped component reports no include")
    void testGetInclude_EmptyList() {
        // given
        when(wrappedComposeComponent.hasInclude()).thenReturn(false);
        when(wrappedComposeComponent.getInclude()).thenReturn(List.of());
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then
        assertThat(result).isNotNull().isEmpty();
        verifyNoInteractions(accessorCache);
    }

    @Test
    @DisplayName("getInclude() returns an empty list if the wrapped component provides no list at all")
    void testGetInclude_NullSafeEmptyList() {
        // given - the mock returns an empty list by default for List return types
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("getInclude() maps a single include onto the accessor from the cache")
    void testGetInclude_SingleInclude() {
        // given
        final ConceptSetComponent include = mock(ConceptSetComponent.class);
        final IConceptSetComponentAccessor includeAccessor = mock(IConceptSetComponentAccessor.class);
        when(wrappedComposeComponent.getInclude()).thenReturn(List.of(include));
        when(accessorCache.getAccessor(include, IConceptSetComponentAccessor.class)).thenReturn(includeAccessor);
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then
        assertThat(result).hasSize(1).containsExactly(includeAccessor);
        verify(accessorCache).getAccessor(include, IConceptSetComponentAccessor.class);
        verifyNoMoreInteractions(accessorCache);
    }

    @Test
    @DisplayName("getInclude() preserves the order of the wrapped includes")
    void testGetInclude_ListWithContentPreservesOrder() {
        // given
        final ConceptSetComponent value1 = mock(ConceptSetComponent.class);
        final ConceptSetComponent value2 = mock(ConceptSetComponent.class);
        final ConceptSetComponent value3 = mock(ConceptSetComponent.class);
        final IConceptSetComponentAccessor wrappedValue1 = mock(IConceptSetComponentAccessor.class);
        final IConceptSetComponentAccessor wrappedValue2 = mock(IConceptSetComponentAccessor.class);
        final IConceptSetComponentAccessor wrappedValue3 = mock(IConceptSetComponentAccessor.class);
        when(wrappedComposeComponent.getInclude()).thenReturn(List.of(value1, value2, value3));
        when(accessorCache.getAccessor(value1, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        when(accessorCache.getAccessor(value2, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue2);
        when(accessorCache.getAccessor(value3, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue3);
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then
        assertThat(result).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
        assertThat(result).hasSize(3);
        verify(accessorCache).getAccessor(value1, IConceptSetComponentAccessor.class);
        verify(accessorCache).getAccessor(value2, IConceptSetComponentAccessor.class);
        verify(accessorCache).getAccessor(value3, IConceptSetComponentAccessor.class);
        verifyNoMoreInteractions(accessorCache);
    }

    @Test
    @DisplayName("getInclude() asks the cache once per wrapped include (duplicates included)")
    void testGetInclude_DuplicateEntries() {
        // given - the identical source element occurs twice
        final ConceptSetComponent value = mock(ConceptSetComponent.class);
        final IConceptSetComponentAccessor wrappedValue = mock(IConceptSetComponentAccessor.class);
        when(wrappedComposeComponent.getInclude()).thenReturn(List.of(value, value));
        when(accessorCache.getAccessor(value, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue);
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then - positional mapping, the same accessor instance appears twice
        assertThat(result).hasSize(2).containsExactly(wrappedValue, wrappedValue);
        assertThat(result.get(0)).isSameAs(result.get(1));
        verify(accessorCache, times(2)).getAccessor(value, IConceptSetComponentAccessor.class);
    }

    @Test
    @DisplayName("getInclude() never touches the exclude list")
    void testGetInclude_DoesNotTouchExclude() {
        // given
        final ConceptSetComponent include = mock(ConceptSetComponent.class);
        final IConceptSetComponentAccessor includeAccessor = mock(IConceptSetComponentAccessor.class);
        when(wrappedComposeComponent.getInclude()).thenReturn(List.of(include));
        when(accessorCache.getAccessor(include, IConceptSetComponentAccessor.class)).thenReturn(includeAccessor);
        // when
        accessor.getInclude();
        // then
        verify(wrappedComposeComponent, never()).getExclude();
        verify(wrappedComposeComponent, never()).hasExclude();
    }

    @Test
    @DisplayName("getInclude() returns an immutable list")
    void testGetInclude_ReturnsImmutableList() {
        // given
        final ConceptSetComponent include = mock(ConceptSetComponent.class);
        final IConceptSetComponentAccessor includeAccessor = mock(IConceptSetComponentAccessor.class);
        when(wrappedComposeComponent.getInclude()).thenReturn(List.of(include));
        when(accessorCache.getAccessor(include, IConceptSetComponentAccessor.class)).thenReturn(includeAccessor);
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then
        assertInstanceOf(ImmutableList.class, result);
        assertThrows(UnsupportedOperationException.class, () -> result.add(includeAccessor));
    }

    @Test
    @DisplayName("getInclude() uses the cache which was provided at construction time")
    void testGetInclude_UsesProvidedCache() {
        // given
        final ConceptSetComponent include = mock(ConceptSetComponent.class);
        final IConceptSetComponentAccessor includeAccessor = mock(IConceptSetComponentAccessor.class);
        when(wrappedComposeComponent.getInclude()).thenReturn(List.of(include));
        when(sharedCache.getAccessor(include, IConceptSetComponentAccessor.class)).thenReturn(includeAccessor);
        final ValueSetComposeComponentAccessorR5 accessorWithSharedCache = new ValueSetComposeComponentAccessorR5(sharedCache, wrappedComposeComponent);
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessorWithSharedCache.getInclude();
        // then
        assertThat(result).containsExactly(includeAccessor);
        verify(sharedCache).getAccessor(include, IConceptSetComponentAccessor.class);
        verifyNoInteractions(accessorCache);
    }

    @Test
    @DisplayName("getInclude() is repeatable and returns an equal result on every invocation")
    void testGetInclude_IsRepeatable() {
        // given
        final ConceptSetComponent include = mock(ConceptSetComponent.class);
        final IConceptSetComponentAccessor includeAccessor = mock(IConceptSetComponentAccessor.class);
        when(wrappedComposeComponent.getInclude()).thenReturn(List.of(include));
        when(accessorCache.getAccessor(include, IConceptSetComponentAccessor.class)).thenReturn(includeAccessor);
        // when
        final ImmutableList<IConceptSetComponentAccessor> first = accessor.getInclude();
        final ImmutableList<IConceptSetComponentAccessor> second = accessor.getInclude();
        // then - equivalent content, but freshly built instances
        assertThat(first).isEqualTo(second).hasSameElementsAs(List.of(includeAccessor));
        assertThat(first).isNotSameAs(second);
        verify(accessorCache, times(2)).getAccessor(include, IConceptSetComponentAccessor.class);
    }

    @Test
    @DisplayName("getInclude() returns an empty list when the wrapped component has no include")
    void testGetInclude_NoIncludeElements() {
        // given - the wrapped compose component provides no 'include' elements at all
        when(wrappedComposeComponent.getInclude()).thenReturn(List.of());
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then - an empty, non-null list is returned and the cache is never queried
        assertThat(result).isNotNull().isEmpty();
        assertThat(result).hasSize(0);
        verify(wrappedComposeComponent).getInclude();
        verifyNoInteractions(accessorCache);
    }

    @Test
    @DisplayName("getInclude() returns an empty list for a freshly created (unset) FHIR compose component")
    void testGetInclude_FreshlyCreatedComposeComponentYieldsEmptyList() {
        // given - a real FHIR model instance with all optional fields unset
        final ValueSetComposeComponent realComposeComponent = new ValueSet.ValueSetComposeComponent();
        final ValueSetComposeComponentAccessorR5 accessorWithRealModel = new ValueSetComposeComponentAccessorR5(accessorCache, realComposeComponent);
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessorWithRealModel.getInclude();
        // then - an empty result list (never null) and no cache interaction whatsoever
        assertThat(result).isNotNull().isEmpty();
        verifyNoInteractions(accessorCache);
    }

    @Test
    @DisplayName("getInclude() tolerates the default (empty) answer of the wrapped component")
    void testGetInclude_DefaultMockBehaviourYieldsEmptyList() {
        // given - no stubbing: Mockito answers an empty List for List return types
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then
        assertThat(result).isNotNull().isEmpty();
        verifyNoInteractions(accessorCache);
    }

    @Test
    @DisplayName("getInclude() places the cached accessor instances (identity) into the result list")
    void testGetInclude_ReturnsCachedAccessorInstancesByIdentity() {
        // given
        final ConceptSetComponent include = mock(ConceptSetComponent.class);
        final IConceptSetComponentAccessor includeAccessor = mock(IConceptSetComponentAccessor.class);
        when(wrappedComposeComponent.getInclude()).thenReturn(Collections.singletonList(include));
        when(accessorCache.getAccessor(eq(include), eq(IConceptSetComponentAccessor.class))).thenReturn(includeAccessor);
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then - the delegation contract: exactly one lookup with the accessor type, identity preserved
        verify(accessorCache, times(1)).getAccessor(include, IConceptSetComponentAccessor.class);
        assertThat(result.get(0)).isSameAs(includeAccessor);
        assertThat(result.contains(include)).isFalse();
    }

    @ParameterizedTest(name = "include count = {0}")
    @ValueSource(ints = { 0, 1, 2, 3, 5 })
    @DisplayName("getInclude() queries the cache exactly once per include element")
    void testGetInclude_OneCacheLookupPerIncludeElement(int includeCount) {
        // given
        final ConceptSetComponent[] includes = new ConceptSetComponent[includeCount];
        final IConceptSetComponentAccessor[] expectedAccessors = new IConceptSetComponentAccessor[includeCount];
        for (int index = 0; index < includeCount; index++) {
            includes[index] = mock(ConceptSetComponent.class);
            expectedAccessors[index] = mock(IConceptSetComponentAccessor.class);
            when(accessorCache.getAccessor(includes[index], IConceptSetComponentAccessor.class)).thenReturn(expectedAccessors[index]);
        }
        when(wrappedComposeComponent.getInclude()).thenReturn(Arrays.asList(includes));
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then - no element skipped, no element duplicated, order retained
        assertThat(result).hasSize(includeCount).containsExactly(expectedAccessors);
        verify(accessorCache, times(includeCount)).getAccessor(any(), eq(IConceptSetComponentAccessor.class));
        verifyNoMoreInteractions(accessorCache);
    }

    @ParameterizedTest(name = "mutation ''{0}'' on a populated result list is rejected")
    @ValueSource(strings = { "add", "set", "remove", "clear", "addAll" })
    @DisplayName("getInclude() returns an immutable list (mutations throw UnsupportedOperationException)")
    void testGetInclude_PopulatedResultIsImmutable(String mutation) {
        // given
        final ConceptSetComponent include = mock(ConceptSetComponent.class);
        final IConceptSetComponentAccessor includeAccessor = mock(IConceptSetComponentAccessor.class);
        when(wrappedComposeComponent.getInclude()).thenReturn(List.of(include));
        when(accessorCache.getAccessor(include, IConceptSetComponentAccessor.class)).thenReturn(includeAccessor);
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then
        assertInstanceOf(ImmutableList.class, result);
        assertThrows(UnsupportedOperationException.class, () -> applyMutation(mutation, result, includeAccessor));
    }

    @Test
    @DisplayName("getInclude() returns an immutable list even when it is empty")
    void testGetInclude_EmptyResultIsImmutable() {
        // given
        when(wrappedComposeComponent.getInclude()).thenReturn(List.of());
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then
        assertThat(result).isEmpty();
        assertThrows(UnsupportedOperationException.class, result::clear);
        assertThrows(UnsupportedOperationException.class, () -> result.add(mock(IConceptSetComponentAccessor.class)));
    }

    @Test
    @DisplayName("getInclude() propagates a NullPointerException when the model returns null")
    void testGetInclude_NullIncludeCollectionThrowsNullPointer() {
        // given - the implementation calls .stream() directly on the model result
        when(wrappedComposeComponent.getInclude()).thenReturn(null);
        // when / then - documented failure mode (no defensive null handling)
        assertThrows(NullPointerException.class, () -> accessor.getInclude());
        verifyNoInteractions(accessorCache);
    }

    @Test
    @DisplayName("getInclude() surfaces a NullPointerException for a null include element")
    void testGetInclude_NullIncludeElementThrowsNullPointer() {
        // given - a null element inside the include collection
        @SuppressWarnings("unchecked")
        final List<ConceptSetComponent> includesWithNull = Arrays.asList((ConceptSetComponent) null);
        when(wrappedComposeComponent.getInclude()).thenReturn(includesWithNull);
        // no stubbing: the mock cache answers null for the unresolved element
        // when / then - ImmutableList forbids null entries, therefore an NPE is raised
        assertThrows(NullPointerException.class, () -> accessor.getInclude());
        verify(accessorCache).getAccessor(null, IConceptSetComponentAccessor.class);
    }

    @Test
    @DisplayName("getInclude() propagates a type mismatch raised by the accessor cache")
    void testGetInclude_IncompatibleCacheResultSurfacesAsClassCast() {
        // given - the cache hands back an object which is no IConceptSetComponentAccessor
        final ConceptSetComponent include = mock(ConceptSetComponent.class);
        final Object incompatibleObject = new Object();
        doReturn(incompatibleObject).when(accessorCache).getAccessor(any(), eq(IConceptSetComponentAccessor.class));
        when(wrappedComposeComponent.getInclude()).thenReturn(List.of(include));
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then - the mismatch is not swallowed, it surfaces as a ClassCastException
        assertThat(result).hasSize(1);
        assertThrows(ClassCastException.class, () -> {
            final IConceptSetComponentAccessor wronglyTyped = result.get(0);
            assertNotNull(wronglyTyped);
        });
    }

    @Test
    @DisplayName("getInclude() keeps structurally identical but distinct elements")
    void testGetInclude_StructurallyIdenticalEntriesAreRetained() {
        // given - two separate (but equally configured) FHIR include elements
        final ConceptSetComponent first = mock(ConceptSetComponent.class);
        final ConceptSetComponent second = mock(ConceptSetComponent.class);
        final IConceptSetComponentAccessor firstAccessor = mock(IConceptSetComponentAccessor.class);
        final IConceptSetComponentAccessor secondAccessor = mock(IConceptSetComponentAccessor.class);
        when(wrappedComposeComponent.getInclude()).thenReturn(List.of(first, second));
        when(accessorCache.getAccessor(first, IConceptSetComponentAccessor.class)).thenReturn(firstAccessor);
        when(accessorCache.getAccessor(second, IConceptSetComponentAccessor.class)).thenReturn(secondAccessor);
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then - both entries are retained in source order, cache asked exactly twice
        assertThat(result).hasSize(2).containsExactly(firstAccessor, secondAccessor);
        verify(accessorCache, times(2)).getAccessor(any(), eq(IConceptSetComponentAccessor.class));
        verifyNoMoreInteractions(accessorCache);
    }

    @Test
    @DisplayName("getInclude() throws NullPointerException for an accessor without compose component")
    void testGetInclude_UninitializedComposeComponentThrowsNullPointer() {
        // given - the private final backbone element is unavailable
        final ValueSetComposeComponentAccessorR5 uninitialisedAccessor = createAccessorWithoutComposeComponent();
        // when / then - the very first statement dereferences the field, the cache stays untouched
        assertThrows(NullPointerException.class, () -> uninitialisedAccessor.getInclude());
        verifyNoInteractions(accessorCache);
    }

    @Test
    @DisplayName("getInclude() propagates exceptions raised by the FHIR model unchanged")
    void testGetInclude_BrokenComposeComponentPropagatesException() {
        // given - a broken model which fails while producing the include list
        final IllegalStateException corruption = new IllegalStateException("corrupted FHIR model");
        when(wrappedComposeComponent.getInclude()).thenThrow(corruption);
        // when
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> accessor.getInclude());
        // then - neither caught nor wrapped
        assertThat(thrown).isSameAs(corruption).hasMessage("corrupted FHIR model");
        verifyNoInteractions(accessorCache);
    }
}
