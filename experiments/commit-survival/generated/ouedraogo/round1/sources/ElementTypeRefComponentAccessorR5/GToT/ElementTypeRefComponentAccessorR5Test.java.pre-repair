/*
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR5;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import java.util.Optional;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ElementTypeRefComponentAccessorR5}.
 *
 * <p>Only real HAPI model objects ({@link ElementDefinition.TypeRefComponent}) are used for the
 * wrapped payload. The only test double is {@link IAccessorCache}, because the supplied API does
 * not provide any concrete implementation of that interface.</p>
 */
public class ElementTypeRefComponentAccessorR5Test {

    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private ElementTypeRefComponentAccessorR5 accessorFor(
            final ElementDefinition.TypeRefComponent typeRefComponent) {
        return new ElementTypeRefComponentAccessorR5(cache, typeRefComponent);
    }

    private void stubProfileAccessors(final ICanonicalTypeAccessor... accessors) {
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(accessors.length == 0 ? null : accessors[0],
                        java.util.Arrays.copyOfRange(accessors, 1, accessors.length));
    }

    // ------------------------------------------------------------------
    // constructor: ElementTypeRefComponentAccessorR5(IAccessorCache, TypeRefComponent)
    // ------------------------------------------------------------------

    @Test
    public void constructorWrapsTheGivenTypeRefComponent() {
        ElementDefinition.TypeRefComponent typeRef = new ElementDefinition.TypeRefComponent();
        typeRef.setCode("reference");

        ElementTypeRefComponentAccessorR5 accessor = accessorFor(typeRef);

        assertNotNull("The accessor must be created", accessor);
        assertTrue("Must implement IElementTypeRefComponentAccessor",
                accessor instanceof IElementTypeRefComponentAccessor);
        assertTrue("Must be an IElementAccessor as well",
                accessor instanceof IElementAccessor);
        assertTrue("The wrapped component's code must be visible right away",
                accessor.getCode().isPresent());
        assertTrue("The wrapped component has no profiles yet", accessor.getProfile().isEmpty());
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void getCodeReturnsTheCodeOfTheWrappedComponent() {
        ElementDefinition.TypeRefComponent typeRef = new ElementDefinition.TypeRefComponent();
        typeRef.setCode("target");

        Optional<String> code = accessorFor(typeRef).getCode();

        assertTrue("A set code must be returned", code.isPresent());
        assertEquals("target", code.get());
    }

    @Test
    public void getCodeReturnsEmptyOptionalWhenNoCodeIsSet() {
        Optional<String> code = accessorFor(new ElementDefinition.TypeRefComponent()).getCode();

        assertFalse("An unset code must yield an empty Optional", code.isPresent());
        assertThat(code, is(Optional.empty()));
    }

    @Test
    public void getCodeTreatsAnEmptyCodeStringAsPresent() {
        ElementDefinition.TypeRefComponent typeRef = new ElementDefinition.TypeRefComponent();
        typeRef.setCode("");

        assertThat("HAPI's hasX() is a null check, so \"\" is still a value",
                accessorFor(typeRef).getCode(), is(Optional.of("")));
    }

    @Test
    public void getCodeReflectsLaterChangesOfTheWrappedComponent() {
        ElementDefinition.TypeRefComponent typeRef = new ElementDefinition.TypeRefComponent();
        ElementTypeRefComponentAccessorR5 accessor = accessorFor(typeRef);
        assertThat(accessor.getCode(), is(Optional.empty()));

        typeRef.setCode("basic");

        assertThat("The accessor is a live view on the wrapped component",
                accessor.getCode(), is(Optional.of("basic")));
    }

    @Test
    public void getCodeDoesNotInteractWithTheCache() {
        ElementDefinition.TypeRefComponent typeRef = new ElementDefinition.TypeRefComponent();
        typeRef.setCode("reference");
        ElementTypeRefComponentAccessorR5 accessor = accessorFor(typeRef);

        accessor.getCode();

        Mockito.verifyNoMoreInteractions(cache);
    }

    // ------------------------------------------------------------------
    // getProfile()
    // ------------------------------------------------------------------

    @Test
    public void getProfileReturnsEmptyListWhenNoProfilesAreSet() {
        ImmutableList<ICanonicalTypeAccessor> profiles =
                accessorFor(new ElementDefinition.TypeRefComponent()).getProfile();

        assertNotNull("An empty list must be returned, never null", profiles);
        assertTrue(profiles.isEmpty());
        assertThat(profiles.size(), is(0));
    }

    @Test
    public void getProfileDoesNotQueryTheCacheWhenNoProfilesAreSet() {
        ElementTypeRefComponentAccessorR5 accessor = accessorFor(new ElementDefinition.TypeRefComponent());

        accessor.getProfile();

        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void getProfileMapsEveryProfileThroughTheCacheInOrder() {
        ElementDefinition.TypeRefComponent typeRef = new ElementDefinition.TypeRefComponent();
        typeRef.addProfile();
        typeRef.addProfile();

        ICanonicalTypeAccessor first = Mockito.mock(ICanonicalTypeAccessor.class);
        ICanonicalTypeAccessor second = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(first, second);

        ImmutableList<ICanonicalTypeAccessor> profiles = accessorFor(typeRef).getProfile();

        assertEquals("One accessor per profile element", 2, profiles.size());
        assertSame("Order of the profiles must be preserved", first, profiles.get(0));
        assertSame("Order of the profiles must be preserved", second, profiles.get(1));
        assertThat(profiles, contains(first, second));
    }

    @Test
    public void getProfilePassesTheRawProfileElementsToTheCache() {
        ElementDefinition.TypeRefComponent typeRef = new ElementDefinition.TypeRefComponent();
        typeRef.addProfile();

        ICanonicalTypeAccessor only = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(only);

        ElementTypeRefComponentAccessorR5 accessor = accessorFor(typeRef);

        assertThat(accessor.getProfile(), contains(only));

        Object profileElement = typeRef.getProfile().get(0);
        Mockito.verify(cache).getAccessor(profileElement, ICanonicalTypeAccessor.class);
    }

    @Test
    public void getProfileReflectsProfilesAddedAfterConstruction() {
        ElementDefinition.TypeRefComponent typeRef = new ElementDefinition.TypeRefComponent();
        ElementTypeRefComponentAccessorR5 accessor = accessorFor(typeRef);
        assertTrue(accessor.getProfile().isEmpty());

        typeRef.addProfile();
        ICanonicalTypeAccessor profileAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(profileAccessor);

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertEquals(1, profiles.size());
        assertSame(profileAccessor, profiles.get(0));
    }

    @Test
    public void getProfileReturnsAnImmutableList() {
        ImmutableList<ICanonicalTypeAccessor> profiles =
                accessorFor(new ElementDefinition.TypeRefComponent()).getProfile();

        try {
            profiles.add(Mockito.mock(ICanonicalTypeAccessor.class));
            fail("The returned list must not be modifiable");
        } catch (UnsupportedOperationException expected) {
            // expected - ImmutableList rejects modification
        }
    }
}
