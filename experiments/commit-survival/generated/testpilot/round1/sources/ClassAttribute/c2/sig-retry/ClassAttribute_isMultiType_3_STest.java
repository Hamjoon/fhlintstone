package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableList;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

// de.fhlintstone.generator.structuredefinition.code.ClassAttribute
// public boolean isMultiType()
public class ClassAttribute_isMultiType_3_STest {

    @Test
    public void testIsMultiType() {
        // The constructor of ClassAttribute needs a complete definition of the attribute.
        // For this test only the name is relevant - all remaining values stay empty/default,
        // especially no multi type configuration is provided.
        ClassAttribute attribute = new ClassAttribute(
                "exampleAttribute",   // String  - name
                "",                  // String
                "",                  // String
                Optional.empty(),    // Optional<String>
                false,               // boolean
                false,               // boolean
                Optional.empty(),    // Optional<String>
                null,                // TypeName
                null,                // TypeName
                null,                // TypeName
                ImmutableList.of(),  // ImmutableCollection<IMappedType>
                ImmutableList.of(),  // ImmutableCollection<String>
                Optional.empty(),    // Optional<TypeName>
                Optional.empty(),    // Optional<String>
                null,                // AccessorGenerationMode
                0,                   // int
                0,                   // int
                false,               // boolean
                Optional.empty(),    // Optional<String>
                ImmutableList.of()   // ImmutableList<IClassAttributeAnnotation>
        );

        assertNotNull("The class attribute has to be created.", attribute);

        // A freshly created attribute carries no multi type configuration,
        // therefore isMultiType() must report "false".
        assertFalse("A newly created class attribute is not a multi type.", attribute.isMultiType());
    }
}
