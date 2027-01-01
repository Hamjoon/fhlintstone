package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

import org.junit.Test;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B
// public Optional<String> getCode()
public class ConceptDefinitionComponentAccessorR4B_getCode_2_STest {

    private static final String CODE = "1234-5";

    @Test
    public void testGetCode() throws Exception {
        // given: a concept definition component carrying a code
        final Object component = newComponent(CODE);

        final ConceptDefinitionComponentAccessorR4B accessor = newAccessor(component);

        // when / then: the code is exposed as a present optional
        final Optional<String> code = accessor.getCode();

        assertNotNull("getCode() must return a non-null Optional", code);
        assertTrue("getCode() must return a present Optional", code.isPresent());
        assertThat(code, Matchers.equalTo(Optional.of(CODE)));
        assertEquals(CODE, code.get());

        // and: a component without a code yields an empty optional
        final ConceptDefinitionComponentAccessorR4B emptyAccessor = newAccessor(newComponent(null));

        final Optional<String> emptyCode = emptyAccessor.getCode();
        assertNotNull("getCode() must return a non-null Optional", emptyCode);
        assertThat(emptyCode, Matchers.equalTo(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // helpers: the component type is resolved from the accessor itself,
    // because it is not available in org.hl7.fhir.r4.model
    // ------------------------------------------------------------------

    private static ConceptDefinitionComponentAccessorR4B newAccessor(final Object component) throws Exception {
        for (final Constructor<?> constructor : ConceptDefinitionComponentAccessorR4B.class.getDeclaredConstructors()) {
            final Class<?>[] parameters = constructor.getParameterTypes();
            if (parameters.length == 1 && parameters[0].isInstance(component)) {
                constructor.setAccessible(true);
                return (ConceptDefinitionComponentAccessorR4B) constructor.newInstance(component);
            }
        }
        throw new AssertionError("ConceptDefinitionComponentAccessorR4B has no constructor accepting a component");
    }

    private static Object newComponent(final String code) throws Exception {
        final Class<?> componentType = componentType();
        final Constructor<?> constructor = componentType.getDeclaredConstructor();
        constructor.setAccessible(true);
        final Object component = constructor.newInstance();
        if (code != null) {
            setCode(component, code);
        }
        return component;
    }

    private static Class<?> componentType() {
        for (final Constructor<?> constructor : ConceptDefinitionComponentAccessorR4B.class.getDeclaredConstructors()) {
            final Class<?>[] parameters = constructor.getParameterTypes();
            if (parameters.length == 1 && hasSetCode(parameters[0])) {
                return parameters[0];
            }
        }
        throw new AssertionError("cannot resolve the component type of ConceptDefinitionComponentAccessorR4B");
    }

    private static boolean hasSetCode(final Class<?> type) {
        for (final Method method : type.getMethods()) {
            if ("setCode".equals(method.getName()) && method.getParameterCount() == 1) {
                return true;
            }
        }
        return false;
    }

    private static void setCode(final Object component, final String code) throws Exception {
        for (final Method method : component.getClass().getMethods()) {
            if (!"setCode".equals(method.getName()) || method.getParameterCount() != 1) {
                continue;
            }
            final Class<?> parameterType = method.getParameterTypes()[0];
            if (parameterType.isInstance(code)) {
                method.invoke(component, code);
                return;
            }
            if (parameterType.isPrimitive()) {
                continue;
            }
            final Object converted = convert(parameterType, code);
            if (converted != null) {
                method.invoke(component, converted);
                return;
            }
        }
        throw new AssertionError("the component provides no usable setCode(..) method");
    }

    private static Object convert(final Class<?> targetType, final String value) throws Exception {
        if (targetType == String.class) {
            return value;
        }
        if (targetType.isEnum()) {
            return targetType.getMethod("valueOf", String.class).invoke(null, value);
        }
        try {
            return targetType.getConstructor(String.class).newInstance(value);
        } catch (final NoSuchMethodException ignored) {
            // no (String) constructor - fall back to a static factory method below
        }
        for (final Method method : targetType.getMethods()) {
            if (Modifier.isStatic(method.getModifiers())
                    && method.getParameterCount() == 1
                    && method.getParameterTypes()[0] == String.class
                    && targetType.isAssignableFrom(method.getReturnType())) {
                return method.invoke(null, value);
            }
        }
        return null;
    }
}
