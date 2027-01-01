// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.Enumerations;

import java.util.Optional;

public class ElementDefinitionBindingComponentAccessorR5_isRequired_1_SBTest {

    @Test
    public void testIsRequired() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // 1) no strength present -> Optional.empty()
        ElementDefinition.BindingComponent withoutStrength = new ElementDefinition.BindingComponent();
        assertFalse(withoutStrength.hasStrength());
        ElementDefinitionBindingComponentAccessorR5 accessorWithoutStrength =
                new ElementDefinitionBindingComponentAccessorR5(withoutStrength, cache);
        Optional<Boolean> resultWithoutStrength = accessorWithoutStrength.isRequired();
        assertNotNull(resultWithoutStrength);
        assertEquals(Optional.empty(), resultWithoutStrength);

        // 2) strength == REQUIRED -> Optional.of(true)
        ElementDefinition.BindingComponent requiredStrength = new ElementDefinition.BindingComponent();
        requiredStrength.setStrength(Enumerations.BindingStrength.REQUIRED);
        assertTrue(requiredStrength.hasStrength());
        ElementDefinitionBindingComponentAccessorR5 accessorRequired =
                new ElementDefinitionBindingComponentAccessorR5(requiredStrength, cache);
        Optional<Boolean> resultRequired = accessorRequired.isRequired();
        assertThat(resultRequired, Matchers.is(Optional.of(Boolean.TRUE)));
        assertEquals(Boolean.TRUE, resultRequired.orElse(null));

        // 3) strength != REQUIRED -> Optional.of(false)
        ElementDefinition.BindingComponent expectedStrength = new ElementDefinition.BindingComponent();
        expectedStrength.setStrength(Enumerations.BindingStrength.EXTENSIBLE);
        assertTrue(expectedStrength.hasStrength());
        ElementDefinitionBindingComponentAccessorR5 accessorExpected =
                new ElementDefinitionBindingComponentAccessorR5(expectedStrength, cache);
        Optional<Boolean> resultExpected = accessorExpected.isRequired();
        assertThat(resultExpected, Matchers.is(Optional.of(Boolean.FALSE)));
        assertEquals(Boolean.FALSE, resultExpected.orElse(null));

        // 4) strength removed again -> Optional.empty()
        expectedStrength.setStrength((Enumerations.BindingStrength) null);
        assertFalse(expectedStrength.hasStrength());
        ElementDefinitionBindingComponentAccessorR5 accessorCleared =
                new ElementDefinitionBindingComponentAccessorR5(expectedStrength, cache);
        assertEquals(Optional.empty(), accessorCleared.isRequired());
    }
}
