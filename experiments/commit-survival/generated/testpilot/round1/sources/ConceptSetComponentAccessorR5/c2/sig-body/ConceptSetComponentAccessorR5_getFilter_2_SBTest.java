// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.List;

public class ConceptSetComponentAccessorR5_getFilter_2_SBTest {

    @Test
    public void testGetFilter() throws Exception {
        // given: a mocked accessor cache and an accessor whose wrapped component
        // currently does not contain any filter components
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptSetComponentAccessorR5 accessor = newAccessor(cache);

        // when: the filter of the concept set component is requested
        List<?> filter = accessor.getFilter();

        // then: a (never null) list of filter component accessors is returned
        assertThat("getFilter() must never return null", filter, Matchers.notNullValue());
        assertEquals("A component without filters must result in an empty list", 0, filter.size());
    }

    /**
     * Creates a {@link ConceptSetComponentAccessorR5} whose collaborators are replaced by mocks:
     * the {@link IAccessorCache} is the given mock, the wrapped model component is a mock as well
     * (its {@code getFilter()} therefore yields no filter components).
     */
    private static ConceptSetComponentAccessorR5 newAccessor(final IAccessorCache cache) {
        for (Constructor<?> constructor : ConceptSetComponentAccessorR5.class.getDeclaredConstructors()) {
            try {
                constructor.setAccessible(true);

                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                boolean usable = true;

                for (int i = 0; i < parameterTypes.length; i++) {
                    if (isCacheType(parameterTypes[i])) {
                        arguments[i] = cache;
                    } else if (parameterTypes[i].isPrimitive()) {
                        usable = false;
                        break;
                    } else {
                        arguments[i] = Mockito.mock(parameterTypes[i]);
                    }
                }

                if (usable) {
                    return (ConceptSetComponentAccessorR5) constructor.newInstance(arguments);
                }
            } catch (Exception ignored) {
                // try the next declared constructor
            }
        }

        throw new IllegalStateException("Could not create a ConceptSetComponentAccessorR5 instance for the test");
    }

    private static boolean isCacheType(final Class<?> type) {
        return !Object.class.equals(type) && IAccessorCache.class.isAssignableFrom(type);
    }
}
