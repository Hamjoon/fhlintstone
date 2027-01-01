// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.code.ClassAttribute;
import de.fhlintstone.accessors.implementations.IMappedType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;

// de.fhlintstone.generator.structuredefinition.code.ClassAttribute
// public boolean isMultiType()
// @Override
//     public boolean isMultiType() {
//         return this.modelTypes.size() > 1;
//     }
public class ClassAttribute_isMultiType_3_SBTest {

    @Test
    public void testIsMultiType() throws Exception {
        // Create an instance without relying on a specific public constructor.
        ClassAttribute attribute =
                Mockito.mock(ClassAttribute.class, Mockito.CALLS_REAL_METHODS);

        Field modelTypesField = findField(ClassAttribute.class, "modelTypes");
        assertNotNull("ClassAttribute is expected to provide a 'modelTypes' field",
                modelTypesField);
        modelTypesField.setAccessible(true);

        // no model types at all -> size() == 0 -> not a multi type
        modelTypesField.set(attribute, newCollection(modelTypesField.getType(), 0));
        assertFalse("An attribute without any model type must not be a multi type",
                attribute.isMultiType());

        // exactly one model type -> size() == 1 -> still not a multi type
        modelTypesField.set(attribute, newCollection(modelTypesField.getType(), 1));
        assertFalse("An attribute with exactly one model type must not be a multi type",
                attribute.isMultiType());

        // more than one model type -> size() > 1 -> multi type
        modelTypesField.set(attribute, newCollection(modelTypesField.getType(), 2));
        assertTrue("An attribute with more than one model type must be a multi type",
                attribute.isMultiType());

        // three model types -> still a multi type
        modelTypesField.set(attribute, newCollection(modelTypesField.getType(), 3));
        assertTrue("An attribute with more than one model type must be a multi type",
                attribute.isMultiType());
    }

    private static Field findField(Class<?> type, String name) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }

    private static Collection<Object> newCollection(Class<?> fieldType, int size) {
        Collection<Object> collection;
        if (java.util.Set.class.isAssignableFrom(fieldType)) {
            collection = new HashSet<Object>();
        } else {
            collection = new ArrayList<Object>();
        }
        for (int i = 0; i < size; i++) {
            collection.add(Mockito.mock(IMappedType.class));
        }
        return collection;
    }
}
