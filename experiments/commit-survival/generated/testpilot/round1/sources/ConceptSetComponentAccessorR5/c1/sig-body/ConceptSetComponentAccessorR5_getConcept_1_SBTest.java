// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptSetComponentAccessorR5_getConcept_1_SBTest {

    /**
     * getConcept() must stream over the concepts of the wrapped component and
     * resolve every single one of them through the accessor cache, so that the
     * returned list contains exactly one (cached) accessor per concept.
     */
    @Test
    public void testGetConcept() throws Exception {
        // ------------------------------------------------------------------
        // find the collaborators of the accessor under test (wrapped component
        // and accessor cache) - the concrete model classes are not part of the
        // contract of this test, therefore they are located structurally.
        // ------------------------------------------------------------------
        Field componentField = null;
        Field cacheField = null;
        Class<?> owner = ConceptSetComponentAccessorR5.class;
        while (owner != null && (componentField == null || cacheField == null)) {
            for (Field field : owner.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                    continue;
                }
                if (cacheField == null && IAccessorCache.class.isAssignableFrom(field.getType())) {
                    cacheField = field;
                } else if (componentField == null) {
                    try {
                        field.getType().getMethod("getConcept");
                        componentField = field;
                    } catch (NoSuchMethodException notAConceptSetComponent) {
                        // this field does not wrap a component offering getConcept()
                    }
                }
            }
            owner = owner.getSuperclass();
        }
        assertNotNull("the accessor must hold a wrapped component", componentField);
        assertNotNull("the accessor must hold an accessor cache", cacheField);
        componentField.setAccessible(true);
        cacheField.setAccessible(true);

        // ------------------------------------------------------------------
        // the wrapped component delivers two concepts
        // ------------------------------------------------------------------
        Class<?> componentType = componentField.getType();
        Class<?> conceptType = Object.class;
        Type returnType = componentType.getMethod("getConcept").getGenericReturnType();
        if (returnType instanceof ParameterizedType) {
            Type element = ((ParameterizedType) returnType).getActualTypeArguments()[0];
            if (element instanceof Class) {
                conceptType = (Class<?>) element;
            }
        }
        final List<Object> concepts = new ArrayList<>();
        concepts.add(Mockito.mock(conceptType));
        concepts.add(Mockito.mock(conceptType));

        Object component = Mockito.mock(componentType, invocation -> {
            String methodName = invocation.getMethod().getName();
            if ("getConcept".equals(methodName)) {
                return concepts;
            }
            if ("equals".equals(methodName)) {
                return invocation.getMock() == invocation.getArguments()[0];
            }
            if ("hashCode".equals(methodName)) {
                return System.identityHashCode(invocation.getMock());
            }
            if ("toString".equals(methodName)) {
                return "ConceptSetComponentStub";
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        });

        // ------------------------------------------------------------------
        // the cache hands out (and remembers) one accessor per concept
        // ------------------------------------------------------------------
        final Map<Object, Object> cachedAccessors = new IdentityHashMap<>();
        final List<Class<?>> requestedAccessorTypes = new ArrayList<>();
        IAccessorCache cache = Mockito.mock(IAccessorCache.class, invocation -> {
            Object[] arguments = invocation.getArguments();
            if (arguments.length != 2 || !(arguments[1] instanceof Class)) {
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
            Class<?> accessorType = (Class<?>) arguments[1];
            requestedAccessorTypes.add(accessorType);
            return cachedAccessors.computeIfAbsent(arguments[0], key -> Mockito.mock(accessorType));
        });

        // ------------------------------------------------------------------
        // assemble the accessor under test and inject its collaborators
        // ------------------------------------------------------------------
        ConceptSetComponentAccessorR5 accessor =
                Mockito.mock(ConceptSetComponentAccessorR5.class, Mockito.CALLS_REAL_METHODS);
        componentField.set(accessor, component);
        cacheField.set(accessor, cache);

        // ------------------------------------------------------------------
        // exercise
        // ------------------------------------------------------------------
        List<?> result = accessor.getConcept();

        assertNotNull("getConcept() must never return null", result);
        assertEquals("one accessor per concept of the component", 2, result.size());
        assertEquals("the cache must be queried for every concept", 2, requestedAccessorTypes.size());
        assertSame("every concept must be resolved with the same accessor type",
                requestedAccessorTypes.get(0), requestedAccessorTypes.get(1));
        assertThat((Object) result.get(0), Matchers.sameInstance(cachedAccessors.get(concepts.get(0))));
        assertThat((Object) result.get(1), Matchers.sameInstance(cachedAccessors.get(concepts.get(1))));
    }
}
