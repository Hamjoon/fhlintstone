/*
 * Fhlintstone FHIR implementation generator
 *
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

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import java.util.Optional;
import org.hl7.fhir.r4.model.Canonical;
import org.hl7.fhir.r4.model.ElementDefinition.TypeRefComponent;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ElementTypeRefComponentAccessorR4}.
 *
 * <p>All FHIR model objects are created through the real HAPI R4 constructors and
 * fluent methods. The only collaborator that cannot be built from the available API
 * surface is {@link IAccessorCache}; it therefore acts as the single mocked
 * boundary, stubbed per model instance so that lookups stay deterministic.</p>
 */
public class ElementTypeRefComponentAccessorR4Test {

    private static final String CODE = "patient";

    private static final String PROFILE_ONE = "http://example.org/StructureDefinition/patient-with-name";
    private static final String PROFILE_TWO = "http://example.org/StructureDefinition/encounter-location";

    private IAccessorCache cache;
    private ICanonicalTypeAccessor canonicalAccessorOne;
    private ICanonicalTypeAccessor canonicalAccessorTwo;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        canonicalAccessorOne = Mockito.mock(ICanonicalTypeAccessor.class);
        canonicalAccessorTwo = Mockito.mock(ICanonicalTypeAccessor.class);
    }

    private static TypeRefComponent newTypeRefComponent() {
        return new TypeRefComponent();
    }

    private ElementTypeRefComponentAccessorR4 newAccessor(final TypeRefComponent typeRefComponent) {
        return new ElementTypeRefComponentAccessorR4(cache, typeRefComponent);
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorWrapsRealModelWithoutEagerWork() {
        TypeRefComponent typeRefComponent = newTypeRefComponent();

        ElementTypeRefComponentAccessorR4 accessor = newAccessor(typeRefComponent);

        assertNotNull("The wrapper must be created.", accessor);
        assertTrue("Must expose the R4 element type ref contract.",
                accessor instanceof IElementTypeRefComponentAccessor);
        assertTrue("Must expose the generic element contract.",
                accessor instanceof IElementAccessor);
        assertTrue("Must expose the base accessor contract.", accessor instanceof IAccessor);
        assertNotNull("Inherited rendering must not fail on an empty component.",
                accessor.toString());
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void testGetCodeReturnsPresentOptionalWhenCodeIsSet() {
        TypeRefComponent typeRefComponent = newTypeRefComponent();
        typeRefComponent.setCode(CODE);

        Optional<String> code = newAccessor(typeRefComponent).getCode();

        assertNotNull("getCode() must never return null.", code);
        assertThat(code.isPresent(), Matchers.is(true));
        assertThat(code.get(), Matchers.is(CODE));
    }

    @Test
    public void testGetCodeReturnsEmptyOptionalWhenNoCodeIsSet() {
        Optional<String> code = newAccessor(newTypeRefComponent()).getCode();

        assertNotNull("getCode() must never return null.", code);
        assertThat(code.isPresent(), Matchers.is(false));
        assertEquals(Optional.empty(), code);
    }

    @Test
    public void testGetCodeTreatsAnEmptyCodeAsAbsent() {
        TypeRefComponent typeRefComponent = newTypeRefComponent();
        typeRefComponent.setCode("");

        Optional<String> code = newAccessor(typeRefComponent).getCode();

        assertNotNull(code);
        assertFalse("A blank primitive is reported as 'not set' by the model.", code.isPresent());
        assertEquals(Optional.empty(), code);
    }

    @Test
    public void testGetCodeReflectsChangesAppliedToTheWrappedModel() {
        TypeRefComponent typeRefComponent = newTypeRefComponent();
        ElementTypeRefComponentAccessorR4 accessor = newAccessor(typeRefComponent);

        assertFalse("Nothing is set yet.", accessor.getCode().isPresent());

        typeRefComponent.setCode(CODE);

        assertThat(accessor.getCode().get(), Matchers.is(CODE));
    }

    // ------------------------------------------------------------------
    // getProfile()
    // ------------------------------------------------------------------

    @Test
    public void testGetProfileReturnsEmptyListWhenNoProfileIsSet() {
        ImmutableList<ICanonicalTypeAccessor> profiles = newAccessor(newTypeRefComponent()).getProfile();

        assertNotNull("getProfile() must never return null.", profiles);
        assertTrue("No profile means an empty list, not null.", profiles.isEmpty());
        Mockito.verifyZeroInteractions(cache);
    }

    @Test
    public void testGetProfileResolvesEveryProfileThroughTheCacheInOrder() {
        TypeRefComponent typeRefComponent = newTypeRefComponent();
        Canonical profileOne = new Canonical(PROFILE_ONE);
        Canonical profileTwo = new Canonical(PROFILE_TWO);
        typeRefComponent.addProfile(profileOne);
        typeRefComponent.addProfile(profileTwo);

        Mockito.when(cache.getAccessor(profileOne, ICanonicalTypeAccessor.class)).thenReturn(canonicalAccessorOne);
        Mockito.when(cache.getAccessor(profileTwo, ICanonicalTypeAccessor.class)).thenReturn(canonicalAccessorTwo);

        ImmutableList<ICanonicalTypeAccessor> profiles = newAccessor(typeRefComponent).getProfile();

        assertEquals("Exactly one accessor per profile.", 2, profiles.size());
        assertSame("Document order must be preserved.", canonicalAccessorOne, profiles.get(0));
        assertSame("Document order must be preserved.", canonicalAccessorTwo, profiles.get(1));
        Mockito.verify(cache).getAccessor(profileOne, ICanonicalTypeAccessor.class);
        Mockito.verify(cache).getAccessor(profileTwo, ICanonicalTypeAccessor.class);
    }

    @Test
    public void testGetProfilePicksUpProfilesAddedAfterConstruction() {
        TypeRefComponent typeRefComponent = newTypeRefComponent();
        ElementTypeRefComponentAccessorR4 accessor = newAccessor(typeRefComponent);

        assertTrue(accessor.getProfile().isEmpty());

        Canonical profile = new Canonical(PROFILE_ONE);
        typeRefComponent.addProfile(profile);
        Mockito.when(cache.getAccessor(profile, ICanonicalTypeAccessor.class)).thenReturn(canonicalAccessorOne);

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertEquals(1, profiles.size());
        assertSame(canonicalAccessorOne, profiles.get(0));
    }

    @Test
    public void testGetProfileReturnsAnImmutableSnapshot() {
        TypeRefComponent typeRefComponent = newTypeRefComponent();
        typeRefComponent.addProfile(new Canonical(PROFILE_ONE));

        Mockito.when(cache.getAccessor(Mockito.any(Object.class), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(canonicalAccessorOne);

        ImmutableList<ICanonicalTypeAccessor> profiles = newAccessor(typeRefComponent).getProfile();

        try {
            profiles.add(canonicalAccessorTwo);
            fail("The returned profile list must be immutable.");
        } catch (UnsupportedOperationException expected) {
            // expected: ImmutableList rejects modification
        }

        assertEquals("The rejected mutation must not change the snapshot.", 1, profiles.size());
        assertSame(canonicalAccessorOne, profiles.get(0));
    }

    @Test
    public void testGetProfilePropagatesCacheLookupFailures() {
        TypeRefComponent typeRefComponent = newTypeRefComponent();
        typeRefComponent.addProfile(new Canonical(PROFILE_ONE));

        Mockito.when(cache.getAccessor(Mockito.any(Object.class), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenThrow(new IllegalStateException("Unable to resolve accessor."));

        ElementTypeRefComponentAccessorR4 accessor = newAccessor(typeRefComponent);

        try {
            accessor.getProfile();
            fail("Cache failures must not be swallowed.");
        } catch (IllegalStateException expected) {
            assertEquals("Unable to resolve accessor.", expected.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // generated Object contract (@EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void testEqualsAndHashCodeFollowTheWrapperContract() {
        ElementTypeRefComponentAccessorR4 accessor = newAccessor(newTypeRefComponent());

        int firstHash = accessor.hashCode();

        assertEquals("Equality must be reflexive.", accessor, accessor);
        assertEquals("Hash codes must be stable.", firstHash, accessor.hashCode());
        assertNotEquals("No object equals null.", accessor, null);
        assertNotEquals("Foreign objects are never equal.", accessor, new Object());
    }
}
