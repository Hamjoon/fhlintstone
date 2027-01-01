// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.mock;

/**
 * Verifies {@link FrameworkTypeLocatorR4#getBackboneElementType()}, which simply hands out
 * the constant backbone element type of the R4 framework.
 */
public class FrameworkTypeLocatorR4_getBackboneElementType_4_SBTest {

    @Test
    public void testGetBackboneElementType() throws Exception {
        FrameworkTypeLocatorR4 locator = createLocator();

        Object backboneElementType = locator.getBackboneElementType();

        assertNotNull("getBackboneElementType() must return the backbone element type",
                backboneElementType);

        // The method returns the fixed BACKBONE_ELEMENT constant, therefore every call
        // has to deliver exactly the same instance again.
        assertSame("getBackboneElementType() must always return the very same backbone element type",
                backboneElementType, locator.getBackboneElementType());
    }

    /**
     * Creates a locator instance without depending on a concrete constructor signature:
     * the constructor with the fewest parameters is used and missing collaborators
     * (e.g. an {@link IContextProvider}) are replaced by mocks.
     */
    private static FrameworkTypeLocatorR4 createLocator() throws Exception {
        Constructor<?>[] constructors = FrameworkTypeLocatorR4.class.getDeclaredConstructors();
        Constructor<?> candidate = constructors[0];
        for (Constructor<?> constructor : constructors) {
            if (constructor.getParameterCount() < candidate.getParameterCount()) {
                candidate = constructor;
            }
        }
        candidate.setAccessible(true);

        Class<?>[] parameterTypes = candidate.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = defaultValueFor(parameterTypes[i]);
        }
        return (FrameworkTypeLocatorR4) candidate.newInstance(arguments);
    }

    private static Object defaultValueFor(Class<?> type) {
        if (type.isInterface()) {
            return mock(type);
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf(' ');
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0d);
        }
        if (type.isEnum() && type.getEnumConstants().length > 0) {
            return type.getEnumConstants()[0];
        }
        return null;
    }
}
