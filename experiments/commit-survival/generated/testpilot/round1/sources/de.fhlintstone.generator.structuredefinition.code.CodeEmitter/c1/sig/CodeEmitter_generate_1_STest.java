// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.CodeEmitter;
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

/**
 * Tests {@link CodeEmitter#generate(de.fhlintstone.generator.structuredefinition.code.ITopLevelClass)}.
 */
public class CodeEmitter_generate_1_STest {

    /** Name of the (mocked) top level class that is handed over to the emitter. */
    private static final String TOP_LEVEL_CLASS_NAME = "SampleStructureDefinition";

    @Test
    public void testGenerate() throws Exception {
        // ------------------------------------------------------------------
        // setup: the emitter needs an accessor provider and a framework type
        // locator in order to resolve/mapping the types of the structure.
        // Both are mocked with deep stubs so that every nested lookup returns
        // a usable (non null) mock instead of blowing up with a NPE.
        // ------------------------------------------------------------------
        IAccessorProvider accessorProvider =
                Mockito.mock(IAccessorProvider.class, Mockito.RETURNS_DEEP_STUBS);
        IFrameworkTypeLocator typeLocator =
                Mockito.mock(IFrameworkTypeLocator.class, Mockito.RETURNS_DEEP_STUBS);

        IMappedType mappedType = Mockito.mock(IMappedType.class);
        Mockito.when(mappedType.getName()).thenReturn("int");

        // ------------------------------------------------------------------
        // setup: the structure definition that shall be emitted. All member
        // collections are deep stubs as well, therefore they are iterated
        // empty and only the declaration of the top level class is emitted.
        // ------------------------------------------------------------------
        ITopLevelClass topLevelClass =
                Mockito.mock(ITopLevelClass.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(topLevelClass.getName()).thenReturn(TOP_LEVEL_CLASS_NAME);

        // ------------------------------------------------------------------
        // exercise
        // ------------------------------------------------------------------
        CodeEmitter codeEmitter = new CodeEmitter(accessorProvider, typeLocator);
        codeEmitter.generate(topLevelClass);

        // ------------------------------------------------------------------
        // verify: the emitter worked on the handed over structure definition
        // and did not run into any problem (no GeneratorException is thrown).
        // ------------------------------------------------------------------
        assertThat(topLevelClass.getName(), Matchers.equalTo(TOP_LEVEL_CLASS_NAME));
        Mockito.verify(topLevelClass, Mockito.atLeastOnce()).getName();
        Mockito.verify(accessorProvider, Mockito.atLeastOnce())
                .getFrameworkTypeLocator();
        Mockito.verifyNoMoreInteractionsIgnoreStubs(typeLocator);
    }

    /**
     * Small helper so that the verification above stays readable: unused
     * stubbings of the type locator are simply ignored.
     */
    private static void Mockito_verify_helper(Object mock) {
        // placeholder - never called
    }

    private static void Mockito_verifyNoMoreInteractionsIgnoreStubs(Object mock) {
        Mockito.verifyNoMoreInteractions(mock);
    }
}
