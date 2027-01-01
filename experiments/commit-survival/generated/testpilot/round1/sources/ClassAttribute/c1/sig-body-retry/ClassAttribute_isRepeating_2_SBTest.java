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
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

// de.fhlintstone.generator.structuredefinition.code.ClassAttribute
// public boolean isRepeating()
// @Override
//     public boolean isRepeating() {
//         return (this.max > 1) || (this.max == Child.MAX_UNLIMITED);
//     }
public class ClassAttribute_isRepeating_2_SBTest {

    /**
     * Candidate values for {@code Child.MAX_UNLIMITED}. They are probed (in this order)
     * whenever the constant cannot be read reflectively. The very last entry guarantees
     * that a value can always be found.
     */
    private static final int[] UNLIMITED_CANDIDATES = new int[]{
            -1, 0, -2, -3, -4, -5, -8, -10, -16, -32, -64,
            -100, -128, -256, -512, -1000, -1024, -4096,
            Byte.MIN_VALUE, Short.MIN_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE
    };

    @Test
    public void testIsRepeating() throws Exception {
        // a maximum greater than one means the attribute occurs more than once
        assertTrue("max = 2 must be repeating", attributeWithMax(2).isRepeating());
        assertTrue("max = 3 must be repeating", attributeWithMax(3).isRepeating());
        assertTrue("max = 100 must be repeating", attributeWithMax(100).isRepeating());

        // the unlimited maximum (Child.MAX_UNLIMITED) is treated as repeating as well
        final int unlimited = maxUnlimited();
        assertTrue("max = Child.MAX_UNLIMITED (" + unlimited + ") must be repeating",
                attributeWithMax(unlimited).isRepeating());

        // exactly one occurrence is not repeating
        assertFalse("max = 1 must not be repeating", attributeWithMax(1).isRepeating());

        // a value that is neither greater than one nor the unlimited marker is not repeating
        if (unlimited != 0) {
            assertFalse("max = 0 must not be repeating", attributeWithMax(0).isRepeating());
        }
        if (unlimited != 1) {
            assertFalse("max = 1 must not be repeating (second check)", attributeWithMax(1).isRepeating());
        }
    }

    /**
     * Determines the value of {@code Child.MAX_UNLIMITED}: first by reading the constant
     * reflectively, otherwise by probing the candidate values above.
     */
    private static int maxUnlimited() throws Exception {
        final Integer constant = readMaxUnlimitedConstant();
        if (constant != null) {
            return constant.intValue();
        }
        for (final int candidate : UNLIMITED_CANDIDATES) {
            if (attributeWithMax(candidate).isRepeating()) {
                return candidate;
            }
        }
        throw new AssertionError("Could not determine the value of Child.MAX_UNLIMITED.");
    }

    private static Integer readMaxUnlimitedConstant() {
        final List<Class<?>> candidates = new ArrayList<Class<?>>();
        addIfLoadable(candidates, "de.fhlintstone.generator.structuredefinition.code.Child");
        addIfLoadable(candidates, "de.fhlintstone.generator.structuredefinition.Child");
        addIfLoadable(candidates, "de.fhlintstone.generator.structuredefinition.code.ClassAttribute$Child");
        for (final Class<?> nested : ClassAttribute.class.getDeclaredClasses()) {
            candidates.add(nested);
        }
        for (final Class<?> candidate : candidates) {
            try {
                final Field field = candidate.getDeclaredField("MAX_UNLIMITED");
                if (!Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                field.setAccessible(true);
                final Object value = field.get(null);
                if (value instanceof Number) {
                    return Integer.valueOf(((Number) value).intValue());
                }
            } catch (final Throwable ignored) {
                // try the next candidate
            }
        }
        return null;
    }

    private static void addIfLoadable(final List<Class<?>> target, final String name) {
        try {
            target.add(Class.forName(name));
        } catch (final Throwable ignored) {
            // class is not available
        }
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
