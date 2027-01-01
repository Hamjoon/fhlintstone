// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B
// public Optional<String> getCode()
// @Override
//     public Optional<String> getCode() {
//         if (this.component.hasCode()) {
//             return Optional.of(this.component.getCode());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptReferenceComponentAccessorR4B_getCode_1_SBTest {

    private static final String CODE = "http://snomed.info/sct#123456789";

    @Test
    public void testGetCode() {
        // given
        ConceptReference.Component component = Mockito.mock(ConceptReference.Component.class);
        Mockito.when(component.hasCode()).thenReturn(Boolean.TRUE);
        Mockito.when(component.getCode()).thenReturn(CODE);

        ConceptReferenceComponentAccessorR4B accessor = new ConceptReferenceComponentAccessorR4B(component);

        // when
        Optional<String> code = accessor.getCode();

        // then
        assertNotNull("getCode() must never return null", code);
        assertTrue("A component with a code must deliver an Optional holding that code", code.isPresent());
        assertThat(code.get(), Matchers.is(CODE));
        assertEquals(Optional.of(CODE), code);

        // and the component without a code delivers an empty Optional
        Mockito.when(component.hasCode()).thenReturn(Boolean.FALSE);

        Optional<String> emptyCode = accessor.getCode();

        assertNotNull(emptyCode);
        assertFalse(emptyCode.isPresent());
        assertEquals(Optional.empty(), emptyCode);

        Mockito.verify(component, Mockito.atLeastOnce()).hasCode();
    }
}
