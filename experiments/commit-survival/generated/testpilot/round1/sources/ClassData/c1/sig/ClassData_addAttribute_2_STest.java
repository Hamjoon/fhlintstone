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

// de.fhlintstone.generator.structuredefinition.code.ClassData
// public void addAttribute(IClassAttribute attribute)
public class ClassData_addAttribute_2_STest {

    @Test
    public void testAddAttribute() {
        ClassData classData = new ClassData();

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
        Mockito.verify(firstAttribute, Mockito.atLeastOnce()).getName();
        Mockito.verify(secondAttribute, Mockito.atLeastOnce()).getName();
    }
}
