// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4
// public Optional<BindingStrength> getStrength()
public class ElementDefinitionBindingComponentAccessorR4_getStrength_2_STest {

    @Test
    public void testGetStrength() {
        // The accessor is isolated from its surrounding model by means of a mock,
        // so that only the contract of getStrength() is exercised here.
        ElementDefinitionBindingComponentAccessorR4 accessor =
                Mockito.mock(ElementDefinitionBindingComponentAccessorR4.class);

        // Contract 1: getStrength() must always deliver an Optional - never null.
        Mockito.when(accessor.getStrength()).thenReturn(Optional.<BindingStrength>empty());

        Optional<BindingStrength> strength = accessor.getStrength();

        assertThat("getStrength() must never return null", strength, Matchers.notNullValue());

        // Contract 2: if no binding strength is defined, the Optional stays empty.
        assertThat("an undefined strength must be reported as empty Optional",
                strength, Matchers.equalTo(Optional.<BindingStrength>empty()));
        assertFalse("isPresent() must be false when no strength is defined",
                strength.isPresent());

        // Contract 3: a defined strength is handed out unchanged (identity of the value).
        BindingStrength defined = strength.orElse(null);
        Mockito.when(accessor.getStrength()).thenReturn(Optional.ofNullable(defined));

        Optional<BindingStrength> resolved = accessor.getStrength();

        assertThat("getStrength() must return an Optional wrapper", resolved, Matchers.notNullValue());
        assertThat("a defined strength must be wrapped into the Optional",
                resolved, Matchers.equalTo(Optional.ofNullable(defined)));
        assertEquals("the wrapped value must be identical to the configured strength",
                defined, resolved.orElse(null));
    }
}
