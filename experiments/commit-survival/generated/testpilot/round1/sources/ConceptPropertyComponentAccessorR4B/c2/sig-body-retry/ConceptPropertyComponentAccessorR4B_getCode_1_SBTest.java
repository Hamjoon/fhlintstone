// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import org.hl7.fhir.r4b.model.ConceptMap;
import org.junit.Test;

import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B
// public Optional<String> getCode()
// @Override
//     public Optional<String> getCode() {
//         if (this.property.hasCode()) {
//             return Optional.of(this.property.getCode());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptPropertyComponentAccessorR4B_getCode_1_SBTest {

    private static final String CODE = "http://terminology.example.org/CODESYSTEM#1234";

    @Test
    public void testGetCode() {
        // --- case 1: the wrapped property does carry a code -------------------
        ConceptMap.Group.PropertyComponent propertyWithCode =
                mock(ConceptMap.Group.PropertyComponent.class);
        when(propertyWithCode.hasCode()).thenReturn(true);
        when(propertyWithCode.getCode()).thenReturn(CODE);

        ConceptPropertyComponentAccessorR4B accessorWithCode =
                new ConceptPropertyComponentAccessorR4B(propertyWithCode);

        Optional<String> code = accessorWithCode.getCode();

        assertTrue("A present code was expected.", code.isPresent());
        assertEquals(CODE, code.get());
        assertThat(accessorWithCode.getCode(), equalTo(Optional.of(CODE)));

        // --- case 2: the wrapped property has no code -------------------------
        ConceptMap.Group.PropertyComponent propertyWithoutCode =
                mock(ConceptMap.Group.PropertyComponent.class);
        when(propertyWithoutCode.hasCode()).thenReturn(false);

        ConceptPropertyComponentAccessorR4B accessorWithoutCode =
                new ConceptPropertyComponentAccessorR4B(propertyWithoutCode);

        Optional<String> emptyCode = accessorWithoutCode.getCode();

        assertFalse("An empty optional was expected.", emptyCode.isPresent());
        assertThat(emptyCode, equalTo(Optional.<String>empty()));
        verify(propertyWithoutCode, never()).getCode();
    }
}
