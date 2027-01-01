// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

public class ConceptSetComponentAccessorR4_getFilter_2_SBTest {

    @Test
    public void testGetFilter() throws Exception {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // Locate the constructor of the accessor which receives the accessor cache.
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : ConceptSetComponentAccessorR4.class.getDeclaredConstructors()) {
            candidate.setAccessible(true);
            boolean takesCache = false;
            for (Class<?> parameterType : candidate.getParameterTypes()) {
                if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                    takesCache = true;
                    break;
                }
            }
            if (takesCache) {
                constructor = candidate;
                break;
            }
            if (constructor == null || candidate.getParameterCount() > constructor.getParameterCount()) {
                constructor = candidate;
            }
        }
        assertNotNull("ConceptSetComponentAccessorR4 has no usable constructor", constructor);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        Class<?> componentType = null;
        Object component = null;
        for (int i = 0; i < parameterTypes.length; i++) {
            if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                arguments[i] = cache;
            } else {
                componentType = parameterTypes[i];
                component = Mockito.mock(componentType);
                arguments[i] = component;
            }
        }
        assertNotNull("ConceptSetComponentAccessorR4 does not wrap a component", componentType);

        ConceptSetComponentAccessorR4 accessor =
                (ConceptSetComponentAccessorR4) constructor.newInstance(arguments);

        // The wrapped component provides two filter components.
        // They have to be real ConceptSetFilterComponent instances (and not plain
        // Objects), because the accessor casts every element of the returned list to
        // ValueSet.ConceptSetFilterComponent. Mocks are used so that the two filters
        // stay distinguishable by identity even if the model class implements
        // value based equality.
        Object firstFilter = Mockito.mock(ValueSet.ConceptSetFilterComponent.class);
        Object secondFilter = Mockito.mock(ValueSet.ConceptSetFilterComponent.class);
        List<Object> filters = new ArrayList<Object>();
        filters.add(firstFilter);
        filters.add(secondFilter);

        Method getFilterOfComponent = null;
        for (Class<?> type = componentType;
             type != null && getFilterOfComponent == null;
             type = type.getSuperclass()) {
            try {
                getFilterOfComponent = type.getDeclaredMethod("getFilter");
            } catch (NoSuchMethodException ignored) {
                // continue with the next type of the hierarchy
            }
        }
        assertNotNull("the wrapped component has no getFilter()", getFilterOfComponent);
        getFilterOfComponent.setAccessible(true);

        // component.getFilter() returns the two filters above.
        Mockito.doReturn(filters).when(component);
        getFilterOfComponent.invoke(component);

        // The cache resolves every filter into its own accessor.
        IConceptSetFilterComponentAccessor firstAccessor =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        IConceptSetFilterComponentAccessor secondAccessor =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        final Map<Object, IConceptSetFilterComponentAccessor> resolvedAccessors =
                new HashMap<Object, IConceptSetFilterComponentAccessor>();
        resolvedAccessors.put(firstFilter, firstAccessor);
        resolvedAccessors.put(secondFilter, secondAccessor);

        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetFilterComponentAccessor.class)))
                .thenAnswer(new Answer<IConceptSetFilterComponentAccessor>() {
                    @Override
                    public IConceptSetFilterComponentAccessor answer(InvocationOnMock invocation) {
                        return resolvedAccessors.get(invocation.getArgument(0));
                    }
                });

        List<IConceptSetFilterComponentAccessor> result = accessor.getFilter();

        assertEquals(2, result.size());
        assertThat(result, Matchers.contains(firstAccessor, secondAccessor));
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetFilterComponentAccessor.class));
    }
}
