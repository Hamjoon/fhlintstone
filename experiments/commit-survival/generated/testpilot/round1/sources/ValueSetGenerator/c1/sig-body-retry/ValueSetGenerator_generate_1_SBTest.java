// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;

import de.fhlintstone.generator.valueSet.ValueSetGenerator;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.Optional;

import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.invocation.Invocation;

/**
 * Tests {@link ValueSetGenerator#generate(ProcessConfiguration, ValueSetEnumConfiguration)}.
 */
public class ValueSetGenerator_generate_1_SBTest {

    @Test
    public void testGenerate() throws Exception {
        // given - a generator instance whose type name registry does not know any enum
        //         for the configured value set (i.e. getEnumName(...) yields an empty Optional)
        ValueSetGenerator generator = Mockito.mock(ValueSetGenerator.class, Mockito.CALLS_REAL_METHODS);

        IGeneratedTypeNameRegistry generatedTypeNameRegistry = Mockito.mock(IGeneratedTypeNameRegistry.class,
                invocation -> Optional.class.isAssignableFrom(invocation.getMethod().getReturnType())
                        ? Optional.empty()
                        : Mockito.RETURNS_DEFAULTS.answer(invocation));

        setField(generator, "generatedTypeNameRegistry", generatedTypeNameRegistry);

        ProcessConfiguration globalConfiguration = Mockito.mock(ProcessConfiguration.class);
        ValueSetEnumConfiguration vsConfiguration = Mockito.mock(ValueSetEnumConfiguration.class);

        // when - generating without a registered enum name must be a no-op
        generator.generate(globalConfiguration, vsConfiguration);

        // then - the value set was handed to the type name registry exactly once ...
        Collection<Invocation> invocations = Mockito.mockingDetails(generatedTypeNameRegistry).getInvocations();
        assertEquals(1, invocations.size());

        Invocation lookup = invocations.iterator().next();
        assertEquals("getEnumName", lookup.getMethod().getName());
        assertEquals(vsConfiguration.getValueSet(), lookup.getArguments()[0]);

        // ... and nothing else was requested from the global configuration
        assertTrue(Mockito.mockingDetails(globalConfiguration).getInvocations().isEmpty());
    }

    /**
     * Sets a field (name based, with a type based fallback) somewhere in the class hierarchy of the
     * given target - used to wire the collaborator under test into the generator instance.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Class<?> valueType = value.getClass();
        for (Class<?> current = target.getClass(); current != null; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (!field.getName().equals(fieldName) && !valueType.isAssignableFrom(field.getType())) {
                    continue;
                }
                field.setAccessible(true);
                field.set(target, value);
                return;
            }
        }
        throw new NoSuchFieldException(
                "Could not set field '" + fieldName + "' on " + target.getClass().getName());
    }
}
