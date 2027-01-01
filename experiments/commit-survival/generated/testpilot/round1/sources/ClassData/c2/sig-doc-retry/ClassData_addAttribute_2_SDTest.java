package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.ClassData;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ClassData_addAttribute_2_SDTest {

    /**
     * Concrete (anonymous) subclass of the abstract class {@link ClassData},
     * so that an instance can be created inside the test.
     */
    private static class TestableClassData extends ClassData {
    }

    @Test
    public void testAddAttribute() {
        // ClassData is abstract -> instantiate a concrete subclass instead
        ClassData classData = new TestableClassData();

        IClassAttribute attribute = Mockito.mock(IClassAttribute.class);

        classData.addAttribute(attribute);

        assertThat(classData.getAttributes(), Matchers.hasItem(attribute));
        assertEquals(1, classData.getAttributes().size());
    }
}
