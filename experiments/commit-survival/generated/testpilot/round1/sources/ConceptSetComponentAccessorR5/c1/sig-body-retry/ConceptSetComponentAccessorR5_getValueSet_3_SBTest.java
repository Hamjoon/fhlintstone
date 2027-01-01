// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;

import org.hl7.fhir.r5.model.CanonicalType;
import org.junit.Test;

import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.same;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5
// public ImmutableList<ICanonicalTypeAccessor> getValueSet()
// @Override
//     public ImmutableList<ICanonicalTypeAccessor> getValueSet() {
//         return this.component.getValueSet().stream()
//                 .map(filter -> getCache().getAccessor(filter, ICanonicalTypeAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ConceptSetComponentAccessorR5_getValueSet_3_SBTest {

    private static final String FIRST_VALUE_SET = "http://fhlintstone.de/fhir/ValueSet/first";
    private static final String SECOND_VALUE_SET = "http://fhlintstone.de/fhir/ValueSet/second";

    @Test
    public void testGetValueSet() throws Exception {
        // given: a concept set component holding two canonical value set references
        Object component = newComponent();
        CanonicalType firstValueSet = new CanonicalType(FIRST_VALUE_SET);
        CanonicalType secondValueSet = new CanonicalType(SECOND_VALUE_SET);
        fillValueSets(component, firstValueSet, secondValueSet);

        // given: a cache that hands out an accessor for every canonical element it is asked for
        final IAccessorCache cache = mock(IAccessorCache.class);
        final List<Object> requestedElements = new ArrayList<Object>();
        final List<Object> handedOutAccessors = new ArrayList<Object>();
        doAnswer(new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                Object[] arguments = invocation.getArguments();
                Object element = arguments[0];
                Object accessor = mock((Class<?>) arguments[1]);
                requestedElements.add(element);
                handedOutAccessors.add(accessor);
                return accessor;
            }
        }).when(cache).getAccessor(any(), any());

        // when: the accessor is created and its value set is requested
        ConceptSetComponentAccessorR5 accessor = newAccessor(component, cache);
        List<?> valueSet = valueSetOf(accessor);

        // then: every canonical element is mapped to its accessor, in the original order
        assertNotNull("The value set must not be null", valueSet);
        assertEquals("Both canonical elements must be represented", 2, valueSet.size());
        assertSame(handedOutAccessors.get(0), valueSet.get(0));
        assertSame(handedOutAccessors.get(1), valueSet.get(1));

        // and: the cache was asked exactly once for each canonical element
        assertEquals("The cache must be asked for both canonical elements", 2, requestedElements.size());
        assertSame(firstValueSet, requestedElements.get(0));
        assertSame(secondValueSet, requestedElements.get(1));
        verify(cache, times(1)).getAccessor(same(firstValueSet), any());
        verify(cache, times(1)).getAccessor(same(secondValueSet), any());
        verify(cache, times(2)).getAccessor(any(), any());
    }

    // ------------------------------------------------------------------
    // helpers: the concrete component type and the concrete accessor type
    // are taken from the accessor under test, so that this test does not
    // depend on names that may differ between versions.
    // ------------------------------------------------------------------

    private static boolean isCacheType(Class<?> type) {
        return IAccessorCache.class.isAssignableFrom(type);
    }

    private static Class<?> componentClass() {
        Class<?> fallback = null;
        for (Constructor<?> candidate : ConceptSetComponentAccessorR5.class.getDeclaredConstructors()) {
            if (candidate.isSynthetic()) {
                continue;
            }
            Class<?>[] parameters = candidate.getParameterTypes();
            boolean withCache = false;
            for (Class<?> parameter : parameters) {
                if (isCacheType(parameter)) {
                    withCache = true;
                }
            }
            for (Class<?> parameter : parameters) {
                if (isCacheType(parameter) || parameter.isPrimitive() || parameter == Class.class) {
                    continue;
                }
                if (withCache) {
                    return parameter;
                }
                if (fallback == null) {
                    fallback = parameter;
                }
            }
        }
        if (fallback != null) {
            return fallback;
        }
        throw new AssertionError("Could not determine the type of the wrapped concept set component");
    }

    private static Object newComponent() throws Exception {
        Class<?> type = componentClass();
        Constructor<?> constructor = type.getDeclaredConstructor();
        constructor.setAccessible(true);
        return constructor.newInstance();
    }

    private static ConceptSetComponentAccessorR5 newAccessor(Object component, IAccessorCache cache)
            throws Exception {
        Constructor<?>[] constructors = ConceptSetComponentAccessorR5.class.getDeclaredConstructors();
        for (Constructor<?> candidate : constructors) {
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length == 2 && isCacheType(parameters[0]) != isCacheType(parameters[1])) {
                candidate.setAccessible(true);
                boolean cacheComesFirst = isCacheType(parameters[0]);
                return (ConceptSetComponentAccessorR5) candidate.newInstance(
                        cacheComesFirst ? cache : component,
                        cacheComesFirst ? component : cache);
            }
        }
        for (Constructor<?> candidate : constructors) {
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length == 1 && !isCacheType(parameters[0]) && !candidate.isSynthetic()) {
                candidate.setAccessible(true);
                ConceptSetComponentAccessorR5 accessor =
                        (ConceptSetComponentAccessorR5) candidate.newInstance(component);
                provideCache(accessor, cache);
                return accessor;
            }
        }
        throw new AssertionError("ConceptSetComponentAccessorR5 does not combine a component with a cache");
    }

    private static void provideCache(Object accessor, IAccessorCache cache) throws Exception {
        for (Class<?> current = accessor.getClass(); current != null; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (isCacheType(field.getType())) {
                    field.setAccessible(true);
                    field.set(accessor, cache);
                    return;
                }
            }
            for (Method method : current.getDeclaredMethods()) {
                Class<?>[] parameters = method.getParameterTypes();
                if (parameters.length == 1 && isCacheType(parameters[0])
                        && method.getName().toLowerCase().contains("cache")) {
                    method.setAccessible(true);
                    method.invoke(accessor, cache);
                    return;
                }
            }
        }
        throw new AssertionError("Could not hand the accessor cache to the accessor under test");
    }

    private static Method noArgMethod(Class<?> type, String name) throws Exception {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Method method = current.getDeclaredMethod(name);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                // look in the next class of the hierarchy
            }
        }
        throw new AssertionError(type.getName() + " offers no no-argument method '" + name + "'");
    }

    @SuppressWarnings("unchecked")
    private static List<CanonicalType> valueSetsOf(Object component) throws Exception {
        Object value = noArgMethod(component.getClass(), "getValueSet").invoke(component);
        assertNotNull("The component must expose its value sets", value);
        return (List<CanonicalType>) value;
    }

    private static List<?> valueSetOf(Object accessor) throws Exception {
        return (List<?>) noArgMethod(accessor.getClass(), "getValueSet").invoke(accessor);
    }

    private static void fillValueSets(Object component, CanonicalType... valueSets) throws Exception {
        List<CanonicalType> existing = valueSetsOf(component);
        for (CanonicalType valueSet : valueSets) {
            existing.add(valueSet);
        }
        if (valueSetsOf(component).size() != valueSets.length) {
            // the component hands out copies - fill it through its setter instead
            List<CanonicalType> replacement = new ArrayList<CanonicalType>();
            for (CanonicalType valueSet : valueSets) {
                replacement.add(valueSet);
            }
            setValueSets(component, replacement);
        }
    }

    private static void setValueSets(Object component, List<CanonicalType> valueSets) throws Exception {
        for (Class<?> current = component.getClass(); current != null; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (method.getName().equalsIgnoreCase("setValueSet")
                        && method.getParameterTypes().length == 1) {
                    method.setAccessible(true);
                    method.invoke(component, valueSets);
                    return;
                }
            }
        }
        throw new AssertionError("Could not fill the value sets of the component");
    }
}
