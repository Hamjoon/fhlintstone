// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.BaseAccessorR5
// public String toString()
// @Override
//     public String toString() {
//         return this.base.toString();
//     }
public class BaseAccessorR5_toString_1_SBTest {

    /**
     * BaseAccessorR5 is constructed from an accessor cache plus the accessor it
     * delegates to (see the compiler message: required IAccessorCache, Base).
     * The constructor and its parameter types are resolved reflectively so that
     * this test does not depend on the concrete type name of the delegated base
     * accessor.
     */
    private static Constructor<?> constructorUnderTest() {
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : BaseAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length != 2) {
                continue;
            }
            if (IAccessorCache.class.isAssignableFrom(parameterTypes[0])) {
                candidate.setAccessible(true);
                return candidate;
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }
        if (fallback != null) {
            fallback.setAccessible(true);
        }
        return fallback;
    }

    @Test
    public void testToString() throws Exception {
        // The base accessor is delegated to, so replace it with a stub whose
        // toString() delivers a clearly recognizable value.
        final String expected = "mocked-base-accessor";

        Constructor<?> constructor = constructorUnderTest();
        assertNotNull("BaseAccessorR5 must offer a constructor taking a cache and a base accessor",
                constructor);

        Class<?>[] parameterTypes = constructor.getParameterTypes();

        Object cache = Mockito.mock(parameterTypes[0]);
        Object base = Mockito.mock(parameterTypes[1]);
        Mockito.when(base.toString()).thenReturn(expected);

        BaseAccessorR5 accessor = (BaseAccessorR5) constructor.newInstance(cache, base);

        // toString() must simply return the base's string representation.
        String result = accessor.toString();

        assertNotNull("toString() must not return null", result);
        assertThat(result, Matchers.equalTo(expected));
        assertEquals(expected, result);
        assertNotEquals("toString() must not fall back to Object's default",
                BaseAccessorR5.class.getName() + "@0", result);
    }
}
