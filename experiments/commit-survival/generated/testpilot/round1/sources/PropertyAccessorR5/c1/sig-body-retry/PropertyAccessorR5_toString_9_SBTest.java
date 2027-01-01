// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public String toString()
// @Override
//     public String toString() {
//         return this.property.toString();
//     }
public class PropertyAccessorR5_toString_9_SBTest {

    /**
     * Locates the {@code (IAccessorCache, Property)} constructor of the class under
     * test. The property type is resolved reflectively so that this test does not
     * depend on the package the {@code Property} type happens to live in.
     */
    private static Constructor<?> findPropertyConstructor(Class<?> type) {
        for (Constructor<?> candidate : type.getDeclaredConstructors()) {
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length == 2 && IAccessorCache.class.isAssignableFrom(parameters[0])) {
                return candidate;
            }
        }
        return null;
    }

    @Test
    public void testToString() throws Exception {
        final Constructor<?> constructor = findPropertyConstructor(PropertyAccessorR5.class);
        assertNotNull("PropertyAccessorR5 must provide a (IAccessorCache, Property) constructor",
                constructor);
        constructor.setAccessible(true);

        final Class<?> propertyType = constructor.getParameterTypes()[1];

        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final Object property = Mockito.mock(propertyType);

        final PropertyAccessorR5 accessor =
                (PropertyAccessorR5) constructor.newInstance(cache, property);

        // toString() delegates to this.property.toString(), so the result must
        // be the textual representation of the wrapped property.
        final String expected = property.toString();

        assertThat(accessor.toString(), Matchers.equalTo(expected));
        assertEquals(expected, accessor.toString());
        assertNotNull(accessor.toString());
    }
}
// fixed test
