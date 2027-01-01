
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
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import java.util.Optional;
import org.hl7.fhir.r5.model.ElementDefinition.TypeRefComponent;
import org.junit.Before;
import org.junit.Test;
import org.hamcrest.Matchers;
import org.mockito.Mockito;

/**
 * Tests for {@link ElementTypeRefComponentAccessorR5}.
 */
public class ElementTypeRefComponentAccessorR5Test {

    private static final String CODE = "Observation-status";
    private static final String PROFILE_ONE = "http://example.com/StructureDefinition/patient-de";
    private static final String PROFILE_TWO = "http://example.com/StructureDefinition/patient-at";

    private IAccessorCache cache;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
    }

    private ElementTypeRefComponentAccessorR5 newAccessor(final TypeRefComponent typeRefComponent) {
        return new ElementTypeRefComponentAccessorR5(this.cache, typeRefComponent);
    }

    // ------------------------------------------------------------------
    // Type hierarchy / interface implementation
    // ------------------------------------------------------------------

    @Test
    public void testAccessorImplementsExpectedTypes() {
        final ElementTypeRefComponentAccessorR5 accessor = newAccessor(new TypeRefComponent());

        assertTrue(accessor instanceof ElementTypeRefComponentAccessorR5);
        assertTrue(accessor instanceof IElementTypeRefComponentAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof Accessor);
        assertTrue(accessor instanceof ElementAccessorR5);
        assertTrue(accessor instanceof BaseAccessorR5);
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void testGetCodeReturnsValueIfCodeIsSet() {
        final TypeRefComponent typeRefComponent = new TypeRefComponent();
        typeRefComponent.setCode(CODE);

        final ElementTypeRefComponentAccessorR5 accessor = newAccessor(typeRefComponent);

        final Optional<String> code = accessor.getCode();
        assertNotNull(code);
        assertTrue(code.isPresent());
        assertEquals(CODE, code.get());
        assertThat(code, Matchers.is(Optional.of(CODE)));
    }

    @Test
    public void testGetCodeReturnsValueEvenIfProfileIsSet() {
        final TypeRefComponent typeRefComponent = new TypeRefComponent();
        typeRefComponent.setCode(CODE);
        typeRefComponent.addProfile(PROFILE_ONE);

        final ElementTypeRefComponentAccessorR5 accessor = newAccessor(typeRefComponent);

        assertThat(accessor.getCode(), Matchers.is(Optional.of(CODE)));
    }

    @Test
    public void testGetCodeReturnsEmptyOptionalIfCodeIsNotSet() {
        final ElementTypeRefComponentAccessorR5 accessor = newAccessor(new TypeRefComponent());

        final Optional<String> code = accessor.getCode();
        assertNotNull(code);
        assertTrue(code.isEmpty());
        assertThat(code, Matchers.is(Optional.empty()));
        assertThat(code, Matchers.equalTo(Optional.<String>empty()));
    }

    @Test
    public void testGetCodeReturnsEmptyOptionalIfOnlyProfilesAreSet() {
        final TypeRefComponent typeRefComponent = new TypeRefComponent();
        typeRefComponent.addProfile(PROFILE_ONE);

        final ElementTypeRefComponentAccessorR5 accessor = newAccessor(typeRefComponent);

        assertThat(accessor.getCode(), Matchers.is(Optional.empty()));
    }

    @Test
    public void testGetCodeIsIdempotent() {
        final TypeRefComponent typeRefComponent = new TypeRefComponent();
        typeRefComponent.setCode(CODE);

        final ElementTypeRefComponentAccessorR5 accessor = newAccessor(typeRefComponent);

        assertThat(accessor.getCode(), Matchers.is(Optional.of(CODE)));
        assertThat(accessor.getCode(), Matchers.is(Optional.of(CODE)));
    }

    // ------------------------------------------------------------------
    // getProfile()
    // ------------------------------------------------------------------

    @Test
    public void testGetProfileReturnsEmptyListIfNoProfileIsSet() {
        final ElementTypeRefComponentAccessorR5 accessor = newAccessor(new TypeRefComponent());

        final ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();
        assertNotNull(profiles);
        assertTrue(profiles.isEmpty());
        assertThat(profiles, Matchers.empty());
        assertThat(profiles, Matchers.<ICanonicalTypeAccessor>is(ImmutableList.<ICanonicalTypeAccessor>of()));
    }

    @Test
    public void testGetProfileDoesNotTouchCacheIfNoProfileIsSet() {
        final ElementTypeRefComponentAccessorR5 accessor = newAccessor(new TypeRefComponent());

        accessor.getProfile();

        verify(this.cache, never()).getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class));
    }

    @Test
    public void testGetProfileReturnsSingleAccessor() {
        final TypeRefComponent typeRefComponent = new TypeRefComponent();
        typeRefComponent.addProfile(PROFILE_ONE);

        final ICanonicalTypeAccessor expected = Mockito.mock(ICanonicalTypeAccessor.class);
        when(this.cache.getAccessor(PROFILE_ONE, ICanonicalTypeAccessor.class)).thenReturn(expected);

        final ElementTypeRefComponentAccessorR5 accessor = newAccessor(typeRefComponent);

        final ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();
        assertThat(profiles, Matchers.hasSize(1));
        assertSame(expected, profiles.get(0));
        assertThat(profiles, Matchers.contains(expected));
        verify(this.cache).getAccessor(PROFILE_ONE, ICanonicalTypeAccessor.class);
    }

    @Test
    public void testGetProfileReturnsAccessorsInModelOrder() {
        final TypeRefComponent typeRefComponent = new TypeRefComponent();
        typeRefComponent.addProfile(PROFILE_ONE);
        typeRefComponent.addProfile(PROFILE_TWO);

        final ICanonicalTypeAccessor first = Mockito.mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor second = Mockito.mock(ICanonicalTypeAccessor.class);
        when(this.cache.getAccessor(PROFILE_ONE, ICanonicalTypeAccessor.class)).thenReturn(first);
        when(this.cache.getAccessor(PROFILE_TWO, ICanonicalTypeAccessor.class)).thenReturn(second);

        final ElementTypeRefComponentAccessorR5 accessor = newAccessor(typeRefComponent);

        final ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();
        assertThat(profiles, Matchers.hasSize(2));
        assertSame(first, profiles.get(0));
        assertSame(second, profiles.get(1));
        assertThat(profiles, Matchers.contains(first, second));
        verify(this.cache).getAccessor(PROFILE_ONE, ICanonicalTypeAccessor.class);
        verify(this.cache).getAccessor(PROFILE_TWO, ICanonicalTypeAccessor.class);
    }

    @Test
    public void testGetProfileReturnsImmutableList() {
        final TypeRefComponent typeRefComponent = new TypeRefComponent();
        typeRefComponent.addProfile(PROFILE_ONE);

        final ICanonicalTypeAccessor expected = Mockito.mock(ICanonicalTypeAccessor.class);
        when(this.cache.getAccessor(PROFILE_ONE, ICanonicalTypeAccessor.class)).thenReturn(expected);

        final ElementTypeRefComponentAccessorR5 accessor = newAccessor(typeRefComponent);

        final ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();
        assertTrue(profiles instanceof ImmutableList);
        try {
            profiles.add(expected);
            fail("Expected the returned profile list to be immutable.");
        } catch (final UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void testGetProfileReturnsEqualResultOnRepeatedCalls() {
        final TypeRefComponent typeRefComponent = new TypeRefComponent();
        typeRefComponent.addProfile(PROFILE_ONE);

        final ICanonicalTypeAccessor expected = Mockito.mock(ICanonicalTypeAccessor.class);
        when(this.cache.getAccessor(PROFILE_ONE, ICanonicalTypeAccessor.class)).thenReturn(expected);

        final ElementTypeRefComponentAccessorR5 accessor = newAccessor(typeRefComponent);

        final ImmutableList<ICanonicalTypeAccessor> firstCall = accessor.getProfile();
        final ImmutableList<ICanonicalTypeAccessor> secondCall = accessor.getProfile();

        assertThat(firstCall, Matchers.is(secondCall));
        assertEquals(firstCall, secondCall);
        assertNotSame(firstCall, secondCall);
    }

    // ------------------------------------------------------------------
    // equals() / hashCode()
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        final ElementTypeRefComponentAccessorR5 accessor = newAccessor(new TypeRefComponent());

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    @Test
    public void testEqualsIsNotSatisfiedByNullOrOtherTypes() {
        final ElementTypeRefComponentAccessorR5 accessor = newAccessor(new TypeRefComponent());

        assertTrue(!accessor.equals(null));
        assertTrue(!accessor.equals("some other object"));
        assertNotEquals(accessor, (Object) null);
        assertNotEquals(accessor, "some other object");
    }

    @Test
    public void testEqualsIsConsistentForSameWrappedModelObject() {
        final TypeRefComponent typeRefComponent = new TypeRefComponent();
        typeRefComponent.setCode(CODE);

        final ElementTypeRefComponentAccessorR5 accessor = newAccessor(typeRefComponent);

        // the very same instance must always be equal to itself, even if the
        // wrapped model object is mutated in the meantime
        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertThat(accessor.getCode(), Matchers.is(Optional.of(CODE)));
    }
}
