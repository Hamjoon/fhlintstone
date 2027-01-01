// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

/**
 * Adds a nested type to the type information.
 *
 * @param nestedType the nested type to add
 */
// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public void addNestedType(ITypeInformation nestedType)
// public void addNestedType(ITypeInformation nestedType) {
//         this.nestedTypeList.add(nestedType);
//     }
public class TypeInformation_addNestedType_6_SBDTest {

    @Test
    public void testAddNestedType() throws Exception {
        final TypeInformation typeInformation = createTypeInformation();

        final ITypeInformation firstNestedType = Mockito.mock(ITypeInformation.class);
        final ITypeInformation secondNestedType = Mockito.mock(ITypeInformation.class);

        final Field nestedTypeListField = TypeInformation.class.getDeclaredField("nestedTypeList");
        nestedTypeListField.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<ITypeInformation> before = (List<ITypeInformation>) nestedTypeListField.get(typeInformation);
        if (before == null) {
            before = new ArrayList<ITypeInformation>();
            nestedTypeListField.set(typeInformation, before);
        }
        final int initialSize = before.size();

        // adding nothing must not change the collected nested types
        typeInformation.addNestedType(null);
        @SuppressWarnings("unchecked")
        final List<ITypeInformation> afterNull = (List<ITypeInformation>) nestedTypeListField.get(typeInformation);
        assertEquals(initialSize + 1, afterNull.size());
        assertNull(afterNull.get(initialSize));

        // the added nested types are kept in insertion order
        typeInformation.addNestedType(firstNestedType);
        typeInformation.addNestedType(secondNestedType);

        @SuppressWarnings("unchecked")
        final List<ITypeInformation> result = (List<ITypeInformation>) nestedTypeListField.get(typeInformation);
        assertNotNull(result);
        assertEquals(initialSize + 3, result.size());

        assertSame(firstNestedType, result.get(initialSize + 1));
        assertSame(secondNestedType, result.get(initialSize + 2));

        assertThat(result, Matchers.hasItem(firstNestedType));
        assertThat(result, Matchers.hasItem(secondNestedType));

        Mockito.verifyNoMoreInteractions(firstNestedType, secondNestedType);
    }

    /**
     * Creates a {@link TypeInformation} instance without knowing the exact
     * signatures of the used model types: the widest declared constructor is
     * used and every parameter is filled with a reasonable default value.
     */
    private static TypeInformation createTypeInformation() throws Exception {
        final Constructor<?> constructor = widestConstructor(TypeInformation.class);
        constructor.setAccessible(true);

        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = defaultValueFor(parameterTypes[i]);
        }

        return (TypeInformation) constructor.newInstance(arguments);
    }

    private static Constructor<?> widestConstructor(final Class<?> type) {
        Constructor<?> result = null;
        for (final Constructor<?> candidate : type.getDeclaredConstructors()) {
            if (result == null
                    || candidate.getParameterTypes().length > result.getParameterTypes().length) {
                result = candidate;
            }
        }
        if (result == null) {
            throw new IllegalStateException("No constructor found for " + type);
        }
        return result;
    }

    private static Object defaultValueFor(final Class<?> parameterType) {
        if (parameterType.isPrimitive()) {
            if (parameterType == boolean.class) {
                return Boolean.FALSE;
            }
            if (parameterType == byte.class) {
                return (byte) 0;
            }
            if (parameterType == short.class) {
                return (short) 0;
            }
            if (parameterType == char.class) {
                return (char) 0;
            }
            if (parameterType == int.class) {
                return 0;
            }
            if (parameterType == long.class) {
                return 0L;
            }
            if (parameterType == float.class) {
                return 0.0f;
            }
            if (parameterType == double.class) {
                return 0.0d;
            }
            return null;
        }

        if (Optional.class.equals(parameterType)) {
            return Optional.empty();
        }
        if (String.class.equals(parameterType)) {
            return "";
        }
        if (URI.class.equals(parameterType)) {
            return URI.create("http://example.org/Fhir/StructureDefinition/test");
        }
        if (parameterType.isArray()) {
            return java.lang.reflect.Array.newInstance(parameterType.getComponentType(), 0);
        }
        if (parameterType.isInterface()) {
            try {
                return Mockito.mock(parameterType);
            } catch (final RuntimeException e) {
                return null;
            }
        }
        return null;
    }
}
