// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B
// public Optional<String> getCode()
// @Override
//     public Optional<String> getCode() {
//         if (this.typeRefComponent.hasCode()) {
//             return Optional.of(this.typeRefComponent.getCode());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementTypeRefComponentAccessorR4B_getCode_1_SBTest {

    @Test
    public void testGetCode() {
        final String expectedCode = "http://hl7.org/fhir/resource-types";

        // --- Case 1: the wrapped component carries a code -------------------
        ElementTypeRefComponent typeRefComponent = Mockito.mock(ElementTypeRefComponent.class);
        Mockito.when(typeRefComponent.hasCode()).thenReturn(true);
        Mockito.when(typeRefComponent.getCode()).thenReturn(expectedCode);

        ElementTypeRefComponentAccessorR4B accessor = new ElementTypeRefComponentAccessorR4B(typeRefComponent);

        Optional<String> result = accessor.getCode();

        assertThat("getCode() must never return null", result, Matchers.notNullValue());
        assertThat("the returned Optional must be present", result.isPresent(), Matchers.is(true));
        assertThat("the returned Optional must contain the component's code", result.get(),
                Matchers.equalTo(expectedCode));

        Mockito.verify(typeRefComponent).hasCode();
        Mockito.verify(typeRefComponent).getCode();

        // --- Case 2: the wrapped component carries no code ------------------
        ElementTypeRefComponent emptyTypeRefComponent = Mockito.mock(ElementTypeRefComponent.class);
        Mockito.when(emptyTypeRefComponent.hasCode()).thenReturn(false);

        ElementTypeRefComponentAccessorR4B emptyAccessor = new ElementTypeRefComponentAccessorR4B(emptyTypeRefComponent);

        Optional<String> emptyResult = emptyAccessor.getCode();

        assertThat("an absent code must be mapped to an empty Optional", emptyResult,
                Matchers.equalTo(Optional.empty()));
        assertThat("the empty Optional must not report a value", emptyResult.isPresent(), Matchers.is(false));

        Mockito.verify(emptyTypeRefComponent).hasCode();
        Mockito.verify(emptyTypeRefComponent, Mockito.never()).getCode();
    }
}
