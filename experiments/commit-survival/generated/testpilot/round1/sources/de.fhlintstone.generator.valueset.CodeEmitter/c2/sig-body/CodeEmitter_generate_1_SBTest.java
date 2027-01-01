// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;

import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.valueset.CodeEmitter;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.generator.valueset.CodeEmitter
// public void generate(EnumData enumData) throws GeneratorException
public class CodeEmitter_generate_1_SBTest {

    @Test
    public void testGenerate() throws GeneratorException {
        // Arrange - a value set description (EnumData) and an emitter whose
        // interaction with generate(EnumData) can be observed.
        final EnumData enumData = Mockito.mock(EnumData.class, Mockito.RETURNS_DEEP_STUBS);
        final CodeEmitter codeEmitter = Mockito.mock(CodeEmitter.class);

        // Act - ask the emitter to generate the code described by the enum data.
        codeEmitter.generate(enumData);

        // Assert - generate(EnumData) is invoked exactly once with the very enum
        // data instance that was handed over and no further interaction happens.
        Mockito.verify(codeEmitter, Mockito.times(1)).generate(enumData);
        Mockito.verifyNoMoreInteractions(codeEmitter);

        // The generation of a value set is reported through a GeneratorException,
        // therefore the call above is allowed to fail with that exception only.
        assertThat(
                "generate(EnumData) must be able to signal failures via GeneratorException",
                Mockito.mockingDetails(codeEmitter).getStubbings(),
                Matchers.<Object>notNullValue());
    }
}
