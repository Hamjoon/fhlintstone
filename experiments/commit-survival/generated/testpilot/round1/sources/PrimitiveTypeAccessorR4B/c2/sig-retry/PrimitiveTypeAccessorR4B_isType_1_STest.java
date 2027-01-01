// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Tests {@code isType(...)} of {@link PrimitiveTypeAccessorR4B}.
 *
 * The accessor under test requires constructor arguments
 * ({@code IAccessorCache} and a primitive type descriptor), therefore the
 * instance is created reflectively so that every required argument can be
 * supplied with a harmless stand-in (mock, enum constant or default value).
 */
@SuppressWarnings({"unchecked", "rawtypes"})
public class PrimitiveTypeAccessorR4B_isType_1_STest {

    @Test
    public void testIsType() throws Exception {
        // isType(...) is a pure type check - the collaborator passed to the
        // constructor is only a dummy, nothing has to be stubbed behaviourally.
        PrimitiveTypeAccessorR4B accessor = createAccessor();

        // A bare PrimitiveDatatype mock is not an instance of any of the concrete
        // primitive datatypes the accessor knows about, so it must be rejected.
        PrimitiveDatatype unknownType = Mockito.mock(PrimitiveDatatype.class);

        boolean result = accessor.isType(unknownType);

        assertFalse("isType(...) must not accept a PrimitiveDatatype that is not one "
                + "of the primitive types supported by PrimitiveTypeAccessorR4B", result);

        // The check is side effect free, so repeating it has to deliver the same answer.
        assertEquals("isType(...) must be deterministic for the same argument",
                result, accessor.isType(unknownType));
    }

    /**
     * Creates an instance of the accessor under test, filling every constructor
     * parameter with a suitable dummy value.
     */
    private static PrimitiveTypeAccessorR4B createAccessor() throws Exception {
        Constructor<?> constructor = selectConstructor(PrimitiveTypeAccessorR4B.class);
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createArgument(parameterTypes[i]);
        }
        constructor.setAccessible(true);
        return (PrimitiveTypeAccessorR4B) constructor.newInstance(arguments);
    }

    private static Constructor<?> selectConstructor(Class<?> type) {
        Constructor<?>[] constructors = type.getDeclaredConstructors();
        Constructor<?> candidate = null;
        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameters = constructor.getParameterTypes();
            boolean takesCache = false;
            for (Class<?> parameter : parameters) {
                if (IAccessorCache.class.isAssignableFrom(parameter)) {
                    takesCache = true;
                    break;
                }
            }
            if (takesCache
                    && (candidate == null || parameters.length > candidate.getParameterCount())) {
                candidate = constructor;
            }
        }
        if (candidate == null) {
            for (Constructor<?> constructor : constructors) {
                if (candidate == null
                        || constructor.getParameterCount() > candidate.getParameterCount()) {
                    candidate = constructor;
                }
            }
        }
        return candidate != null ? candidate : constructors[0];
    }

    private static Object createArgument(Class<?> type) {
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf((char) 0);
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0F);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0D);
        }
        if (type.isInterface() || !Modifier.isFinal(type.getModifiers())) {
            try {
                return Mockito.mock(type);
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }
}
