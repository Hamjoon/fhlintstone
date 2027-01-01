/*
 * Tests for ResourceAccessorR4B.
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 */
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IResourceAccessor;
import de.fhlintstone.accessors.model.ResourceAccessorR4B;
import org.hamcrest.Matchers;
import org.hl7.fhir.r4b.model.Resource;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link ResourceAccessorR4B}.
 *
 * <p>The class under test declares exactly two members of its own public surface:
 * the constructor {@code ResourceAccessorR4B(IAccessorCache, Resource)} and
 * {@code getId()}. Everything else ({@code toString()}, {@code children()},
 * {@code getChildByName(String)}) is inherited from {@link BaseAccessorR4B} and is
 * covered by that class' own test suite; here only the type/contract wiring is checked.</p>
 *
 * <p>{@link IAccessorCache} is an interface without any public implementation, therefore a
 * behaviour neutral Mockito stub is used purely to satisfy the constructor signature. No
 * behaviour of the class under test depends on it.</p>
 */
public class ResourceAccessorR4BTest {

    private static final String IDENTIFIER = "resource-accessor-r4b-0001";

    // --------------------------------------------------------------------------------
    // helpers - real objects only, no mocking of FHIR model types
    // --------------------------------------------------------------------------------

    private static IAccessorCache newCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    private static Resource newResource() {
        return new Resource();
    }

    private static Resource newResourceWithId(String id) {
        Resource resource = newResource();
        resource.setId(id);
        return resource;
    }

    private static ResourceAccessorR4B newAccessor(Resource resource) {
        return new ResourceAccessorR4B(newCache(), resource);
    }

    private static String repeat(char character, int count) {
        StringBuilder builder = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            builder.append(character);
        }
        return builder.toString();
    }

    // --------------------------------------------------------------------------------
    // Target 1: public ResourceAccessorR4B(IAccessorCache cache, Resource resource)
    // --------------------------------------------------------------------------------

    /**
     * Basic happy path (Expert A + B): the constructor produces a fully wired accessor that
     * exposes every contract of the R4B accessor hierarchy and keeps the given resource.
     */
    @Test
    public void constructorShouldExposeTheAccessorThroughItsContracts() {
        Resource resource = newResourceWithId(IDENTIFIER);

        ResourceAccessorR4B accessor = new ResourceAccessorR4B(newCache(), resource);

        assertNotNull("The constructor must return a usable accessor", accessor);
        assertTrue("The accessor must extend BaseAccessorR4B", accessor instanceof BaseAccessorR4B);
        assertTrue("The accessor must implement IBaseAccessor", accessor instanceof IBaseAccessor);
        assertTrue("The accessor must implement IResourceAccessor", accessor instanceof IResourceAccessor);
        assertTrue("The accessor must implement IAccessor", accessor instanceof IAccessor);
    }

    // --------------------------------------------------------------------------------
    // Target 2: public Optional<String> getId()
    // --------------------------------------------------------------------------------

    /**
     * Basic happy path (Expert A/B): a resource carrying an logical id yields a present Optional.
     */
    @Test
    public void getIdShouldReturnPresentOptionalWhenResourceHasId() {
        Resource resource = newResourceWithId(IDENTIFIER);

        ResourceAccessorR4B accessor = new ResourceAccessorR4B(newCache(), resource);

        Optional<String> id = accessor.getId();

        assertThat(id, Matchers.is(Matchers.notNullValue()));
        assertThat(id, Matchers.is(Optional.of(IDENTIFIER)));
        assertTrue(id.isPresent());
        assertEquals(IDENTIFIER, id.get());
        assertEquals("The accessor must mirror the wrapped resource",
                resource.getId(), id.orElse(null));
    }

    /**
     * Basic negative path (Expert B): a freshly created resource carries no id.
     */
    @Test
    public void getIdShouldReturnEmptyOptionalWhenResourceHasNoId() {
        ResourceAccessorR4B accessor = newAccessor(newResource());

        Optional<String> id = accessor.getId();

        assertThat(id, Matchers.is(Matchers.notNullValue()));
        assertThat(id, Matchers.is(Optional.empty()));
        assertFalse("A resource without an id must not report one", id.isPresent());
    }

    /**
     * Edge case (Expert B): an id that is present as an object but carries no content
     * (empty string, or explicitly cleared) must be reported as "no id".
     */
    @Test
    public void getIdShouldReturnEmptyOptionalWhenIdIsEmptyOrExplicitlyCleared() {
        Resource emptyId = newResource();
        emptyId.setId("");

        Resource clearedId = newResourceWithId(IDENTIFIER);
        clearedId.setId(null);

        assertEquals(Optional.empty(), newAccessor(emptyId).getId());
        assertEquals(Optional.empty(), newAccessor(clearedId).getId());
    }

    /**
     * Edge case (Expert B): the accessor wraps the live resource, it does not snapshot it.
     * Assignments performed after construction must become visible immediately.
     */
    @Test
    public void getIdShouldReflectChangesAppliedAfterConstruction() {
        Resource resource = newResource();
        ResourceAccessorR4B accessor = new ResourceAccessorR4B(newCache(), resource);

        assertEquals(Optional.empty(), accessor.getId());

        resource.setId("first");
        assertEquals(Optional.of("first"), accessor.getId());

        resource.setId("second");
        assertEquals(Optional.of("second"), accessor.getId());

        resource.setId(null);
        assertEquals(Optional.empty(), accessor.getId());
    }

    /**
     * Edge case (Expert B): identifiers are opaque strings - separators, URNs, non ASCII
     * characters and long values must be handed back verbatim.
     */
    @Test
    public void getIdShouldSupportSpecialCharactersUnicodeAndLongIdentifiers() {
        String[] identifiers = new String[] {
                "a-b_c.d:e",
                "urn:uuid:2f2b8d4e-9c1a-4c07-9b3f-7f0f9a1c2d3e",
                "\u00e4\u00f6\u00fc-\u00df-\u03a9-\uD83D\uDE80",
                repeat('x', 512)
        };

        for (String identifier : identifiers) {
            ResourceAccessorR4B accessor = newAccessor(newResourceWithId(identifier));

            Optional<String> id = accessor.getId();
            assertTrue("Identifier must be reported: " + identifier, id.isPresent());
            assertEquals(identifier, id.get());
        }
    }

    /**
     * Invariant (Expert C): getId() is a pure query - it never returns null and is repeatable.
     */
    @Test
    public void getIdShouldAlwaysReturnAnOptionalAndBeRepeatable() {
        ResourceAccessorR4B withId = newAccessor(newResourceWithId(IDENTIFIER));
        ResourceAccessorR4B withoutId = newAccessor(newResource());

        Optional<String> first = withId.getId();
        Optional<String> second = withId.getId();

        assertThat(first, Matchers.is(Matchers.notNullValue()));
        assertThat(second, Matchers.is(Matchers.notNullValue()));
        assertEquals("Repeated queries must be stable", first, second);
        assertThat(first, Matchers.is(Optional.of(IDENTIFIER)));

        assertThat(withoutId.getId(), Matchers.is(Matchers.notNullValue()));
        assertThat(withoutId.getId(), Matchers.is(Optional.empty()));
    }

    /**
     * Edge case (Expert A/B): the id is scoped to the wrapped resource only - no caching or
     * leakage between accessors, while two accessors around one resource must agree.
     */
    @Test
    public void getIdShouldBeScopedToTheWrappedResourceOnly() {
        Resource alpha = newResourceWithId("alpha");
        Resource beta = newResourceWithId("beta");
        Resource anonymous = newResource();

        ResourceAccessorR4B alphaAccessor = new ResourceAccessorR4B(newCache(), alpha);
        ResourceAccessorR4B betaAccessor = new ResourceAccessorR4B(newCache(), beta);
        ResourceAccessorR4B anonymousAccessor = new ResourceAccessorR4B(newCache(), anonymous);
        ResourceAccessorR4B aliasOfAlpha = new ResourceAccessorR4B(newCache(), alpha);

        assertEquals(Optional.of("alpha"), alphaAccessor.getId());
        assertEquals(Optional.of("beta"), betaAccessor.getId());
        assertEquals(Optional.empty(), anonymousAccessor.getId());
        assertEquals("Two accessors around the same resource must agree",
                alphaAccessor.getId(), aliasOfAlpha.getId());

        // mutating one resource must not affect the other accessor
        beta.setId("gamma");
        assertEquals(Optional.of("beta"), alphaAccessor.getId());
        assertEquals(Optional.of("gamma"), betaAccessor.getId());
    }

    // --------------------------------------------------------------------------------
    // Encapsulation of the privately generated resource getter
    // --------------------------------------------------------------------------------

    /**
     * Encapsulation (Expert C): {@code @Getter(AccessLevel.PRIVATE)} must keep the wrapped
     * resource invisible - no public accessor may expose it.
     */
    @Test
    public void wrappedResourceShouldStayEncapsulated() throws Exception {
        Method generatedGetter = ResourceAccessorR4B.class.getDeclaredMethod("getResource");
        assertTrue("The generated getter must not be part of the public API",
                Modifier.isPrivate(generatedGetter.getModifiers()));

        for (Method method : ResourceAccessorR4B.class.getMethods()) {
            if (Resource.class.equals(method.getReturnType())) {
                fail("Public method leaks the wrapped FHIR resource: " + method.toGenericString());
            }
        }
    }

    // --------------------------------------------------------------------------------
    // Value based equality generated by @EqualsAndHashCode(callSuper = true)
    // --------------------------------------------------------------------------------

    /**
     * Contract check (Expert A): only the safe, implementation independent properties are
     * asserted - reflexivity, rejection of null/foreign types and a stable hash code.
     */
    @Test
    public void equalsAndHashCodeShouldFollowTheBasicContract() {
        ResourceAccessorR4B accessor = newAccessor(newResourceWithId(IDENTIFIER));

        assertEquals("An accessor must equal itself", accessor, accessor);
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
        assertFalse(accessor.equals(newResourceWithId(IDENTIFIER)));

        int firstHash = accessor.hashCode();
        assertEquals("The hash code must be stable for an unchanged accessor",
                firstHash, accessor.hashCode());
    }

    // --------------------------------------------------------------------------------
    // Error scenario
    // --------------------------------------------------------------------------------

    /**
     * Error scenario (Expert C, revised): a missing resource must never silently degrade into
     * "no id". Either the superclass rejects the argument during construction - which is a
     * legitimate outcome - or getId() has to fail loudly.
     */
    @Test
    public void accessorWithoutResourceMustNotSilentlyReportAnId() {
        ResourceAccessorR4B accessor;
        try {
            accessor = new ResourceAccessorR4B(newCache(), null);
        } catch (RuntimeException rejectedBySuperClass) {
            // the superclass refuses a null resource: nothing left to verify here
            return;
        }

        try {
            Optional<String> id = accessor.getId();
            fail("Expected a NullPointerException for a missing resource, but received " + id);
        } catch (NullPointerException expected) {
            // documented behaviour: getId() dereferences the wrapped resource
        }
    }
}
