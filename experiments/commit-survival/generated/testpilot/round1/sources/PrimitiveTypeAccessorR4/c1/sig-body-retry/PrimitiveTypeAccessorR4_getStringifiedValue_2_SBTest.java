// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Optional;

public class PrimitiveTypeAccessorR4_getStringifiedValue_2_SBTest {

    @Test
    public void testGetStringifiedValue() throws Exception {
        // given an accessor that does not hold any primitive type (yet)
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final PrimitiveTypeAccessorR4 accessor = newAccessorWithoutValue(cache);

        // when the stringified value is requested
        final var result = accessor.getStringifiedValue();

        // then the shortcut for a missing value is taken and no StringifiedValue is built
        assertTrue("an empty primitive type must not be converted", result.isEmpty());
        assertThat(result, Matchers.is(Optional.empty()));

        // and the accessor stays usable/repeatable without throwing an UnsupportedTypeException
        final var resultAgain = accessor.getStringifiedValue();
        assertThat(resultAgain, Matchers.is(Optional.empty()));
    }

    /**
     * Creates the accessor under test.
     * <p>
     * The constructor of {@code PrimitiveTypeAccessorR4} requires an {@link IAccessorCache}
     * <em>and</em> a primitive type descriptor, therefore the second argument is supplied here.
     * The instance for that descriptor is resolved dynamically (first enum constant if the
     * descriptor is an enum, otherwise a mock) so that the test does not depend on the concrete
     * constants of that type - the accessor still holds no value afterwards.
     */
    private static PrimitiveTypeAccessorR4 newAccessorWithoutValue(final IAccessorCache cache) throws Exception {
        for (final Constructor<?> constructor : PrimitiveTypeAccessorR4.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 2 && IAccessorCache.class.equals(parameterTypes[0])) {
                constructor.setAccessible(true);
                try {
                    return (PrimitiveTypeAccessorR4) constructor.newInstance(cache, sample(parameterTypes[1]));
                } catch (final InvocationTargetException exception) {
                    final Throwable cause = exception.getCause();
                    if (cause instanceof Exception) {
                        throw (Exception) cause;
                    }
                    throw exception;
                }
            }
        }
        throw new UnsupportedOperationException(
                "PrimitiveTypeAccessorR4 provides no (IAccessorCache, primitive type) constructor");
    }

    private static Object sample(final Class<?> type) {
        if (type.isEnum()) {
            try {
                final Object[] constants = (Object[]) type.getMethod("values").invoke(null);
                if (constants.length > 0) {
                    return constants[0];
                }
            } catch (final ReflectiveOperationException exception) {
                throw new IllegalStateException("unable to determine an instance of " + type.getName(), exception);
            }
        }
        return Mockito.mock(type);
    }
}
