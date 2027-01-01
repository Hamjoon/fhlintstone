// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import java.net.URI;
import java.util.Optional;
import java.util.function.Function;

import com.google.common.collect.ImmutableCollection;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IMappedType;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.TypeName;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public ImmutableCollection<IMappedType> determineModelTypes(
//             IElementDefinitionAccessor element, Function<URI, Optional<TypeName>> preferredTypeMapper)
//             throws TypeLocatorException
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
        Function<URI, Optional<TypeName>> preferredTypeMapper = new Function<URI, Optional<TypeName>>() {
            @Override
            public Optional<TypeName> apply(URI uri) {
                return Optional.empty();
            }
        };

        // when --------------------------------------------------------------
        ImmutableCollection<IMappedType> modelTypes =
                locatorSelector.determineModelTypes(element, preferredTypeMapper);

        // then --------------------------------------------------------------
        // The contract of determineModelTypes is to always hand back a
        // (possibly empty) immutable collection - never null.
        assertThat("determineModelTypes must never return null",
                modelTypes, Matchers.notNullValue());

        // The result must be an immutable Guava collection ...
        assertThat(modelTypes, Matchers.instanceOf(ImmutableCollection.class));

        // ... and the resolution must be deterministic, i.e. calling the
        // selector twice with the same element and the same preferred type
        // mapper has to deliver the very same set of mapped types.
        ImmutableCollection<IMappedType> modelTypesAgain =
                locatorSelector.determineModelTypes(element, preferredTypeMapper);

        assertThat("determineModelTypes must be deterministic",
                modelTypesAgain, Matchers.equalTo(modelTypes));
        assertThat(modelTypesAgain, Matchers.sameInstance(Matchers.notNullValue()));
    }
}
