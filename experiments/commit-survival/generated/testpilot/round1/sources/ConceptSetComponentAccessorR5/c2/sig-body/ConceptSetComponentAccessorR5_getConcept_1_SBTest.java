// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5
// public ImmutableList<IConceptReferenceComponentAccessor> getConcept()
// @Override
//     public ImmutableList<IConceptReferenceComponentAccessor> getConcept() {
//         return this.component.getConcept().stream()
//                 .map(concept -> getCache().getAccessor(concept, IConceptReferenceComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ConceptSetComponentAccessorR5_getConcept_1_SBTest {

    @Test
    public void testGetConcept() throws Throwable {
        // Create the accessor without running a constructor so that the collaborators
        // (the wrapped component and the accessor cache) can be injected afterwards.
        ConceptSetComponentAccessorR5 accessor =
                Mockito.mock(ConceptSetComponentAccessorR5.class, Mockito.CALLS_REAL_METHODS);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        IConceptReferenceComponentAccessor mappedAccessor =
                Mockito.mock(IConceptReferenceComponentAccessor.class);

        // --- hand out the cache that getConcept() uses through getCache() -------
        Field cacheField = findField(accessor.getClass(), IAccessorCache.class);
        if (cacheField != null) {
            cacheField.setAccessible(true);
            cacheField.set(accessor, cache);
        }

        Method getCache = findNoArgMethod(accessor.getClass(), "getCache");
        if (getCache != null) {
            try {
                getCache.setAccessible(true);
                Object alreadyCached = getCache.invoke(accessor);
                Mockito.when(alreadyCached).thenReturn(cache);
            } catch (Throwable ignored) {
                // fall back to the injected cache field above
            }
        }

        // --- build the wrapped component reporting two concepts -----------------
        Field componentField = findComponentField(accessor.getClass());
        assertNotNull("the accessor must wrap a component providing getConcept()", componentField);
        componentField.setAccessible(true);

        Class<?> componentType = componentField.getType();
        Object component = Mockito.mock(componentType);

        Method getConcept = componentType.getMethod("getConcept");
        getConcept.setAccessible(true);

        Class<?> conceptType = elementTypeOf(getConcept);
        List<Object> concepts = new ArrayList<Object>();
        concepts.add(Mockito.mock(conceptType));
        concepts.add(Mockito.mock(conceptType));

        @SuppressWarnings("unchecked")
        List<Object> reportedConcepts = (List<Object>) getConcept.invoke(component);
        Mockito.when(reportedConcepts).thenReturn(concepts);

        componentField.set(accessor, component);

        // --- every concept is resolved through the accessor cache ---------------
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class)))
                .thenReturn(mappedAccessor);

        // --- behaviour under test ----------------------------------------------
        List<IConceptReferenceComponentAccessor> result = accessor.getConcept();

        assertNotNull("getConcept() must never return null", result);
        assertEquals("exactly one accessor per concept", concepts.size(), result.size());
        assertThat(result, Matchers.everyItem(Matchers.sameInstance(mappedAccessor)));

        Mockito.verify(cache, Mockito.times(concepts.size()))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class));
    }

    private static Field findField(Class<?> type, Class<?> wantedType) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) && wantedType.isAssignableFrom(field.getType())) {
                    return field;
                }
            }
        }
        return null;
    }

    private static Field findComponentField(Class<?> type) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())
                        || IAccessorCache.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                try {
                    if (field.getType().getMethod("getConcept").getParameterTypes().length == 0) {
                        return field;
                    }
                } catch (NoSuchMethodException ignored) {
                    // not the wrapped component
                }
            }
        }
        return null;
    }

    private static Method findNoArgMethod(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                return current.getDeclaredMethod(name);
            } catch (NoSuchMethodException ignored) {
                // keep looking in the super classes
            }
        }
        return null;
    }

    private static Class<?> elementTypeOf(Method method) {
        Type returnType = method.getGenericReturnType();
        if (returnType instanceof ParameterizedType) {
            for (Type argument : ((ParameterizedType) returnType).getActualTypeArguments()) {
                if (argument instanceof Class) {
                    return (Class<?>) argument;
                }
            }
        }
        return Object.class;
    }
}
