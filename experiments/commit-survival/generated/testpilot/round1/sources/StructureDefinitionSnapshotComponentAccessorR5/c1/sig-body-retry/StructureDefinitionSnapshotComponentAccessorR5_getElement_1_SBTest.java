// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.StructureDefinition;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR5
// public ImmutableList<IElementDefinitionAccessor> getElement()
public class StructureDefinitionSnapshotComponentAccessorR5_getElement_1_SBTest {

    /**
     * The snapshot component is an internal (generated) class of the hapi fhir r5 model, therefore
     * its type is resolved through the model api instead of being named explicitly.
     */
    @SuppressWarnings("unchecked")
    private static <T> T snapshotComponentOf(StructureDefinition structureDefinition) throws Exception {
        Object snapshotComponent = structureDefinition.getSnapshot();
        if (snapshotComponent == null) {
            Class<?> componentClass = StructureDefinition.class.getMethod("getSnapshot").getReturnType();
            Constructor<?> constructor = componentClass.getDeclaredConstructor();
            constructor.setAccessible(true);
            snapshotComponent = constructor.newInstance();
            for (Method method : StructureDefinition.class.getMethods()) {
                if ("setSnapshot".equals(method.getName()) && method.getParameterCount() == 1
                        && method.getParameterTypes()[0].isInstance(snapshotComponent)) {
                    method.setAccessible(true);
                    method.invoke(structureDefinition, snapshotComponent);
                    break;
                }
            }
        }
        return (T) snapshotComponent;
    }

    private static boolean hasElement(Object snapshotComponent) throws Exception {
        return (Boolean) snapshotComponent.getClass().getMethod("hasElement").invoke(snapshotComponent);
    }

    @SuppressWarnings("unchecked")
    private static List<ElementDefinition> elementsOf(Object snapshotComponent) throws Exception {
        Object elements = snapshotComponent.getClass().getMethod("getElement").invoke(snapshotComponent);
        if (elements == null) {
            elements = new ArrayList<ElementDefinition>();
            snapshotComponent.getClass().getMethod("setElement", List.class)
                    .invoke(snapshotComponent, elements);
        }
        return (List<ElementDefinition>) elements;
    }

    @Test
    public void testGetElement() throws Exception {
        // given
        StructureDefinition structureDefinition = new StructureDefinition();
        Object snapshotComponent = snapshotComponentOf(structureDefinition);
        assertNotNull(snapshotComponent);

        ElementDefinition firstElement = new ElementDefinition();
        firstElement.setPath("ElementDefinition.path.first");
        ElementDefinition secondElement = new ElementDefinition();
        secondElement.setPath("ElementDefinition.path.second");

        IElementDefinitionAccessor firstAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondAccessor = Mockito.mock(IElementDefinitionAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(firstElement, IElementDefinitionAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondElement, IElementDefinitionAccessor.class)).thenReturn(secondAccessor);

        StructureDefinitionSnapshotComponentAccessorR5 accessor =
                new StructureDefinitionSnapshotComponentAccessorR5(snapshotComponentOf(structureDefinition), cache);

        // when / then - no elements present -> empty immutable list
        assertFalse(hasElement(snapshotComponent));
        ImmutableList<IElementDefinitionAccessor> emptyResult = accessor.getElement();
        assertNotNull(emptyResult);
        assertThat(emptyResult, Matchers.<IElementDefinitionAccessor>empty());
        assertEquals(0, emptyResult.size());
        Mockito.verifyNoInteractions(cache);

        // when - elements are added to the snapshot component
        elementsOf(snapshotComponent).addAll(Arrays.asList(firstElement, secondElement));

        // then - every element is mapped through the cache to its accessor
        assertTrue(hasElement(snapshotComponent));
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();
        assertNotNull(result);
        assertEquals(2, result.size());
        assertThat(result, Matchers.contains(firstAccessor, secondAccessor));
        assertThat(result, Matchers.containsInAnyOrder(firstAccessor, secondAccessor));

        Mockito.verify(cache).getAccessor(firstElement, IElementDefinitionAccessor.class);
        Mockito.verify(cache).getAccessor(secondElement, IElementDefinitionAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);
    }
}
