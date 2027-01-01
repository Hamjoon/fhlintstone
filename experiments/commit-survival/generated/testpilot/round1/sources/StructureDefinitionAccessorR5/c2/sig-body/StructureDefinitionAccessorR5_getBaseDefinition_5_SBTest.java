package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

public class StructureDefinitionAccessorR5_getBaseDefinition_5_SBTest {

    @Test
    public void testGetBaseDefinition() throws Exception {
        final StructureDefinition structureDefinition = Mockito.mock(StructureDefinition.class);
        final StructureDefinitionAccessorR5 accessor = newAccessor(structureDefinition);

        // Case 1: the wrapped structure definition does not define a base definition
        //         -> the accessor must report Optional.empty()
        Mockito.when(structureDefinition.hasBaseDefinition()).thenReturn(false);

        final Optional<String> resultWithoutBaseDefinition = accessor.getBaseDefinition();
        assertThat(resultWithoutBaseDefinition.isPresent(), Matchers.is(false));
        assertThat(resultWithoutBaseDefinition, Matchers.equalTo(Optional.<String>empty()));

        // Case 2: the wrapped structure definition defines a base definition
        //         -> the accessor must report Optional.of(baseDefinition)
        Mockito.when(structureDefinition.hasBaseDefinition()).thenReturn(true);
        Mockito.when(structureDefinition.getBaseDefinition()).thenReturn("DomainResource");

        final Optional<String> resultWithBaseDefinition = accessor.getBaseDefinition();
        assertThat(resultWithBaseDefinition.isPresent(), Matchers.is(true));
        assertThat(resultWithBaseDefinition, Matchers.equalTo(Optional.of("DomainResource")));
        assertThat(resultWithBaseDefinition.get(), Matchers.equalTo("DomainResource"));
    }

    /**
     * Creates the accessor under test around the given (mocked) structure definition.
     * The constructor is resolved by parameter type so that the test does not depend on
     * the exact parameter order of the accessor's constructor.
     */
    private static StructureDefinitionAccessorR5 newAccessor(final StructureDefinition structureDefinition) throws Exception {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        for (final Constructor<?> constructor : StructureDefinitionAccessorR5.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean acceptsStructureDefinition = false;

            for (int i = 0; i < parameterTypes.length; i++) {
                if (StructureDefinition.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = structureDefinition;
                    acceptsStructureDefinition = true;
                } else if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = cache;
                }
            }

            if (acceptsStructureDefinition) {
                constructor.setAccessible(true);
                return (StructureDefinitionAccessorR5) constructor.newInstance(arguments);
            }
        }

        throw new IllegalStateException("StructureDefinitionAccessorR5 provides no constructor accepting a "
                + StructureDefinition.class.getName() + ".");
    }
}
