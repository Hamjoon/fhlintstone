// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.ClassData;
import de.fhlintstone.generator.structuredefinition.code.IClassAttribute;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.code.ClassData
// public void addAttribute(IClassAttribute attribute)
public class ClassData_addAttribute_2_STest {

    @Test
    public void testAddAttribute() throws Exception {
        ClassData classData = new ClassData();
        IClassAttribute attribute = Mockito.mock(IClassAttribute.class);
        assertNotNull("mock attribute must be created", attribute);

        // exercise the method under test
        classData.addAttribute(attribute);

        // the added attribute has to be kept by the ClassData instance:
        // look for it in every readable collection/array of the object
        List<String> holders = new ArrayList<String>();

        for (Method method : ClassData.class.getMethods()) {
            if (method.getParameterTypes().length != 0) {
                continue;
            }
            Object value;
            try {
                method.setAccessible(true);
                value = method.invoke(classData);
            } catch (Throwable ignored) {
                continue;
            }
            if (holds(value, attribute)) {
                holders.add(method.getName());
            }
        }

        for (Field field : ClassData.class.getDeclaredFields()) {
            field.setAccessible(true);
            Object value;
            try {
                value = field.get(classData);
            } catch (Throwable ignored) {
                continue;
            }
            if (holds(value, attribute)) {
                holders.add(field.getName());
            }
        }

        assertFalse("addAttribute() did not store the given attribute in the ClassData instance",
                holders.isEmpty());
    }

    private static boolean holds(Object container, Object attribute) {
        if (container == null) {
            return false;
        }
        if (container instanceof Collection) {
            return ((Collection<?>) container).contains(attribute);
        }
        if (container instanceof Map) {
            return ((Map<?, ?>) container).containsValue(attribute);
        }
        if (container.getClass().isArray()) {
            for (int i = 0; i < Array.getLength(container); i++) {
                if (attribute.equals(Array.get(container, i))) {
                    return true;
                }
            }
        }
        return false;
    }
}
