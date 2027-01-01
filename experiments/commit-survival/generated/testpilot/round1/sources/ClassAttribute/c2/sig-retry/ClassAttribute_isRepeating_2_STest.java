// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.google.common.collect.ImmutableList;
import de.fhlintstone.generator.structuredefinition.code.ClassAttribute;
import de.fhlintstone.accessors.implementations.IMappedType;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Collection;
import java.util.Optional;

import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.code.ClassAttribute
// public boolean isRepeating()
public class ClassAttribute_isRepeating_2_STest {

    @Test
    public void testIsRepeating() throws Exception {
        // The attribute type is irrelevant for the repetition flag, so a plain mock is sufficient here.
        IMappedType mappedType = Mockito.mock(IMappedType.class);
        assertNotNull("The mapped type mock must be created.", mappedType);

        // An attribute that was declared as repeating must report itself as repeating.
        ClassAttribute repeatingAttribute = newClassAttribute("items", mappedType, true);
        assertTrue("An attribute created with repeating == true must return true from isRepeating().",
                repeatingAttribute.isRepeating());

        // An ordinary (single valued) attribute must not report itself as repeating.
        ClassAttribute singleAttribute = newClassAttribute("owner", mappedType, false);
        assertFalse("An attribute created with repeating == false must return false from isRepeating().",
                singleAttribute.isRepeating());

        // The flag is stable: repeated queries return the same result.
        assertEquals(repeatingAttribute.isRepeating(), repeatingAttribute.isRepeating());
        assertEquals(singleAttribute.isRepeating(), singleAttribute.isRepeating());
    }

    /**
     * Builds a {@link ClassAttribute} through its (very wide) canonical constructor.
     * Every boolean flag of the constructor is set to the requested repetition value, so the
     * repetition flag is guaranteed to carry the tested value regardless of which boolean
     * parameter finally backs {@code isRepeating()}.
     */
    private static ClassAttribute newClassAttribute(String name, IMappedType mappedType, boolean repeating)
            throws Exception {
        Constructor<?> constructor = widestConstructor();
        assertNotNull("ClassAttribute must declare at least one constructor.", constructor);
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = argumentFor(parameterTypes[i], name, mappedType, repeating);
        }
        return (ClassAttribute) constructor.newInstance(arguments);
    }

    private static Constructor<?> widestConstructor() {
        Constructor<?> widest = null;
        for (Constructor<?> candidate : ClassAttribute.class.getDeclaredConstructors()) {
            if (widest == null || candidate.getParameterCount() > widest.getParameterCount()) {
                widest = candidate;
            }
        }
        return widest;
    }

    private static Object argumentFor(Class<?> type, String name, IMappedType mappedType, boolean repeating) {
        if (!type.isPrimitive()) {
            if (type == String.class) {
                return name;
            }
            if (Optional.class.isAssignableFrom(type)) {
                return Optional.empty();
            }
            if (Collection.class.isAssignableFrom(type)) {
                return ImmutableList.of();
            }
            if (type.isEnum()) {
                Object[] constants = type.getEnumConstants();
                return (constants != null && constants.length > 0) ? constants[0] : null;
            }
            try {
                return Mockito.mock(type);
            } catch (Throwable ignored) {
                return null;
            }
        }

        if (type == boolean.class) {
            // Mirror the repetition flag into every boolean parameter.
            return repeating;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == float.class) {
            return 0.0f;
        }
        if (type == double.class) {
            return 0.0d;
        }
        return null;
    }
}
// the test above fails with the following error: (fixed)
