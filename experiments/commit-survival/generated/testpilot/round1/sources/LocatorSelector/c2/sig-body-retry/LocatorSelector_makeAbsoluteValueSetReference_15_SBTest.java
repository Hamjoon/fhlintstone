package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class LocatorSelector_makeAbsoluteValueSetReference_15_SBTest {

    private static final String RELATIVE_VALUE_SET_REFERENCE = "value/valueset-example";
    private static final URI ABSOLUTE_VALUE_SET_REFERENCE = URI.create("http://example.org/fhir/ValueSet/example");

    @Test
    public void testMakeAbsoluteValueSetReference() throws Exception {
        final List<String> referencesReceivedByLocator = new ArrayList<String>();

        Class<?> locatorType = resolveLocatorType();
        assertNotNull("Could not determine the locator type behind LocatorSelector#locatorSupplier", locatorType);

        Class<?> locatorSupplierType = resolveLocatorSupplierType();
        assertNotNull("Could not determine the locator supplier type of LocatorSelector", locatorSupplierType);

        // The locator that is handed out by the supplier records every reference it receives
        // and answers with a fixed absolute reference.
        Object locator = Mockito.mock(locatorType, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                if ("makeAbsoluteValueSetReference".equals(invocation.getMethod().getName())) {
                    Object[] arguments = invocation.getArguments();
                    referencesReceivedByLocator.add(arguments.length > 0 ? String.valueOf(arguments[0]) : null);
                    return ABSOLUTE_VALUE_SET_REFERENCE;
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        });

        // The supplier always hands out the very same locator instance.
        Object locatorSupplier = Mockito.mock(locatorSupplierType, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                if ("get".equals(invocation.getMethod().getName())) {
                    return locator;
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        });

        LocatorSelector selector = createLocatorSelector(locatorSupplier);
        installLocatorSupplier(selector, locatorSupplier);

        URI absoluteReference = selector.makeAbsoluteValueSetReference(RELATIVE_VALUE_SET_REFERENCE);

        assertThat("LocatorSelector must return the reference resolved by the selected locator",
                absoluteReference, is(ABSOLUTE_VALUE_SET_REFERENCE));
        assertEquals("LocatorSelector must forward the reference to the selected locator exactly once",
                Arrays.asList(RELATIVE_VALUE_SET_REFERENCE), referencesReceivedByLocator);
    }

    private static Class<?> resolveLocatorSupplierType() {
        try {
            return LocatorSelector.class.getDeclaredField("locatorSupplier").getType();
        } catch (NoSuchFieldException exception) {
            return null;
        }
    }

    private static Class<?> resolveLocatorType() {
        Class<?> supplierType = resolveLocatorSupplierType();
        if (supplierType == null) {
            return null;
        }
        try {
            Type declaredType = LocatorSelector.class.getDeclaredField("locatorSupplier").getGenericType();
            if (declaredType instanceof ParameterizedType) {
                Type producedType = ((ParameterizedType) declaredType).getActualTypeArguments()[0];
                if (producedType instanceof Class) {
                    return (Class<?>) producedType;
                }
            }
        } catch (NoSuchFieldException exception) {
            return null;
        }
        for (Method method : supplierType.getMethods()) {
            if (method.getParameterCount() == 0 && !Modifier.isStatic(method.getModifiers())) {
                Class<?> producedType = method.getReturnType();
                if (producedType != void.class && producedType != Object.class && !producedType.isPrimitive()) {
                    return producedType;
                }
            }
        }
        return null;
    }

    private static LocatorSelector createLocatorSelector(Object locatorSupplier) {
        Constructor<?>[] constructors = LocatorSelector.class.getDeclaredConstructors();
        Arrays.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return Integer.compare(left.getParameterCount(), right.getParameterCount());
            }
        });

        Throwable lastFailure = null;
        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                Class<?> parameterType = parameterTypes[i];
                if (parameterType.isInstance(locatorSupplier)) {
                    arguments[i] = locatorSupplier;
                } else if (parameterType.isPrimitive()) {
                    arguments[i] = defaultValue(parameterType);
                } else {
                    arguments[i] = createStub(parameterType);
                }
            }
            try {
                return (LocatorSelector) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException failure) {
                lastFailure = failure;
            }
        }
        throw new AssertionError("Unable to instantiate " + LocatorSelector.class.getName(), lastFailure);
    }

    private static void installLocatorSupplier(LocatorSelector selector, Object locatorSupplier) {
        try {
            Field field = LocatorSelector.class.getDeclaredField("locatorSupplier");
            field.setAccessible(true);
            field.set(selector, locatorSupplier);
        } catch (ReflectiveOperationException ignored) {
            // The constructor already wired up the locator supplier.
        }
    }

    private static Object createStub(Class<?> type) {
        try {
            return Mockito.mock(type);
        } catch (Throwable failure) {
            return null;
        }
    }

    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == char.class) {
            return Character.valueOf((char) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        return null;
    }
}
