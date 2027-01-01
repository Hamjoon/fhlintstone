// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.hl7.fhir.r4.model.ConceptSet;
import org.junit.Test;

import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptSetComponentAccessorR4B_getFilter_2_SBTest {

    @Test
    public void testGetFilter() throws Exception {
        // given ------------------------------------------------------------------
        ConceptSet.ConceptSetFilter firstFilter = new ConceptSet.ConceptSetFilter();
        firstFilter.setCode("code-one");
        ConceptSet.ConceptSetFilter secondFilter = new ConceptSet.ConceptSetFilter();
        secondFilter.setSystem("system-two");

        ConceptSet.ConceptSetComponent component = Mockito.mock(ConceptSet.ConceptSetComponent.class);
        Mockito.when(component.getFilter()).thenReturn(Arrays.asList(firstFilter, secondFilter));

        IConceptSetFilterComponentAccessor firstAccessor = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        IConceptSetFilterComponentAccessor secondAccessor = Mockito.mock(IConceptSetFilterComponentAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(firstFilter, IConceptSetFilterComponentAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondFilter, IConceptSetFilterComponentAccessor.class)).thenReturn(secondAccessor);

        ConceptSetComponentAccessorR4B accessor = newAccessor(component, cache);

        // when -----------------------------------------------------------------
        List<IConceptSetFilterComponentAccessor> filter = accessor.getFilter();

        // then -----------------------------------------------------------------
        assertThat("getFilter() must never return null", filter, Matchers.notNullValue());
        assertThat("every filter of the component must be mapped", filter, Matchers.hasSize(2));
        assertThat("the filters must be mapped in their original order",
                filter, Matchers.contains(firstAccessor, secondAccessor));
        assertSame(firstAccessor, filter.get(0));
        assertSame(secondAccessor, filter.get(1));

        Mockito.verify(cache).getAccessor(firstFilter, IConceptSetFilterComponentAccessor.class);
        Mockito.verify(cache).getAccessor(secondFilter, IConceptSetFilterComponentAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);

        // and: a component without filters yields an empty (but never null) list
        ConceptSet.ConceptSetComponent emptyComponent = Mockito.mock(ConceptSet.ConceptSetComponent.class);
        Mockito.when(emptyComponent.getFilter()).thenReturn(Collections.emptyList());
        IAccessorCache emptyCache = Mockito.mock(IAccessorCache.class);

        List<IConceptSetFilterComponentAccessor> emptyFilter = newAccessor(emptyComponent, emptyCache).getFilter();

        assertThat("an empty filter list must be mapped to an empty list", emptyFilter, Matchers.empty());
        Mockito.verifyNoMoreInteractions(emptyCache);
    }

    /**
     * Builds the accessor under test with the given component and accessor cache.
     */
    private static ConceptSetComponentAccessorR4B newAccessor(Object component, IAccessorCache cache) throws Exception {
        for (Constructor<?> constructor : ConceptSetComponentAccessorR4B.class.getConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 2
                    && parameterTypes[0].isInstance(component)
                    && IAccessorCache.class.isAssignableFrom(parameterTypes[1])) {
                constructor.setAccessible(true);
                return (ConceptSetComponentAccessorR4B) constructor.newInstance(component, cache);
            }
        }

        // Fallback: create the instance without a constructor call and inject the collaborators.
        ConceptSetComponentAccessorR4B accessor =
                Mockito.mock(ConceptSetComponentAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
        injectCollaborators(accessor, component, cache);
        return accessor;
    }

    private static void injectCollaborators(Object target, Object component, IAccessorCache cache) throws Exception {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                field.setAccessible(true);
                if (IAccessorCache.class.isAssignableFrom(field.getType())) {
                    field.set(target, cache);
                } else if (field.getName().toLowerCase().contains("component")
                        && !field.getType().isPrimitive()
                        && field.getType().isInstance(component)) {
                    field.set(target, component);
                }
            }
        }
    }
}
