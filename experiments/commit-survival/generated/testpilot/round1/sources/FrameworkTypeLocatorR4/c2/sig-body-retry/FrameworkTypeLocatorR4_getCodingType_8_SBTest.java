// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Method;

public class FrameworkTypeLocatorR4_getCodingType_8_SBTest {

    /**
     * Looks up a parameterless method by name, walking up the class hierarchy.
     */
    private static Method findNoArgMethod(Class<?> type, String name) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            for (Method candidate : current.getDeclaredMethods()) {
                if (candidate.getName().equals(name) && candidate.getParameterTypes().length == 0) {
                    return candidate;
                }
            }
            current = current.getSuperclass();
        }
        return null;
    }

    /**
     * Invokes getCodingType() reflectively so that this test does not need a
     * compile time dependency on the type system library used by the locator.
     */
    private static Object invokeGetCodingType(FrameworkTypeLocatorR4 fixture) throws Exception {
        Method method = findNoArgMethod(fixture.getClass(), "getCodingType");
        assertNotNull("FrameworkTypeLocatorR4 must declare a parameterless getCodingType() method", method);
        method.setAccessible(true);
        return method.invoke(fixture);
    }

    /**
     * Derives the simple name of the returned type name object without relying
     * on any concrete type name implementation being on the compile class path.
     */
    private static String simpleNameOf(Object typeName) throws Exception {
        Method getter = findNoArgMethod(typeName.getClass(), "getSimpleName");
        if (getter != null) {
            getter.setAccessible(true);
            Object result = getter.invoke(typeName);
            if (result != null) {
                return String.valueOf(result);
            }
        }
        String rendered = String.valueOf(typeName);
        int lastDot = rendered.lastIndexOf('.');
        return lastDot >= 0 ? rendered.substring(lastDot + 1) : rendered;
    }

    @Test
    public void testGetCodingType() throws Exception {
        // Arrange: the locator only needs a context provider, which is not used
        // by getCodingType(), so a plain mock is sufficient.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        FrameworkTypeLocatorR4 fixture = new FrameworkTypeLocatorR4(contextProvider);

        // Act
        Object codingType = invokeGetCodingType(fixture);

        // Assert: the coding type is resolved to a (class based) Coding type name
        assertNotNull("getCodingType() must not return null", codingType);

        String rendered = String.valueOf(codingType);
        assertThat(rendered, Matchers.endsWith(".Coding"));
        assertThat(simpleNameOf(codingType), Matchers.is("Coding"));

        // Calling it again yields the same, stable type name
        Object again = invokeGetCodingType(fixture);
        assertThat(again, Matchers.equalTo(codingType));
        assertThat(String.valueOf(again), Matchers.endsWith(".Coding"));
    }
}
