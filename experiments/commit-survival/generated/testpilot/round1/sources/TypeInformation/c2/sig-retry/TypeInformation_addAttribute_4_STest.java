package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public void addAttribute(ITypeAttribute attribute)
public class TypeInformation_addAttribute_4_STest {

    private static final int STRATEGY_NULLS = 0;
    private static final int STRATEGY_MOCKS = 1;
    private static final int STRATEGY_DEEP_STUBS = 2;

    @Test
    public void testAddAttribute() {
        ITypeAttribute firstAttribute = Mockito.mock(ITypeAttribute.class);
        ITypeAttribute secondAttribute = Mockito.mock(ITypeAttribute.class);

        TypeInformation typeInformation = newTypeInformation();

        typeInformation.addAttribute(firstAttribute);
        typeInformation.addAttribute(secondAttribute);

        assertThat(typeInformation.getAttributes(),
                Matchers.hasItems(firstAttribute, secondAttribute));
    }

    /**
     * TypeInformation has no no-argument constructor, so an instance is created
     * reflectively using the constructor with the most parameters. This keeps the
     * test independent of the exact signature (and packages) of the constructor
     * arguments.
     */
    private static TypeInformation newTypeInformation() {
        Constructor<?> constructor = constructorWithMostParameters(TypeInformation.class);
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Exception lastFailure = null;
        for (int strategy = STRATEGY_DEEP_STUBS; strategy >= STRATEGY_NULLS; strategy--) {
            try {
                return (TypeInformation) constructor.newInstance(arguments(parameterTypes, strategy));
            } catch (Exception failure) {
                lastFailure = failure;
            }
        }
        throw new AssertionError("Could not create an instance of TypeInformation.", lastFailure);
    }

    private static Constructor<?> constructorWithMostParameters(Class<?> type) {
        Constructor<?> best = null;
        for (Constructor<?> candidate : type.getDeclaredConstructors()) {
            if (!Modifier.isPublic(candidate.getModifiers())) {
                continue;
            }
            if (best == null
                    || candidate.getParameterTypes().length > best.getParameterTypes().length) {
                best = candidate;
            }
        }
        if (best == null) {
            for (Constructor<?> candidate : type.getDeclaredConstructors()) {
                if (best == null
                        || candidate.getParameterTypes().length > best.getParameterTypes().length) {
                    best = candidate;
                }
            }
        }
        if (best == null) {
            throw new AssertionError("TypeInformation declares no constructor.");
        }
        return best;
    }

    private static Object[] arguments(Class<?>[] parameterTypes, int strategy) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = argumentFor(parameterTypes[i], strategy);
        }
        return arguments;
    }

    private static Object argumentFor(Class<?> type, int strategy) {
        if (type.isPrimitive()) {
            if (type == boolean.class) {
                return Boolean.FALSE;
            }
            if (type == int.class) {
                return Integer.valueOf(0);
            }
            if (type == long.class) {
                return Long.valueOf(0L);
            }
            if (type == double.class) {
                return Double.valueOf(0d);
            }
            if (type == float.class) {
                return Float.valueOf(0f);
            }
            if (type == short.class) {
                return Short.valueOf((short) 0);
            }
            if (type == byte.class) {
                return Byte.valueOf((byte) 0);
            }
            return Character.valueOf((char) 0);
        }

        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }

        if (strategy == STRATEGY_NULLS) {
            return null;
        }

        if (Optional.class.isAssignableFrom(type)) {
            return Optional.empty();
        }
        if (type == String.class) {
            return "";
        }
        if (type == URI.class) {
            return URI.create("http://example.org/StructureDefinition/Test");
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }

        boolean mockable = type.isInterface()
                || (!Modifier.isAbstract(type.getModifiers()) && !Modifier.isFinal(type.getModifiers()));
        if (!mockable) {
            return null;
        }

        try {
            if (strategy == STRATEGY_DEEP_STUBS) {
                return Mockito.mock(type, Mockito.RETURNS_DEEP_STUBS);
            }
            return Mockito.mock(type);
        } catch (Throwable failure) {
            return null;
        }
    }
}
