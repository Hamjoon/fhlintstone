// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.code.ClassAttribute;
import de.fhlintstone.accessors.implementations.IMappedType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.code.ClassAttribute
// public boolean isRepeating()
public class ClassAttribute_isRepeating_2_STest {

    @Test
    public void testIsRepeating() {
        // The attribute type is irrelevant for the repetition flag, so a plain mock is sufficient here.
        IMappedType mappedType = Mockito.mock(IMappedType.class);

        // An attribute that was declared as repeating must report itself as repeating.
        ClassAttribute repeatingAttribute = new ClassAttribute("items", mappedType, true);
        assertTrue("An attribute created with repeating == true must return true from isRepeating().",
                repeatingAttribute.isRepeating());

        // An ordinary (single valued) attribute must not report itself as repeating.
        ClassAttribute singleAttribute = new ClassAttribute("owner", mappedType, false);
        assertFalse("An attribute created with repeating == false must return false from isRepeating().",
                singleAttribute.isRepeating());

        // The flag is stable: repeated queries return the same result.
        assertEquals(repeatingAttribute.isRepeating(), repeatingAttribute.isRepeating());
        assertEquals(singleAttribute.isRepeating(), singleAttribute.isRepeating());
    }
}
