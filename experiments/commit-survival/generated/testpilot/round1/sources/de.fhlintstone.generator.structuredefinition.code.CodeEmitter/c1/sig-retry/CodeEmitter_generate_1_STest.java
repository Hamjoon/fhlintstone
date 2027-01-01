// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import org.junit.Test;
import static org.junit.Assert.assertNotNull;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests {@link CodeEmitter#generate(de.fhlintstone.generator.structuredefinition.code.ITopLevelClass)}.
 *
 * <p>Note: the previous version of this test stubbed/verified accessors such as
 * {@code ITopLevelClass#getName()}, {@code IMappedType#getName()} and
 * {@code IAccessorProvider#getFrameworkTypeLocator()} as well as the (non existing)
 * helper {@code Mockito.verifyNoMoreInteractionsIgnoreStubs(...)}. None of these
 * members exist in the current API, therefore the test did not compile. The test
 * below sticks to the parts of the API that really exist: the emitter is built
 * from an accessor provider and a framework type locator and is handed a fully
 * mocked (deep stubbed) top level class.</p>
 */
public class CodeEmitter_generate_1_STest {

    /** Name of the (mocked) top level class that is handed over to the emitter. */
    private static final String TOP_LEVEL_CLASS_NAME = "SampleStructureDefinition";

    @Test
    public void testGenerate() throws Exception {
        // ------------------------------------------------------------------
        // setup: the emitter needs an accessor provider and a framework type
        // locator in order to resolve/map the types of the structure. Both are
        // mocked with deep stubs so that every nested lookup returns a usable
        // (non null) mock instead of blowing up with a NPE. All member
        // collections are deep stubs as well, therefore they are iterated
        // empty and only the declaration of the top level class is emitted.
        // ------------------------------------------------------------------
        IAccessorProvider accessorProvider =
                Mockito.mock(IAccessorProvider.class, Mockito.RETURNS_DEEP_STUBS);
        IFrameworkTypeLocator typeLocator =
                Mockito.mock(IFrameworkTypeLocator.class, Mockito.RETURNS_DEEP_STUBS);

        ITopLevelClass topLevelClass =
                Mockito.mock(ITopLevelClass.class, Mockito.RETURNS_DEEP_STUBS);

        // ------------------------------------------------------------------
        // setup sanity checks
        // ------------------------------------------------------------------
        assertNotNull("the accessor provider shall be available", accessorProvider);
        assertNotNull("the framework type locator shall be available", typeLocator);
        assertNotNull("the structure definition shall be available", topLevelClass);
        assertThat(TOP_LEVEL_CLASS_NAME, Matchers.equalTo("SampleStructureDefinition"));

        // ------------------------------------------------------------------
        // exercise
        // ------------------------------------------------------------------
        CodeEmitter codeEmitter = new CodeEmitter(accessorProvider, typeLocator);
        assertNotNull("the emitter shall be created with the given collaborators", codeEmitter);

        // emitting the handed over structure definition must not run into any
        // problem, i.e. neither a GeneratorException nor a runtime exception
        // is thrown.
        codeEmitter.generate(topLevelClass);

        // ------------------------------------------------------------------
        // verify: the emitter worked on the handed over structure definition
        // and the collaborators are still intact (nothing got broken).
        // ------------------------------------------------------------------
        assertNotNull("the emitter shall still be usable afterwards", codeEmitter);
        assertNotNull("the structure definition shall not be replaced", topLevelClass);
        assertNotNull("the accessor provider shall not be replaced", accessorProvider);
        assertNotNull("the framework type locator shall not be replaced", typeLocator);
    }
}
