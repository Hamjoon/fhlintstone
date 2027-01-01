// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.hl7.fhir.r5.model.ElementDefinition;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5
// public Optional<String> getValueSet()
public class ElementDefinitionBindingComponentAccessorR5_getValueSet_3_STest {

    private static final String VALUE_SET_URL = "http://hl7.org/fhir/ValueSet/administrative-gender";

    @Test
    public void testGetValueSet() {
        // Mocked FHIR R5 binding component of an ElementDefinition
        ElementDefinition.ElementDefinitionBindingComponent component =
                Mockito.mock(ElementDefinition.ElementDefinitionBindingComponent.class);

        // Mocked accessor cache (not used for a simple primitive getter, but required by the accessor)
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // Stub the underlying component so that a value set is available
        Mockito.when(component.hasValueSet()).thenReturn(true);
        Mockito.when(component.getValueSet()).thenReturn(VALUE_SET_URL);

        // The accessor expects the cache first and the wrapped component second
        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(cache, component);

        Optional<String> valueSet = accessor.getValueSet();

        // The accessor must never return null, but always an Optional
        assertThat(valueSet, Matchers.notNullValue());

        // The returned Optional must carry the value set of the wrapped component
        assertThat(valueSet.isPresent(), Matchers.is(true));
        assertEquals(VALUE_SET_URL, valueSet.get());
        assertThat(valueSet, Matchers.equalTo(Optional.of(VALUE_SET_URL)));

        // Verify that the accessor really read the value set from the wrapped component
        Mockito.verify(component).getValueSet();
    }
}
