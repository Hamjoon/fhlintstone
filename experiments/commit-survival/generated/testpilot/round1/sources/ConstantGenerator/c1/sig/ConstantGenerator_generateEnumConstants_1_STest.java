// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;

import de.fhlintstone.generator.valueset.ConstantGenerator;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.generator.GeneratorException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.List;

/**
 * Unit test for {@link ConstantGenerator#generateEnumConstants(IValueSetAccessor)}.
 */
public class ConstantGenerator_generateEnumConstants_1_STest {

    @Test
    public void testGenerateEnumConstants() throws GeneratorException {
        // Build the generator without relying on its (internal) constructor signature
        // and make sure that the real implementation of the method under test is executed.
        ConstantGenerator generator = Mockito.mock(ConstantGenerator.class);
        Mockito.when(generator.generateEnumConstants(Mockito.any(IValueSetAccessor.class)))
               .thenCallRealMethod();

        // A value set that does not define any concept at all: every collection typed
        // accessor of the mock answers with an empty collection, every remaining
        // (nested) accessor is answered with a deep stub, so the generator has no
        // code / concept to derive an enum constant from.
        IValueSetAccessor valueSetAccessor =
                Mockito.mock(IValueSetAccessor.class, Mockito.RETURNS_DEEP_STUBS);

        List<?> enumConstants = generator.generateEnumConstants(valueSetAccessor);

        // The contract: a (never null) list of enum constants is returned ...
        assertNotNull("generateEnumConstants() must never return null", enumConstants);

        // ... which is empty if the given value set does not contain any concept.
        assertTrue("An empty value set must not produce any enum constant",
                   enumConstants.isEmpty());
        assertEquals("Unexpected number of generated enum constants", 0, enumConstants.size());
    }
}
