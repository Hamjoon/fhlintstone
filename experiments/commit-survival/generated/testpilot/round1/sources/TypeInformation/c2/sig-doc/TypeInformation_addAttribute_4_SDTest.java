// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation#addAttribute(ITypeAttribute).
 */
public class TypeInformation_addAttribute_4_SDTest {

    @Test
    public void testAddAttribute() throws Exception {
        TypeInformation typeInformation = newTypeInformation();

        ITypeAttribute attribute = Mockito.mock(ITypeAttribute.class);
        assertNotNull("The test attribute could not be created.", attribute);

        List<ITypeAttribute> attributesBeforeAdding = attributesOf(typeInformation);
        int sizeBeforeAdding = attributesBeforeAdding.size();

        typeInformation.addAttribute(attribute);

        List<ITypeAttribute> attributesAfterAdding = attributesOf(typeInformation);

        assertEquals("Exactly one attribute was added to the type information.",
                sizeBeforeAdding + 1, attributesAfterAdding.size());
        assertTrue("The added attribute is part of the type information.",
                attributesAfterAdding.contains(attribute));
        assertThat(attributesAfterAdding, Matchers.hasItem(attribute));
    }

    /**
     * Creates a type information instance without knowing the concrete constructor signature.
     */
    private static TypeInformation newTypeInformation() throws Exception {
        Exception lastFailure = null;
        for (Constructor<?> constructor : TypeInformation.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = argumentFor(parameterTypes[i]);
            }
            try {
                return (TypeInformation) constructor.newInstance(arguments);
            } catch (Exception e) {
                lastFailure = e;
            }
        }
        throw new AssertionError("Unable to instantiate " + TypeInformation.class.getName(), lastFailure);
    }

    private static Object argumentFor(Class<?> type) {
        if (type == String.class) {
            return "TestType";
        }
        if (type == Class.class) {
            return Object.class;
        }
        if (type.isInterface()) {
            return Mockito.mock(type);
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants != null && constants.length > 0 ? constants[0] : null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0F);
        }
        if (type == double.class) {
            return Double.valueOf(0D);
        }
        if (type == char.class) {
            return Character.valueOf((char) 0);
        }
        try {
            return type.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Reads the currently registered attributes of the given type information.
     */
    private static List<ITypeAttribute> attributesOf(TypeInformation typeInformation) throws Exception {
        Method accessor = findAccessor(typeInformation, true);
        if (accessor == null) {
            accessor = findAccessor(typeInformation, false);
        }
        if (accessor == null) {
            throw new AssertionError("TypeInformation does not provide access to its attributes.");
        }
        Object value = accessor.invoke(typeInformation);
        Collection<?> values;
        if (value instanceof Collection) {
            values = (Collection<?>) value;
        } else if (value instanceof Map) {
            values = ((Map<?, ?>) value).values();
        } else {
            throw new AssertionError("Unexpected attribute container: " + value);
        }
        List<ITypeAttribute> attributes = new ArrayList<ITypeAttribute>();
        for (Object element : values) {
            attributes.add((ITypeAttribute) element);
        }
        return attributes;
    }

    private static Method findAccessor(TypeInformation typeInformation, boolean attributeNameOnly) {
        for (Method method : TypeInformation.class.getMethods()) {
            if (method.getParameterTypes().length != 0) {
                continue;
            }
            if (!Collection.class.isAssignableFrom(method.getReturnType())
                    && !Map.class.isAssignableFrom(method.getReturnType())) {
                continue;
            }
            if (attributeNameOnly && !method.getName().toLowerCase().contains("attribute")) {
                continue;
            }
            return method;
        }
        return null;
    }
}
