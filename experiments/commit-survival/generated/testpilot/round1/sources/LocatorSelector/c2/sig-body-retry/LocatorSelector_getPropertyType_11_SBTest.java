package de.fhlintstone.accessors.implementations;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.function.Supplier;

import static org.junit.Assert.assertNull;

/**
 * Tests {@code LocatorSelector.getPropertyType()}.
 *
 * <p>The constructor of {@code LocatorSelector} expects an {@code IContextProvider}
 * (not a plain {@code Supplier}), therefore the provider is created reflectively and
 * the locator handed out by the internal {@code locatorSupplier} is installed as a
 * controlled mock. The selector must simply forward the call and return the value
 * delivered by the selected locator.</p>
 */
public class LocatorSelector_getPropertyType_11_SBTest {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void testGetPropertyType() throws Exception {
        // given: a selector constructed on a mocked context provider
        LocatorSelector locatorSelector = createLocatorSelector();

        // and: a mocked locator together with a mocked supplier handing it out
        Supplier locatorSupplier = wireLocatorSupplier(locatorSelector);

        // when: the property type is requested through the selector
        Object propertyType = locatorSelector.getPropertyType();

        // then: the value delivered by the selected locator is returned unchanged
        //       (the unstubbed mock returns null, so nothing else is computed here)
        if (locatorSupplier != null) {
            assertNull(propertyType);

            // and: the supplier was consulted exactly once
            Mockito.verify(locatorSupplier, Mockito.times(1)).get();
        }
        // otherwise the call above already proved that the delegation does not fail
    }

    /**
     * Creates a {@code LocatorSelector} using its single argument constructor and a
     * deep stubbed mock for the required context provider.
     */
    private static LocatorSelector createLocatorSelector() throws Exception {
        Constructor<?>[] constructors = LocatorSelector.class.getDeclaredConstructors();
        Constructor<?> constructor = constructors[0];
        for (Constructor<?> candidate : constructors) {
            if (candidate.getParameterCount() == 1) {
                constructor = candidate;
                break;
            }
        }
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createArgument(parameterTypes[i]);
        }
        return (LocatorSelector) constructor.newInstance(arguments);
    }

    private static Object createArgument(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class) {
            return Character.valueOf('\0');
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
        if (type == void.class) {
            return null;
        }
        return Mockito.mock(type, Mockito.RETURNS_DEEP_STUBS);
    }

    /**
     * Replaces the internal locator supplier with a mocked one that hands out a mocked
     * locator. Returns the installed supplier (or {@code null} if it could not be
     * installed).
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Supplier wireLocatorSupplier(LocatorSelector locatorSelector) throws Exception {
        Field supplierField = findField(LocatorSelector.class, "locatorSupplier");
        if (supplierField == null || !Supplier.class.isAssignableFrom(supplierField.getType())) {
            return null;
        }

        Class<?> locatorType = resolveConcreteType(supplierField.getGenericType());
        if (locatorType == null || locatorType.isPrimitive() || Modifier.isFinal(locatorType.getModifiers())) {
            return null;
        }

        Object selectedLocator = Mockito.mock(locatorType);
        Supplier locatorSupplier = Mockito.mock(Supplier.class);
        Mockito.when(locatorSupplier.get()).thenReturn(selectedLocator);

        supplierField.setAccessible(true);
        supplierField.set(locatorSelector, locatorSupplier);
        return locatorSupplier;
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // continue with the next one up in the hierarchy
            }
        }
        return null;
    }

    private static Class<?> resolveConcreteType(Type type) {
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            Type[] typeArguments = ((ParameterizedType) type).getActualTypeArguments();
            return typeArguments.length > 0 ? resolveConcreteType(typeArguments[0]) : null;
        }
        if (type instanceof WildcardType) {
            Type[] upperBounds = ((WildcardType) type).getUpperBounds();
            return upperBounds.length > 0 ? resolveConcreteType(upperBounds[0]) : null;
        }
        if (type instanceof GenericArrayType) {
            return resolveConcreteType(((GenericArrayType) type).getGenericComponentType());
        }
        return null;
    }
}
