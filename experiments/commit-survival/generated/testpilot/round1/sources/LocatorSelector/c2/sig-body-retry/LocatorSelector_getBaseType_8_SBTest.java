package de.fhlintstone.accessors.implementations;

import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;

/**
 * Test for {@code LocatorSelector#getBaseType()}.
 *
 * <p>The previous revision of this test imported
 * {@code de.fhlintstone.accessors.model.Locator} and
 * {@code de.fhlintstone.accessors.model.TypeName}; those classes do not live in that
 * package, therefore the test did not compile (and {@code is(...)} was used without an
 * import). All required types are now derived dynamically from the class under test, so
 * the test is independent of the packages of {@code Locator} and {@code TypeName}.</p>
 */
public class LocatorSelector_getBaseType_8_SBTest {

    private static final String GET_BASE_TYPE = "getBaseType";

    @Test
    public void testGetBaseType() throws Throwable {
        Class<?> selectorClass = LocatorSelector.class;

        // The type that the underlying locator is expected to report.
        Method selectorGetBaseType = selectorClass.getMethod(GET_BASE_TYPE);
        Class<?> baseTypeClass = selectorGetBaseType.getReturnType();
        Object expectedBaseType = createInstance(baseTypeClass);

        // The locator that is handed out by the supplier.
        Constructor<?> constructor = supplierConstructor(selectorClass);
        Class<?> locatorClass = suppliedType(constructor);

        Object locator = Mockito.mock(locatorClass);
        Method locatorGetBaseType = locatorClass.getMethod(GET_BASE_TYPE);
        setAccessible(locatorGetBaseType);
        Object recordedCall = invoke(locator, locatorGetBaseType);
        Mockito.when(recordedCall).thenReturn(expectedBaseType);

        // The selector simply delegates to whatever its supplier provides.
        Answer<Object> alwaysProvideLocator = new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                return locator;
            }
        };
        Object supplier = Mockito.mock(constructor.getParameterTypes()[0], alwaysProvideLocator);
        Object locatorSelector = constructor.newInstance(supplier);

        Object actualBaseType = invoke(locatorSelector, selectorGetBaseType);

        assertThat(actualBaseType, notNullValue());
        assertThat(actualBaseType, sameInstance(expectedBaseType));

        // The supplier was consulted and the result was forwarded unchanged.
        Object verifiedLocator = Mockito.verify(locator);
        invoke(verifiedLocator, locatorGetBaseType);
        Mockito.verifyNoMoreInteractions(verifiedLocator);
    }

    /**
     * Finds the constructor of the selector that receives the locator supplier.
     */
    private static Constructor<?> supplierConstructor(Class<?> selectorClass) {
        Constructor<?> fallback = null;
        for (Constructor<?> constructor : selectorClass.getDeclaredConstructors()) {
            if (constructor.getParameterCount() != 1) {
                continue;
            }
            if (!constructor.getParameterTypes()[0].isInterface()) {
                continue;
            }
            setAccessible(constructor);
            if (fallback == null) {
                fallback = constructor;
            }
            try {
                suppliedType(constructor).getMethod(GET_BASE_TYPE);
                return constructor;
            } catch (NoSuchMethodException ignored) {
                // Not the constructor we are looking for, keep searching.
            }
        }
        if (fallback != null) {
            return fallback;
        }
        throw new IllegalStateException("LocatorSelector provides no supplier based constructor");
    }

    /**
     * Determines the type that the supplier hands out (i.e. the locator type).
     */
    private static Class<?> suppliedType(Constructor<?> constructor) {
        Type genericType = constructor.getGenericParameterTypes()[0];
        if (genericType instanceof ParameterizedType) {
            Type argument = ((ParameterizedType) genericType).getActualTypeArguments()[0];
            if (argument instanceof Class) {
                return (Class<?>) argument;
            }
        }
        Class<?> rawType = constructor.getParameterTypes()[0];
        for (Method method : rawType.getMethods()) {
            if (method.getParameterCount() == 0
                    && !method.getReturnType().isPrimitive()
                    && method.getReturnType() != void.class
                    && method.getDeclaringClass() != Object.class) {
                return method.getReturnType();
            }
        }
        throw new IllegalStateException("Unable to determine the supplied locator type");
    }

    /**
     * Creates an arbitrary instance of the given type - a mock if possible, otherwise a
     * freshly instantiated object.
     */
    private static Object createInstance(Class<?> type) {
        try {
            return Mockito.mock(type);
        } catch (Throwable mockingFailed) {
            try {
                Constructor<?> constructor = type.getDeclaredConstructor();
                setAccessible(constructor);
                return constructor.newInstance();
            } catch (Throwable instantiationFailed) {
                throw new IllegalStateException("Unable to create an instance of " + type,
                        instantiationFailed);
            }
        }
    }

    private static Object invoke(Object target, Method method) throws Throwable {
        try {
            return method.invoke(target);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            throw (cause == null) ? exception : cause;
        }
    }

    private static void setAccessible(java.lang.reflect.AccessibleObject accessible) {
        try {
            accessible.setAccessible(true);
        } catch (RuntimeException ignored) {
            // Direct access is not required in that case.
        }
    }
}
