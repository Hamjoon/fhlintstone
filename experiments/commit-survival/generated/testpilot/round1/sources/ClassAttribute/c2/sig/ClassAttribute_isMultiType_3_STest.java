package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.accessors.implementations.IMappedType;
import org.junit.Test;

import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.code.ClassAttribute
// public boolean isMultiType()
public class ClassAttribute_isMultiType_3_STest {

    @Test
    public void testIsMultiType() {
        IMappedType type = Mockito.mock(IMappedType.class);

        ClassAttribute attribute = new ClassAttribute("exampleAttribute", type);

        assertNotNull("The class attribute has to be created.", attribute);

        // A freshly created attribute carries no multi type configuration,
        // therefore isMultiType() must report "false".
        assertFalse("A newly created class attribute is not a multi type.", attribute.isMultiType());
    }
}
