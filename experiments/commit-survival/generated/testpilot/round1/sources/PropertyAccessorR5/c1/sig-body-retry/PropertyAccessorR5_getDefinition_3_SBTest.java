// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public String getDefinition()
// @Override
//     public String getDefinition() {
//         return this.property.getDefinition();
//     }
public class PropertyAccessorR5_getDefinition_3_SBTest {

    @Test
    public void testGetDefinition() throws Exception {
        final String expectedDefinition =
                "de.fhlintstone.accessors.model.PropertyAccessorR5#getDefinition()";

        // The accessor delegates to the wrapped property, so the property is the
        // only collaborator that has to be simulated.  The static type of the
        // wrapped property is not visible from this test, therefore the mock is
        // created from the type of the matching constructor parameter.
        Constructor<?> constructor = wrappingConstructor();
        assertNotNull("PropertyAccessorR5 does not provide a constructor.", constructor);
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = Mockito.mock(parameterTypes[i]);
        }

        int propertyIndex = -1;
        for (int i = 0; i < parameterTypes.length; i++) {
            if (getDefinition(parameterTypes[i]) != null) {
                propertyIndex = i;
                break;
            }
        }
        assertTrue("PropertyAccessorR5 does not wrap a property.", propertyIndex >= 0);

        Object property = arguments[propertyIndex];
        Method definitionMethod = getDefinition(parameterTypes[propertyIndex]);

        Mockito.when((String) definitionMethod.invoke(property)).thenReturn(expectedDefinition);

        PropertyAccessorR5 accessor = (PropertyAccessorR5) constructor.newInstance(arguments);

        // The definition of the accessor must be exactly the definition of the
        // wrapped property (no wrapping, trimming or other modification).
        String actualDefinition = accessor.getDefinition();

        assertThat(actualDefinition, Matchers.is(expectedDefinition));

        // Every call has to be delegated to the wrapped property again.
        assertThat(accessor.getDefinition(), Matchers.is(expectedDefinition));

        definitionMethod.invoke(Mockito.verify(property, Mockito.times(2)));
        Mockito.verifyNoMoreInteractions(property);
    }

    /**
     * Returns the constructor of {@link PropertyAccessorR5} that wraps a property,
     * i.e. the constructor owning a parameter offering a no argument
     * {@code getDefinition()} method.
     */
    private static Constructor<?> wrappingConstructor() {
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : PropertyAccessorR5.class.getDeclaredConstructors()) {
            for (Class<?> parameterType : candidate.getParameterTypes()) {
                if (getDefinition(parameterType) != null) {
                    return candidate;
                }
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }
        return fallback;
    }

    /**
     * Looks up the no argument {@code getDefinition()} method of the given type.
     */
    private static Method getDefinition(Class<?> type) {
        if (type == null) {
            return null;
        }
        try {
            Method method = type.getMethod("getDefinition");
            if (method.getParameterCount() == 0) {
                method.setAccessible(true);
                return method;
            }
        } catch (NoSuchMethodException ignored) {
            // continue with the super class
        }
        return getDefinition(type.getSuperclass());
    }
}
