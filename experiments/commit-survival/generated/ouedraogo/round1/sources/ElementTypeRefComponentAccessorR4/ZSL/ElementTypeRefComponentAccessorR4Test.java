
/*
 *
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
 *
 */
package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.model.ElementAccessorR4;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import java.util.Optional;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ElementTypeRefComponentAccessorR4}.
 */
public class ElementTypeRefComponentAccessorR4Test {

    private static final String PROFILE_A = "http://example.com/StructureDefinition/accessor-a";
    private static final String PROFILE_B = "http://example.com/StructureDefinition/accessor-b";

    /**
     * Creates a mocked accessor cache.
     *
     * @return the mocked cache
     */
    private static IAccessorCache createCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    /**
     * Creates a mocked {@link ElementDefinition.TypeRefComponent}.
     *
     * @return the mocked type reference component
     */
    private static ElementDefinition.TypeRefComponent createTypeRefComponent() {
        return Mockito.mock(ElementDefinition.TypeRefComponent.class);
    }

    @Test
    public void testConstructorWrapsRealEmptyTypeRefComponent() {
        final IAccessorCache cache = createCache();
        final ElementDefinition.TypeRefComponent typeRefComponent = new ElementDefinition.TypeRefComponent();

        final ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, typeRefComponent);

        assertNotNull(accessor);
        assertThat(accessor, is(instanceOf(IElementTypeRefComponentAccessor.class)));
        assertThat(accessor, is(instanceOf(IElementAccessor.class)));
        assertThat(accessor, is(instanceOf(IBaseAccessor.class)));
        assertThat(accessor, is(instanceOf(IAccessor.class)));
        assertThat(accessor, is(instanceOf(Accessor.class)));
        assertThat(accessor, is(instanceOf(ElementAccessorR4.class)));
        assertThat(accessor, is(instanceOf(BaseAccessorR4.class)));
        assertThat(accessor, is(instanceOf(ElementTypeRefComponentAccessorR4.class)));
    }

    @Test
    public void testConstructorAcceptsNullCache() {
        final ElementDefinition.TypeRefComponent typeRefComponent = new ElementDefinition.TypeRefComponent();

        final ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(null, typeRefComponent);

        assertNotNull(accessor);
        assertThat(accessor.getCode(), is(Optional.empty()));
    }

    @Test
    public void testGetCodeReturnsEmptyOptionalIfCodeIsMissing() {
        final IAccessorCache cache = createCache();
        final ElementDefinition.TypeRefComponent typeRefComponent = new ElementDefinition.TypeRefComponent();

        final ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, typeRefComponent);

        final Optional<String> code = accessor.getCode();

        assertThat(code, is(notNullValue()));
        assertFalse(code.isPresent());
        assertThat(code, is(Optional.empty()));
        // no interaction with the cache is needed for reading the code
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetCodeReturnsWrappedCodeIfPresent() {
        final IAccessorCache cache = createCache();
        final ElementDefinition.TypeRefComponent typeRefComponent = createTypeRefComponent();
        Mockito.when(typeRefComponent.hasCode()).thenReturn(true);
        Mockito.when(typeRefComponent.getCode()).thenReturn("element");

        final ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, typeRefComponent);

        final Optional<String> code = accessor.getCode();

        assertThat(code, is(Optional.of("element")));
        assertTrue(code.isPresent());
        assertEquals("element", code.get());
        Mockito.verify(typeRefComponent).hasCode();
        Mockito.verify(typeRefComponent).getCode();
    }

    @Test
    public void testGetCodeReturnsEmptyStringIfCodeIsEmpty() {
        final IAccessorCache cache = createCache();
        final ElementDefinition.TypeRefComponent typeRefComponent = createTypeRefComponent();
        Mockito.when(typeRefComponent.hasCode()).thenReturn(true);
        Mockito.when(typeRefComponent.getCode()).thenReturn("");

        final ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, typeRefComponent);

        assertThat(accessor.getCode(), is(Optional.of("")));
    }

    @Test
    public void testGetProfileReturnsEmptyListIfNoProfilesAreSet() {
        final IAccessorCache cache = createCache();
        final ElementDefinition.TypeRefComponent typeRefComponent = new ElementDefinition.TypeRefComponent();

        final ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, typeRefComponent);

        final ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertThat(profiles, is(notNullValue()));
        assertThat(profiles, is(empty()));
        assertTrue(profiles.isEmpty());
        assertEquals(ImmutableList.of(), profiles);
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetProfileReturnsEmptyListIfFlagIsFalseEvenThoughListExists() {
        final IAccessorCache cache = createCache();
        final ElementDefinition.TypeRefComponent typeRefComponent = createTypeRefComponent();
        Mockito.when(typeRefComponent.hasProfile()).thenReturn(false);

        final ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, typeRefComponent);

        final ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertThat(profiles, is(empty()));
        Mockito.verify(typeRefComponent, Mockito.never()).getProfile();
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetProfileReturnsEmptyListIfProfileListIsEmpty() {
        final IAccessorCache cache = createCache();
        final ElementDefinition.TypeRefComponent typeRefComponent = createTypeRefComponent();
        Mockito.when(typeRefComponent.hasProfile()).thenReturn(true);
        Mockito.when(typeRefComponent.getProfile()).thenReturn(ImmutableList.of());

        final ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, typeRefComponent);

        final ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertThat(profiles, is(empty()));
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetProfileMapsSingleProfileToCanonicalTypeAccessor() {
        final IAccessorCache cache = createCache();
        final ICanonicalTypeAccessor canonicalAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(PROFILE_A, ICanonicalTypeAccessor.class)).thenReturn(canonicalAccessor);

        final ElementDefinition.TypeRefComponent typeRefComponent = createTypeRefComponent();
        Mockito.when(typeRefComponent.hasProfile()).thenReturn(true);
        Mockito.when(typeRefComponent.getProfile()).thenReturn(ImmutableList.of(PROFILE_A));

        final ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, typeRefComponent);

        final ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertThat(profiles, is(hasSize(1)));
        assertSame(canonicalAccessor, profiles.get(0));
        Mockito.verify(cache).getAccessor(PROFILE_A, ICanonicalTypeAccessor.class);
    }

    @Test
    public void testGetProfilePreservesOrderOfAllProfiles() {
        final IAccessorCache cache = createCache();
        final ICanonicalTypeAccessor accessorA = Mockito.mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor accessorB = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(PROFILE_A, ICanonicalTypeAccessor.class)).thenReturn(accessorA);
        Mockito.when(cache.getAccessor(PROFILE_B, ICanonicalTypeAccessor.class)).thenReturn(accessorB);

        final ElementDefinition.TypeRefComponent typeRefComponent = createTypeRefComponent();
        Mockito.when(typeRefComponent.hasProfile()).thenReturn(true);
        Mockito.when(typeRefComponent.getProfile())
                .thenReturn(ImmutableList.of(PROFILE_A, PROFILE_B));

        final ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, typeRefComponent);

        final ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertThat(profiles, is(hasSize(2)));
        assertSame(accessorA, profiles.get(0));
        assertSame(accessorB, profiles.get(1));
        assertEquals(ImmutableList.of(accessorA, accessorB), profiles);
        Mockito.verify(cache).getAccessor(PROFILE_A, ICanonicalTypeAccessor.class);
        Mockito.verify(cache).getAccessor(PROFILE_B, ICanonicalTypeAccessor.class);
    }

    @Test
    public void testGetProfileResultIsImmutable() {
        final IAccessorCache cache = createCache();
        final ICanonicalTypeAccessor canonicalAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(PROFILE_A, ICanonicalTypeAccessor.class)).thenReturn(canonicalAccessor);

        final ElementDefinition.TypeRefComponent typeRefComponent = createTypeRefComponent();
        Mockito.when(typeRefComponent.hasProfile()).thenReturn(true);
        Mockito.when(typeRefComponent.getProfile()).thenReturn(ImmutableList.of(PROFILE_A));

        final ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, typeRefComponent);

        final ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();
        try {
            profiles.add(canonicalAccessor);
            fail("Expected an UnsupportedOperationException for the immutable profile list.");
        } catch (final UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void testGetProfileResultWithoutProfilesIsImmutable() {
        final IAccessorCache cache = createCache();
        final ElementDefinition.TypeRefComponent typeRefComponent = new ElementDefinition.TypeRefComponent();

        final ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, typeRefComponent);

        final ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();
        try {
            profiles.add(Mockito.mock(ICanonicalTypeAccessor.class));
            fail("Expected an UnsupportedOperationException for the immutable profile list.");
        } catch (final UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void testGetCodeAndProfileCanBeCombined() {
        final IAccessorCache cache = createCache();
        final ICanonicalTypeAccessor canonicalAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(PROFILE_B, ICanonicalTypeAccessor.class)).thenReturn(canonicalAccessor);

        final ElementDefinition.TypeRefComponent typeRefComponent = createTypeRefComponent();
        Mockito.when(typeRefComponent.hasCode()).thenReturn(true);
        Mockito.when(typeRefComponent.getCode()).thenReturn("reference");
        Mockito.when(typeRefComponent.hasProfile()).thenReturn(true);
        Mockito.when(typeRefComponent.getProfile()).thenReturn(ImmutableList.of(PROFILE_B));

        final ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, typeRefComponent);

        assertThat(((IElementTypeRefComponentAccessor) accessor).getCode(), is(Optional.of("reference")));
        assertThat(accessor.getProfile(), is(hasSize(1)));
        assertSame(canonicalAccessor, accessor.getProfile().get(0));
    }

    @Test
    public void testRepeatedCallsReturnConsistentResults() {
        final IAccessorCache cache = createCache();
        final ICanonicalTypeAccessor canonicalAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(PROFILE_A, ICanonicalTypeAccessor.class)).thenReturn(canonicalAccessor);

        final ElementDefinition.TypeRefComponent typeRefComponent = createTypeRefComponent();
        Mockito.when(typeRefComponent.hasCode()).thenReturn(true);
        Mockito.when(typeRefComponent.getCode()).thenReturn("element");
        Mockito.when(typeRefComponent.hasProfile()).thenReturn(true);
        Mockito.when(typeRefComponent.getProfile()).thenReturn(ImmutableList.of(PROFILE_A));

        final ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, typeRefComponent);

        assertEquals(Optional.of("element"), accessor.getCode());
        assertEquals(Optional.of("element"), accessor.getCode());
        assertEquals(accessor.getProfile(), accessor.getProfile());
        assertEquals(1, accessor.getProfile().size());
    }

    @Test
    public void testEqualityAndHashCode() {
        final IAccessorCache cache = createCache();
        final ElementDefinition.TypeRefComponent sharedComponent = createTypeRefComponent();
        final ElementDefinition.TypeRefComponent otherComponent = createTypeRefComponent();

        final ElementTypeRefComponentAccessorR4 first =
                new ElementTypeRefComponentAccessorR4(cache, sharedComponent);
        final ElementTypeRefComponentAccessorR4 second =
                new ElementTypeRefComponentAccessorR4(cache, sharedComponent);
        final ElementTypeRefComponentAccessorR4 other =
                new ElementTypeRefComponentAccessorR4(cache, otherComponent);

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, other);
        assertNotEquals(first, null);
        assertNotEquals(first, new Object());
    }

    @Test
    public void testToStringIsAvailable() {
        final IAccessorCache cache = createCache();
        final ElementDefinition.TypeRefComponent typeRefComponent = new ElementDefinition.TypeRefComponent();

        final ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, typeRefComponent);

        assertThat(accessor.toString(), is(notNullValue()));
    }
}
