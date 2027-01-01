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
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Tests {@link PropertyAccessorR5#getName()}.
 *
 * <p>{@code getName()} is a plain delegation: it returns the name of the property the
 * accessor wraps. Therefore the test builds an accessor around a stubbed property and
 * verifies that the reported name is exactly the name of that property.</p>
 */
public class PropertyAccessorR5_getName_1_SBUTest {

    /** The name the wrapped property is stubbed to report. */
    private static final String STUBBED_PROPERTY_NAME = "colorAbsent";

    /** Marker indicating that a value could not be stubbed. */
    private static final Object NOT_STUBBABLE = new Object();

    @Test
    public void testGetName() throws Exception {
        PropertyAccessorR5 accessor = newAccessorWrappingStubbedProperty();

        String name = accessor.getName();

        Object property = readProperty(accessor);
        assertNotNull("PropertyAccessorR5 has to delegate to a wrapped property", property);

        // getName() must forward to the wrapped property ...
        assertThat(name, Matchers.is(invokeGetName(property)));

        // ... and therefore report exactly the name of the property it wraps.
        if (Mockito.mockingDetails(property).isMock()) {
            assertThat(name, Matchers.is(STUBBED_PROPERTY_NAME));
        }
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /**
     * Creates a {@link PropertyAccessorR5} whose wrapped property reports
     * {@link #STUBBED_PROPERTY_NAME}. The class under test is instantiated through one of
     * its constructors whenever that constructor can be satisfied; otherwise the accessor
     * is created without invoking a constructor and the property is injected reflectively.
     */
    private static PropertyAccessorR5 newAccessorWrappingStubbedProperty() throws Exception {
        final Answer<Object> propertyAnswer = nameReportingAnswer();
        final Field propertyField = propertyField();

        List<Constructor<?>> constructors =
                new ArrayList<Constructor<?>>(Arrays.asList(PropertyAccessorR5.class.getDeclaredConstructors()));
        Collections.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(final Constructor<?> left, final Constructor<?> right) {
                return Integer.compare(right.getParameterCount(), left.getParameterCount());
            }
        });

        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean stubbable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = stub(parameterTypes[i], propertyAnswer);
                if (arguments[i] == NOT_STUBBABLE) {
                    stubbable = false;
                    break;
                }
            }
            if (!stubbable) {
                continue;
            }
            try {
                PropertyAccessorR5 candidate = (PropertyAccessorR5) constructor.newInstance(arguments);
                if (propertyField.get(candidate) != null) {
                    return candidate;
                }
            } catch (Exception ignored) {
                // try the next constructor
            }
        }

        // Last resort: bypass the constructor completely and inject the property.
        PropertyAccessorR5 accessor = Mockito.mock(PropertyAccessorR5.class, Mockito.CALLS_REAL_METHODS);
        Object property = stub(propertyField.getType(), propertyAnswer);
        assertNotSame("the wrapped property could not be stubbed", NOT_STUBBABLE, property);
        propertyField.set(accessor, property);
        return accessor;
    }

    /** An answer reporting {@link #STUBBED_PROPERTY_NAME} for {@code getName()}. */
    private static Answer<Object> nameReportingAnswer() {
        return new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                String method = invocation.getMethod().getName();
                if ("getName".equals(method)) {
                    return STUBBED_PROPERTY_NAME;
                }
                if ("toString".equals(method)) {
                    return "stubbed property";
                }
                if ("hashCode".equals(method)) {
                    return Integer.valueOf(System.identityHashCode(invocation.getMock()));
                }
                if ("equals".equals(method)) {
                    return Boolean.valueOf(invocation.getMock() == invocation.getArguments()[0]);
                }
                try {
                    return Mockito.RETURNS_DEFAULTS.answer(invocation);
                } catch (Throwable t) {
                    return null;
                }
            }
        };
    }

    /** Creates a stubbed value for the given parameter type. */
    private static Object stub(final Class<?> type, final Answer<Object> answer) {
        if (type.isPrimitive()) {
            if (boolean.class.equals(type)) return Boolean.FALSE;
            if (byte.class.equals(type)) return Byte.valueOf((byte) 0);
            if (short.class.equals(type)) return Short.valueOf((short) 0);
            if (char.class.equals(type)) return Character.valueOf('\0');
            if (int.class.equals(type)) return Integer.valueOf(0);
            if (long.class.equals(type)) return Long.valueOf(0L);
            if (float.class.equals(type)) return Float.valueOf(0f);
            if (double.class.equals(type)) return Double.valueOf(0d);
            return NOT_STUBBABLE;
        }
        if (String.class.equals(type)) return "";
        if (Class.class.equals(type)) return PropertyAccessorR5.class;
        if (type.isArray()) return Array.newInstance(type.getComponentType(), 0);
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants == null || constants.length == 0) ? null : constants[0];
        }
        try {
            return Mockito.mock(type, answer);
        } catch (Throwable t) {
            return NOT_STUBBABLE;
        }
    }

    /** Reads the property wrapped by the given accessor. */
    private static Object readProperty(final PropertyAccessorR5 accessor) throws Exception {
        Field field = propertyField();
        field.setAccessible(true);
        return field.get(accessor);
    }

    /** Locates the field holding the wrapped property. */
    private static Field propertyField() {
        try {
            Field field = PropertyAccessorR5.class.getDeclaredField("property");
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException ignored) {
            // fall through and look for any field exposing a name
        }
        for (Class<?> type = PropertyAccessorR5.class; type != null && !Object.class.equals(type);
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) {
                    continue;
                }
                if (hasGetName(field.getType())) {
                    try {
                        field.setAccessible(true);
                        return field;
                    } catch (RuntimeException ignored) {
                        // keep looking
                    }
                }
            }
        }
        throw new IllegalStateException("Could not determine the property wrapped by PropertyAccessorR5");
    }

    private static boolean hasGetName(final Class<?> type) {
        try {
            Method method = type.getMethod("getName");
            return String.class.equals(method.getReturnType());
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    private static Object invokeGetName(final Object target) throws Exception {
        return target.getClass().getMethod("getName").invoke(target);
    }
}
