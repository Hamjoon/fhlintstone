// Use this package and copy the imports your test needs.
package de.fhlintstone.generator;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

// Copy the imports your test needs.
import de.fhlintstone.generator.GeneratedTypeNameRegistry;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests {@link GeneratedTypeNameRegistry#getNestedClassName(URI, String)}.
 */
public class GeneratedTypeNameRegistry_getNestedClassName_4_STest {

    private static final URI PATIENT_URI = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
    private static final URI UNREGISTERED_URI = URI.create("http://hl7.org/fhir/StructureDefinition/NotRegistered");
    private static final String ELEMENT_ID = "Patient.identifier";
    private static final String UNREGISTERED_ELEMENT_ID = "NotRegistered.element";

    @Test
    public void testGetNestedClassName() {
        GeneratedTypeNameRegistry registry = newRegistry();

        // Lookup of a (possibly registered) nested element of the given parent resource.
        Optional<?> nestedClassName = registry.getNestedClassName(PATIENT_URI, ELEMENT_ID);

        assertThat("getNestedClassName() must never return null", nestedClassName, Matchers.notNullValue());
        nestedClassName.ifPresent(className ->
                assertThat("a resolved nested class name must not be blank",
                        className.toString(), Matchers.not(Matchers.emptyString())));

        // Lookup of an element which is not registered below the given parent must not blow up either.
        Optional<?> unregistered = registry.getNestedClassName(UNREGISTERED_URI, UNREGISTERED_ELEMENT_ID);

        assertThat("an unregistered lookup must return an Optional as well", unregistered, Matchers.notNullValue());
    }

    /**
     * Creates the registry under test. The concrete constructor signature is not part of the
     * behaviour under test, therefore the instance is created reflectively, feeding every
     * constructor parameter with a mocked (or otherwise sensible) collaborator. As a last resort
     * an instance is created without invoking any constructor at all, so that the real
     * {@code getNestedClassName(..)} implementation is still exercised.
     */
    private static GeneratedTypeNameRegistry newRegistry() {
        final Object[] collaborators = {
                Mockito.mock(ProcessConfiguration.class),
                Mockito.mock(StructureDefinitionClassConfiguration.class),
                Mockito.mock(ValueSetEnumConfiguration.class)
        };

        Constructor<?>[] constructors = GeneratedTypeNameRegistry.class.getDeclaredConstructors();
        Arrays.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> first, Constructor<?> second) {
                return Integer.compare(first.getParameterCount(), second.getParameterCount());
            }
        });

        for (Constructor<?> constructor : constructors) {
            Object[] arguments;
            try {
                arguments = resolveArguments(constructor.getParameterTypes(), collaborators);
            } catch (IllegalArgumentException unsupported) {
                continue; // this constructor cannot be satisfied
            }
            try {
                constructor.setAccessible(true);
                return (GeneratedTypeNameRegistry) constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next candidate constructor
            }
        }

        return Mockito.mock(GeneratedTypeNameRegistry.class, Mockito.CALLS_REAL_METHODS);
    }

    private static Object[] resolveArguments(Class<?>[] parameterTypes, Object[] collaborators) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = resolveArgument(parameterTypes[i], collaborators);
        }
        return arguments;
    }

    private static Object resolveArgument(Class<?> type, Object[] collaborators) {
        for (Object collaborator : collaborators) {
            if (type.isInstance(collaborator)) {
                return collaborator;
            }
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('\0');
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0.0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0.0d);
        }
        if (type == String.class) {
            return "";
        }
        if (type == URI.class) {
            return PATIENT_URI;
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<Object, Object>();
        }
        if (HashSet.class.isAssignableFrom(type)) {
            return new HashSet<Object>();
        }
        if (Set.class.isAssignableFrom(type) || Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (type.isInterface() || !Modifier.isFinal(type.getModifiers())) {
            try {
                return Mockito.mock(type);
            } catch (Throwable ignored) {
                // not mockable - report the type as unsupported below
            }
        }
        throw new IllegalArgumentException("Cannot create a value for parameter of type " + type);
    }
}
