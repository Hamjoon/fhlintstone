// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class FrameworkTypeLocatorR4_getExtensionType_5_SBTest {

    /**
     * Searches the given method (no arguments) inside the complete class hierarchy.
     */
    private static Method findNoArgMethod(Class<?> type, String methodName) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredMethod(methodName);
            } catch (NoSuchMethodException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }

    /**
     * Invokes the given method and rethrows any target exception directly.
     */
    private static Object invoke(Method method, Object target) throws Throwable {
        try {
            return method.invoke(target);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        } catch (IllegalAccessException e) {
            throw e;
        }
    }

    @Test
    public void testGetExtensionType() throws Throwable {
        // Arrange: the locator only needs a context provider, which is not used
        // by getExtensionType(), so a plain mock is sufficient here.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        FrameworkTypeLocatorR4 typeLocator = new FrameworkTypeLocatorR4(contextProvider);

        // Act: resolve the method reflectively so that no optional third party
        // type (e.g. a "TypeName" abstraction) has to be present on the compile
        // class path of this test.
        Method getExtensionType = findNoArgMethod(typeLocator.getClass(), "getExtensionType");
        assertNotNull("FrameworkTypeLocatorR4#getExtensionType() was not found.", getExtensionType);

        Object extensionType = invoke(getExtensionType, typeLocator);

        // Assert
        assertThat(extensionType, Matchers.notNullValue());

        // The locator resolves the "Extension" annotation/type of the used framework.
        String canonicalName = String.valueOf(extensionType);
        assertThat(canonicalName, Matchers.endsWith(".Extension"));
        assertFalse("Expected a top level type without nested parts.",
                canonicalName.contains("$"));

        // Calling the method twice must deliver the very same type.
        Object secondCall = invoke(getExtensionType, typeLocator);
        assertThat(secondCall, Matchers.equalTo(extensionType));
    }
}
