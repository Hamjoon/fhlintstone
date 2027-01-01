// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public String getName()
// @Override
//     public String getName() {
//         return this.property.getName();
//     }
public class PropertyAccessorR4B_getName_1_SBTest {

    /** The name the wrapped property is stubbed with. */
    private static final String PROPERTY_NAME = "http://fhlintstone.de/accessors/test/propertyName";

    @Test
    public void testGetName() throws Exception {
        // getName() simply delegates to the wrapped property, so the property has to be stubbed.
        Constructor<?> constructor = findPropertyConstructor();
        assertNotNull("PropertyAccessorR4B must be constructible with a property", constructor);

        Class<?>[] parameterTypes = constructor.getParameterTypes();

        int propertyIndex = -1;
        for (int i = 0; i < parameterTypes.length; i++) {
            if (findGetName(parameterTypes[i]) != null) {
                propertyIndex = i;
                break;
            }
        }
        assertTrue("no constructor parameter providing getName() was found", propertyIndex >= 0);

        Class<?> propertyType = parameterTypes[propertyIndex];
        Object property = Mockito.mock(propertyType);

        Method propertyGetName = findGetName(propertyType);
        assertNotNull("the wrapped property must provide a getName() method", propertyGetName);
        Mockito.when((String) propertyGetName.invoke(property)).thenReturn(PROPERTY_NAME);

        Object[] arguments = new Object[parameterTypes.length];
        arguments[propertyIndex] = property;

        PropertyAccessorR4B accessor = (PropertyAccessorR4B) constructor.newInstance(arguments);

        // the accessor has to hand out the name of the wrapped property
        assertEquals(PROPERTY_NAME, accessor.getName());
        assertThat(accessor.getName(), Matchers.equalTo(PROPERTY_NAME));
    }

    /**
     * Searches the declared constructors of {@link PropertyAccessorR4B} for the one that receives
     * the property (i.e. a parameter offering a no-argument {@code getName()} method).
     */
    private static Constructor<?> findPropertyConstructor() {
        for (Constructor<?> constructor : PropertyAccessorR4B.class.getDeclaredConstructors()) {
            try {
                constructor.setAccessible(true);
            } catch (RuntimeException ignored) {
                // not accessible - handled below
            }
            for (Class<?> parameterType : constructor.getParameterTypes()) {
                if (findGetName(parameterType) != null) {
                    return constructor;
                }
            }
        }
        fail("PropertyAccessorR4B is expected to be constructed with a property exposing getName()");
        return null;
    }

    /**
     * Looks up a no-argument {@code getName()} method in the given type or one of its supertypes.
     */
    private static Method findGetName(Class<?> type) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                Method method = current.getDeclaredMethod("getName");
                try {
                    method.setAccessible(true);
                } catch (RuntimeException ignored) {
                    // keep the method as it is
                }
                return method;
            } catch (NoSuchMethodException exception) {
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
