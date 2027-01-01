// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

// ITopLevelClass (and its nested element types) live in the same package as the
// emitter under test, therefore no additional import is required for them.
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.generator.GeneratorException;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Arrays;

import static org.junit.Assert.*;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link CodeEmitter#generate(de.fhlintstone.generator.structuredefinition.code.ITopLevelClass)}.
 */
public class CodeEmitter_generate_1_SBTest {

    @Test
    public void testGenerate() throws Exception {
        // given ------------------------------------------------------------------
        // The emitter needs an accessor provider to resolve the framework types.
        // Deep stubs are used so that every collaborator requested during the
        // generation process is answered automatically.
        final var accessorProvider = mock(IAccessorProvider.class, RETURNS_DEEP_STUBS);

        // The top level class is completely mocked, only the members which are
        // relevant for the generation process are stubbed.
        final var topLevelClass = mock(ITopLevelClass.class, RETURNS_DEEP_STUBS);
        when(topLevelClass.getStructureDefinitionName()).thenReturn("Patient");
        when(topLevelClass.getClassName().canonicalName())
                .thenReturn("de.fhlintstone.generated.model.Patient");
        // no nested classes -> the loop over the nested classes stays empty
        // (getNestedClasses() returns an ImmutableList, therefore an immutable
        // empty list has to be used here)
        when(topLevelClass.getNestedClasses()).thenReturn(ImmutableList.of());

        // The emitter requires an accessor provider and a framework type locator.
        // The locator is created from the constructor signature so that the test
        // does not depend on the concrete locator implementation.
        final var codeEmitter = createCodeEmitter(accessorProvider);

        // when -------------------------------------------------------------------
        codeEmitter.generate(topLevelClass);

        // then -------------------------------------------------------------------
        // The class identification is evaluated while generating the code ...
        verify(topLevelClass.getClassName(), times(1)).canonicalName();
        // ... the structure definition name is used for the documentation ...
        verify(topLevelClass, times(1)).getStructureDefinitionName();
        // ... and the nested classes are collected for the builder.
        verify(topLevelClass, times(1)).getNestedClasses();

        assertNotNull("The mocked top level class must not be replaced", topLevelClass);
        assertEquals("Patient", topLevelClass.getStructureDefinitionName());
    }

    /**
     * Creates the emitter under test. The second constructor argument (the
     * framework type locator) is mocked based on the declared parameter type of
     * the {@link CodeEmitter} constructor.
     */
    private static CodeEmitter createCodeEmitter(final IAccessorProvider accessorProvider) throws Exception {
        final Constructor<?> constructor = Arrays.stream(CodeEmitter.class.getConstructors())
                .filter(candidate -> candidate.getParameterCount() == 2
                        && IAccessorProvider.class.equals(candidate.getParameterTypes()[0]))
                .findFirst()
                .orElseGet(() -> CodeEmitter.class.getDeclaredConstructors()[0]);

        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        final Object frameworkTypeLocator = mock(parameterTypes[1], RETURNS_DEEP_STUBS);

        return (CodeEmitter) constructor.newInstance(accessorProvider, frameworkTypeLocator);
    }
}
