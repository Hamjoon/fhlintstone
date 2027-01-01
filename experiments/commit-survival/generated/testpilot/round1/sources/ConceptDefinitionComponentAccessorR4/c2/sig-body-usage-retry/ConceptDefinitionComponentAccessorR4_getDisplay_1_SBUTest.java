package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Optional;

import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConceptDefinitionComponentAccessorR4_getDisplay_1_SBUTest {

    /**
     * The accessor under test requires an {@code IAccessorCache} in addition to the
     * {@link CodeSystem.ConceptDefinitionComponent}. Since the cache is an infrastructure
     * collaborator (and not the subject of this test) it is supplied as a harmless stub,
     * resolved reflectively so that the test does not depend on the concrete cache type.
     */
    private static ConceptDefinitionComponentAccessorR4 createAccessor(
            CodeSystem.ConceptDefinitionComponent component) throws Exception {

        Constructor<?> chosen = null;
        for (Constructor<?> candidate : ConceptDefinitionComponentAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length >= 1
                    && CodeSystem.ConceptDefinitionComponent.class.equals(parameterTypes[parameterTypes.length - 1])) {
                chosen = candidate;
                break;
            }
        }
        if (chosen == null) {
            throw new IllegalStateException(
                    "No constructor accepting a ConceptDefinitionComponent (plus an IAccessorCache) was found");
        }

        chosen.setAccessible(true);
        Class<?>[] parameterTypes = chosen.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            if (i == parameterTypes.length - 1) {
                arguments[i] = component;
            } else {
                arguments[i] = createStub(parameterTypes[i]);
            }
        }
        return (ConceptDefinitionComponentAccessorR4) chosen.newInstance(arguments);
    }

    private static Object createStub(Class<?> type) throws Exception {
        if (type == null || type.equals(Object.class)) {
            return null;
        }
        if (type.isInterface()) {
            return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] { type },
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) {
                            return defaultValue(method.getReturnType());
                        }
                    });
        }
        try {
            Constructor<?> ctor = type.getDeclaredConstructor();
            ctor.setAccessible(true);
            return ctor.newInstance();
        } catch (Exception ignored) {
            return null;
        }
    }

    private static Object defaultValue(Class<?> returnType) {
        if (returnType == null || !returnType.isPrimitive()) {
            return null;
        }
        if (boolean.class.equals(returnType)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(returnType)) {
            return (byte) 0;
        }
        if (short.class.equals(returnType)) {
            return (short) 0;
        }
        if (char.class.equals(returnType)) {
            return (char) 0;
        }
        if (int.class.equals(returnType)) {
            return Integer.valueOf(0);
        }
        if (long.class.equals(returnType)) {
            return Long.valueOf(0L);
        }
        if (float.class.equals(returnType)) {
            return Float.valueOf(0f);
        }
        return Double.valueOf(0d);
    }

    @Test
    public void testGetDisplay() throws Exception {
        // --- case 1: the concept definition component carries a display value ---
        CodeSystem.ConceptDefinitionComponent conceptWithDisplay = new CodeSystem.ConceptDefinitionComponent();
        conceptWithDisplay.setCode("BLACK");
        conceptWithDisplay.setDisplay("Black (#000000FF)");

        ConceptDefinitionComponentAccessorR4 accessor = createAccessor(conceptWithDisplay);

        Optional<String> display = accessor.getDisplay();

        assertTrue("getDisplay() must return a present Optional when the concept has a display",
                display.isPresent());
        assertEquals("Black (#000000FF)", display.get());
        assertThat(display, Matchers.equalTo(Optional.of("Black (#000000FF)")));

        // --- case 2: the concept definition component has no display value ---
        CodeSystem.ConceptDefinitionComponent conceptWithoutDisplay = new CodeSystem.ConceptDefinitionComponent();
        conceptWithoutDisplay.setCode("WHITE");

        ConceptDefinitionComponentAccessorR4 emptyAccessor = createAccessor(conceptWithoutDisplay);

        Optional<String> emptyDisplay = emptyAccessor.getDisplay();

        assertFalse("getDisplay() must return an empty Optional when the concept has no display",
                emptyDisplay.isPresent());
        assertThat(emptyDisplay, Matchers.equalTo(Optional.<String>empty()));
    }
}
