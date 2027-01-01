// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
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

public class CodeEmitter_generate_1_SBTest {

    private static final String STRUCTURE_DEFINITION_NAME = "Patient";

    @Test
    public void testGenerate() throws GeneratorException {
        // given - the emitter only needs its collaborators to be present, the
        //         structure definition itself is completely mocked
        final var accessorProvider = Mockito.mock(IAccessorProvider.class);
        final var frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        final var mappedType = Mockito.mock(IMappedType.class);
        assertNotNull("The framework type locator mock must be available", frameworkTypeLocator);
        assertNotNull("A mapped framework type must be resolvable", mappedType);

        final var codeEmitter = new CodeEmitter(accessorProvider, frameworkTypeLocator);
        assertNotNull("The code emitter under test must be created", codeEmitter);

        // deep stubs take care of all intermediate objects (class name, element
        // references, ...) so that only the relevant behaviour has to be defined
        final var topLevelClass = Mockito.mock(ITopLevelClass.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(topLevelClass.getStructureDefinitionName()).thenReturn(STRUCTURE_DEFINITION_NAME);
        Mockito.when(topLevelClass.getElementId()).thenReturn(STRUCTURE_DEFINITION_NAME.toLowerCase());

        // when - generating the code must not fail for a class without nested classes
        codeEmitter.generate(topLevelClass);

        // then - the structure definition was evaluated and the (empty) list of
        //        nested classes was processed
        assertThat(topLevelClass.getStructureDefinitionName(), Matchers.equalTo(STRUCTURE_DEFINITION_NAME));
        Mockito.verify(topLevelClass).getStructureDefinitionName();
        Mockito.verify(topLevelClass).getNestedClasses();
        Mockito.verifyNoMoreInteractions(topLevelClass.getClassName());
    }
}
