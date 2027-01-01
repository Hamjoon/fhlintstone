// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r5.model.ConceptPropertyComponent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptPropertyComponentAccessorR5_getCode_1_SUTest {

    /** The code that the wrapped concept property component reports. */
    private static final String EXPECTED_CODE = "http://example.org/fhir/CodeSystem/colors#red";

    @Test
    public void testGetCode() {
        // given a concept property component that carries a code
        final ConceptPropertyComponent component = Mockito.mock(ConceptPropertyComponent.class);
        Mockito.when(component.getCode()).thenReturn(EXPECTED_CODE);

        // when the accessor is created for that component
        final ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(component);

        // then the code is handed out as an optional value
        final Optional<String> code = accessor.getCode();

        assertNotNull("getCode() must never return null", code);
        assertTrue("The code of the wrapped component must be present", code.isPresent());
        assertEquals(EXPECTED_CODE, code.get());

        // and repeated calls deliver the very same result
        assertThat(accessor.getCode(), Matchers.equalTo(Optional.of(EXPECTED_CODE)));

        // the accessor delegates to the wrapped component
        Mockito.verify(component, Mockito.atLeastOnce()).getCode();
        Mockito.verifyNoMoreInteractions(component);
    }
}
