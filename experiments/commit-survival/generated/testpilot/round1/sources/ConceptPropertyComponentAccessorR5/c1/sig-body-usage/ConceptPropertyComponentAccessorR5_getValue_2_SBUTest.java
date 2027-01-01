// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Concept;
import org.hl7.fhir.r5.model.Coding;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptPropertyComponentAccessorR5_getValue_2_SBUTest {

    @Test
    public void testGetValue() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // ---- case 1: the property does not carry a value -> Optional#isEmpty() ----
        final Concept.Property propertyWithoutValue = Mockito.mock(Concept.Property.class);
        Mockito.when(propertyWithoutValue.hasValue()).thenReturn(false);

        final ConceptPropertyComponentAccessorR5 accessorWithoutValue =
                new ConceptPropertyComponentAccessorR5(propertyWithoutValue, cache);

        final Optional<ITypeAccessor> resultWithoutValue = accessorWithoutValue.getValue();

        assertNotNull("getValue() must never return null", resultWithoutValue);
        assertFalse("a property without a value must lead to an empty Optional",
                resultWithoutValue.isPresent());
        assertThat(resultWithoutValue, Matchers.equalTo(Optional.empty()));

        // ---- case 2: the property carries a value -> accessor of that value ----
        final Coding coding = new Coding(
                "http://terminology.hl7.org/CodeSystem/v3-ActCode",
                "SUBSETTED",
                "subsetted");

        final Concept.Property propertyWithValue = Mockito.mock(Concept.Property.class);
        Mockito.when(propertyWithValue.hasValue()).thenReturn(true);
        Mockito.doReturn(coding).when(propertyWithValue).getValue();

        final ITypeAccessor expectedValueAccessor = Mockito.mock(ITypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(expectedValueAccessor);

        final ConceptPropertyComponentAccessorR5 accessorWithValue =
                new ConceptPropertyComponentAccessorR5(propertyWithValue, cache);

        final Optional<ITypeAccessor> resultWithValue = accessorWithValue.getValue();

        assertTrue("a property with a value must lead to a present Optional",
                resultWithValue.isPresent());
        assertThat(resultWithValue.get(), Matchers.sameInstance(expectedValueAccessor));

        Mockito.verify(cache).getAccessor(Mockito.eq(coding), Mockito.eq(ITypeAccessor.class));
    }
}
