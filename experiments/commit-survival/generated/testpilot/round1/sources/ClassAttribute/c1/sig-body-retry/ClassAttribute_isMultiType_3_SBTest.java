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

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;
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
        ClassAttribute attribute = newAttribute();

        // no model types at all -> not a multi type
        setModelTypes(attribute);
        assertFalse("An attribute without any model type is no multi type.",
                attribute.isMultiType());

        // exactly one model type -> still not a multi type
        setModelTypes(attribute, mockType());
        assertFalse("An attribute with exactly one model type is no multi type.",
                attribute.isMultiType());

        // two model types -> multi type
        setModelTypes(attribute, mockType(), mockType());
        assertTrue("An attribute with two model types is a multi type.",
                attribute.isMultiType());

        // more than two model types -> multi type
        setModelTypes(attribute, mockType(), mockType(), mockType());
        assertTrue("An attribute with more than one model type is a multi type.",
                attribute.isMultiType());
    }

    /**
     * Creates an instance of the class under test without depending on a concrete
     * constructor signature (falls back to a real-method mock if no default
     * constructor exists).
     */
    private static ClassAttribute newAttribute() throws Exception {
        try {
            Constructor<?> constructor = ClassAttribute.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            return (ClassAttribute) constructor.newInstance();
        } catch (Exception ignored) {
            return Mockito.mock(ClassAttribute.class, Mockito.CALLS_REAL_METHODS);
        }
    }

    private static IMappedType mockType() {
        return Mockito.mock(IMappedType.class);
    }

    /**
     * Fills the internal {@code modelTypes} collection of the given attribute.
     */
    private static void setModelTypes(ClassAttribute attribute, IMappedType... modelTypes) throws Exception {
        Field field = findField(attribute.getClass(), "modelTypes");
        field.setAccessible(true);

        Class<?> fieldType = field.getType();
        Collection<IMappedType> value = Set.class.isAssignableFrom(fieldType)
                ? new LinkedHashSet<IMappedType>(Arrays.asList(modelTypes))
                : new ArrayList<IMappedType>(Arrays.asList(modelTypes));

        field.set(attribute, value);
    }

    private static Field findField(Class<?> type, String name) throws Exception {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("No field '" + name + "' found in " + type.getName());
    }
}
