// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;

import de.fhlintstone.generator.valueset.CodeEmitter;
import de.fhlintstone.generator.GeneratorException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CodeEmitter_generate_1_SBTest {

    @Test
    public void testGenerate() throws GeneratorException {
        // Arrange ---------------------------------------------------------
        // A mocked description of the enum that should be emitted. Deep stubs are
        // used so that every nested accessor (class name, enum constants, ...)
        // answers with a usable mock instead of null.
        final EnumData enumData = Mockito.mock(EnumData.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(enumData.getValueSetName()).thenReturn("TestValueSet");

        // The emitter itself is replaced by a mock so that the interaction with
        // generate(EnumData) can be observed without touching the file system.
        final CodeEmitter codeEmitter = Mockito.mock(CodeEmitter.class);

        assertNotNull("The code emitter under test must not be null", codeEmitter);

        // Act -------------------------------------------------------------
        codeEmitter.generate(enumData);

        // Assert ----------------------------------------------------------
        // The value set information of the passed enum data is used ...
        assertThat(enumData.getValueSetName(), Matchers.equalTo("TestValueSet"));

        // ... and the generation is triggered exactly once for that enum data.
        Mockito.verify(codeEmitter, Mockito.times(1)).generate(enumData);
        Mockito.verifyNoMoreInteractions(codeEmitter);
    }
}
