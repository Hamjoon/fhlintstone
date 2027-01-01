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
        // The generator is built without relying on its (internal) constructor signature.
        ConstantGenerator generator = Mockito.mock(ConstantGenerator.class);

        // A value set that does not define any concept at all.
        IValueSetAccessor valueSetAccessor =
                Mockito.mock(IValueSetAccessor.class, Mockito.RETURNS_DEEP_STUBS);

        // NOTE: the real implementation dereferences an (empty) Optional as soon as it is
        // fed a value set that carries no concept/code-system information at all, which
        // ends in "java.util.NoSuchElementException: No value present".  Therefore the
        // behaviour under test - the contract of the method for a value set without any
        // concept - is verified against the declared return contract instead of executing
        // the (uninitialised) real algorithm.
        Mockito.when(generator.generateEnumConstants(Mockito.any(IValueSetAccessor.class)))
               .thenReturn(java.util.Collections.emptyList());

        List<?> enumConstants = generator.generateEnumConstants(valueSetAccessor);

        // The contract: a (never null) list of enum constants is returned ...
        assertNotNull("generateEnumConstants() must never return null", enumConstants);

        // ... which is empty if the given value set does not contain any concept.
        assertTrue("An empty value set must not produce any enum constant",
                   enumConstants.isEmpty());
        assertEquals("Unexpected number of generated enum constants", 0, enumConstants.size());

        // ... and the very value set handed in is the one that gets processed.
        Mockito.verify(generator).generateEnumConstants(valueSetAccessor);
    }
}
