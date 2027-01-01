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

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;

/**
 * Tests {@link PropertyAccessorR4B#getName()}.
 *
 * <p>{@code getName()} only delegates to the name of the wrapped property, therefore the
 * test installs a stubbed property into the accessor under test and verifies that the
 * delegated name is returned unchanged.</p>
 */
public class PropertyAccessorR4B_getName_1_SBUTest {

    /** The name the wrapped property is stubbed with. */
    private static final String EXPECTED_NAME = "colorAbsent";

    /** Sentinel used when no sensible dummy value can be produced for a constructor parameter. */
    private static final Object MISSING = new Object();

    @Test
    public void testGetName() throws Exception {
        // 1) locate the field the implementation delegates to
        Field propertyField = findPropertyField();

        // 2) obtain an instance of the accessor under test
        PropertyAccessorR4B accessor = newAccessor();

        // 3) install a property whose getName() delivers a known value
        Object property = newPropertyStub(propertyField.getType());
        propertyField.set(accessor, property);

        // 4) the accessor must simply forward the name of its property
        assertThat(accessor.getName(), Matchers.equalTo(EXPECTED_NAME));
        assertThat(accessor.getName(), Matchers.is(EXPECTED_NAME));
    }

    /**
     * Creates a mock of the given property type whose {@code getName()} returns
     * {@link #EXPECTED_NAME}.
     */
    private static Object newPropertyStub(Class<?> propertyType) throws Exception {
        Object property = Mockito.mock(propertyType);
        Method getName = propertyType.getMethod("getName");
        Mockito.when(getName.invoke(property)).thenReturn(EXPECTED_NAME);
        return property;
    }

    /** Searches the whole class hierarchy for the delegating {@code property} field. */
    private static Field findPropertyField() throws NoSuchFieldException {
        for (Class<?> type = PropertyAccessorR4B.class; type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField("property");
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // continue with the next class of the hierarchy
            }
        }
        throw new NoSuchFieldException("No field 'property' found in " + PropertyAccessorR4B.class.getName());
    }

    /**
     * Instantiates the accessor. The shortest usable constructor is preferred; if no
     * constructor can be satisfied the class is instantiated as a mock that still
     * executes the real (non intercepted) methods.
     */
    private static PropertyAccessorR4B newAccessor() {
        Constructor<?>[] constructors = PropertyAccessorR4B.class.getDeclaredConstructors();
        Arrays.sort(constructors, (a, b) -> Integer.compare(a.getParameterCount(), b.getParameterCount()));

        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean complete = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = dummyValue(parameterTypes[i]);
                if (arguments[i] == MISSING) {
                    complete = false;
                    break;
                }
            }
            if (!complete) {
                continue;
            }
            try {
                return (PropertyAccessorR4B) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next constructor
            }
        }
        return Mockito.mock(PropertyAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
    }

    /** Produces a harmless dummy value for the given parameter type or {@link #MISSING}. */
    private static Object dummyValue(Class<?> type) {
        if (type == String.class) {
            return "";
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return (byte) 0;
        }
        if (type == short.class || type == Short.class) {
            return (short) 0;
        }
        if (type == int.class || type == Integer.class) {
            return 0;
        }
        if (type == long.class || type == Long.class) {
            return 0L;
        }
        if (type == float.class || type == Float.class) {
            return 0f;
        }
        if (type == double.class || type == Double.class) {
            return 0d;
        }
        if (type == char.class || type == Character.class) {
            return ' ';
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isInterface() || (!type.isPrimitive() && !Modifier.isFinal(type.getModifiers()))) {
            try {
                return Mockito.mock(type);
            } catch (RuntimeException error) {
                return MISSING;
            }
        }
        return MISSING;
    }
}
