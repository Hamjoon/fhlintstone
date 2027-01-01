// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.Invocation;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Arrays;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element)
//             throws TypeLocatorException
// @Override
//     public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element)
//             throws TypeLocatorException {
//         return this.locatorSupplier.get().determineModelTypes(element);
//     }
public class LocatorSelector_determineModelTypes_2_SBTest {

    /**
     * The value the stubbed locator hands back. The selector under test has to pass it
     * through unchanged, therefore this exact instance has to be returned.
     */
    private static final Object LOCATOR_RESULT = ImmutableList.of();

    @Test
    public void testDetermineModelTypes() throws Exception {
        LocatorSelector selector = createSelector();

        IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);

        Object locator = stubLocatorSupplier(selector, element);

        Object determinedTypes = selector.determineModelTypes(element);

        assertSame("determineModelTypes must return the result delivered by the selected locator",
                LOCATOR_RESULT, determinedTypes);

        boolean delegated = false;
        for (Invocation invocation : Mockito.mockingDetails(locator).getInvocations()) {
            Object[] arguments = invocation.getArguments();
            if (arguments.length == 1 && arguments[0] == element) {
                delegated = true;
            }
        }
        assertTrue("the very same element definition accessor must be handed to the locator", delegated);
    }

    /**
     * Builds a {@link LocatorSelector} instance. The concrete constructor signature is not
     * required here - the first constructor that can be fed with dummy values is used, the
     * locator supplier is replaced afterwards anyway.
     */
    private static LocatorSelector createSelector() throws Exception {
        Constructor<?>[] constructors = LocatorSelector.class.getDeclaredConstructors();
        Arrays.sort(constructors,
                (first, second) -> Integer.compare(first.getParameterCount(), second.getParameterCount()));

        Exception firstFailure = null;
        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = dummyValue(parameterTypes[i]);
                }
                return (LocatorSelector) constructor.newInstance(arguments);
            } catch (Exception failure) {
                if (firstFailure == null) {
                    firstFailure = failure;
                }
            }
        }
        throw new IllegalStateException("Unable to instantiate LocatorSelector", firstFailure);
    }

    /**
     * Replaces the lazily resolved locator supplier of the given selector with a stub whose
     * {@code get()} returns a mocked locator. The mocked locator answers
     * {@code determineModelTypes(..)} with {@link #LOCATOR_RESULT}.
     *
     * @return the mocked locator the selector delegates to
     */
    private static Object stubLocatorSupplier(LocatorSelector selector,
                                              IElementDefinitionAccessor element) throws Exception {
        Field supplierField = findField("locatorSupplier");
        supplierField.setAccessible(true);

        Class<?> supplierType = supplierField.getType();
        Object supplier = Mockito.mock(supplierType);
        Method get = supplierType.getMethod("get");

        Class<?> locatorType = resolveLocatorType(supplierField, get);
        Object locator = Mockito.mock(locatorType);

        // get() takes no arguments - invoke it without any further parameters
        Mockito.when(get.invoke(supplier)).thenReturn(locator);
        supplierField.set(selector, supplier);

        // determineModelTypes(..) expects exactly one argument, therefore the element
        // definition accessor has to be passed to the reflective invocation as well
        Method determineModelTypes =
                locatorType.getMethod("determineModelTypes", IElementDefinitionAccessor.class);
        Mockito.when(determineModelTypes.invoke(locator, element)).thenReturn(LOCATOR_RESULT);

        return locator;
    }

    /** Determines the type of object the supplier delivers on {@code get()}. */
    private static Class<?> resolveLocatorType(Field supplierField, Method get) {
        Type declaredType = supplierField.getGenericType();
        if (declaredType instanceof ParameterizedType) {
            Type[] typeArguments = ((ParameterizedType) declaredType).getActualTypeArguments();
            if (typeArguments.length == 1 && typeArguments[0] instanceof Class) {
                return (Class<?>) typeArguments[0];
            }
        }
        Class<?> returnType = get.getReturnType();
        if (returnType != Object.class && returnType != void.class) {
            return returnType;
        }
        throw new IllegalStateException("Cannot determine the supplied locator type of " + supplierField);
    }

    private static Field findField(String name) {
        for (Class<?> type = LocatorSelector.class; type != null; type = type.getSuperclass()) {
            try {
                return type.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // continue with the next level of the hierarchy
            }
        }
        throw new IllegalStateException("LocatorSelector has no field '" + name + "'");
    }

    private static Object dummyValue(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0.0f;
        }
        if (type == double.class) {
            return 0.0d;
        }
        if (type == String.class) {
            return "";
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants.length > 0) {
                return constants[0];
            }
        }
        return Mockito.mock(type);
    }
}
