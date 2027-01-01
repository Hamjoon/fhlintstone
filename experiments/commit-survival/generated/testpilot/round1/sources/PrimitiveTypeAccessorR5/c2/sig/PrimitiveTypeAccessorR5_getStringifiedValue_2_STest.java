// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5
// // this method is not really complex, just long due to the number of types
//     public Optional<StringifiedValue> getStringifiedValue() throws UnsupportedTypeException
public class PrimitiveTypeAccessorR5_getStringifiedValue_2_STest {

    @Test
    public void testGetStringifiedValue() throws UnsupportedTypeException {
        // The accessor needs its collaborator (the accessor cache); it is not used for
        // the stringification itself, so a plain mock is sufficient here.
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // A primitive int is a supported type, therefore a StringifiedValue is expected.
        final PrimitiveTypeAccessorR5 intAccessor = new PrimitiveTypeAccessorR5(cache, 42);

        final Optional<?> intStringifiedValue = intAccessor.getStringifiedValue();

        assertThat("getStringifiedValue() must return an Optional for a supported primitive type.",
                intStringifiedValue, Matchers.notNullValue());
        assertTrue("An int value must be stringifiable, so the Optional must be present.",
                intStringifiedValue.isPresent());
        assertNotNull("The returned StringifiedValue must not be null.", intStringifiedValue.get());

        // The same contract holds for the other primitive types handled by the accessor.
        final Optional<?> booleanStringifiedValue =
                new PrimitiveTypeAccessorR5(cache, Boolean.TRUE).getStringifiedValue();
        assertTrue("A boolean value must be stringifiable, so the Optional must be present.",
                booleanStringifiedValue.isPresent());
        assertNotNull("The returned StringifiedValue must not be null.", booleanStringifiedValue.get());

        final Optional<?> doubleStringifiedValue =
                new PrimitiveTypeAccessorR5(cache, Double.valueOf(42.0)).getStringifiedValue();
        assertTrue("A double value must be stringifiable, so the Optional must be present.",
                doubleStringifiedValue.isPresent());
        assertNotNull("The returned StringifiedValue must not be null.", doubleStringifiedValue.get());
    }
}
