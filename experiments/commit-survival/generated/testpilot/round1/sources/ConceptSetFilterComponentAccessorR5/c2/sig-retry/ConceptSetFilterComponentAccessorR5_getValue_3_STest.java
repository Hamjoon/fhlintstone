package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests {@link ConceptSetFilterComponentAccessorR5#getValue()}.
 *
 * <p>The concrete model type wrapped by the accessor is resolved reflectively from the
 * accessor's own constructor signature.  This keeps the test independent from the exact
 * (possibly nested) location of the model class, which is the reason the previous version
 * of this test did not compile.</p>
 */
public class ConceptSetFilterComponentAccessorR5_getValue_3_STest {

    @Test
    public void testGetValue() throws Exception {
        final String expectedValue = "2.16.840.1.113883.2.9.3.3.10";

        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);
        Constructor<?> accessorConstructor = findAccessorConstructor();

        // --- component carrying a value -------------------------------------
        ConceptSetFilterComponentAccessorR5 accessor =
                newAccessor(accessorConstructor, accessorCache, expectedValue);

        Optional<String> result = accessor.getValue();

        assertThat(result, Matchers.notNullValue());
        assertTrue(result.isPresent());
        assertEquals(expectedValue, result.get());
        assertThat(result, Matchers.equalTo(Optional.of(expectedValue)));

        // --- component without a value --------------------------------------
        ConceptSetFilterComponentAccessorR5 emptyAccessor =
                newAccessor(accessorConstructor, accessorCache, null);

        Optional<String> emptyResult = emptyAccessor.getValue();

        assertThat(emptyResult, Matchers.notNullValue());
        assertThat(emptyResult, Matchers.equalTo(Optional.<String>empty()));
        assertFalse(emptyResult.isPresent());
    }

    private static ConceptSetFilterComponentAccessorR5 newAccessor(Constructor<?> accessorConstructor,
                                                                   IAccessorCache accessorCache,
                                                                   String value) throws Exception {
        Object[] arguments = buildArguments(accessorConstructor.getParameterTypes(), accessorCache, value);
        return (ConceptSetFilterComponentAccessorR5) accessorConstructor.newInstance(arguments);
    }

    private static Object[] buildArguments(Class<?>[] parameterTypes,
                                           IAccessorCache accessorCache,
                                           String value) throws Exception {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                arguments[i] = accessorCache;
            } else {
                arguments[i] = createComponent(parameterType, value);
            }
        }
        return arguments;
    }

    private static Object createComponent(Class<?> componentType, String value) throws Exception {
        Constructor<?> componentConstructor = componentType.getDeclaredConstructor();
        componentConstructor.setAccessible(true);
        Object component = componentConstructor.newInstance();

        if (value != null) {
            Method setter = findValueSetter(componentType);
            assertNotNull("no setValue(..) method found on " + componentType.getName(), setter);
            setter.invoke(component, value);
        }
        return component;
    }

    private static Method findValueSetter(Class<?> componentType) {
        for (Method method : componentType.getMethods()) {
            if (!"setValue".equals(method.getName()) || method.getParameterCount() != 1) {
                continue;
            }
            Class<?> parameterType = method.getParameterTypes()[0];
            if (parameterType == String.class || parameterType.isAssignableFrom(String.class)) {
                return method;
            }
        }
        return null;
    }

    private static Constructor<?> findAccessorConstructor() {
        Constructor<?>[] constructors = ConceptSetFilterComponentAccessorR5.class.getDeclaredConstructors();

        Constructor<?> candidate = null;
        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 0) {
                continue;
            }

            boolean usesCache = false;
            for (Class<?> parameterType : parameterTypes) {
                if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                    usesCache = true;
                    break;
                }
            }
            if (!usesCache) {
                continue;
            }

            if (candidate == null || parameterTypes.length > candidate.getParameterTypes().length) {
                candidate = constructor;
            }
        }

        if (candidate == null && constructors.length > 0) {
            candidate = constructors[0];
        }

        assertNotNull("no usable constructor found on ConceptSetFilterComponentAccessorR5", candidate);
        candidate.setAccessible(true);
        return candidate;
    }
}
