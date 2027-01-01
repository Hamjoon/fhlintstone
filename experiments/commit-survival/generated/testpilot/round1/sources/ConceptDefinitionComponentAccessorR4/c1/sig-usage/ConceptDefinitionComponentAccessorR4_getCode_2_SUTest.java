package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests {@link ConceptDefinitionComponentAccessorR4#getCode()}.
 */
public class ConceptDefinitionComponentAccessorR4_getCode_2_SUTest {

    private static final String CODE = "http://loinc.org#8462-4";

    @Test
    public void testGetCode() throws Exception {
        // given: an accessor wrapping a concept definition component that carries a code
        final ConceptDefinitionComponentAccessorR4 accessor = newAccessor(CODE);

        // when
        final Optional<String> code = accessor.getCode();

        // then
        assertTrue("The code of the wrapped concept definition component must be returned.",
                code.isPresent());
        assertEquals(CODE, code.get());
        assertThat(accessor.getCode(), Matchers.equalTo(Optional.of(CODE)));

        // and: a component without any code is reported as "no code"
        assertFalse("A component without a code must not be reported as present.",
                newAccessor(null).getCode().isPresent());
    }

    /**
     * Creates an accessor for a concept definition component carrying the given code
     * (a {@code null} code leaves the component without a code).
     */
    private static ConceptDefinitionComponentAccessorR4 newAccessor(final String code) {
        for (final Constructor<?> constructor : ConceptDefinitionComponentAccessorR4.class.getDeclaredConstructors()) {
            final ConceptDefinitionComponentAccessorR4 accessor = tryNewAccessor(constructor, code);
            if (accessor != null) {
                return accessor;
            }
        }
        throw new AssertionError("Could not create an instance of "
                + ConceptDefinitionComponentAccessorR4.class.getName());
    }

    private static ConceptDefinitionComponentAccessorR4 tryNewAccessor(final Constructor<?> constructor,
                                                                      final String code) {
        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        if (parameterTypes.length == 0) {
            return null;
        }
        final Object[] arguments = new Object[parameterTypes.length];
        try {
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = newArgument(parameterTypes[i], code);
            }
            constructor.setAccessible(true);
            return (ConceptDefinitionComponentAccessorR4) constructor.newInstance(arguments);
        } catch (final ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private static Object newArgument(final Class<?> type, final String code) throws ReflectiveOperationException {
        if (IAccessorCache.class.isAssignableFrom(type)) {
            return Mockito.mock(IAccessorCache.class);
        }
        if (type.isPrimitive() || type.isArray() || type.isEnum()) {
            throw new ReflectiveOperationException("Unsupported parameter type: " + type);
        }
        try {
            final Object component = type.getDeclaredConstructor().newInstance();
            final Method setter = findMethod(type, "setCode", String.class);
            if (setter == null) {
                throw new ReflectiveOperationException(type + " does not carry a code.");
            }
            if (code != null) {
                setter.invoke(component, code);
            }
            return component;
        } catch (final ReflectiveOperationException e) {
            return mockComponent(type, code);
        }
    }

    private static Object mockComponent(final Class<?> type, final String code) throws ReflectiveOperationException {
        final Method getter = findMethod(type, "getCode");
        if (getter == null || !String.class.equals(getter.getReturnType())) {
            throw new ReflectiveOperationException("Unsupported component type: " + type);
        }
        final Object component = Mockito.mock(type);
        if (code != null) {
            Mockito.when((String) getter.invoke(component)).thenReturn(code);
        }
        return component;
    }

    private static Method findMethod(final Class<?> type, final String name, final Class<?>... parameterTypes) {
        try {
            return type.getMethod(name, parameterTypes);
        } catch (final NoSuchMethodException e) {
            return null;
        }
    }
}
