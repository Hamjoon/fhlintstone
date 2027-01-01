// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The accessor's constructor does not accept raw values (int, Boolean, Double, ...) but a
 * dedicated {@code PrimitiveType} argument, therefore the previous version of this test did not
 * compile.  The test below determines the accepted argument type reflectively and supplies a
 * fitting value (an enum constant, a boxed primitive, a String, a freshly built instance or a
 * mock - whatever the parameter type allows), so the contract of
 * {@link PrimitiveTypeAccessorR5#getStringifiedValue()} can be verified independently of the
 * exact spelling of the type constants.
 */
public class PrimitiveTypeAccessorR5_getStringifiedValue_2_STest {

    private static final int MAX_DEPTH = 3;

    @Test
    public void testGetStringifiedValue() throws Exception {
        // The accessor needs its collaborator (the accessor cache); it is not used for
        // the stringification itself, so a plain mock is sufficient here.
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        final Constructor<?> constructor = accessorConstructor();
        final Class<?> valueType = constructor.getParameterTypes()[1];
        final List<Object> candidates = candidateValues(valueType);

        assertFalse("No value could be created for the accessor's type parameter " + valueType + ".",
                candidates.isEmpty());

        int stringified = 0;
        for (Object candidate : candidates) {
            final PrimitiveTypeAccessorR5 accessor = newAccessor(constructor, cache, candidate);

            final Optional<?> stringifiedValue;
            try {
                stringifiedValue = accessor.getStringifiedValue();
            } catch (UnsupportedTypeException notSupported) {
                // Types the accessor is not responsible for are simply skipped.
                continue;
            }

            assertThat("getStringifiedValue() must always return an Optional.",
                    stringifiedValue, Matchers.notNullValue());

            if (stringifiedValue.isPresent()) {
                assertNotNull("The returned StringifiedValue must not be null.", stringifiedValue.get());
                stringified++;
            }
        }

        assertTrue("At least one primitive type must be stringifiable, so the Optional must be present.",
                stringified > 0);
    }

    /** Returns the constructor of the accessor that takes the cache and the type. */
    private static Constructor<?> accessorConstructor() {
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : PrimitiveTypeAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length != 2) {
                continue;
            }
            candidate.setAccessible(true);
            if (IAccessorCache.class.isAssignableFrom(parameters[0])) {
                return candidate;
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }
        if (fallback != null) {
            return fallback;
        }
        throw new AssertionError("PrimitiveTypeAccessorR5 exposes no two-argument constructor.");
    }

    /** Creates an accessor instance for the given type value. */
    private static PrimitiveTypeAccessorR5 newAccessor(Constructor<?> constructor, IAccessorCache cache,
                                                       Object value) throws Exception {
        try {
            return (PrimitiveTypeAccessorR5) constructor.newInstance(cache, value);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw exception;
        }
    }

    /** Builds usable values for the given parameter type. */
    private static List<Object> candidateValues(Class<?> type) {
        return candidateValues(type, 0);
    }

    private static List<Object> candidateValues(Class<?> type, int depth) {
        final List<Object> values = new ArrayList<Object>();

        if (type.isEnum()) {
            for (Object constant : type.getEnumConstants()) {
                values.add(constant);
            }
            return values;
        }

        if (type == boolean.class || type == Boolean.class) values.add(Boolean.TRUE);
        if (type == byte.class || type == Byte.class) values.add(Byte.valueOf((byte) 42));
        if (type == short.class || type == Short.class) values.add(Short.valueOf((short) 42));
        if (type == char.class || type == Character.class) values.add(Character.valueOf('x'));
        if (type == int.class || type == Integer.class) values.add(Integer.valueOf(42));
        if (type == long.class || type == Long.class) values.add(Long.valueOf(42L));
        if (type == float.class || type == Float.class) values.add(Float.valueOf(42.0f));
        if (type == double.class || type == Double.class) values.add(Double.valueOf(42.0d));
        if (type == String.class) values.add("42");
        if (!values.isEmpty()) {
            return values;
        }

        if (depth >= MAX_DEPTH) {
            return values;
        }

        if (!type.isInterface() && !Modifier.isAbstract(type.getModifiers())) {
            for (Constructor<?> constructor : type.getDeclaredConstructors()) {
                Class<?>[] parameters = constructor.getParameterTypes();
                Object[] arguments = new Object[parameters.length];
                boolean resolvable = true;
                for (int i = 0; i < parameters.length; i++) {
                    List<Object> nested = candidateValues(parameters[i], depth + 1);
                    if (nested.isEmpty()) {
                        resolvable = false;
                        break;
                    }
                    arguments[i] = nested.get(0);
                }
                if (!resolvable) {
                    continue;
                }
                try {
                    constructor.setAccessible(true);
                    values.add(constructor.newInstance(arguments));
                    return values;
                } catch (Exception ignored) {
                    // try the next constructor
                }
            }
        }

        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            values.add(Mockito.mock(type));
        }
        return values;
    }
}
