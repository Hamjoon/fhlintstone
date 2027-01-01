package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for {@link ElementTypeRefComponentAccessorR4B}.
 *
 * <p>Covers the typical use cases of {@code getCode()} and {@code getProfile()}, their boundary
 * conditions (absent code / absent, empty or single-valued profiles, verbatim values, live-view
 * semantics, immutability of the returned list) and the error path in which the accessor cache
 * fails.</p>
 */
public class ElementTypeRefComponentAccessorR4BTest {

    private static final String CODE_PATIENT = "Patient";
    private static final String CODE_OBSERVATION = "Observation";
    private static final String CODE_VERBATIM = "  http://hl7.org/fhir/StructureDefinition/Patient#2019-10-21 ";

    private static final String PROFILE_PATIENT = "http://example.org/fhir/StructureDefinition/Patient";
    private static final String PROFILE_OBSERVATION = "http://example.org/fhir/StructureDefinition/Observation";

    /** The only collaborator that has to be stubbed; it is a pure service interface. */
    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------ helpers

    private static TypeRefComponent newTypeRefComponent() {
        return new TypeRefComponent();
    }

    private static TypeRefComponent typeRefWithCode(String code) {
        TypeRefComponent component = newTypeRefComponent();
        component.setCode(code);
        return component;
    }

    private static TypeRefComponent typeRefWithProfiles(String... profiles) {
        TypeRefComponent component = newTypeRefComponent();
        for (String profile : profiles) {
            component.addProfile(profile);
        }
        return component;
    }

    private static ICanonicalTypeAccessor canonicalAccessorStub() {
        return Mockito.mock(ICanonicalTypeAccessor.class);
    }

    private void registerCanonicalAccessor(String profileUrl, ICanonicalTypeAccessor accessor) {
        Mockito.when(cache.getAccessor(profileUrl, ICanonicalTypeAccessor.class)).thenReturn(accessor);
    }

    // ------------------------------------------------------- constructor / typing

    /**
     * Typical use: the constructor wraps the given component and the result satisfies every
     * accessor contract of the R4B model.
     */
    @Test
    public void constructorWrapsComponentAndImplementsTheAccessorContracts() {
        TypeRefComponent component = typeRefWithCode(CODE_PATIENT);

        ElementTypeRefComponentAccessorR4B accessor = new ElementTypeRefComponentAccessorR4B(cache, component);

        assertNotNull(accessor);
        assertTrue("must implement the element type ref accessor contract",
                accessor instanceof IElementTypeRefComponentAccessor);
        assertTrue("must remain an element accessor", accessor instanceof IElementAccessor);
        assertEquals("the wrapped component must be readable through getCode()",
                Optional.of(CODE_PATIENT), accessor.getCode());
    }

    /** Construction against a completely unconfigured cache must not fail. */
    @Test
    public void constructorSucceedsWithAnUnconfiguredCache() {
        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, newTypeRefComponent());

        assertNotNull(accessor);
        assertFalse(accessor.getCode().isPresent());
        assertTrue(accessor.getProfile().isEmpty());
    }

    // ------------------------------------------------------------------- getCode

    /** Typical use: a code is present. */
    @Test
    public void getCodeReturnsPresentOptionalWhenCodeIsSet() {
        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, typeRefWithCode(CODE_PATIENT));

        Optional<String> code = accessor.getCode();

        assertNotNull(code);
        assertTrue(code.isPresent());
        assertEquals(CODE_PATIENT, code.get());
        assertEquals(Optional.of(CODE_PATIENT), code);
    }

    /** Boundary: {@code hasCode() == false} must yield an empty Optional, never null. */
    @Test
    public void getCodeReturnsEmptyOptionalWhenNoCodeIsSet() {
        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, newTypeRefComponent());

        Optional<String> code = accessor.getCode();

        assertNotNull("getCode() must never return null", code);
        assertFalse(code.isPresent());
        assertEquals(Optional.empty(), code);
    }

    /** Boundary: values are passed through verbatim - no trimming, no normalisation. */
    @Test
    public void getCodeReturnsTheValueVerbatim() {
        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, typeRefWithCode(CODE_VERBATIM));

        assertEquals(Optional.of(CODE_VERBATIM), accessor.getCode());
        assertEquals(CODE_VERBATIM, accessor.getCode().orElse(""));
    }

    /** The wrapper is a live view of the wrapped component, not a snapshot. */
    @Test
    public void accessorReflectsLaterChangesOfTheWrappedComponent() {
        TypeRefComponent component = typeRefWithCode(CODE_PATIENT);
        ICanonicalTypeAccessor profileAccessor = canonicalAccessorStub();
        registerCanonicalAccessor(PROFILE_PATIENT, profileAccessor);

        ElementTypeRefComponentAccessorR4B accessor = new ElementTypeRefComponentAccessorR4B(cache, component);
        assertEquals(Optional.of(CODE_PATIENT), accessor.getCode());
        assertTrue(accessor.getProfile().isEmpty());

        component.setCode(CODE_OBSERVATION);
        component.addProfile(PROFILE_PATIENT);

        assertEquals(Optional.of(CODE_OBSERVATION), accessor.getCode());
        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();
        assertEquals(1, profiles.size());
        assertSame(profileAccessor, profiles.get(0));
    }

    // --------------------------------------------------------------- getProfile

    /** Boundary: no profile at all ({@code hasProfile() == false}). */
    @Test
    public void getProfileReturnsEmptyImmutableListWhenNoProfilesAreSet() {
        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, newTypeRefComponent());

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertNotNull("getProfile() must never return null", profiles);
        assertTrue(profiles.isEmpty());
        assertEquals(ImmutableList.of(), profiles);
    }

    /** Boundary: an explicitly initialised but empty profile collection behaves like "absent". */
    @Test
    public void getProfileTreatsAnExplicitlyEmptyProfileCollectionAsAbsent() {
        TypeRefComponent component = newTypeRefComponent();
        component.setProfile(List.of());

        ElementTypeRefComponentAccessorR4B accessor = new ElementTypeRefComponentAccessorR4B(cache, component);

        assertNotNull(accessor.getProfile());
        assertTrue(accessor.getProfile().isEmpty());
    }

    /** Typical use: exactly one profile. */
    @Test
    public void getProfileResolvesASingleProfile() {
        ICanonicalTypeAccessor patientAccessor = canonicalAccessorStub();
        registerCanonicalAccessor(PROFILE_PATIENT, patientAccessor);

        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, typeRefWithProfiles(PROFILE_PATIENT));

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertEquals(1, profiles.size());
        assertSame(patientAccessor, profiles.get(0));
    }

    /** Typical use: several profiles - the declaration order must be preserved. */
    @Test
    public void getProfileResolvesEveryProfileInDeclarationOrder() {
        ICanonicalTypeAccessor patientAccessor = canonicalAccessorStub();
        ICanonicalTypeAccessor observationAccessor = canonicalAccessorStub();
        registerCanonicalAccessor(PROFILE_PATIENT, patientAccessor);
        registerCanonicalAccessor(PROFILE_OBSERVATION, observationAccessor);

        ElementTypeRefComponentAccessorR4B accessor = new ElementTypeRefComponentAccessorR4B(cache,
                typeRefWithProfiles(PROFILE_PATIENT, PROFILE_OBSERVATION));

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertEquals(2, profiles.size());
        assertSame(patientAccessor, profiles.get(0));
        assertSame(observationAccessor, profiles.get(1));
        Mockito.verify(cache, Mockito.atLeastOnce())
                .getAccessor(PROFILE_PATIENT, ICanonicalTypeAccessor.class);
        Mockito.verify(cache, Mockito.atLeastOnce())
                .getAccessor(PROFILE_OBSERVATION, ICanonicalTypeAccessor.class);
    }

    /** Independence of the two accessors: a profile without a code. */
    @Test
    public void profileAndCodeAreResolvedIndependently() {
        ICanonicalTypeAccessor patientAccessor = canonicalAccessorStub();
        registerCanonicalAccessor(PROFILE_PATIENT, patientAccessor);

        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, typeRefWithProfiles(PROFILE_PATIENT));

        assertFalse(accessor.getCode().isPresent());
        assertEquals(ImmutableList.of(patientAccessor), accessor.getProfile());
    }

    /** Repeated invocations must be idempotent and must not accumulate state. */
    @Test
    public void repeatedInvocationsAreIdempotent() {
        ICanonicalTypeAccessor patientAccessor = canonicalAccessorStub();
        ICanonicalTypeAccessor observationAccessor = canonicalAccessorStub();
        registerCanonicalAccessor(PROFILE_PATIENT, patientAccessor);
        registerCanonicalAccessor(PROFILE_OBSERVATION, observationAccessor);

        ElementTypeRefComponentAccessorR4B accessor = new ElementTypeRefComponentAccessorR4B(cache,
                typeRefWithCode(CODE_PATIENT));
        TypeRefComponent component = typeRefWithProfiles(PROFILE_PATIENT, PROFILE_OBSERVATION);
        ElementTypeRefComponentAccessorR4B profiledAccessor =
                new ElementTypeRefComponentAccessorR4B(cache, component);

        assertEquals(Optional.of(CODE_PATIENT), accessor.getCode());
        assertEquals(Optional.of(CODE_PATIENT), accessor.getCode());

        ImmutableList<ICanonicalTypeAccessor> first = profiledAccessor.getProfile();
        ImmutableList<ICanonicalTypeAccessor> second = profiledAccessor.getProfile();

        assertEquals(first, second);
        assertEquals(2, second.size());
        assertEquals(ImmutableList.of(patientAccessor, observationAccessor), second);
    }

    /** The returned list must be an immutable Guava list. */
    @Test
    public void returnedProfileListIsImmutable() {
        registerCanonicalAccessor(PROFILE_PATIENT, canonicalAccessorStub());

        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, typeRefWithProfiles(PROFILE_PATIENT));
        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        try {
            profiles.add(canonicalAccessorStub());
            fail("the list returned by getProfile() must be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            profiles.set(0, canonicalAccessorStub());
            fail("the list returned by getProfile() must be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        assertEquals(1, profiles.size());
    }

    // --------------------------------------------------------- error scenarios

    /** Failures of the accessor cache must be propagated unchanged by getProfile(). */
    @Test
    public void cacheFailuresArePropagatedByGetProfile() {
        IAccessorCache failingCache = Mockito.mock(IAccessorCache.class);
        Mockito.when(failingCache.getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenThrow(new IllegalStateException("no accessor registered for canonical types"));

        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(failingCache, typeRefWithProfiles(PROFILE_PATIENT));

        try {
            accessor.getProfile();
            fail("the exception raised by the accessor cache must be propagated");
        } catch (IllegalStateException expected) {
            assertEquals("no accessor registered for canonical types", expected.getMessage());
        }
    }

    /** getCode() is a pure read of the wrapped component and must survive a broken cache. */
    @Test
    public void getCodeIsUnaffectedByAFailingCache() {
        IAccessorCache failingCache = Mockito.mock(IAccessorCache.class);
        Mockito.when(failingCache.getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenThrow(new IllegalStateException("no accessor registered for canonical types"));

        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(failingCache, typeRefWithCode(CODE_PATIENT));

        assertEquals(Optional.of(CODE_PATIENT), accessor.getCode());
    }

    // ---------------------------------------------- value semantics (Lombok)

    /** {@code @EqualsAndHashCode(callSuper = true)} guarantees a sane value contract. */
    @Test
    public void equalsAndHashCodeFollowTheWrapperContract() {
        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, typeRefWithCode(CODE_PATIENT));

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
        assertNotEquals(accessor,
                new ElementTypeRefComponentAccessorR4B(cache, typeRefWithCode(CODE_OBSERVATION)));
    }
}
