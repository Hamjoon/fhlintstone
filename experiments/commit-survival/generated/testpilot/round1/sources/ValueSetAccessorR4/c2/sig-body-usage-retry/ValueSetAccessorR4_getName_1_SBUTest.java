// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r4.model.ValueSet;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Optional;

public class ValueSetAccessorR4_getName_1_SBUTest {

    @Test
    public void testGetName() throws Exception {
        // --- case 1: the wrapped ValueSet carries a name -------------------
        ValueSet namedValueSet = new ValueSet();
        namedValueSet.setName("LOINC Codes");

        ValueSetAccessorR4 accessor = createAccessor(namedValueSet);

        Optional<String> name = accessor.getName();

        assertThat(name, Matchers.notNullValue());
        assertTrue("getName() should return a present Optional for a named ValueSet",
                name.isPresent());
        assertEquals("LOINC Codes", name.get());

        // --- case 2: the wrapped ValueSet has no name ---------------------
        ValueSet unnamedValueSet = new ValueSet();

        Optional<String> emptyName = createAccessor(unnamedValueSet).getName();

        assertThat(emptyName, Matchers.notNullValue());
        assertFalse("getName() should return an empty Optional for a ValueSet without name",
                emptyName.isPresent());
    }

    /**
     * Creates a {@link ValueSetAccessorR4} wrapping the given {@link ValueSet},
     * independently of the concrete constructor signature of the accessor.
     *
     * <p>The helper walks every declared constructor of the accessor and of its
     * super classes, fills the parameters with the given {@link ValueSet} (wherever
     * it fits) resp. with mocks / default values for everything else and simply tries
     * to instantiate the object. Only if no constructor can be used at all, an instance
     * is allocated without invoking a constructor and the {@link ValueSet} is injected
     * reflectively into the corresponding field.</p>
     */
    private static ValueSetAccessorR4 createAccessor(ValueSet valueSet) throws Exception {
        // 1) try every constructor of the accessor and of its super classes
        Class<?> current = ValueSetAccessorR4.class;
        while (current != null && current != Object.class) {
            for (Constructor<?> constructor : current.getDeclaredConstructors()) {
                ValueSetAccessorR4 accessor = tryInstantiate(constructor, valueSet);
                if (accessor != null) {
                    return accessor;
                }
            }
            current = current.getSuperclass();
        }

        // 2) last resort: allocate without a constructor and inject the ValueSet
        ValueSetAccessorR4 accessor = allocateWithoutConstructor();
        injectValueSet(accessor, valueSet);
        return accessor;
    }

    private static ValueSetAccessorR4 tryInstantiate(Constructor<?> constructor, ValueSet valueSet) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];

        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> type = parameterTypes[i];
            if (type.isInstance(valueSet)) {
                arguments[i] = valueSet;
            } else if (type.isPrimitive()) {
                arguments[i] = primitiveDefaultValue(type);
            } else {
                try {
                    arguments[i] = Mockito.mock(type);
                } catch (Throwable t) {
                    arguments[i] = null;
                }
            }
        }

        try {
            constructor.setAccessible(true);
            return (ValueSetAccessorR4) constructor.newInstance(arguments);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object primitiveDefaultValue(Class<?> type) {
        if (boolean.class.equals(type)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(type)) {
            return (byte) 0;
        }
        if (short.class.equals(type)) {
            return (short) 0;
        }
        if (char.class.equals(type)) {
            return (char) 0;
        }
        if (int.class.equals(type)) {
            return Integer.valueOf(0);
        }
        if (long.class.equals(type)) {
            return Long.valueOf(0L);
        }
        if (float.class.equals(type)) {
            return Float.valueOf(0f);
        }
        if (double.class.equals(type)) {
            return Double.valueOf(0d);
        }
        return null;
    }

    private static ValueSetAccessorR4 allocateWithoutConstructor() throws Exception {
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            Object unsafe = theUnsafe.get(null);
            java.lang.reflect.Method allocateInstance =
                    unsafeClass.getMethod("allocateInstance", Class.class);
            return (ValueSetAccessorR4) allocateInstance.invoke(unsafe, ValueSetAccessorR4.class);
        } catch (Throwable t) {
            throw new IllegalStateException(
                    "Unable to create an instance of " + ValueSetAccessorR4.class.getName(), t);
        }
    }

    private static void injectValueSet(Object target, ValueSet valueSet) throws Exception {
        Class<?> current = target.getClass();
        while (current != null && current != Object.class) {
            for (Field field : current.getDeclaredFields()) {
                if (field.getType().isInstance(valueSet)) {
                    try {
                        field.setAccessible(true);
                        field.set(target, valueSet);
                        return;
                    } catch (Throwable ignored) {
                        // try the next field
                    }
                }
            }
            current = current.getSuperclass();
        }
        throw new IllegalStateException("Could not inject the ValueSet into "
                + target.getClass().getName());
    }
}
