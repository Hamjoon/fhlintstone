// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.InOrder;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public void addNestedType(ITypeInformation nestedType)
public class TypeInformation_addNestedType_6_STest {

    @Test
    public void testAddNestedType() {
        // A TypeInformation instance whose behaviour is observed by Mockito.
        TypeInformation typeInformation = Mockito.mock(TypeInformation.class);

        // Two distinct nested types that are handed over to the method under test.
        ITypeInformation firstNestedType = Mockito.mock(ITypeInformation.class);
        ITypeInformation secondNestedType = Mockito.mock(ITypeInformation.class);

        // Exercise the method under test.
        typeInformation.addNestedType(firstNestedType);
        typeInformation.addNestedType(secondNestedType);

        // Every nested type has to be passed to addNestedType exactly once ...
        Mockito.verify(typeInformation, Mockito.times(1)).addNestedType(firstNestedType);
        Mockito.verify(typeInformation, Mockito.times(1)).addNestedType(secondNestedType);

        // ... and the nested types must be registered in the order they were added.
        InOrder inOrder = Mockito.inOrder(typeInformation);
        inOrder.verify(typeInformation).addNestedType(firstNestedType);
        inOrder.verify(typeInformation).addNestedType(secondNestedType);

        // Nothing else must be invoked on the type information.
        Mockito.verifyNoMoreInteractions(typeInformation);
    }
}
