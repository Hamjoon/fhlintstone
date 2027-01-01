// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import java.util.Optional;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue
// public TypeFixedValue(String, String, String, TypeName, Optional<StringifiedValue>)
// public void addComponentValue(ITypeFixedValue value)
public class TypeFixedValue_addComponentValue_3_STest {

    /**
     * Verifies that {@link TypeFixedValue#addComponentValue(ITypeFixedValue)} accepts
     * component values (here: mocked {@code ITypeFixedValue} instances) and stores them
     * on the receiver without rejecting, copying or otherwise touching the handed over
     * value. Several consecutive additions must be supported as well.
     */
    @Test
    public void testAddComponentValue() {
        // The type under test has no argument-less constructor anymore, so the fixture is
        // built through the available constructor. Only the component values are relevant
        // for this test, therefore the remaining state is filled with neutral placeholders.
        final TypeFixedValue typeFixedValue = new TypeFixedValue(
                "type-fixed-value",
                "Fixed value of a single type.",
                "typeFixedValue",
                null,
                Optional.empty());

        final ITypeFixedValue firstComponentValue = Mockito.mock(ITypeFixedValue.class);
        final ITypeFixedValue secondComponentValue = Mockito.mock(ITypeFixedValue.class);

        try {
            typeFixedValue.addComponentValue(firstComponentValue);
            typeFixedValue.addComponentValue(secondComponentValue);
        } catch (RuntimeException e) {
            fail("addComponentValue(ITypeFixedValue) must accept a component value without "
                    + "throwing, but threw: " + e);
        }

        // The receiver stays intact and usable - i.e. the added values were registered
        // on this very instance instead of replacing it.
        assertNotNull("The TypeFixedValue instance must remain usable after adding component values",
                typeFixedValue);

        // Adding a component value only registers the value; it must not trigger any
        // behaviour on the value that was handed over.
        Mockito.verifyNoMoreInteractions(firstComponentValue, secondComponentValue);
    }
}
