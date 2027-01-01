package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ConceptPropertyComponentAccessorR5_getCode_1_SBTest {

    @Test
    public void testGetCode() {
        // given a property that carries a code
        ConceptProperty property = Mockito.mock(ConceptProperty.class);
        Mockito.when(property.hasCode()).thenReturn(true);
        Mockito.when(property.getCode()).thenReturn("urn:oid:1.2.276.0.39804050470123");

        ConceptPropertyComponentAccessorR5 accessor = new ConceptPropertyComponentAccessorR5(property);

        // when
        Optional<String> code = accessor.getCode();

        // then the code of the property is returned
        assertTrue("getCode() must return a value if the property has a code", code.isPresent());
        assertEquals("urn:oid:1.2.276.0.39804050470123", code.get());

        // and a property without a code leads to an empty optional
        ConceptProperty propertyWithoutCode = Mockito.mock(ConceptProperty.class);
        Mockito.when(propertyWithoutCode.hasCode()).thenReturn(false);

        ConceptPropertyComponentAccessorR5 emptyAccessor =
                new ConceptPropertyComponentAccessorR5(propertyWithoutCode);

        Optional<String> emptyCode = emptyAccessor.getCode();

        assertFalse("getCode() must be empty if the property has no code", emptyCode.isPresent());
        assertEquals(Optional.empty(), emptyCode);
    }
}
