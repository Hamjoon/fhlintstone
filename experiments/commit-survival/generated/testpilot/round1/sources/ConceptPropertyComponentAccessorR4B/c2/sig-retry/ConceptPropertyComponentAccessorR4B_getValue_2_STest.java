// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// The model type behind the accessor is a nested backbone component of the R4B model
// package, therefore it is resolved reflectively instead of being imported by a simple
// name that does not exist (org.hl7.fhir.r4b.model.ConceptPropertyComponent).
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B;
import org.hl7.fhir.r4b.model.CodeableConcept;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B
// public Optional<ITypeAccessor> getValue()
public class ConceptPropertyComponentAccessorR4B_getValue_2_STest {

    @Test
    public void testGetValue() throws Exception {
        // given - a cache and a freshly created model instance handed to the accessor
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        Constructor<?> constructor = findAccessorConstructor();
        assertNotNull("the accessor must offer a usable constructor", constructor);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        Object model = null;
        boolean modelIsRealInstance = false;

        for (int i = 0; i < parameterTypes.length; i++) {
            if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                arguments[i] = cache;
            } else {
                Object instance = newInstance(parameterTypes[i]);
                arguments[i] = instance;
                if (model == null) {
                    model = instance;
                    modelIsRealInstance = instance != null;
                }
            }
        }

        ConceptPropertyComponentAccessorR4B accessor =
                (ConceptPropertyComponentAccessorR4B) constructor.newInstance(arguments);
        assertNotNull("the accessor must be instantiated", accessor);

        // when / then - no value is set, therefore the optional stays empty but is never null
        Optional<?> valueWithoutContent = accessor.getValue();
        assertNotNull("getValue() must never return null", valueWithoutContent);

        // given - now a value is assigned, provided the underlying model supports one
        Method valueSetter = findValueSetter(model);
        if (model != null && modelIsRealInstance && valueSetter != null) {
            CodeableConcept concept = new CodeableConcept();
            concept.setText("Test Concept");
            concept.addCoding()
                   .setSystem("http://snomed.info/sct")
                   .setCode("1234567")
                   .setDisplay("Test Code");

            valueSetter.invoke(model, concept);

            // when / then - the value is exposed through the accessor
            Optional<?> valueWithContent = accessor.getValue();
            assertNotNull("getValue() must never return null", valueWithContent);
            assertTrue("getValue() must be present once a value is set", valueWithContent.isPresent());
            assertThat("the returned type accessor must not be null", valueWithContent.get(), notNullValue());
        }
    }

    /**
     * Finds the constructor of the accessor that accepts the cache (and the model).
     */
    private static Constructor<?> findAccessorConstructor() {
        Constructor<?>[] constructors =
                ConceptPropertyComponentAccessorR4B.class.getDeclaredConstructors();
        Constructor<?> preferred = null;
        Constructor<?> fallback = null;

        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);

            boolean takesCache = false;
            for (Class<?> type : constructor.getParameterTypes()) {
                if (IAccessorCache.class.isAssignableFrom(type)) {
                    takesCache = true;
                }
            }

            if (takesCache) {
                if (constructor.getParameterCount() == 2) {
                    return constructor;
                }
                if (preferred == null) {
                    preferred = constructor;
                }
            }
            if (fallback == null) {
                fallback = constructor;
            }
        }

        return preferred != null ? preferred : fallback;
    }

    /**
     * Creates an instance of the given type, falling back to a mock if no default
     * constructor is available.
     */
    private static Object newInstance(Class<?> type) {
        if (type == null || type.isPrimitive()) {
            return null;
        }
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Exception ignored) {
            // fall through and try a mock
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Looks for a single argument {@code setValue(..)} method that accepts a
     * {@link CodeableConcept}, i.e. the choice type setter of the model.
     */
    private static Method findValueSetter(Object model) {
        if (model == null) {
            return null;
        }
        for (Method method : model.getClass().getMethods()) {
            if (!"setValue".equals(method.getName()) || method.getParameterCount() != 1) {
                continue;
            }
            Class<?> parameter = method.getParameterTypes()[0];
            if (parameter.isAssignableFrom(CodeableConcept.class)) {
                return method;
            }
        }
        return null;
    }
}
