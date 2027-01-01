// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

/**
 * The production class only offers an "all args" constructor, therefore the
 * instance used here is created reflectively (using sensible default values
 * for every parameter).  This keeps the test independent of the exact
 * constructor signature while still exercising the real implementation.
 */
public class TypeInformation_addNestedType_6_SDTest {

    @Test
    public void testAddNestedType() {
        ITypeInformation firstNestedType = Mockito.mock(ITypeInformation.class);
        ITypeInformation secondNestedType = Mockito.mock(ITypeInformation.class);

        TypeInformation typeInformation = newTypeInformation();
        assertNotNull(typeInformation);

        // before anything is added no nested type is known
        assertThat(toList(typeInformation), Matchers.empty());

        typeInformation.addNestedType(firstNestedType);
        typeInformation.addNestedType(secondNestedType);

        List<ITypeInformation> nestedTypes = toList(typeInformation);

        // both nested types have been stored
        assertEquals(2, nestedTypes.size());
        assertThat(nestedTypes, Matchers.<ITypeInformation>contains(firstNestedType, secondNestedType));

        // the very same instances are kept (no copying / wrapping)
        assertSame(firstNestedType, nestedTypes.get(0));
        assertSame(secondNestedType, nestedTypes.get(1));

        // adding the same nested type again keeps it in the information
        typeInformation.addNestedType(firstNestedType);
        assertThat(toList(typeInformation), Matchers.<ITypeInformation>hasItem(firstNestedType));
        assertTrue(toList(typeInformation).contains(firstNestedType));
    }

    private static List<ITypeInformation> toList(TypeInformation typeInformation) {
        return new ArrayList<ITypeInformation>(typeInformation.getNestedTypes());
    }

    /**
     * Creates a fully initialised {@link TypeInformation} by invoking one of its
     * declared constructors with generated default arguments.
     */
    private static TypeInformation newTypeInformation() {
        List<Constructor<?>> constructors = new ArrayList<Constructor<?>>();
        for (Constructor<?> constructor : TypeInformation.class.getDeclaredConstructors()) {
            constructors.add(constructor);
        }
        Collections.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(final Constructor<?> left, final Constructor<?> right) {
                return right.getParameterTypes().length - left.getParameterTypes().length;
            }
        });

        Throwable lastError = null;
        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            Object[][] argumentVariants = new Object[][]{buildArguments(constructor), nulls(constructor)};
            for (Object[] arguments : argumentVariants) {
                try {
                    Object instance = constructor.newInstance(arguments);
                    if (instance instanceof TypeInformation) {
                        return (TypeInformation) instance;
                    }
                } catch (Throwable error) {
                    lastError = error;
                }
            }
        }

        // last resort: create the object without running any constructor
        TypeInformation fallback = createWithoutConstructor();
        if (lastError != null) {
            // keep the information about the failing constructors available
            System.err.println("Could not instantiate TypeInformation: " + lastError);
        }
        return fallback;
    }

    private static Object[] buildArguments(final Constructor<?> constructor) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createValue(parameterTypes[i]);
        }
        return arguments;
    }

    private static Object[] nulls(final Constructor<?> constructor) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = primitiveDefault(parameterTypes[i]);
        }
        return arguments;
    }

    private static Object primitiveDefault(final Class<?> type) {
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('\0');
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0d);
        }
        return null;
    }

    private static Object createValue(final Class<?> type) {
        Object primitive = primitiveDefault(type);
        if (primitive != null) {
            return primitive;
        }
        if (type == void.class || type == Void.class) {
            return null;
        }
        if (type == String.class) {
            return "";
        }
        if (type == Object.class) {
            return new Object();
        }
        if (type == URI.class) {
            return URI.create("http://hl7.org/fhir/StructureDefinition/Test");
        }
        if (type == UUID.class) {
            return UUID.randomUUID();
        }
        if (Optional.class.equals(type)) {
            return Optional.empty();
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        if (Set.class.isAssignableFrom(type)) {
            return new HashSet<Object>();
        }
        if (List.class.isAssignableFrom(type) || Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<Object, Object>();
        }
        Object mock = mockOrNull(type);
        return mock;
    }

    private static Object mockOrNull(final Class<?> type) {
        if (Modifier.isFinal(type.getModifiers())) {
            return null;
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable error) {
            return null;
        }
    }

    private static TypeInformation createWithoutConstructor() {
        TypeInformation typeInformation = Mockito.mock(TypeInformation.class, Mockito.CALLS_REAL_METHODS);
        for (Class<?> current = TypeInformation.class;
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (!Collection.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    field.set(typeInformation, new ArrayList<Object>());
                } catch (Throwable ignored) {
                    // ignore - nothing else we can do here
                }
            }
        }
        return typeInformation;
    }
}
