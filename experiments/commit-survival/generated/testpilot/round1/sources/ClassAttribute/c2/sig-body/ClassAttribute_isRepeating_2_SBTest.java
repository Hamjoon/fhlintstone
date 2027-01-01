package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.ClassAttribute;
import de.fhlintstone.accessors.implementations.IMappedType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

// de.fhlintstone.generator.structuredefinition.code.ClassAttribute
// public boolean isRepeating()
// @Override
//     public boolean isRepeating() {
//         return (this.max > 1) || (this.max == Child.MAX_UNLIMITED);
//     }
public class ClassAttribute_isRepeating_2_SBTest {

    @Test
    public void testIsRepeating() throws Exception {
        // max > 1 -> repeating
        ClassAttribute attribute = createWithMax(2);
        assertTrue("A max greater than one must be repeating.", attribute.isRepeating());

        // max == 1 -> not repeating
        attribute = createWithMax(1);
        assertFalse("A max of exactly one must not be repeating.", attribute.isRepeating());

        // max == Child.MAX_UNLIMITED (0) -> repeating
        attribute = createWithMax(0);
        assertTrue("An unlimited max must be repeating.", attribute.isRepeating());
    }

    /**
     * Creates a ClassAttribute instance and forces its private {@code max} field
     * to the supplied value so that {@link ClassAttribute#isRepeating()} can be
     * exercised deterministically.
     */
    private static ClassAttribute createWithMax(int max) throws Exception {
        ClassAttribute instance = constructInstance(max);

        Field maxField = ClassAttribute.class.getDeclaredField("max");
        maxField.setAccessible(true);
        maxField.setInt(instance, max);

        return instance;
    }

    /**
     * Builds a ClassAttribute through whichever declared constructor can be
     * satisfied with primitive defaults / mocks for its parameters.
     */
    private static ClassAttribute constructInstance(int max) throws Exception {
        for (Constructor<?> ctor : ClassAttribute.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            Object[] args = new Object[params.length];
            boolean usable = true;

            for (int i = 0; i < params.length; i++) {
                Class<?> p = params[i];
                if (p == int.class) {
                    args[i] = max;
                } else if (p == long.class) {
                    args[i] = (long) max;
                } else if (p == boolean.class) {
                    args[i] = Boolean.FALSE;
                } else if (p == double.class) {
                    args[i] = 0.0d;
                } else if (p == float.class) {
                    args[i] = 0.0f;
                } else if (p == short.class) {
                    args[i] = (short) max;
                } else if (p == byte.class) {
                    args[i] = (byte) max;
                } else if (p == char.class) {
                    args[i] = (char) 0;
                } else if (p == String.class) {
                    args[i] = "";
                } else if (IMappedType.class.isAssignableFrom(p)) {
                    args[i] = Mockito.mock(IMappedType.class);
                } else {
                    usable = false;
                    break;
                }
            }

            if (usable) {
                ctor.setAccessible(true);
                return (ClassAttribute) ctor.newInstance(args);
            }
        }

        throw new IllegalStateException("No usable constructor found for ClassAttribute.");
    }
}
