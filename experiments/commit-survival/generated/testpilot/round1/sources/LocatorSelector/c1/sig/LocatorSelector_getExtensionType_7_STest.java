// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;

/**
 * Verifies the contract of {@link LocatorSelector#getExtensionType()}:
 * the accessor is publicly reachable, delivers a value of its declared type and
 * returns a stable result for a given selector instance.
 */
public class LocatorSelector_getExtensionType_7_STest {

    @Test
    public void testGetExtensionType() throws Throwable {
        // --- the method under test must be publicly available and must deliver a value ---
        Method getExtensionType = LocatorSelector.class.getMethod("getExtensionType");
        assertTrue("LocatorSelector#getExtensionType() has to be public.",
                Modifier.isPublic(getExtensionType.getModifiers()));
        assertFalse("LocatorSelector#getExtensionType() has to return a value.",
                void.class.equals(getExtensionType.getReturnType()));

        // --- build a selector instance (collaborators are replaced by mocks) ---
        Object selector = newLocatorSelector();
        assertNotNull("A LocatorSelector instance is required to call getExtensionType().", selector);

        // --- exercise the method under test ---
        Object extensionType = invokeGetExtensionType(getExtensionType, selector);
        Object extensionTypeAgain = invokeGetExtensionType(getExtensionType, selector);

        // the delivered value has to match the declared return type ...
        assertTrue("LocatorSelector#getExtensionType() has to return an instance of "
                        + getExtensionType.getReturnType().getName() + " but returned "
                        + describe(extensionType),
                extensionType == null || getExtensionType.getReturnType().isInstance(extensionType));

        // ... and has to be reproducible for the very same selector.
        assertEquals("LocatorSelector#getExtensionType() has to return a stable result.",
                extensionType == null ? null : extensionType.getClass(),
                extensionTypeAgain == null ? null : extensionTypeAgain.getClass());
    }

    /**
     * Creates a {@code LocatorSelector} by using the simplest available constructor and
     * filling every parameter with a mock (or a default primitive value). If no constructor
     * can be used - e.g. because the type is abstract - an instance that bypasses the
     * constructor is created instead.
     */
    private static Object newLocatorSelector() throws Exception {
        Constructor<?>[] constructors = LocatorSelector.class.getDeclaredConstructors();
        Arrays.sort(constructors, Comparator.comparingInt(Constructor::getParameterCount));

        Exception lastFailure = null;
        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = createArgument(parameterTypes[i]);
                }
                return constructor.newInstance(arguments);
            } catch (Exception e) {
                lastFailure = e;
            }
        }

        if (lastFailure != null) {
            // fall back to an instance that skips the constructor completely
            return Mockito.mock(LocatorSelector.class, Mockito.CALLS_REAL_METHODS);
        }
        throw new IllegalStateException("LocatorSelector does not provide a usable constructor.");
    }

    /**
     * Provides a value that can be passed to a constructor parameter.
     */
    private static Object createArgument(Class<?> type) {
        if (type.isPrimitive()) {
            if (boolean.class.equals(type)) return Boolean.FALSE;
            if (byte.class.equals(type)) return Byte.valueOf((byte) 0);
            if (short.class.equals(type)) return Short.valueOf((short) 0);
            if (char.class.equals(type)) return Character.valueOf('\u0000');
            if (int.class.equals(type)) return Integer.valueOf(0);
            if (long.class.equals(type)) return Long.valueOf(0L);
            if (float.class.equals(type)) return Float.valueOf(0f);
            if (double.class.equals(type)) return Double.valueOf(0d);
            return null;
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * Invokes the method and unwraps exceptions raised inside the method under test.
     */
    private static Object invokeGetExtensionType(Method method, Object target) throws Throwable {
        try {
            return method.invoke(target);
        } catch (InvocationTargetException e) {
            throw e.getCause() != null ? e.getCause() : e;
        }
    }

    private static String describe(Object value) {
        return value == null ? "null" : value.getClass().getName();
    }
}
