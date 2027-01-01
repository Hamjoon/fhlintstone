package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Optional;
import java.util.function.Supplier;

import static org.junit.Assert.assertNotNull;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public TypeName getExtensionType()
// @Override
//     public TypeName getExtensionType() {
//         return this.locatorSupplier.get().getExtensionType();
//     }
public class LocatorSelector_getExtensionType_7_SBTest {

    private static final String LOCATOR_SUPPLIER_FIELD = "locatorSupplier";
    private static final String GET_EXTENSION_TYPE = "getExtensionType";

    /**
     * Behaves like {@link Mockito#RETURNS_DEEP_STUBS} but never hands out an empty
     * {@link Optional}.
     * <p>
     * The original test failed with "java.util.NoSuchElementException: No value present"
     * because {@code Optional} is a final class and therefore cannot be mocked by Mockito.
     * Every call returning an {@code Optional} on the mocked context provider yielded
     * {@code Optional.empty()}, which the locator supplier then dereferenced with
     * {@code Optional#get()}.
     */
    private static final Answer<Object> DEEP_STUBS_WITH_PRESENT_OPTIONALS = new Answer<Object>() {
        @Override
        public Object answer(InvocationOnMock invocation) throws Throwable {
            Method method = invocation.getMethod();
            if (Optional.class.isAssignableFrom(method.getReturnType())) {
                Object value = valueFor(method.getGenericReturnType());
                return value instanceof Optional ? value : Optional.empty();
            }
            return Mockito.RETURNS_DEEP_STUBS.answer(invocation);
        }
    };

    @Test
    public void testGetExtensionType() throws UnsupportedFHIRVersionException {
        IContextProvider contextProvider =
                Mockito.mock(IContextProvider.class, DEEP_STUBS_WITH_PRESENT_OPTIONALS);

        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // Make sure the lazily supplied locator is a fully fledged stub, so that
        // getExtensionType() really delegates to a usable locator.
        installStubbedLocator(locatorSelector);

        Object extensionType = locatorSelector.getExtensionType();

        assertNotNull(extensionType);
    }

    /**
     * Replaces the internally used locator supplier by a supplier returning a stubbed locator.
     * Failures are ignored – the deep stubs of the context provider are used as a fallback.
     */
    private static void installStubbedLocator(LocatorSelector locatorSelector) {
        try {
            Field locatorSupplierField = LocatorSelector.class.getDeclaredField(LOCATOR_SUPPLIER_FIELD);
            locatorSupplierField.setAccessible(true);

            Class<?> locatorType = locatorTypeOf(locatorSupplierField.getGenericType());
            if (locatorType == null) {
                return;
            }
            Method getExtensionType = findNoArgMethod(locatorType, GET_EXTENSION_TYPE);
            if (getExtensionType == null || !isProducible(getExtensionType.getReturnType())) {
                return;
            }

            Object locator = Mockito.mock(locatorType, DEEP_STUBS_WITH_PRESENT_OPTIONALS);
            locatorSupplierField.set(locatorSelector, new StubbedLocatorSupplier(locator));
        } catch (Exception e) {
            // ignore, fall back to the deep stubs
        }
    }

    private static Class<?> locatorTypeOf(Type fieldType) {
        if (fieldType instanceof ParameterizedType) {
            Type argument = ((ParameterizedType) fieldType).getActualTypeArguments()[0];
            if (argument instanceof Class) {
                return (Class<?>) argument;
            }
        }
        return null;
    }

    private static Method findNoArgMethod(Class<?> type, String name) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == 0) {
                return method;
            }
        }
        return null;
    }

    private static boolean isProducible(Class<?> type) {
        if (type.isPrimitive() || type.isArray() || type.isEnum() || type == String.class) {
            return true;
        }
        if (Optional.class.isAssignableFrom(type)) {
            return true;
        }
        return type.isInterface() || !Modifier.isFinal(type.getModifiers());
    }

    /**
     * Creates a usable (non null) value for the given type, whereby {@code Optional}s are
     * always returned as present values.
     */
    private static Object valueFor(Type type) {
        if (type instanceof ParameterizedType) {
            ParameterizedType parameterizedType = (ParameterizedType) type;
            if (parameterizedType.getRawType() == Optional.class) {
                Object value = valueFor(parameterizedType.getActualTypeArguments()[0]);
                return value == null ? Optional.empty() : Optional.of(value);
            }
            type = parameterizedType.getRawType();
        }
        if (!(type instanceof Class)) {
            return null;
        }

        Class<?> clazz = (Class<?>) type;
        if (clazz.isPrimitive()) {
            return defaultValue(clazz);
        }
        if (clazz == String.class) {
            return "";
        }
        if (clazz == Optional.class) {
            return Optional.empty();
        }
        if (clazz.isArray()) {
            return Array.newInstance(clazz.getComponentType(), 0);
        }
        if (clazz.isEnum()) {
            Object[] constants = clazz.getEnumConstants();
            return constants.length == 0 ? null : constants[0];
        }
        if (clazz.isInterface() || !Modifier.isFinal(clazz.getModifiers())) {
            try {
                return Mockito.mock(clazz, DEEP_STUBS_WITH_PRESENT_OPTIONALS);
            } catch (RuntimeException e) {
                return null;
            }
        }
        return null;
    }

    private static Object defaultValue(Class<?> clazz) {
        if (clazz == boolean.class) {
            return Boolean.FALSE;
        }
        if (clazz == byte.class) {
            return (byte) 0;
        }
        if (clazz == short.class) {
            return (short) 0;
        }
        if (clazz == char.class) {
            return (char) 0;
        }
        if (clazz == int.class) {
            return 0;
        }
        if (clazz == long.class) {
            return 0L;
        }
        if (clazz == float.class) {
            return 0f;
        }
        if (clazz == double.class) {
            return 0d;
        }
        return null;
    }

    private static final class StubbedLocatorSupplier implements Supplier<Object> {

        private final Object locator;

        private StubbedLocatorSupplier(Object locator) {
            this.locator = locator;
        }

        @Override
        public Object get() {
            return this.locator;
        }
    }
}
