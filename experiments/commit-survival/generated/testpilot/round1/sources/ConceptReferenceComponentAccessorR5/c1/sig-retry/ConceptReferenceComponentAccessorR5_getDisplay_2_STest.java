// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5
// public Optional<String> getDisplay()
public class ConceptReferenceComponentAccessorR5_getDisplay_2_STest {

    @Test
    public void testGetDisplay() {
        // given a concept reference component that carries a display value
        final ValueSet.ConceptReferenceComponent conceptReferenceComponent =
                new ValueSet.ConceptReferenceComponent();
        conceptReferenceComponent.setDisplay("Example Display");

        final IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        final ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(accessorCache, conceptReferenceComponent);

        // when
        final Optional<String> display = accessor.getDisplay();

        // then
        assertThat(display, Matchers.notNullValue());
        assertThat(display.isPresent(), Matchers.is(true));
        assertThat(display, Matchers.equalTo(Optional.of("Example Display")));
        assertEquals("Example Display", display.get());
    }
}
