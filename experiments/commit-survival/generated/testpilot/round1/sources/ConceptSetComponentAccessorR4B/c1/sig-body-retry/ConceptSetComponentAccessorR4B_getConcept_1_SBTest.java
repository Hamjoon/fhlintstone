package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Tests {@code ConceptSetComponentAccessorR4B.getConcept()}.
 *
 * <p>The concrete HAPI model types behind the accessor are resolved reflectively from the
 * accessor's own constructor, therefore this test does not depend on the (version specific)
 * package of the wrapped model classes.</p>
 */
public class ConceptSetComponentAccessorR4B_getConcept_1_SBTest {

    /**
     * Looks for a constructor of the accessor that takes exactly one component and one
     * {@link IAccessorCache} (in whichever order).
     */
    private static Constructor<?> findComponentConstructor(Class<?> accessorClass) {
        for (Class<?> current = accessorClass;
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Constructor<?> candidate : current.getDeclaredConstructors()) {
                Class<?>[] parameters = candidate.getParameterTypes();
                if (parameters.length != 2) {
                    continue;
                }
                boolean firstIsCache = IAccessorCache.class.isAssignableFrom(parameters[0]);
                boolean secondIsCache = IAccessorCache.class.isAssignableFrom(parameters[1]);
                if (firstIsCache != secondIsCache) {
                    candidate.setAccessible(true);
                    return candidate;
                }
            }
        }
        return null;
    }

    /**
     * Determines the type of the elements returned by {@code getConcept()} of the component.
     */
    private static Class<?> conceptElementType(Class<?> componentClass) {
        for (Method method : componentClass.getMethods()) {
            if (!"getConcept".equals(method.getName()) || method.getParameterCount() != 0) {
                continue;
            }
            Type returnType = method.getGenericReturnType();
            if (returnType instanceof ParameterizedType) {
                Type elementType = ((ParameterizedType) returnType).getActualTypeArguments()[0];
                try {
                    return Class.forName(elementType.getTypeName());
                } catch (ClassNotFoundException ignored) {
                    // keep looking
                }
            }
        }
        for (Method method : componentClass.getMethods()) {
            if (method.getName().startsWith("addConcept") && method.getParameterCount() == 1) {
                return method.getParameterTypes()[0];
            }
        }
        return Object.class;
    }

    @Test
    public void testGetConcept() throws Exception {
        // given: the accessor and the component type it wraps
        Constructor<?> constructor = findComponentConstructor(ConceptSetComponentAccessorR4B.class);
        assertNotNull("ConceptSetComponentAccessorR4B must offer a (component, cache) constructor",
                constructor);

        Class<?>[] parameters = constructor.getParameterTypes();
        boolean cacheFirst = IAccessorCache.class.isAssignableFrom(parameters[0]);
        Class<?> componentClass = cacheFirst ? parameters[1] : parameters[0];

        // given: a component holding two concept references
        Class<?> conceptClass = conceptElementType(componentClass);
        Object firstConcept = Mockito.mock(conceptClass);
        Object secondConcept = Mockito.mock(conceptClass);
        final List<Object> concepts = Arrays.asList(firstConcept, secondConcept);

        Object component = Mockito.mock(componentClass, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                Method method = invocation.getMethod();
                if ("getConcept".equals(method.getName()) && method.getParameterCount() == 0) {
                    return concepts;
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        });

        // given: the cache hands out one accessor per concept reference
        IConceptReferenceComponentAccessor firstAccessor =
                Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor secondAccessor =
                Mockito.mock(IConceptReferenceComponentAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class)))
                .thenReturn(firstAccessor, secondAccessor);

        ConceptSetComponentAccessorR4B accessor = (ConceptSetComponentAccessorR4B) constructor.newInstance(
                cacheFirst ? cache : component,
                cacheFirst ? component : cache);

        // when
        Object result = ConceptSetComponentAccessorR4B.class.getMethod("getConcept").invoke(accessor);

        // then: every concept of the component is mapped to its cached accessor, in order
        assertNotNull("getConcept() must not return null", result);
        assertTrue("getConcept() must return a list of accessors", result instanceof List);

        List<?> concept = (List<?>) result;
        assertEquals(2, concept.size());
        assertThat(concept, Matchers.contains(firstAccessor, secondAccessor));
        assertSame(firstAccessor, concept.get(0));
        assertSame(secondAccessor, concept.get(1));

        // then: the cache was asked exactly once per concept reference
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptReferenceComponentAccessor.class));
    }
}
