// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.ClassData;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.code.ClassData
// public void addAttribute(IClassAttribute attribute)
// public void addAttribute(IClassAttribute attribute) {
//         this.attributeList.add(attribute);
//     }
public class ClassData_addAttribute_2_SBTest {

    @Test
    public void testAddAttribute() throws Exception {
        // given
        ClassData classData = new ClassData();

        IClassAttribute firstAttribute = Mockito.mock(IClassAttribute.class);
        IClassAttribute secondAttribute = Mockito.mock(IClassAttribute.class);

        // when
        classData.addAttribute(firstAttribute);
        classData.addAttribute(secondAttribute);

        // then - both attributes are stored in the internal attribute list, in insertion order
        Field attributeListField = ClassData.class.getDeclaredField("attributeList");
        attributeListField.setAccessible(true);
        Object storedValue = attributeListField.get(classData);

        assertNotNull("the attribute list must be initialised", storedValue);
        assertTrue("the attribute list must be a List", storedValue instanceof List);

        @SuppressWarnings("unchecked")
        List<IClassAttribute> attributes = (List<IClassAttribute>) storedValue;

        assertEquals(2, attributes.size());
        assertSame(firstAttribute, attributes.get(0));
        assertSame(secondAttribute, attributes.get(1));
        assertThat(attributes, Matchers.contains(firstAttribute, secondAttribute));
    }
}
