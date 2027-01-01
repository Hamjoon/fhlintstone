// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.CodeableConcept;
import org.hl7.fhir.r4b.model.ConceptPropertyComponent;
import org.hl7.fhir.r4b.model.Quantity;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B
// public Optional<ITypeAccessor> getValue()
public class ConceptPropertyComponentAccessorR4B_getValue_2_STest {

    @Test
    public void testGetValue() {
        // given - a concept property component without any value
        ConceptPropertyComponent component = new ConceptPropertyComponent();
        assertFalse("precondition: the component carries no value", component.hasValue());

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptPropertyComponentAccessorR4B accessor =
                new ConceptPropertyComponentAccessorR4B(component, cache);

        // when / then - no value is set, therefore the optional stays empty
        Optional<?> valueWithoutContent = accessor.getValue();
        assertNotNull("getValue() must never return null", valueWithoutContent);
        assertFalse("getValue() must be empty while no value is set", valueWithoutContent.isPresent());

        // given - now a CodeableConcept is assigned as the value
        CodeableConcept concept = new CodeableConcept();
        concept.setText("Test Concept");
        concept.addCoding()
               .setSystem("http://snomed.info/sct")
               .setCode("1234567")
               .setDisplay("Test Code");
        component.setValue(concept);
        assertTrue("precondition: the component carries a value now", component.hasValue());

        // when / then - the value is exposed through the accessor
        Optional<?> valueWithContent = accessor.getValue();
        assertNotNull("getValue() must never return null", valueWithContent);
        assertTrue("getValue() must be present once a value is set", valueWithContent.isPresent());
        assertThat("the returned type accessor must not be null", valueWithContent.get(), Matchers.notNullValue());

        // given - another choice type (a Quantity) is used on a separate component
        ConceptPropertyComponent quantityComponent = new ConceptPropertyComponent();
        quantityComponent.setValue(new Quantity()
                .setValue(42.0)
                .setUnit("mg")
                .setSystem("http://unitsofmeasure.org")
                .setCode("mg"));

        ConceptPropertyComponentAccessorR4B quantityAccessor =
                new ConceptPropertyComponentAccessorR4B(quantityComponent, Mockito.mock(IAccessorCache.class));

        // when / then - the alternative choice type is reported as well
        Optional<?> quantityValue = quantityAccessor.getValue();
        assertTrue("getValue() must also resolve a Quantity value", quantityValue.isPresent());
        assertThat("the returned type accessor must not be null", quantityValue.get(), Matchers.notNullValue());
    }
}
