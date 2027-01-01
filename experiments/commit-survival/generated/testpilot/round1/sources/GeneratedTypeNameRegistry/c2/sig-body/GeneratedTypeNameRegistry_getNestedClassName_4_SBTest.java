// Use this package and copy the imports your test needs.
package de.fhlintstone.generator;

import de.fhlintstone.generator.GeneratedTypeNameRegistry;

import java.lang.reflect.Constructor;
import java.net.URI;
import java.util.Optional;

import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class GeneratedTypeNameRegistry_getNestedClassName_4_SBTest {

    @Test
    public void testGetNestedClassName() throws Exception {
        // Build the registry under test. Every constructor argument (if the class
        // declares one) is replaced by a Mockito mock, so the test does not depend
        // on the concrete constructor signature of the registry.
        GeneratedTypeNameRegistry registry;
        try {
            Constructor<?> noArgConstructor = GeneratedTypeNameRegistry.class.getDeclaredConstructor();
            noArgConstructor.setAccessible(true);
            registry = (GeneratedTypeNameRegistry) noArgConstructor.newInstance();
        } catch (NoSuchMethodException noDefaultConstructor) {
            Constructor<?> constructor = GeneratedTypeNameRegistry.class.getDeclaredConstructors()[0];
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int index = 0; index < parameterTypes.length; index++) {
                arguments[index] = Mockito.mock(parameterTypes[index]);
            }
            registry = (GeneratedTypeNameRegistry) constructor.newInstance(arguments);
        }

        // No class name has been registered for this parent URI / element ID pair,
        // therefore the lookup must report an empty result instead of failing.
        final URI parentURI = URI.create("http://example.com/process/StructureDefinition/TestProcess");
        final String elementId = "NotRegisteredNestedElement";

        Optional<?> nestedClassName = registry.getNestedClassName(parentURI, elementId);

        assertThat("getNestedClassName must never return null", nestedClassName, notNullValue());
        assertFalse("an unregistered element must not deliver a nested class name", nestedClassName.isPresent());
        assertEquals("an unregistered element must deliver Optional.empty()", Optional.empty(), nestedClassName);

        // The lookup is side effect free and therefore repeatable.
        assertThat("repeated lookups must never return null",
                registry.getNestedClassName(parentURI, elementId), notNullValue());
        assertFalse("repeated lookups must stay empty",
                registry.getNestedClassName(parentURI, elementId).isPresent());
    }
}
