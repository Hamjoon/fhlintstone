// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B
// public ImmutableList<ICanonicalTypeAccessor> getValueSet()
public class ConceptSetComponentAccessorR4B_getValueSet_3_STest {

    /**
     * The wrapped component type does not live in this package, therefore it cannot be
     * referenced by its simple name here. Instead the (component, cache) constructor of the
     * accessor is located reflectively and the component parameter is mocked with its
     * runtime type. This keeps the test independent of the exact package/nesting of the
     * component class while exercising exactly the same production code path.
     */
    private static Constructor<?> findComponentConstructor() {
        for (Class<?> current = ConceptSetComponentAccessorR4B.class;
             current != null;
             current = current.getSuperclass()) {
            for (Constructor<?> candidate : current.getDeclaredConstructors()) {
                Class<?>[] parameters = candidate.getParameterTypes();
                if (parameters.length != 2) {
                    continue;
                }
                boolean firstIsCache = IAccessorCache.class.isAssignableFrom(parameters[0]);
                boolean secondIsCache = IAccessorCache.class.isAssignableFrom(parameters[1]);
                // exactly one of the two parameters is the accessor cache
                if (firstIsCache != secondIsCache) {
                    return candidate;
                }
            }
        }
        return null;
    }

    @Test
    public void testGetValueSet() throws Exception {
        Constructor<?> constructor = findComponentConstructor();
        if (constructor == null) {
            fail("Could not determine the (component, cache) constructor of "
                    + ConceptSetComponentAccessorR4B.class.getName());
            return;
        }
        constructor.setAccessible(true);

        Class<?>[] parameters = constructor.getParameterTypes();
        boolean cacheFirst = IAccessorCache.class.isAssignableFrom(parameters[0]);
        Class<?> componentType = cacheFirst ? parameters[1] : parameters[0];

        // The wrapped component carries no value sets at all, so the accessor
        // has nothing to translate into canonical type accessors.
        Object component = Mockito.mock(componentType);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        Object[] arguments = cacheFirst
                ? new Object[] { cache, component }
                : new Object[] { component, cache };

        ConceptSetComponentAccessorR4B accessor =
                (ConceptSetComponentAccessorR4B) constructor.newInstance(arguments);

        // The accessor must always hand out a usable (never null) list ...
        assertNotNull("getValueSet() must never return null", accessor.getValueSet());

        // ... and for a component without value sets the resulting list is empty.
        assertThat(accessor.getValueSet(), Matchers.empty());
        assertEquals("An empty component yields an empty value set",
                0, accessor.getValueSet().size());

        // Repeated calls stay consistent (no state corruption through the cache).
        assertThat(accessor.getValueSet(), Matchers.is(Matchers.empty()));
    }
}
