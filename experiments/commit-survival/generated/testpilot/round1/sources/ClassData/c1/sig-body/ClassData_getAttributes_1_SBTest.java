package de.fhlintstone.generator.structuredefinition.code;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ClassData_getAttributes_1_SBTest {

    @Test
    public void testGetAttributes() throws Exception {
        // Create an instance without running the (unknown) constructor logic,
        // but let the real implementation of getAttributes() be executed.
        ClassData classData = Mockito.mock(ClassData.class, Mockito.CALLS_REAL_METHODS);

        // Inject the internal attribute list used by getAttributes()
        Field attributeListField = ClassData.class.getDeclaredField("attributeList");
        attributeListField.setAccessible(true);

        IClassAttribute firstAttribute = Mockito.mock(IClassAttribute.class);
        IClassAttribute secondAttribute = Mockito.mock(IClassAttribute.class);

        List<IClassAttribute> storedAttributes =
                new ArrayList<IClassAttribute>(Arrays.asList(firstAttribute, secondAttribute));
        attributeListField.set(classData, storedAttributes);

        List<IClassAttribute> attributes = classData.getAttributes();

        // all stored attributes are returned, in their original order
        assertNotNull("getAttributes() must never return null", attributes);
        assertThat(attributes, Matchers.hasSize(2));
        assertThat(attributes, Matchers.contains(firstAttribute, secondAttribute));

        // a defensive copy is returned, not the internal list itself
        assertNotSame(storedAttributes, attributes);

        // the returned list is immutable
        try {
            attributes.add(Mockito.mock(IClassAttribute.class));
            fail("the returned attribute list should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected for an ImmutableList
        }

        // later changes of the internal list do not influence the returned copy
        storedAttributes.clear();
        assertThat(attributes, Matchers.hasSize(2));
        assertThat(attributes, Matchers.contains(firstAttribute, secondAttribute));
    }
}
