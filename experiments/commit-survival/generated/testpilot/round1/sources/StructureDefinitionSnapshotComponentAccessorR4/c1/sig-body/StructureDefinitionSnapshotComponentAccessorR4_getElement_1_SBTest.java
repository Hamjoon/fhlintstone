// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.Map;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4
// public ImmutableList<IElementDefinitionAccessor> getElement()
public class StructureDefinitionSnapshotComponentAccessorR4_getElement_1_SBTest {

    @Test
    public void testGetElement() {
        // given a snapshot component that carries two elements
        StructureDefinition.SnapshotComponent snapshotComponent =
                Mockito.mock(StructureDefinition.SnapshotComponent.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ElementDefinition firstElement = new ElementDefinition();
        firstElement.setId("element-1");
        ElementDefinition secondElement = new ElementDefinition();
        secondElement.setId("element-2");

        IElementDefinitionAccessor firstAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondAccessor = Mockito.mock(IElementDefinitionAccessor.class);

        Map<ElementDefinition, IElementDefinitionAccessor> accessorsByElement =
                new IdentityHashMap<ElementDefinition, IElementDefinitionAccessor>();
        accessorsByElement.put(firstElement, firstAccessor);
        accessorsByElement.put(secondElement, secondAccessor);

        Mockito.when(snapshotComponent.hasElement()).thenReturn(true);
        Mockito.when(snapshotComponent.getElement())
                .thenReturn(Arrays.asList(firstElement, secondElement));
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenAnswer(invocation -> accessorsByElement.get(invocation.getArguments()[0]));

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                createAccessor(snapshotComponent, cache);

        // when
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // then every element is mapped to its own accessor, keeping the original order
        assertNotNull(result);
        assertEquals(2, result.size());
        assertThat(result, Matchers.contains(firstAccessor, secondAccessor));
        Mockito.verify(snapshotComponent).hasElement();
        Mockito.verify(snapshotComponent).getElement();
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class));

        // and a snapshot component without elements results in an empty list
        StructureDefinition.SnapshotComponent emptyComponent =
                Mockito.mock(StructureDefinition.SnapshotComponent.class);
        IAccessorCache emptyCache = Mockito.mock(IAccessorCache.class);
        Mockito.when(emptyComponent.hasElement()).thenReturn(false);

        StructureDefinitionSnapshotComponentAccessorR4 emptyAccessor =
                createAccessor(emptyComponent, emptyCache);

        ImmutableList<IElementDefinitionAccessor> emptyResult = emptyAccessor.getElement();

        assertNotNull(emptyResult);
        assertTrue(emptyResult.isEmpty());
        assertEquals(0, emptyResult.size());
        Mockito.verify(emptyComponent, Mockito.never()).getElement();
    }

    /**
     * Creates the accessor under test, independent of the exact parameter order of its constructor.
     */
    private static StructureDefinitionSnapshotComponentAccessorR4 createAccessor(
            StructureDefinition.SnapshotComponent snapshotComponent, IAccessorCache cache) {
        for (Constructor<?> constructor
                : StructureDefinitionSnapshotComponentAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length != 2) {
                continue;
            }
            boolean componentFirst = parameterTypes[0].isAssignableFrom(snapshotComponent.getClass())
                    && parameterTypes[1].isAssignableFrom(cache.getClass());
            boolean cacheFirst = !componentFirst
                    && parameterTypes[0].isAssignableFrom(cache.getClass())
                    && parameterTypes[1].isAssignableFrom(snapshotComponent.getClass());
            if (!componentFirst && !cacheFirst) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return (StructureDefinitionSnapshotComponentAccessorR4) constructor.newInstance(
                        componentFirst
                                ? new Object[] { snapshotComponent, cache }
                                : new Object[] { cache, snapshotComponent });
            } catch (ReflectiveOperationException | RuntimeException exception) {
                throw new AssertionError(
                        "Could not instantiate StructureDefinitionSnapshotComponentAccessorR4", exception);
            }
        }
        throw new AssertionError(
                "No suitable constructor found for StructureDefinitionSnapshotComponentAccessorR4");
    }
}
