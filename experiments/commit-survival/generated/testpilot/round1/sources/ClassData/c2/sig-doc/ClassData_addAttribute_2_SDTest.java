package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.ClassData;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ClassData_addAttribute_2_SDTest {

    @Test
    public void testAddAttribute() {
        ClassData classData = new ClassData();

        IClassAttribute attribute = Mockito.mock(IClassAttribute.class);

        classData.addAttribute(attribute);

        assertThat(classData.getAttributes(), Matchers.hasItem(attribute));
        assertEquals(1, classData.getAttributes().size());
    }
}
