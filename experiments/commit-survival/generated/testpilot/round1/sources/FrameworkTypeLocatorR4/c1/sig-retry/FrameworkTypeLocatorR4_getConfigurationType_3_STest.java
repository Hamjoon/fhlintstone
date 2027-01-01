// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public TypeName getConfigurationType()
public class FrameworkTypeLocatorR4_getConfigurationType_3_STest {

    @Test
    public void testGetConfigurationType() throws Exception {
        FrameworkTypeLocatorR4 locator = newLocator();

        // The concrete return type of getConfigurationType() is resolved reflectively,
        // so this test does not depend on the exact package/name of that type.
        Object configurationType = invokeGetConfigurationType(locator);

        // the locator must always be able to deliver the configuration type
        assertNotNull("getConfigurationType() must not return null", configurationType);
        assertThat("getConfigurationType() must return a reference type",
                configurationType instanceof CharSequence || !configurationType.getClass().isPrimitive(),
                Matchers.is(true));
        assertThat("getConfigurationType() must return a non empty result",
                String.valueOf(configurationType),
                Matchers.not(Matchers.emptyString()));

        // the result must be stable for repeated calls
        assertThat("getConfigurationType() must return a stable result",
                String.valueOf(configurationType),
                Matchers.is(String.valueOf(invokeGetConfigurationType(locator))));
    }

    /**
     * Invokes the no argument method {@code getConfigurationType()} on the given locator,
     * even if it is not publicly visible.
     */
    private static Object invokeGetConfigurationType(FrameworkTypeLocatorR4 locator) throws Exception {
        Method method = findNoArgMethod(locator.getClass(), "getConfigurationType");
        method.setAccessible(true);
        return method.invoke(locator);
    }

    private static Method findNoArgMethod(Class<?> type, String name) {
        // public methods (including inherited and interface methods) first
        for (Method candidate : type.getMethods()) {
            if (candidate.getName().equals(name) && candidate.getParameterTypes().length == 0) {
                return candidate;
            }
        }
        // then any declared (possibly non public) method in the class hierarchy
        Class<?> current = type;
        while (current != null && current != Object.class) {
            for (Method candidate : current.getDeclaredMethods()) {
                if (candidate.getName().equals(name) && candidate.getParameterTypes().length == 0) {
                    return candidate;
                }
            }
            current = current.getSuperclass();
        }
        throw new IllegalStateException(
                "No method '" + name + "' found on " + type.getName());
    }

    /**
     * Creates the object under test. The no-arg constructor is preferred; if the
     * locator requires collaborators, they are supplied as Mockito mocks.
     */
    private static FrameworkTypeLocatorR4 newLocator() throws Exception {
        Constructor<?>[] constructors = FrameworkTypeLocatorR4.class.getDeclaredConstructors();
        Constructor<?> constructor = constructors[0];
        for (Constructor<?> candidate : constructors) {
            if (candidate.getParameterTypes().length == 0) {
                constructor = candidate;
                break;
            }
        }
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = Mockito.mock(parameterTypes[i]);
        }
        return (FrameworkTypeLocatorR4) constructor.newInstance(arguments);
    }
}
