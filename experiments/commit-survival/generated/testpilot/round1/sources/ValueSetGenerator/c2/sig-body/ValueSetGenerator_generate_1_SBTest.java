// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.valueset.ValueSetGenerator;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ValueSetGenerator_generate_1_SBTest {

    /**
     * Tests {@link ValueSetGenerator#generate(ProcessConfiguration, ValueSetEnumConfiguration)}.
     * <p>
     * The generator asks the {@link IGeneratedTypeNameRegistry} for the enum name that is configured
     * for the given value set.  In this scenario no enum name is configured (the registry returns an
     * empty {@link Optional}), therefore the generator must simply skip the value set: no accessor is
     * resolved and no code is emitted by any of the collaborators.
     */
    @Test
    public void testGenerate() throws Exception {
        // given ------------------------------------------------------------------------
        final ProcessConfiguration globalConfiguration = Mockito.mock(ProcessConfiguration.class);
        final ValueSetEnumConfiguration vsConfiguration = Mockito.mock(ValueSetEnumConfiguration.class);

        // the type name registry decides whether an enum has to be generated at all
        final IGeneratedTypeNameRegistry typeNameRegistry = Mockito.mock(IGeneratedTypeNameRegistry.class);
        Mockito.when(typeNameRegistry.getEnumName(Mockito.any())).thenReturn(Optional.empty());

        // build the generator under test, every collaborator is mocked
        final List<Object> collaborators = new ArrayList<>();
        ValueSetGenerator generator = null;
        for (final Constructor<?> constructor : ValueSetGenerator.class.getDeclaredConstructors()) {
            if (constructor.isSynthetic()) {
                continue;
            }
            constructor.setAccessible(true);
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean mockable = true;
            for (int i = 0; i < parameterTypes.length && mockable; i++) {
                try {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                    collaborators.add(arguments[i]);
                } catch (Throwable notMockable) {
                    mockable = false;
                }
            }
            if (!mockable) {
                continue;
            }
            try {
                generator = (ValueSetGenerator) constructor.newInstance(arguments);
                break;
            } catch (Throwable ignored) {
                generator = null;
            }
        }
        if (generator == null) {
            // last resort: create the instance without invoking any constructor
            generator = Mockito.mock(ValueSetGenerator.class, Mockito.CALLS_REAL_METHODS);
        }

        // make sure the generator works with the stubbed type name registry
        for (Class<?> type = generator.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            try {
                final Field registryField = type.getDeclaredField("generatedTypeNameRegistry");
                registryField.setAccessible(true);
                if (IGeneratedTypeNameRegistry.class.isAssignableFrom(registryField.getType())) {
                    registryField.set(generator, typeNameRegistry);
                }
            } catch (final NoSuchFieldException ignored) {
                // continue with the next (super) class
            }
        }

        // when -------------------------------------------------------------------------
        generator.generate(globalConfiguration, vsConfiguration);

        // then -------------------------------------------------------------------------
        // the configured value set is looked up exactly once ...
        Mockito.verify(typeNameRegistry, Mockito.times(1)).getEnumName(Mockito.any());
        // ... and because no enum name is configured, none of the other collaborators is used
        for (final Object collaborator : collaborators) {
            if (collaborator != typeNameRegistry) {
                Mockito.verifyNoMoreInteractions(collaborator);
            }
        }
        assertNotNull(generator);
    }
}
