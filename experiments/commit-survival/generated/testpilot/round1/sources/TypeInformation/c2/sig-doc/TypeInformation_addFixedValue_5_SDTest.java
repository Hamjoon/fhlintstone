// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// /**
//      * Adds a fixed value to the type information.
//      *
//      * @param value the value to add
//      */
// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public void addFixedValue(ITypeFixedValue value)
public class TypeInformation_addFixedValue_5_SDTest {

    @Test
    public void testAddFixedValue() {
        // given
        TypeInformation typeInformation = new TypeInformation();

        ITypeFixedValue firstValue = Mockito.mock(ITypeFixedValue.class);
        ITypeFixedValue secondValue = Mockito.mock(ITypeFixedValue.class);

        // no fixed values are registered before anything is added
        assertNotNull(typeInformation.getFixedValues());
        assertTrue(typeInformation.getFixedValues().isEmpty());

        // when
        typeInformation.addFixedValue(firstValue);

        // then
        assertThat(typeInformation.getFixedValues(), Matchers.<ITypeFixedValue>contains(firstValue));

        // when a further fixed value is added
        typeInformation.addFixedValue(secondValue);

        // then both values are kept in the order they were added
        assertThat(typeInformation.getFixedValues(),
                Matchers.<ITypeFixedValue>contains(firstValue, secondValue));
        assertEquals(2, typeInformation.getFixedValues().size());

        // the added instances are stored unchanged
        assertTrue(typeInformation.getFixedValues().contains(firstValue));
        assertTrue(typeInformation.getFixedValues().contains(secondValue));
    }
}
