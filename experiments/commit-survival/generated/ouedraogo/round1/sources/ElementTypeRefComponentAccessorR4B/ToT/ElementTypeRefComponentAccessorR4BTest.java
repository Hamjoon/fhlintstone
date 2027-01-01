
/*
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 */
package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import java.util.Optional;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Unit tests for {@link ElementTypeRefComponentAccessorR4B}.
 *
 * <p>All FHIR model objects ({@link TypeRefComponent}, {@link CanonicalType}) are created as real
 * instances through their public constructors/setters. Only the collaborators that have no public
 * implementation in the API under test - the {@link IAccessorCache} and the resolved
 * {@link ICanonicalTypeAccessor}s - are replaced by test doubles, so that the delegation of
 * {@code getProfile()} can be observed.</p>
 */
public class ElementTypeRefComponentAccessorR4BTest {

    private static final String TYPE_CODE = "http://hl7.org/fhir/types/Patient";
    private static final String PROFILE_ONE = "http://example.org/StructureDefinition/patient-extended";
    private static final String PROFILE_TWO = "http://example.org/StructureDefinition/observation-lab";

    private IAccessorCache cache;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------------------------------

    /**
     * Builds a real TypeRefComponent. A {@code null} code leaves the "code" element unset.
     */
    private static TypeRefComponent typeRef(final String code, final String... profiles) {
        final TypeRefComponent typeRef = new TypeRefComponent();
        if (code != null) {
            typeRef.setCode(code);
        }
        for (final String profile : profiles) {
            typeRef.addProfile(new CanonicalType(profile));
        }
        return typeRef;
    }

    private ElementTypeRefComponentAccessorR4B accessor(final TypeRefComponent typeRef) {
        return new ElementTypeRefComponentAccessorR4B(cache, typeRef);
    }

    // ------------------------------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------------------------------

    @Test
    public void constructorWrapsModelAndExposesTheFullAccessorContract() {
        final TypeRefComponent typeRef = typeRef(TYPE_CODE);

        final ElementTypeRefComponentAccessorR4B accessor = accessor(typeRef);

        assertNotNull(accessor);
        assertThat(accessor, instanceOf(IElementTypeRefComponentAccessor.class));
        assertThat(accessor, instanceOf(IElementAccessor.class));
        assertThat(accessor, instanceOf(IBaseAccessor.class));
        assertThat(accessor, instanceOf(Accessor.class));
        // the wrapped model is immediately usable through the interface contract
        assertThat(accessor.getCode(), is(Optional.of(TYPE_CODE)));
    }

    // ------------------------------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------------------------------

    @Test
    public void getCodeReturnsTheCodeOfTheWrappedTypeRef() {
        final ElementTypeRefComponentAccessorR4B accessor = accessor(typeRef(TYPE_CODE));

        final Optional<String> code = accessor.getCode();

        assertNotNull(code);
        assertTrue(code.isPresent());
        assertEquals(TYPE_CODE, code.get());
        // the accessor is a view on the model, repeated calls are stable
        assertThat(accessor.getCode(), is(Optional.of(TYPE_CODE)));
    }

    @Test
    public void getCodeIsEmptyWhenNoCodeIsDeclared() {
        final ElementTypeRefComponentAccessorR4B accessor = accessor(typeRef(null));

        assertEquals(Optional.empty(), accessor.getCode());
    }

    @Test
    public void getCodeIsEmptyWhenTheCodeIsRemovedFromTheWrappedModel() {
        final TypeRefComponent typeRef = typeRef(TYPE_CODE);
        final ElementTypeRefComponentAccessorR4B accessor = accessor(typeRef);
        assertThat(accessor.getCode(), is(Optional.of(TYPE_CODE)));

        typeRef.setCode(null);

        assertEquals(Optional.empty(), accessor.getCode());
    }

    @Test
    public void getCodeReflectsLaterChangesOfTheWrappedModel() {
        final TypeRefComponent typeRef = typeRef(null);
        final ElementTypeRefComponentAccessorR4B accessor = accessor(typeRef);
        assertEquals(Optional.empty(), accessor.getCode());

        typeRef.setCode("Observation");

        assertThat(accessor.getCode(), is(Optional.of("Observation")));
    }

    // ------------------------------------------------------------------------------------------
    // getProfile()
    // ------------------------------------------------------------------------------------------

    @Test
    public void getProfileIsEmptyListWhenNoProfileIsDeclared() {
        final ElementTypeRefComponentAccessorR4B accessor = accessor(typeRef(TYPE_CODE));

        final ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertNotNull(profiles);
        assertTrue(profiles.isEmpty());
        assertEquals(0, profiles.size());
        // nothing may be resolved from the cache when no profile is declared
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class));
    }

    @Test
    public void getProfileResolvesEveryDeclaredProfileThroughTheCacheInOrder() {
        final CanonicalType profileOne = new CanonicalType(PROFILE_ONE);
        final CanonicalType profileTwo = new CanonicalType(PROFILE_TWO);
        final TypeRefComponent typeRef = new TypeRefComponent();
        typeRef.setCode(TYPE_CODE);
        typeRef.addProfile(profileOne);
        typeRef.addProfile(profileTwo);

        final ICanonicalTypeAccessor first = Mockito.mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor second = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(profileOne), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(first);
        Mockito.when(cache.getAccessor(Mockito.same(profileTwo), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(second);

        final ImmutableList<ICanonicalTypeAccessor> profiles = accessor(typeRef).getProfile();

        assertEquals(2, profiles.size());
        assertSame(first, profiles.get(0));
        assertSame(second, profiles.get(1));
        Mockito.verify(cache).getAccessor(Mockito.same(profileOne), Mockito.eq(ICanonicalTypeAccessor.class));
        Mockito.verify(cache).getAccessor(Mockito.same(profileTwo), Mockito.eq(ICanonicalTypeAccessor.class));
    }

    @Test
    public void getProfileReturnsAnImmutableList() {
        final CanonicalType profile = new CanonicalType(PROFILE_ONE);
        final TypeRefComponent typeRef = new TypeRefComponent();
        typeRef.addProfile(profile);
        final ICanonicalTypeAccessor resolved = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(profile), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(resolved);

        final ImmutableList<ICanonicalTypeAccessor> profiles = accessor(typeRef).getProfile();

        assertEquals(1, profiles.size());
        try {
            profiles.add(resolved);
            fail("Expected the returned profile list to be immutable");
        } catch (final UnsupportedOperationException expected) {
            // expected: callers must not be able to modify the accessor's view
        }
    }

    @Test
    public void getProfileIsEmptyAndImmutableWhenNoProfileIsDeclared() {
        final ElementTypeRefComponentAccessorR4B accessor = accessor(typeRef(TYPE_CODE));

        final ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertTrue(profiles.isEmpty());
        try {
            profiles.add(Mockito.mock(ICanonicalTypeAccessor.class));
            fail("Expected the returned profile list to be immutable");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void getProfilePropagatesFailuresOfTheCache() {
        final CanonicalType profile = new CanonicalType(PROFILE_ONE);
        final TypeRefComponent typeRef = new TypeRefComponent();
        typeRef.addProfile(profile);
        Mockito.when(cache.getAccessor(Mockito.same(profile), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenThrow(new IllegalStateException("no accessor registered for " + PROFILE_ONE));

        final ElementTypeRefComponentAccessorR4B accessor = accessor(typeRef);

        try {
            accessor.getProfile();
            fail("Expected the cache failure to reach the caller");
        } catch (final IllegalStateException expected) {
            assertEquals("no accessor registered for " + PROFILE_ONE, expected.getMessage());
        }
    }

    @Test
    public void getProfileFailsFastWhenTheCacheCannotResolveAProfile() {
        final CanonicalType profile = new CanonicalType(PROFILE_ONE);
        final TypeRefComponent typeRef = new TypeRefComponent();
        typeRef.addProfile(profile);
        // the cache is deliberately left unstubbed: it answers null for the unknown model object

        final ElementTypeRefComponentAccessorR4B accessor = accessor(typeRef);

        try {
            accessor.getProfile();
            fail("Expected a NullPointerException instead of a list holding null accessors");
        } catch (final NullPointerException expected) {
            // expected: ImmutableList.copyOf() rejects null elements
        }
    }

    // ------------------------------------------------------------------------------------------
    // generated equals()/hashCode() (@EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------------------------------

    @Test
    public void equalsAndHashCodeFollowTheGeneratedContract() {
        final ElementTypeRefComponentAccessorR4B accessor = accessor(new TypeRefComponent());

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
        assertNotEquals(accessor, TYPE_CODE);
    }
}

