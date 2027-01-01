// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import com.google.common.collect.ImmutableList;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.code.ClassData;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ClassData_getAttributes_1_SBTest {

    @Test
    public void testGetAttributes() throws Exception {
        IClassAttribute firstAttribute = Mockito.mock(IClassAttribute.class);
        IClassAttribute secondAttribute = Mockito.mock(IClassAttribute.class);

        // create an instance without invoking any constructor and run the real method body
        ClassData classData = Mockito.mock(ClassData.class, Mockito.CALLS_REAL_METHODS);

        List<IClassAttribute> backingList =
                new ArrayList<IClassAttribute>(Arrays.asList(firstAttribute, secondAttribute));
        injectAttributeList(classData, backingList);

        ImmutableList<IClassAttribute> attributes = classData.getAttributes();

        assertThat("getAttributes() must not return null", attributes, Matchers.notNullValue());
        assertThat("all attributes have to be returned in their insertion order",
                attributes, Matchers.contains(firstAttribute, secondAttribute));
        assertThat("getAttributes() has to return every stored attribute",
                attributes, Matchers.hasSize(2));

        // the returned list is a defensive copy: later changes of the internal list are not visible
        backingList.clear();
        assertThat("the returned list must be a copy of the internal attribute list",
                attributes, Matchers.hasSize(2));

        // the returned list itself is immutable
        try {
            attributes.add(Mockito.mock(IClassAttribute.class));
            fail("getAttributes() must return an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour of an ImmutableList
        }
    }

    private static void injectAttributeList(ClassData target, List<IClassAttribute> attributes) throws Exception {
        Field field = findField(target.getClass(), "attributeList");
        field.setAccessible(true);
        try {
            field.set(target, attributes);
        } catch (IllegalAccessException | IllegalArgumentException cannotSet) {
            Object current = field.get(target);
            if (current instanceof Collection) {
                @SuppressWarnings("unchecked")
                Collection<IClassAttribute> collection = (Collection<IClassAttribute>) current;
                collection.addAll(attributes);
            } else {
                throw cannotSet;
            }
        }
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException notFound) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }
}
