package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

import org.hl7.fhir.r4.model.Coding;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

/**
 * Tests de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4#getValue().
 *
 * The wrapped component is the concept map element component that carries the value[x]
 * (e.g. ConceptMap.ConceptMapGroupComponent.ConceptMapGroupComponentElementComponent);
 * it is resolved from the accessor's constructor so the test stays bound to the real signature.
 */
public class ConceptPropertyComponentAccessorR4_getValue_2_STest {

    private static Coding sampleCoding() {
        return new Coding("http://terminology.hl7.org/CodeSystem/example", "test-code", "Test Display");
    }

    @Test
    public void testGetValue() throws Exception {
        Class<?> componentType = componentType();

        // A concept property component without any value[x] must not deliver a value accessor.
        Object emptyProperty = newComponent(componentType);

        ConceptPropertyComponentAccessorR4 emptyAccessor = newAccessor(emptyProperty);

        Optional<?> emptyValue = emptyAccessor.getValue();
        assertNotNull("getValue() must always return an Optional", emptyValue);
        assertFalse("an empty value[x] must result in an empty Optional", emptyValue.isPresent());

        // A concept property component carrying a value[x] must deliver the corresponding accessor.
        Object property = newComponent(componentType);
        assignValue(property, sampleCoding());

        ConceptPropertyComponentAccessorR4 accessor = newAccessor(property);

        Optional<?> value = accessor.getValue();

        assertNotNull("getValue() must always return an Optional", value);
        assertTrue("a set value[x] must be wrapped into an accessor", value.isPresent());
        assertNotNull("the delivered value accessor must not be null", value.get());
    }

    // ------------------------------------------------------------------ helpers

    private static Constructor<?> accessorConstructor() {
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : ConceptPropertyComponentAccessorR4.class.getConstructors()) {
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length == 2 && IAccessorCache.class.isAssignableFrom(parameters[1])) {
                return candidate;
            }
            if (fallback == null && parameters.length > 0) {
                fallback = candidate;
            }
        }
        if (fallback == null) {
            throw new IllegalStateException("ConceptPropertyComponentAccessorR4 exposes no usable constructor");
        }
        return fallback;
    }

    private static Class<?> componentType() {
        for (Class<?> parameter : accessorConstructor().getParameterTypes()) {
            if (!IAccessorCache.class.isAssignableFrom(parameter)) {
                return parameter;
            }
        }
        throw new IllegalStateException("ConceptPropertyComponentAccessorR4 does not accept a wrapped component");
    }

    private static Object newComponent(Class<?> componentType) throws Exception {
        return componentType.getDeclaredConstructor().newInstance();
    }

    private static ConceptPropertyComponentAccessorR4 newAccessor(Object component) throws Exception {
        Constructor<?> constructor = accessorConstructor();
        Class<?>[] parameters = constructor.getParameterTypes();
        Object[] arguments = new Object[parameters.length];
        for (int i = 0; i < parameters.length; i++) {
            if (IAccessorCache.class.isAssignableFrom(parameters[i])) {
                arguments[i] = accessorCache();
            } else if (i == 0) {
                arguments[i] = component;
            } else {
                arguments[i] = null;
            }
        }
        return (ConceptPropertyComponentAccessorR4) constructor.newInstance(arguments);
    }

    private static void assignValue(Object component, Coding coding) throws Exception {
        for (Method method : component.getClass().getMethods()) {
            Class<?>[] parameters = method.getParameterTypes();
            if (parameters.length == 1
                    && Coding.class.isAssignableFrom(parameters[0])
                    && method.getName().startsWith("setValue")) {
                method.invoke(component, coding);
                return;
            }
        }
        fail("unable to set a value[x] on " + component.getClass().getName());
    }

    private static IAccessorCache accessorCache() {
        final Class<?> typeAccessor = typeAccessorClass();
        return Mockito.mock(IAccessorCache.class, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                Object fallback = Mockito.RETURNS_DEFAULTS.answer(invocation);
                Class<?> returnType = invocation.getMethod().getReturnType();
                if (fallback == null && typeAccessor != null && typeAccessor.isAssignableFrom(returnType)) {
                    return Mockito.mock(typeAccessor);
                }
                if (fallback == null && Optional.class.isAssignableFrom(returnType)) {
                    return Optional.empty();
                }
                return fallback;
            }
        });
    }

    private static Class<?> typeAccessorClass() {
        String[] candidates = {"de.fhlintstone.accessors.ITypeAccessor", "de.fhlintstone.accessors.model.ITypeAccessor"};
        for (String candidate : candidates) {
            try {
                return Class.forName(candidate);
            } catch (ClassNotFoundException ignored) {
                // try the next candidate
            }
        }
        return null;
    }
}
