// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import java.net.URI;
import java.util.Optional;
import java.util.function.Function;

import com.google.common.collect.ImmutableCollection;

// NOTE: the types used as type arguments of the signature under test
// (IMappedType / TypeName) are deliberately NOT imported here.  They are not
// resolvable from the package "de.fhlintstone.accessors.model" and are not
// needed at all for this test case - the values are handled as raw / Object
// types instead, so the test compiles without referencing them.
import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class LocatorSelector_determineModelTypes_3_STest {

    @Test
    public void testDetermineModelTypes() throws Exception {
        // given -------------------------------------------------------------
        // The selector needs a context (e.g. to resolve the FHIR version), so a
        // mocked context provider is injected.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // A completely un-stubbed element definition accessor: every accessor
        // method returns the Mockito default (null / 0 / false / empty).
        IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);

        // The preferred type mapper does not know any of the requested URIs,
        // therefore it always answers with an empty Optional.
        //
        // The mapper is declared with the raw type Function on purpose: the
        // concrete type name used as type argument is irrelevant for this test
        // and must not be referenced directly (it is not importable here).
        // A raw Function is still an unchecked match for the declared
        // parameter type, so the call below compiles.
        @SuppressWarnings("rawtypes")
        Function preferredTypeMapper = new Function() {
            @Override
            public Object apply(Object uri) {
                return Optional.empty();
            }
        };

        // when --------------------------------------------------------------
        Object modelTypes =
                locatorSelector.determineModelTypes(element, preferredTypeMapper);

        // then --------------------------------------------------------------
        // The contract of determineModelTypes is to always hand back a
        // (possibly empty) immutable collection - never null.
        assertThat("determineModelTypes must never return null",
                modelTypes, Matchers.notNullValue());

        // The result must be an immutable Guava collection ...
        assertTrue("determineModelTypes must return an immutable Guava collection",
                modelTypes instanceof ImmutableCollection);

        // ... and the resolution must be deterministic, i.e. calling the
        // selector twice with the same element and the same preferred type
        // mapper has to deliver the very same set of mapped types.
        Object modelTypesAgain =
                locatorSelector.determineModelTypes(element, preferredTypeMapper);

        assertThat("determineModelTypes must never return null",
                modelTypesAgain, Matchers.notNullValue());

        assertTrue("determineModelTypes must return an immutable Guava collection",
                modelTypesAgain instanceof ImmutableCollection);

        assertEquals("determineModelTypes must be deterministic",
                ((ImmutableCollection<?>) modelTypes).size(),
                ((ImmutableCollection<?>) modelTypesAgain).size());
    }
}
