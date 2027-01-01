// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public String getName()
// @Override
//     public String getName() {
//         return this.property.getName();
//     }
public class PropertyAccessorR4B_getName_1_SBTest {

    private static final String EXPECTED_NAME = "element.definition.path";

    @Test
    public void testGetName() throws Exception {
        // Locate the field that holds the underlying property ("this.property").
        Field propertyField = findPropertyField();
        propertyField.setAccessible(true);

        // Build a stand-in for the underlying property whose getName() returns a known value.
        final Class<?> propertyType = propertyField.getType();
        Object property = Mockito.mock(propertyType, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                return EXPECTED_NAME;
            }
        });

        // Create the accessor without running its (unknown) constructor logic.
        PropertyAccessorR4B accessor =
                Mockito.mock(PropertyAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
        assertNotNull("The accessor under test must not be null", accessor);

        // Inject the property so that the real getName() implementation is exercised.
        propertyField.set(accessor, property);

        String actualName = accessor.getName();

        assertThat(actualName, Matchers.equalTo(EXPECTED_NAME));
        assertEquals(EXPECTED_NAME, actualName);
    }

    /**
     * Searches the class hierarchy of {@link PropertyAccessorR4B} for the field that keeps
     * the wrapped property (a non JDK type providing a no arg getName() method).
     */
    private static Field findPropertyField() {
        Class<?> type = PropertyAccessorR4B.class;
        while (type != null && type != Object.class) {
            for (Field field : type.getDeclaredFields()) {
                if (field.isSynthetic()) {
                    continue;
                }
                Class<?> fieldType = field.getType();
                if (fieldType.isPrimitive()
                        || fieldType.isArray()
                        || fieldType.getName().startsWith("java.")
                        || fieldType == IAccessorCache.class
                        || Accessor.class.isAssignableFrom(fieldType)) {
                    continue;
                }
                if (!hasNoArgMethod(fieldType, "getName")) {
                    continue;
                }
                return field;
            }
            type = type.getSuperclass();
        }
        fail("Could not determine the wrapped property field of "
                + PropertyAccessorR4B.class.getName());
        return null;
    }

    private static boolean hasNoArgMethod(Class<?> type, String name) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterTypes().length == 0) {
                return true;
            }
        }
        return false;
    }
}
