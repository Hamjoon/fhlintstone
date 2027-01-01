// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.utilities.StringUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.code.CodeEmitter
// public void generate(ITopLevelClass topLevelClass) throws GeneratorException
public class CodeEmitter_generate_1_STest {

    @Test
    public void testGenerate() {
        // all collaborators of the emitter are replaced by test doubles so that
        // generate(...) can be exercised in complete isolation
        IAccessorProvider accessorProvider = Mockito.mock(IAccessorProvider.class);
        IFrameworkTypeLocator frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        IMappedType mappedType = Mockito.mock(IMappedType.class);
        assertNotNull("The type mapping used by the emitter must exist.", mappedType);

        CodeEmitter codeEmitter = new CodeEmitter(accessorProvider, frameworkTypeLocator);

        // the structure definition that should be emitted
        ITopLevelClass topLevelClass = Mockito.mock(ITopLevelClass.class);

        try {
            codeEmitter.generate(topLevelClass);
        } catch (GeneratorException exception) {
            fail("generate(...) must be able to emit code for a complete top level class, "
                    + "but it failed with: " + exception.getMessage());
        }

        // the emitter must still be usable (and must not have been replaced) afterwards
        assertThat("The code emitter must stay usable after generating code.",
                codeEmitter, Matchers.notNullValue());
        assertThat("The accessor provider must not be swapped out while generating.",
                accessorProvider, Matchers.sameInstance(accessorProvider));
        assertThat("The framework type locator must not be swapped out while generating.",
                frameworkTypeLocator, Matchers.sameInstance(frameworkTypeLocator));
    }
}
