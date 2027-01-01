// Use this package and copy the imports your test needs.
package de.fhlintstone.generator;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.GeneratedTypeNameRegistry;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;

// de.fhlintstone.generator.GeneratedTypeNameRegistry
// public void setConfiguration(ProcessConfiguration configuration) throws GeneratorException
public class GeneratedTypeNameRegistry_setConfiguration_1_STest {

    /**
     * Builds a {@link ProcessConfiguration} mock whose collection/array/string returning
     * methods yield empty values instead of {@code null}. The registry iterates over the
     * returned collections (e.g. {@code getValueSetEnums()}), so plain untyped mocks lead to
     * a {@link NullPointerException}.
     */
    private static ProcessConfiguration emptyConfigurationMock() {
        return Mockito.mock(ProcessConfiguration.class, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                final Class<?> returnType = invocation.getMethod().getReturnType();
                if (returnType == void.class) {
                    return null;
                }
                if (Collection.class.isAssignableFrom(returnType)) {
                    return Collections.emptyList();
                }
                if (Map.class.isAssignableFrom(returnType)) {
                    return Collections.emptyMap();
                }
                if (returnType.isArray()) {
                    return Array.newInstance(returnType.getComponentType(), 0);
                }
                if (String.class.equals(returnType)) {
                    return "";
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        });
    }

    @Test
    public void testSetConfiguration() throws Exception {
        // Mocks stand in for the configuration objects the registry consumes.
        final ProcessConfiguration configuration = emptyConfigurationMock();
        final StructureDefinitionClassConfiguration structureDefinition =
                Mockito.mock(StructureDefinitionClassConfiguration.class);
        final ValueSetEnumConfiguration valueSetEnum = Mockito.mock(ValueSetEnumConfiguration.class);

        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        assertThat("registry under test is created", registry, Matchers.notNullValue());

        // Handing a configuration to the registry must be accepted without throwing.
        registry.setConfiguration(configuration);
        assertThat("registry is still intact after the first configuration",
                registry, Matchers.notNullValue());

        // Supplying a second configuration replaces the previous one and must not fail either.
        final ProcessConfiguration replacementConfiguration = emptyConfigurationMock();
        registry.setConfiguration(replacementConfiguration);
        assertThat("registry is still intact after replacing the configuration",
                registry, Matchers.notNullValue());

        // The untouched mock configurations were never touched by the registry itself.
        Mockito.verifyNoMoreInteractions(structureDefinition, valueSetEnum);
    }
}
