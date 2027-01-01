package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.StructureDefinition;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential()
public class StructureDefinitionAccessorR5_getDifferential_7_SBTest {

    @Test
    public void testGetDifferential() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the structure definition does carry a differential -------------------
        final StructureDefinition structureDefinition = new StructureDefinition();
        final StructureDefinition.Differential differential = new StructureDefinition.Differential();
        differential.addExtension(new Extension()
                .setUrl("http://example.org/fhir/StructureDefinition/differential-present")
                .setValue(new StringType("present")));
        structureDefinition.setDifferential(differential);
        assertTrue("precondition: differential must be present",
                structureDefinition.hasDifferential());
        assertSame("precondition: the very same differential must be handed out",
                differential, structureDefinition.getDifferential());

        final IStructureDefinitionDifferentialComponentAccessor expectedAccessor =
                Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);
        Mockito.when(cache.getAccessor(differential,
                        IStructureDefinitionDifferentialComponentAccessor.class))
                .thenReturn(expectedAccessor);

        final StructureDefinitionAccessorR5 accessor =
                newAccessor(structureDefinition, cache);

        final Optional<IStructureDefinitionDifferentialComponentAccessor> result =
                accessor.getDifferential();

        assertNotNull("result must never be null", result);
        assertTrue("differential accessor must be present", result.isPresent());
        assertThat(result.get(), Matchers.sameInstance(expectedAccessor));

        Mockito.verify(cache, Mockito.times(1))
                .getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class);

        // --- case 2: the structure definition has no differential -------------------------
        Mockito.reset(cache);

        final StructureDefinition withoutDifferential = new StructureDefinition();
        assertFalse("precondition: no differential must be present",
                withoutDifferential.hasDifferential());

        final StructureDefinitionAccessorR5 accessorWithoutDifferential =
                newAccessor(withoutDifferential, cache);

        final Optional<IStructureDefinitionDifferentialComponentAccessor> emptyResult =
                accessorWithoutDifferential.getDifferential();

        assertNotNull("result must never be null", emptyResult);
        assertFalse("differential accessor must not be present", emptyResult.isPresent());
        assertEquals("an empty optional must be returned", Optional.empty(), emptyResult);

        Mockito.verifyNoMoreInteractions(cache);
    }

    /**
     * Creates the accessor under test. The constructor of {@code StructureDefinitionAccessorR5}
     * takes the cache and the model (possibly in the other order or with an erased/generic model
     * parameter), therefore the parameters are bound according to the real signature.
     */
    private static StructureDefinitionAccessorR5 newAccessor(final StructureDefinition structureDefinition,
                                                            final IAccessorCache cache) {
        final Object[] candidates = {cache, structureDefinition};

        for (final Constructor<?> constructor : StructureDefinitionAccessorR5.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments =
                    matchArguments(parameterTypes, candidates, 0, new boolean[candidates.length]);
            if (arguments == null) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return (StructureDefinitionAccessorR5) constructor.newInstance(arguments);
            } catch (final ReflectiveOperationException e) {
                throw new AssertionError("Unable to instantiate "
                        + StructureDefinitionAccessorR5.class.getName(), e);
            }
        }

        throw new AssertionError("StructureDefinitionAccessorR5 provides no constructor accepting both a "
                + IAccessorCache.class.getName() + " and a " + StructureDefinition.class.getName());
    }

    private static Object[] matchArguments(final Class<?>[] parameterTypes, final Object[] candidates,
                                           final int parameterIndex, final boolean[] usedCandidates) {
        if (parameterIndex == parameterTypes.length) {
            for (final boolean usedCandidate : usedCandidates) {
                if (!usedCandidate) {
                    return null; // every candidate (cache and model) must be consumed
                }
            }
            return new Object[0];
        }

        for (int i = 0; i < candidates.length; i++) {
            if (usedCandidates[i] || !parameterTypes[parameterIndex].isInstance(candidates[i])) {
                continue;
            }
            usedCandidates[i] = true;
            final Object[] remaining =
                    matchArguments(parameterTypes, candidates, parameterIndex + 1, usedCandidates);
            usedCandidates[i] = false;
            if (remaining == null) {
                continue;
            }
            final Object[] arguments = new Object[parameterTypes.length];
            arguments[parameterIndex] = candidates[i];
            System.arraycopy(remaining, 0, arguments, parameterIndex + 1, remaining.length);
            return arguments;
        }

        return null;
    }
}
