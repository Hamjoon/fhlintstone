// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B
// public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept()
// @Override
//     public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() {
//         return this.concept.getConcept().stream()
//                 .map(component -> getCache().getAccessor(component, IConceptDefinitionComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ConceptDefinitionComponentAccessorR4B_getChildConcept_4_SBTest {

    /**
     * The wrapped HAPI model type is resolved reflectively (from the constructor of the class
     * under test) so that this test does not depend on the exact package/name of the model class.
     */
    @Test
    public void testGetChildConcept() throws Exception {
        // given: the wrapped concept definition component with two child entries
        Constructor<?> constructor = findConceptCacheConstructor();
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        boolean cacheFirst = IAccessorCache.class.isAssignableFrom(parameterTypes[0]);
        Class<?> conceptClass = cacheFirst ? parameterTypes[1] : parameterTypes[0];

        Object firstChild = Mockito.mock(conceptClass);
        Object secondChild = Mockito.mock(conceptClass);

        List<Object> childElements = new ArrayList<>();
        childElements.add(firstChild);
        childElements.add(secondChild);

        Object concept = Mockito.mock(conceptClass);
        Method getConcept = findGetConceptMethod(conceptClass);
        Mockito.when(getConcept.invoke(concept)).thenReturn(childElements);

        // given: the accessor cache hands out (cached) accessors for every child entry
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        IConceptDefinitionComponentAccessor firstAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor secondAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(cache.getAccessor(firstChild, IConceptDefinitionComponentAccessor.class))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondChild, IConceptDefinitionComponentAccessor.class))
                .thenReturn(secondAccessor);

        constructor.setAccessible(true);
        ConceptDefinitionComponentAccessorR4B accessor =
                (ConceptDefinitionComponentAccessorR4B) constructor.newInstance(
                        cacheFirst ? new Object[]{cache, concept} : new Object[]{concept, cache});

        // when
        List<IConceptDefinitionComponentAccessor> childConcepts = accessor.getChildConcept();

        // then: every child is resolved through the cache, in the original order
        assertNotNull("getChildConcept() must not return null", childConcepts);
        assertEquals("both child concepts must be mapped", 2, childConcepts.size());
        assertThat(childConcepts, Matchers.contains(firstAccessor, secondAccessor));
        assertSame(firstAccessor, childConcepts.get(0));
        assertSame(secondAccessor, childConcepts.get(1));

        Mockito.verify(cache).getAccessor(firstChild, IConceptDefinitionComponentAccessor.class);
        Mockito.verify(cache).getAccessor(secondChild, IConceptDefinitionComponentAccessor.class);
    }

    /**
     * Finds the (concept, cache) constructor of the class under test.
     */
    private static Constructor<?> findConceptCacheConstructor() {
        for (Constructor<?> candidate : ConceptDefinitionComponentAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length != 2) {
                continue;
            }
            boolean firstIsCache = IAccessorCache.class.isAssignableFrom(parameterTypes[0]);
            boolean secondIsCache = IAccessorCache.class.isAssignableFrom(parameterTypes[1]);
            if (firstIsCache ^ secondIsCache) {
                return candidate;
            }
        }
        throw new AssertionError("No (concept, cache) constructor found on "
                + ConceptDefinitionComponentAccessorR4B.class.getName());
    }

    /**
     * Finds the getter of the child concepts on the wrapped model type.
     */
    private static Method findGetConceptMethod(Class<?> conceptClass) {
        try {
            return conceptClass.getMethod("getConcept");
        } catch (NoSuchMethodException ignored) {
            for (Method candidate : conceptClass.getMethods()) {
                if (List.class.isAssignableFrom(candidate.getReturnType())
                        && candidate.getName().toLowerCase().contains("concept")) {
                    return candidate;
                }
            }
        }
        throw new AssertionError("No getter for the child concepts found on " + conceptClass.getName());
    }
}
