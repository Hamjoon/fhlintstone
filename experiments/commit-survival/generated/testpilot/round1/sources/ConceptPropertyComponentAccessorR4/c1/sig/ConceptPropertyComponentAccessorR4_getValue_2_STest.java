// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.ConceptMap;

import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4
// public Optional<ITypeAccessor> getValue()
public class ConceptPropertyComponentAccessorR4_getValue_2_STest {

    @Test
    public void testGetValue() {
        // A concept property component without any value[x] must not deliver a value accessor.
        ConceptMap.ConceptMapGroupComponent.ConceptMapElementComponent.ConceptComponent.PropertyComponent emptyProperty =
                new ConceptMap.ConceptMapGroupComponent.ConceptMapElementComponent.ConceptComponent.PropertyComponent();

        ConceptPropertyComponentAccessorR4 emptyAccessor =
                new ConceptPropertyComponentAccessorR4(emptyProperty, Mockito.mock(IAccessorCache.class));

        Optional<?> emptyValue = emptyAccessor.getValue();
        assertNotNull("getValue() must always return an Optional", emptyValue);
        assertFalse("an empty value[x] must result in an empty Optional", emptyValue.isPresent());

        // A concept property component carrying a value[x] must deliver the corresponding accessor.
        Coding coding = new Coding("http://terminology.hl7.org/CodeSystem/example", "test-code", "Test Display");

        ConceptMap.ConceptMapGroupComponent.ConceptMapElementComponent.ConceptComponent.PropertyComponent property =
                new ConceptMap.ConceptMapGroupComponent.ConceptMapElementComponent.ConceptComponent.PropertyComponent();
        property.setValue(coding);

        ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(property, Mockito.mock(IAccessorCache.class));

        Optional<?> value = accessor.getValue();

        assertNotNull("getValue() must always return an Optional", value);
        assertTrue("a set value[x] must be wrapped into an accessor", value.isPresent());
        assertNotNull("the delivered value accessor must not be null", value.get());
    }
}
