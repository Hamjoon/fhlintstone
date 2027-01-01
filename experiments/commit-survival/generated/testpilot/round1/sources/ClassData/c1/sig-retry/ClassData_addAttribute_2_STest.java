// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.code.ClassData;
import de.fhlintstone.fhir.ClassAnnotation;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// de.fhlintstone.generator.structuredefinition.code.ClassData
// public void addAttribute(IClassAttribute attribute)
public class ClassData_addAttribute_2_STest {

    /**
     * ClassData is abstract, therefore it cannot be instantiated directly.
     * A partially mocked instance (all real methods are executed) is used instead and its
     * collection state is initialised, so that the real addAttribute/getAttributes logic runs.
     */
    private static ClassData newClassData() throws Exception {
        ClassData classData = Mockito.mock(ClassData.class, Mockito.CALLS_REAL_METHODS);
        initializeCollectionState(classData);
        return classData;
    }

    private static void initializeCollectionState(Object target) throws Exception {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                    continue;
                }
                Class<?> fieldType = field.getType();
                if (!Collection.class.isAssignableFrom(fieldType) && !Map.class.isAssignableFrom(fieldType)) {
                    continue;
                }
                field.setAccessible(true);
                if (field.get(target) != null) {
                    continue;
                }
                Object empty;
                if (Map.class.isAssignableFrom(fieldType)) {
                    empty = new LinkedHashMap<Object, Object>();
                } else if (Set.class.isAssignableFrom(fieldType)) {
                    empty = new LinkedHashSet<Object>();
                } else {
                    empty = new ArrayList<Object>();
                }
                field.set(target, empty);
            }
        }
    }

    @Test
    public void testAddAttribute() throws Exception {
        ClassData classData = newClassData();

        IClassAttribute firstAttribute = Mockito.mock(IClassAttribute.class);
        Mockito.when(firstAttribute.getName()).thenReturn("firstAttribute");

        IClassAttribute secondAttribute = Mockito.mock(IClassAttribute.class);
        Mockito.when(secondAttribute.getName()).thenReturn("secondAttribute");

        // adding a single attribute stores it
        classData.addAttribute(firstAttribute);

        assertThat(classData.getAttributes(), Matchers.hasItem(firstAttribute));
        assertThat(classData.getAttributes().size(), Matchers.is(1));

        // adding a second attribute keeps both, in insertion order
        classData.addAttribute(secondAttribute);

        assertThat(classData.getAttributes(), Matchers.hasItems(firstAttribute, secondAttribute));
        assertThat(classData.getAttributes().size(), Matchers.is(2));
        assertThat(classData.getAttributes().get(0), Matchers.sameInstance(firstAttribute));
        assertThat(classData.getAttributes().get(1), Matchers.sameInstance(secondAttribute));

        // the added attributes are the very instances that were handed in
        assertThat(classData.getAttributes(), Matchers.contains(sameInstance(firstAttribute), sameInstance(secondAttribute)));
    }
}
