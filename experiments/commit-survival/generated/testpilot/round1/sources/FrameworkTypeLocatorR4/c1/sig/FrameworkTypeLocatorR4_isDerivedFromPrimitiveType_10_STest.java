// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.r4.model.TypeName;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.mockito.Mockito;

public class FrameworkTypeLocatorR4_isDerivedFromPrimitiveType_10_STest {

    @Test
    public void testIsDerivedFromPrimitiveType() {
        // The locator only needs the surrounding context to resolve type definitions,
        // therefore a plain mock is sufficient for this unit test.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        FrameworkTypeLocatorR4 typeLocator = new FrameworkTypeLocatorR4(contextProvider);

        // --- primitive types -------------------------------------------------
        TypeName stringType = new TypeName();
        stringType.setName("http://hl7.org/fhir/data-types#string");
        assertTrue("string must be recognised as a primitive type",
                typeLocator.isDerivedFromPrimitiveType(stringType));

        TypeName booleanType = new TypeName();
        booleanType.setName("http://hl7.org/fhir/data-types#boolean");
        assertTrue("boolean must be recognised as a primitive type",
                typeLocator.isDerivedFromPrimitiveType(booleanType));

        TypeName uriType = new TypeName();
        uriType.setName("http://hl7.org/fhir/data-types#uri");
        assertTrue("uri must be recognised as a primitive type",
                typeLocator.isDerivedFromPrimitiveType(uriType));

        // --- complex (non primitive) types -----------------------------------
        TypeName humanNameType = new TypeName();
        humanNameType.setName("http://hl7.org/fhir/data-types#HumanName");
        assertFalse("HumanName must not be recognised as a primitive type",
                typeLocator.isDerivedFromPrimitiveType(humanNameType));

        TypeName referenceType = new TypeName();
        referenceType.setName("http://hl7.org/fhir/data-types#Reference");
        assertFalse("Reference must not be recognised as a primitive type",
                typeLocator.isDerivedFromPrimitiveType(referenceType));

        TypeName elementType = new TypeName();
        elementType.setName("http://hl7.org/fhir/data-types#Element");
        assertFalse("Element must not be recognised as a primitive type",
                typeLocator.isDerivedFromPrimitiveType(elementType));
    }
}
