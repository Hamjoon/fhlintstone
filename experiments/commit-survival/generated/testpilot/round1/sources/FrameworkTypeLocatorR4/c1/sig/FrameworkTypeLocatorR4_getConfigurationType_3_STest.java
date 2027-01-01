// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import java.lang.reflect.Constructor;

import de.fhlintstone.accessors.model.TypeName;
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

        TypeName configurationType = locator.getConfigurationType();

        // the locator must always be able to deliver the configuration type
        assertNotNull("getConfigurationType() must not return null", configurationType);
        assertThat(configurationType, Matchers.instanceOf(TypeName.class));
        assertThat(configurationType.toString(), Matchers.not(Matchers.emptyString()));

        // the result must be stable for repeated calls
        assertThat("getConfigurationType() must return a stable result",
                configurationType.toString(),
                Matchers.is(locator.getConfigurationType().toString()));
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
