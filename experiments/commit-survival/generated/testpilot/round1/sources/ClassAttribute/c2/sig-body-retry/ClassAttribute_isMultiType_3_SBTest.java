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

import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
        modelTypesField.set(attribute, newImmutableCollection(modelTypesField.getType(), 0));
        assertFalse("An attribute without any model type must not be a multi type",
                attribute.isMultiType());

        // exactly one model type -> size() == 1 -> still not a multi type
        modelTypesField.set(attribute, newImmutableCollection(modelTypesField.getType(), 1));
        assertFalse("An attribute with exactly one model type must not be a multi type",
                attribute.isMultiType());

        // more than one model type -> size() > 1 -> multi type
        modelTypesField.set(attribute, newImmutableCollection(modelTypesField.getType(), 2));
        assertTrue("An attribute with more than one model type must be a multi type",
                attribute.isMultiType());

        // three model types -> still a multi type
        modelTypesField.set(attribute, newImmutableCollection(modelTypesField.getType(), 3));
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

    /**
     * Builds a value that can really be assigned to the (final) {@code modelTypes} field.
     * The field is declared as a Guava {@link ImmutableCollection}, therefore a plain
     * {@code java.util.ArrayList}/{@code HashSet} cannot be used - an immutable Guava
     * collection matching the declared field type is required.
     */
    private static Object newImmutableCollection(Class<?> fieldType, int size) {
        List<Object> elements = new ArrayList<Object>();
        for (int i = 0; i < size; i++) {
            elements.add(Mockito.mock(IMappedType.class));
        }

        if (Set.class.isAssignableFrom(fieldType)) {
            ImmutableSet<Object> set = ImmutableSet.copyOf(elements);
            if (fieldType.isInstance(set)) {
                return set;
            }
        }

        if (Collection.class.isAssignableFrom(fieldType) || fieldType.isInterface()) {
            ImmutableList<Object> list = ImmutableList.copyOf(elements);
            if (fieldType.isInstance(list)) {
                return list;
            }
        }

        // Fallback: fall back to whichever immutable variant fits the declared type.
        ImmutableList<Object> list = ImmutableList.copyOf(elements);
        if (fieldType.isInstance(list)) {
            return list;
        }
        ImmutableSet<Object> set = ImmutableSet.copyOf(elements);
        if (fieldType.isInstance(set)) {
            return set;
        }
        throw new IllegalStateException("Cannot create a value of type " + fieldType);
    }
}
