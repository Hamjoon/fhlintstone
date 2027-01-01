// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.ClassData;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

public class ClassData_addAttribute_2_SBDTest {

    @Test
    public void testAddAttribute() throws Exception {
        // Create the object under test without relying on one concrete constructor signature.
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : ClassData.class.getDeclaredConstructors()) {
            if (constructor == null || candidate.getParameterCount() < constructor.getParameterCount()) {
                constructor = candidate;
            }
        }
        assertNotNull("ClassData must provide a usable constructor", constructor);
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            if (parameterTypes[i] == String.class) {
                arguments[i] = "TestStructureDefinition";
            } else if (parameterTypes[i] == boolean.class) {
                arguments[i] = Boolean.FALSE;
            } else if (parameterTypes[i] == int.class) {
                arguments[i] = 0;
            } else if (parameterTypes[i] == long.class) {
                arguments[i] = 0L;
            } else if (parameterTypes[i].isArray()) {
                arguments[i] = Array.newInstance(parameterTypes[i].getComponentType(), 0);
            }
        }

        ClassData classData = (ClassData) constructor.newInstance(arguments);

        IClassAttribute firstAttribute = mock(IClassAttribute.class);
        IClassAttribute secondAttribute = mock(IClassAttribute.class);

        // exercise the method under test
        classData.addAttribute(firstAttribute);
        classData.addAttribute(secondAttribute);

        // read the internal attribute collection of the class under test
        Field attributeListField = null;
        for (Class<?> type = ClassData.class; type != null && attributeListField == null; type = type.getSuperclass()) {
            try {
                attributeListField = type.getDeclaredField("attributeList");
            } catch (NoSuchFieldException ignored) {
                // continue with the next class of the hierarchy
            }
        }
        assertNotNull("ClassData has to keep its attributes in 'attributeList'", attributeListField);
        attributeListField.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<IClassAttribute> attributeList = (List<IClassAttribute>) attributeListField.get(classData);

        assertNotNull("The attribute list must be initialised", attributeList);
        assertThat("both added attributes have to be stored", attributeList, hasSize(2));
        assertThat(attributeList, hasItems(firstAttribute, secondAttribute));
    }
}
