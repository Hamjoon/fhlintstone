// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.CodeableConcept;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ConceptPropertyComponentAccessorR4B_getValue_2_SBUTest {

    @Test
    public void testGetValue() {
        // --- given: a ConceptPropertyComponent that carries a value ---
        // ConceptPropertyComponent and ConceptProperty live in the very same package
        // as this test (de.fhlintstone.accessors.model), therefore no import is required
        // and none of the (non-existing) org.hl7.fhir.r4.model.* types may be used.
        final ConceptPropertyComponent property = new ConceptPropertyComponent();
        final ConceptProperty conceptProperty = new ConceptProperty();
        conceptProperty.setValue(new CodeableConcept().setText("color"));
        property.setProperty(conceptProperty);

        // --- given: a mocked accessor cache that hands out the accessor for the value ---
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final Object valueAccessor = Mockito.mock(Object.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.any())).thenReturn(valueAccessor);

        final ConceptPropertyComponentAccessorR4B accessor =
                new ConceptPropertyComponentAccessorR4B(property, cache);

        // --- when: the value is requested ---
        final Optional<?> value = accessor.getValue();

        // --- then: the cached accessor of the property value is returned ---
        assertTrue("getValue() must return a value for a populated property", value.isPresent());
        assertSame("getValue() must return the accessor delivered by the cache",
                valueAccessor,
                value.get());
        Mockito.verify(cache).getAccessor(Mockito.same(property.getValue()), Mockito.any());
        Mockito.verifyNoMoreInteractions(cache);
    }
}
