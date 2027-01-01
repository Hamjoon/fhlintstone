// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.List;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public void addAttribute(ITypeAttribute attribute)
// public void addAttribute(ITypeAttribute attribute) {
//         this.attributeList.add(attribute);
//     }
public class TypeInformation_addAttribute_4_SBTest {

    @Test
    public void testAddAttribute() throws Exception {
        // arrange
        TypeInformation typeInformation = createTypeInformation();
        ITypeAttribute firstAttribute = Mockito.mock(ITypeAttribute.class);
        ITypeAttribute secondAttribute = Mockito.mock(ITypeAttribute.class);

        // act
        typeInformation.addAttribute(firstAttribute);
        typeInformation.addAttribute(secondAttribute);

        // assert
        List<ITypeAttribute> attributes = attributeList(typeInformation);
        assertNotNull("the attribute list must be available", attributes);
        assertThat(attributes, Matchers.hasItem(firstAttribute));
        assertThat(attributes, Matchers.hasItem(secondAttribute));
        assertThat(attributes, Matchers.hasItems(firstAttribute, secondAttribute));
        assertTrue("the added attributes must keep their insertion order",
                attributes.indexOf(firstAttribute) < attributes.indexOf(secondAttribute));
    }

    /**
     * Creates an instance of the class under test without depending on the concrete
     * constructor signature: the constructor with the least parameters is used and every
     * parameter is filled with a mock (or a primitive default value).
     */
    private static TypeInformation createTypeInformation() throws Exception {
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : TypeInformation.class.getDeclaredConstructors()) {
            if (constructor == null
                    || candidate.getParameterCount() < constructor.getParameterCount()) {
                constructor = candidate;
            }
        }
        assertNotNull("TypeInformation must declare at least one constructor", constructor);
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createArgument(parameterTypes[i]);
        }
        return (TypeInformation) constructor.newInstance(arguments);
    }

    private static Object createArgument(Class<?> type) {
        if (!type.isPrimitive()) {
            try {
                return Mockito.mock(type);
            } catch (Throwable unsupported) {
                return null;
            }
        }
        if (boolean.class.equals(type)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(type)) {
            return (byte) 0;
        }
        if (short.class.equals(type)) {
            return (short) 0;
        }
        if (char.class.equals(type)) {
            return (char) 0;
        }
        if (int.class.equals(type)) {
            return Integer.valueOf(0);
        }
        if (long.class.equals(type)) {
            return Long.valueOf(0L);
        }
        if (float.class.equals(type)) {
            return Float.valueOf(0f);
        }
        if (double.class.equals(type)) {
            return Double.valueOf(0d);
        }
        return null;
    }

    /**
     * Reads the internal attribute list of the given instance.
     */
    @SuppressWarnings("unchecked")
    private static List<ITypeAttribute> attributeList(TypeInformation typeInformation)
            throws Exception {
        Field field = TypeInformation.class.getDeclaredField("attributeList");
        field.setAccessible(true);
        Object value = field.get(typeInformation);
        assertNotNull("attributeList must be initialised", value);
        return (List<ITypeAttribute>) value;
    }
}
