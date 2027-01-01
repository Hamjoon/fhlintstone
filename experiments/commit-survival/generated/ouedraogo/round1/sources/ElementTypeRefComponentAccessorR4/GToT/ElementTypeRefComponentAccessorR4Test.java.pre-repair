/*
 * Tests for ElementTypeRefComponentAccessorR4 (FHIR Release R4).
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.ElementDefinition.TypeRefComponent;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Unit tests for {@link ElementTypeRefComponentAccessorR4}.
 *
 * <p>Covers the constructor, {@code getCode()}, {@code getProfile()} as well as the
 * typical use cases, edge cases and error scenarios of the accessor.</p>
 */
public class ElementTypeRefComponentAccessorR4Test {

    private static final String CODE_ELEMENT = "element";
    private static final String CODE_REFERENCE = "reference";
    private static final String PROFILE_PATIENT = "http://hl7.org/fhir/StructureDefinition/Patient";
    private static final String PROFILE_ENCOUNTER = "http://hl7.org/fhir/StructureDefinition/Encounter";

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static CanonicalType canonical(String url) {
        CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue(url);
        return canonicalType;
    }

    private static ElementTypeRefComponentAccessorR4 newAccessor(TypeRefComponent component) {
        return new ElementTypeRefComponentAccessorR4(new RecordingAccessorCache(), component);
    }

    // ------------------------------------------------------------------
    // constructor / declared contract
    // ------------------------------------------------------------------

    /**
     * Happy path for the constructor: the wrapper must be created and must expose the
     * full accessor contract (IElementTypeRefComponentAccessor -> IElementAccessor ->
     * IBaseAccessor -> IAccessor).
     */
    @Test
    public void testConstructorKeepsTheDeclaredAccessorContract() {
        ElementTypeRefComponentAccessorR4 accessor = newAccessor(new TypeRefComponent());

        assertNotNull(accessor);
        assertTrue(accessor instanceof IElementTypeRefComponentAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
    }

    /**
     * Error scenario: a null TypeRefComponent is not supported. Depending on the
     * implementation of the super class it is either rejected while constructing or it
     * fails lazily when the wrapped component is dereferenced - both outcomes are
     * acceptable, a silent success is not.
     */
    @Test
    public void testNullWrappedComponentIsRejectedOrFailsOnAccess() {
        RecordingAccessorCache cache = new RecordingAccessorCache();

        ElementTypeRefComponentAccessorR4 accessor;
        try {
            accessor = new ElementTypeRefComponentAccessorR4(cache, null);
        } catch (RuntimeException rejectedEagerly) {
            return; // constructor refused the null component
        }

        try {
            accessor.getCode();
            fail("Expected a failure when the wrapped TypeRefComponent is null");
        } catch (NullPointerException expected) {
            // documented behaviour: the null reference fails lazily
        }
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    /** Basic case: no code set -> Optional.empty(). */
    @Test
    public void testGetCodeIsEmptyWhenNoCodeIsSet() {
        TypeRefComponent component = new TypeRefComponent();
        assertFalse(component.hasCode());

        Optional<String> code = newAccessor(component).getCode();

        assertNotNull(code);
        assertFalse(code.isPresent());
        assertEquals(Optional.empty(), code);
    }

    /** Basic case: a code is set -> Optional containing exactly that code. */
    @Test
    public void testGetCodeReturnsTheCodeOfTheWrappedComponent() {
        TypeRefComponent component = new TypeRefComponent();
        component.setCode(CODE_ELEMENT);
        assertTrue(component.hasCode());

        Optional<String> code = newAccessor(component).getCode();

        assertTrue(code.isPresent());
        assertEquals(CODE_ELEMENT, code.get());
        assertEquals(Optional.of(CODE_ELEMENT), code);
    }

    /** Edge case: the accessor is a live view on the wrapped component and repeatable. */
    @Test
    public void testGetCodeAlwaysReflectsTheCurrentStateOfTheWrappedComponent() {
        TypeRefComponent component = new TypeRefComponent();
        ElementTypeRefComponentAccessorR4 accessor = newAccessor(component);

        assertEquals(Optional.empty(), accessor.getCode());

        component.setCode(CODE_ELEMENT);
        assertEquals(Optional.of(CODE_ELEMENT), accessor.getCode());

        component.setCode(CODE_REFERENCE);
        assertEquals(Optional.of(CODE_REFERENCE), accessor.getCode());

        // repeated invocation must not change anything
        assertEquals(Optional.of(CODE_REFERENCE), accessor.getCode());
    }

    /** Edge case: two accessors sharing component and cache observe the same state. */
    @Test
    public void testTwoAccessorsOverTheSameComponentShareItsState() {
        TypeRefComponent component = new TypeRefComponent();
        component.setCode(CODE_ELEMENT);
        RecordingAccessorCache cache = new RecordingAccessorCache();

        ElementTypeRefComponentAccessorR4 first = new ElementTypeRefComponentAccessorR4(cache, component);
        ElementTypeRefComponentAccessorR4 second = new ElementTypeRefComponentAccessorR4(cache, component);

        assertEquals(first.getCode(), second.getCode());

        component.setCode(CODE_REFERENCE);
        assertEquals(Optional.of(CODE_REFERENCE), first.getCode());
        assertEquals(Optional.of(CODE_REFERENCE), second.getCode());
    }

    // ------------------------------------------------------------------
    // getProfile()
    // ------------------------------------------------------------------

    /** Basic case: no profiles -> non-null, empty list. */
    @Test
    public void testGetProfileIsEmptyWhenNoProfileIsSet() {
        TypeRefComponent component = new TypeRefComponent();
        assertFalse(component.hasProfile());

        ImmutableList<ICanonicalTypeAccessor> profiles = newAccessor(component).getProfile();

        assertNotNull(profiles);
        assertTrue(profiles.isEmpty());
        assertEquals(0, profiles.size());
    }

    /** Edge case: the returned list must never be modifiable (ImmutableList contract). */
    @Test
    public void testReturnedProfileListIsImmutable() {
        ImmutableList<ICanonicalTypeAccessor> profiles = newAccessor(new TypeRefComponent()).getProfile();

        try {
            profiles.add(null);
            fail("Expected the returned profile list to be immutable");
        } catch (UnsupportedOperationException expected) {
            // documented behaviour: ImmutableList is never modifiable
        }
    }

    /** Edge case: repeated invocation for components without profiles stays stable. */
    @Test
    public void testGetProfileIsRepeatableForComponentsWithoutProfiles() {
        ElementTypeRefComponentAccessorR4 accessor = newAccessor(new TypeRefComponent());

        ImmutableList<ICanonicalTypeAccessor> first = accessor.getProfile();
        ImmutableList<ICanonicalTypeAccessor> second = accessor.getProfile();

        assertNotNull(first);
        assertEquals(first, second);
        assertTrue(second.isEmpty());
    }

    /**
     * Populated profile branch: every profile entry must be handed to the cache exactly
     * once, in document order, asking for an ICanonicalTypeAccessor.
     *
     * <p>No concrete ICanonicalTypeAccessor can be produced inside this test (neither by
     * construction nor without mocking library interfaces), therefore the recording cache
     * hands back {@code null} and the resulting ImmutableList.copyOf(...) rejection is
     * asserted as the observable consequence.</p>
     */
    @Test
    public void testGetProfileResolvesEveryProfileThroughTheCache() {
        TypeRefComponent component = new TypeRefComponent();
        component.addProfile(canonical(PROFILE_PATIENT));
        component.addProfile(canonical(PROFILE_ENCOUNTER));

        RecordingAccessorCache cache = new RecordingAccessorCache();
        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, component);

        int lookupsBeforeCall = cache.typedRequests().size();

        try {
            accessor.getProfile();
            fail("Expected the unresolved canonical type lookups to fail loudly");
        } catch (NullPointerException expected) {
            // the recording cache cannot deliver ICanonicalTypeAccessor instances, so
            // ImmutableList.copyOf(...) receives null entries and rejects them
        }

        List<Class<?>> requestedTypes = cache.typedRequestTypes();
        List<Object> requestedObjects = cache.typedRequests();

        assertEquals(lookupsBeforeCall + 2, requestedTypes.size());
        assertEquals(ICanonicalTypeAccessor.class, requestedTypes.get(lookupsBeforeCall));
        assertEquals(ICanonicalTypeAccessor.class, requestedTypes.get(lookupsBeforeCall + 1));
        assertEquals(PROFILE_PATIENT, ((CanonicalType) requestedObjects.get(lookupsBeforeCall)).getValue());
        assertEquals(PROFILE_ENCOUNTER, ((CanonicalType) requestedObjects.get(lookupsBeforeCall + 1)).getValue());
    }

    // ------------------------------------------------------------------
    // generated equals()/hashCode()
    // ------------------------------------------------------------------

    /** Basic contract of the Lombok generated equals()/hashCode() pair. */
    @Test
    public void testEqualsAndHashCodeFollowTheBasicContract() {
        ElementTypeRefComponentAccessorR4 accessor = newAccessor(new TypeRefComponent());

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
        assertFalse(accessor.equals(CODE_ELEMENT));
    }

    // ------------------------------------------------------------------
    // test double
    // ------------------------------------------------------------------

    /**
     * Hand written IAccessorCache implementation (not a mock) that records every lookup.
     * It always returns {@code null} because no concrete library accessor can be built
     * inside the test.
     */
    private static final class RecordingAccessorCache implements IAccessorCache {

        private final List<Object> plainRequests = new ArrayList<>();
        private final List<Object> typedRequests = new ArrayList<>();
        private final List<Class<?>> typedRequestTypes = new ArrayList<>();

        @Override
        public IAccessor getAccessor(Object modelObject) {
            plainRequests.add(modelObject);
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            typedRequests.add(modelObject);
            typedRequestTypes.add(accessorType);
            return null;
        }

        List<Object> plainRequests() {
            return Collections.unmodifiableList(plainRequests);
        }

        List<Object> typedRequests() {
            return Collections.unmodifiableList(typedRequests);
        }

        List<Class<?>> typedRequestTypes() {
            return Collections.unmodifiableList(typedRequestTypes);
        }
    }
}
