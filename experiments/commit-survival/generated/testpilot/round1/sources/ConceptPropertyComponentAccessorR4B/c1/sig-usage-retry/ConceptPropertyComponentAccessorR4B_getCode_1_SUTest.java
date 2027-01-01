// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.hamcrest.Matchers;
import org.mockito.Mockito;

/**
 * Tests for {@link ConceptPropertyComponentAccessorR4B#getCode()}.
 *
 * <p>The concrete type of the concept property component that is handed to the accessor is not
 * resolvable from this compilation unit, so the component instance is created reflectively based
 * on the accessor's own constructor signature. This keeps the test independent of the exact
 * package/name of the component type while still exercising the real accessor behaviour.</p>
 */
public class ConceptPropertyComponentAccessorR4B_getCode_1_SUTest {

    private static final String CODE = "http://example.org/fhir/CodeSystem/example#example-code";

    @Test
    public void testGetCode() throws Exception {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // given: a concept property component that carries a code
        final Object component = newComponent();
        setCode(component, CODE);

        final ConceptPropertyComponentAccessorR4B accessor = newAccessor(component, cache);

        // when: the code is read through the accessor
        final Optional<String> code = accessor.getCode();

        // then: the configured code is returned wrapped in an optional
        assertNotNull("getCode() must never return null", code);
        assertTrue("getCode() must be present when a code is set", code.isPresent());
        assertThat(code.get(), Matchers.equalTo(CODE));

        // and: a component without any code results in an empty optional
        final Object emptyComponent = newComponent();
        final ConceptPropertyComponentAccessorR4B emptyAccessor = newAccessor(emptyComponent, cache);

        final Optional<String> emptyCode = emptyAccessor.getCode();
        assertNotNull("getCode() must never return null", emptyCode);
        assertFalse("getCode() must be empty when no code is set", emptyCode.isPresent());
        assertThat(emptyCode, Matchers.equalTo(Optional.<String>empty()));
    }

    private static ConceptPropertyComponentAccessorR4B newAccessor(final Object component,
            final IAccessorCache cache) throws Exception {
        final Constructor<?> constructor = accessorConstructor();
        constructor.setAccessible(true);

        final Class<?>[] parameters = constructor.getParameterTypes();
        final Object[] arguments = new Object[parameters.length];
        for (int i = 0; i < parameters.length; i++) {
            arguments[i] = IAccessorCache.class.isAssignableFrom(parameters[i]) ? cache : component;
        }

        return (ConceptPropertyComponentAccessorR4B) constructor.newInstance(arguments);
    }

    private static Constructor<?> accessorConstructor() {
        for (final Constructor<?> constructor
                : ConceptPropertyComponentAccessorR4B.class.getDeclaredConstructors()) {
            if (hasExactlyOneComponentParameter(constructor)) {
                return constructor;
            }
        }
        throw new IllegalStateException(
                "ConceptPropertyComponentAccessorR4B exposes no (component, cache) constructor");
    }

    private static boolean hasExactlyOneComponentParameter(final Constructor<?> constructor) {
        int componentParameters = 0;
        for (final Class<?> parameter : constructor.getParameterTypes()) {
            if (!IAccessorCache.class.isAssignableFrom(parameter)) {
                componentParameters++;
            }
        }
        return componentParameters == 1;
    }

    private static Object newComponent() throws Exception {
        final Class<?> type = componentType();
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            return Mockito.mock(type);
        }
        try {
            final Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (final ReflectiveOperationException | LinkageError e) {
            return Mockito.mock(type);
        }
    }

    private static Class<?> componentType() {
        final Class<?>[] parameters = accessorConstructor().getParameterTypes();
        for (final Class<?> parameter : parameters) {
            if (!IAccessorCache.class.isAssignableFrom(parameter)) {
                return parameter;
            }
        }
        throw new IllegalStateException("No component parameter found on the accessor constructor");
    }

    private static void setCode(final Object component, final String code) throws Exception {
        for (final Method method : component.getClass().getMethods()) {
            if (!"setCode".equals(method.getName()) || method.getParameterCount() != 1) {
                continue;
            }
            final Class<?> parameterType = method.getParameterTypes()[0];
            if (parameterType == String.class || parameterType.isInstance(code)) {
                method.invoke(component, code);
                return;
            }
        }

        // fallback: write the backing field directly
        Class<?> type = component.getClass();
        while (type != null && type != Object.class) {
            try {
                final Field field = type.getDeclaredField("code");
                field.setAccessible(true);
                field.set(component, code);
                return;
            } catch (final NoSuchFieldException e) {
                type = type.getSuperclass();
            }
        }

        throw new IllegalStateException("Could not set a code on " + component.getClass());
    }
}
