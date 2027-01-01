// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import java.util.ArrayList;
import java.util.List;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// /**
//      * Adds a nested type to the type information.
//      *
//      * @param nestedType the nested type to add
//      */
// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public void addNestedType(ITypeInformation nestedType)
public class TypeInformation_addNestedType_6_SDTest {

    @Test
    public void testAddNestedType() {
        ITypeInformation firstNestedType = Mockito.mock(ITypeInformation.class);
        ITypeInformation secondNestedType = Mockito.mock(ITypeInformation.class);

        TypeInformation typeInformation = new TypeInformation();

        // before anything is added no nested type is known
        assertThat(toList(typeInformation), Matchers.empty());

        typeInformation.addNestedType(firstNestedType);
        typeInformation.addNestedType(secondNestedType);

        List<ITypeInformation> nestedTypes = toList(typeInformation);

        // both nested types have been stored
        assertEquals(2, nestedTypes.size());
        assertThat(nestedTypes, Matchers.<ITypeInformation>contains(firstNestedType, secondNestedType));

        // the very same instances are kept (no copying / wrapping)
        assertSame(firstNestedType, nestedTypes.get(0));
        assertSame(secondNestedType, nestedTypes.get(1));

        // adding the same nested type again keeps it in the information
        typeInformation.addNestedType(firstNestedType);
        assertThat(toList(typeInformation), Matchers.<ITypeInformation>hasItem(firstNestedType));
        assertTrue(toList(typeInformation).contains(firstNestedType));
    }

    private static List<ITypeInformation> toList(TypeInformation typeInformation) {
        return new ArrayList<ITypeInformation>(typeInformation.getNestedTypes());
    }
}
