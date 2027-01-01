// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.code.ClassAttribute;
import de.fhlintstone.accessors.implementations.IMappedType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

// de.fhlintstone.generator.structuredefinition.code.ClassAttribute
// public boolean isRepeating()
// @Override
//     public boolean isRepeating() {
//         return (this.max > 1) || (this.max == Child.MAX_UNLIMITED);
//     }
public class ClassAttribute_isRepeating_2_SBTest {

    /** XStream's Child.MAX_UNLIMITED value. */
    private static final int MAX_UNLIMITED = 0;

    @Test
    public void testIsRepeating() throws Exception {
        // a maximum greater than one means the attribute occurs more than once
        assertTrue("max = 2 must be repeating", attributeWithMax(2).isRepeating());
        assertTrue("max = 3 must be repeating", attributeWithMax(3).isRepeating());
        assertTrue("max = 100 must be repeating", attributeWithMax(100).isRepeating());

        // an unlimited maximum (Child.MAX_UNLIMITED == 0) is treated as repeating
        assertTrue("max = Child.MAX_UNLIMITED must be repeating",
                attributeWithMax(MAX_UNLIMITED).isRepeating());

        // exactly one occurrence is not repeating
        assertFalse("max = 1 must not be repeating", attributeWithMax(1).isRepeating());

        // anything below the unlimited marker and not greater than one is not repeating
        assertFalse("max = -1 must not be repeating", attributeWithMax(-1).isRepeating());
    }

    /**
     * Creates a ClassAttribute instance (without invoking any constructor) and sets its
     * {@code max} field to the given value, so that {@link ClassAttribute#isRepeating()}
     * can be exercised for every interesting boundary of the expression
     * {@code (this.max > 1) || (this.max == Child.MAX_UNLIMITED)}.
     */
    private static ClassAttribute attributeWithMax(final int max) throws Exception {
        ClassAttribute attribute = Mockito.mock(ClassAttribute.class, Mockito.CALLS_REAL_METHODS);
        Field field = findField(attribute.getClass(), "max");
        field.setAccessible(true);
        if (field.getType() == Integer.class) {
            field.set(attribute, Integer.valueOf(max));
        } else {
            field.setInt(attribute, max);
        }
        return attribute;
    }

    private static Field findField(final Class<?> type, final String name) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (final NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }
}
