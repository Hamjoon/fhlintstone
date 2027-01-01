package de.fhlintstone.generator.valueset;

import de.fhlintstone.generator.valueset.ConstantGenerator;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.generator.GeneratorException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Optional;

public class ConstantGenerator_generateEnumConstants_1_SBTest {

    @Test
    public void testGenerateEnumConstants() throws GeneratorException {
        IValueSetAccessor valueSetAccessor = Mockito.mock(IValueSetAccessor.class);
        Mockito.when(valueSetAccessor.getUrl())
                .thenReturn(Optional.of("http://example.org/ValueSet/test"));
        Mockito.when(valueSetAccessor.getCompose())
                .thenReturn(Optional.empty());

        ConstantGenerator generator = new ConstantGenerator();
        var result = generator.generateEnumConstants(valueSetAccessor);

        assertThat(result, Matchers.empty());
    }
}
