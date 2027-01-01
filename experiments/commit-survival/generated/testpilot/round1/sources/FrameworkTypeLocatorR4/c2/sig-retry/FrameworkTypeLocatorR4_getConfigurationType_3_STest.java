// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public TypeName getConfigurationType()
public class FrameworkTypeLocatorR4_getConfigurationType_3_STest {

    @Test
    public void testGetConfigurationType() throws Exception {
        // Build the locator under test. The constructor with the fewest parameters is used and
        // every constructor argument is replaced by a Mockito mock, so the test does not depend
        // on the concrete collaborator(s) the locator needs.
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : FrameworkTypeLocatorR4.class.getDeclaredConstructors()) {
            if (constructor == null
                    || candidate.getParameterTypes().length < constructor.getParameterTypes().length) {
                constructor = candidate;
            }
        }
        assertNotNull("FrameworkTypeLocatorR4 must declare at least one constructor", constructor);
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = Mockito.mock(parameterTypes[i]);
        }

        FrameworkTypeLocatorR4 locator = (FrameworkTypeLocatorR4) constructor.newInstance(arguments);

        // exercise the method under test
        Object configurationType = locator.getConfigurationType();

        // the locator must hand out a configuration type
        assertNotNull("getConfigurationType() must not return null", configurationType);
        assertThat("the returned configuration type must be described by a name",
                configurationType.toString(), Matchers.not(Matchers.isEmptyOrNullString()));

        // the method must stay usable and keep delivering a configuration type
        // (no identity guarantee: the locator may build a fresh instance per call)
        Object secondCall = locator.getConfigurationType();
        assertNotNull("repeated calls of getConfigurationType() must not return null", secondCall);
        assertThat("repeated calls must be described by a name as well",
                secondCall.toString(), Matchers.not(Matchers.isEmptyOrNullString()));
        assertEquals("repeated calls must deliver the same kind of configuration type",
                configurationType.getClass(), secondCall.getClass());
    }
}
