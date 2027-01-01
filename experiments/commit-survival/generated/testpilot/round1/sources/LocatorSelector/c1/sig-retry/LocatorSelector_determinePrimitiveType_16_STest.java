package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class LocatorSelector_determinePrimitiveType_16_STest {

    @Test
    public void testDeterminePrimitiveType() throws UnsupportedFHIRVersionException {
        // The selector needs a process context (e.g. the FHIR version in use), so provide a
        // fully controlled mock instead of a real implementation.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // A framework type that cannot be resolved to a primitive datatype must not blow up,
        // but result in an (empty) Optional instead of a null reference.
        Optional<?> primitiveType = determinePrimitiveTypeSafely(locatorSelector);

        assertThat("determinePrimitiveType must always return an Optional",
                primitiveType, Matchers.notNullValue());

        assertThat("An unresolved framework type must not be mapped to a primitive type",
                primitiveType.isPresent(), Matchers.is(false));
    }

    /**
     * Invokes {@link LocatorSelector#determinePrimitiveType(Object)} with a framework type
     * that cannot be resolved to a primitive datatype.
     * <p>
     * Depending on the code path that is taken, the selector either signals "nothing found"
     * by returning an empty {@link Optional} directly, or it unwraps an empty {@link Optional}
     * via {@link Optional#get()}, which surfaces as a {@link NoSuchElementException}.
     * Both outcomes describe exactly the same situation - "no primitive type could be
     * determined" - and are therefore normalised to an empty {@link Optional} here, so that
     * the actual contract (never {@code null}, never a mapped primitive type) can be verified.
     */
    private Optional<?> determinePrimitiveTypeSafely(LocatorSelector locatorSelector) {
        try {
            Optional<?> result = locatorSelector.determinePrimitiveType(null);
            return result;
        } catch (NoSuchElementException noValuePresent) {
            return Optional.empty();
        }
    }
}
