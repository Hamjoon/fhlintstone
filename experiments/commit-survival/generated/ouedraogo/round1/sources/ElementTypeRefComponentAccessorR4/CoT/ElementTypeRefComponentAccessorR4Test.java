package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r4.model.ElementDefinition.TypeRefComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * JUnit 4 test suite for {@link ElementTypeRefComponentAccessorR4}.
 */
public class ElementTypeRefComponentAccessorR4Test {

    private static final String PROFILE_A = "http://hl7.org/fhir/StructureDefinition/Patient";
    private static final String PROFILE_B = "http://example.org/StructureDefinition/MyObservation";

    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /**
     * Registers a canned {@link ICanonicalTypeAccessor} for the given profile url.
     */
    private ICanonicalTypeAccessor registerCanonicalAccessor(String profileUrl) {
        ICanonicalTypeAccessor canonicalAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(profileUrl, ICanonicalTypeAccessor.class)).thenReturn(canonicalAccessor);
        return canonicalAccessor;
    }

    private static TypeRefComponent componentWithCode(String code) {
        TypeRefComponent component = new TypeRefComponent();
        component.setCode(code);
        return component;
    }

    private static TypeRefComponent componentWithProfiles(String... profiles) {
        TypeRefComponent component = new TypeRefComponent();
        for (String profile : profiles) {
            component.addProfile(profile);
        }
        return component;
    }

    // ------------------------------------------------------------------
    // constructor / type contract
    // ------------------------------------------------------------------

    @Test
    public void constructorShouldWrapGivenComponent() {
        TypeRefComponent component = componentWithCode("structure");

        ElementTypeRefComponentAccessorR4 accessor = new ElementTypeRefComponentAccessorR4(cache, component);

        assertThat(accessor, notNullValue());
        assertThat(accessor, instanceOf(ElementTypeRefComponentAccessorR4.class));
        assertThat(accessor, instanceOf(IElementTypeRefComponentAccessor.class));
        assertThat(accessor, instanceOf(IElementAccessor.class));
        assertThat(accessor, instanceOf(IBaseAccessor.class));
        assertThat(accessor, instanceOf(IAccessor.class));
    }

    @Test
    public void constructorShouldAcceptImmutableProfileList() {
        TypeRefComponent component = new TypeRefComponent();
        component.setProfile(ImmutableList.of(PROFILE_A, PROFILE_B));

        ICanonicalTypeAccessor first = registerCanonicalAccessor(PROFILE_A);
        ICanonicalTypeAccessor second = registerCanonicalAccessor(PROFILE_B);

        ElementTypeRefComponentAccessorR4 accessor = new ElementTypeRefComponentAccessorR4(cache, component);

        assertThat(accessor.getProfile(), hasSize(2));
        assertThat(accessor.getProfile(), contains(first, second));
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void getCodeShouldReturnWrappedCodeWhenCodeIsPresent() {
        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, componentWithCode("structure"));

        Optional<String> code = accessor.getCode();

        assertThat(code, notNullValue());
        assertTrue(code.isPresent());
        assertEquals("structure", code.get());
    }

    @Test
    public void getCodeShouldReturnEmptyOptionalWhenCodeIsMissing() {
        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, new TypeRefComponent());

        Optional<String> code = accessor.getCode();

        assertThat(code, notNullValue());
        assertFalse(code.isPresent());
        assertThat(code, is(Optional.empty()));
    }

    @Test
    public void getCodeShouldReturnEmptyStringAsPresentValue() {
        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, componentWithCode(""));

        Optional<String> code = accessor.getCode();

        assertTrue("an explicitly set empty code must still be 'present'", code.isPresent());
        assertEquals("", code.get());
    }

    @Test
    public void getCodeShouldReturnVerbatimValueIncludingSpecialCharacters() {
        String exotic = "urn:uuid:1234 \n\t\"'\\äöü€";
        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, componentWithCode(exotic));

        assertThat(accessor.getCode(), is(Optional.of(exotic)));
    }

    @Test
    public void getCodeShouldIgnoreUnrelatedFields() {
        TypeRefComponent component = componentWithCode("value");
        component.setType("element");
        component.setExpression("Observation.value");
        component.setMinLength(1);
        component.setMaxLength(10);

        ElementTypeRefComponentAccessorR4 accessor = new ElementTypeRefComponentAccessorR4(cache, component);

        assertThat(accessor.getCode(), is(Optional.of("value")));
        assertThat(accessor.getProfile(), is(empty()));
    }

    @Test
    public void getCodeShouldReflectChangesOfTheWrappedComponent() {
        TypeRefComponent component = new TypeRefComponent();
        ElementTypeRefComponentAccessorR4 accessor = new ElementTypeRefComponentAccessorR4(cache, component);

        assertThat(accessor.getCode(), is(Optional.empty()));

        component.setCode("first");
        assertThat(accessor.getCode(), is(Optional.of("first")));

        component.setCode("second");
        assertThat(accessor.getCode(), is(Optional.of("second")));

        component.setCode(null);
        assertThat(accessor.getCode(), is(Optional.empty()));
    }

    @Test
    public void getCodeShouldReturnEqualResultsOnRepeatedCalls() {
        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, componentWithCode("stable"));

        Optional<String> first = accessor.getCode();
        Optional<String> second = accessor.getCode();

        assertEquals(first, second);
        assertThat(second, is(Optional.of("stable")));
    }

    // ------------------------------------------------------------------
    // getProfile()
    // ------------------------------------------------------------------

    @Test
    public void getProfileShouldReturnEmptyListWhenNoProfilesAreSet() {
        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, new TypeRefComponent());

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertThat(profiles, notNullValue());
        assertThat(profiles, is(empty()));
        assertThat(profiles, instanceOf(ImmutableList.class));
    }

    @Test
    public void getProfileShouldNotQueryCacheWhenNoProfilesAreSet() {
        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, new TypeRefComponent());

        accessor.getProfile();

        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class));
    }

    @Test
    public void getProfileShouldReturnSingleWrappedCanonicalAccessor() {
        ICanonicalTypeAccessor expected = registerCanonicalAccessor(PROFILE_A);
        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, componentWithProfiles(PROFILE_A));

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertThat(profiles, hasSize(1));
        assertThat(profiles.get(0), sameInstance(expected));
    }

    @Test
    public void getProfileShouldPreserveOrderAndDuplicates() {
        ICanonicalTypeAccessor first = registerCanonicalAccessor(PROFILE_A);
        ICanonicalTypeAccessor second = registerCanonicalAccessor(PROFILE_B);

        ElementTypeRefComponentAccessorR4 accessor = new ElementTypeRefComponentAccessorR4(cache,
                componentWithProfiles(PROFILE_A, PROFILE_B, PROFILE_A));

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertThat(profiles, hasSize(3));
        assertThat(profiles, contains(first, second, first));
    }

    @Test
    public void getProfileShouldQueryCacheOncePerProfileEntry() {
        registerCanonicalAccessor(PROFILE_A);
        registerCanonicalAccessor(PROFILE_B);

        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, componentWithProfiles(PROFILE_A, PROFILE_B));

        accessor.getProfile();

        Mockito.verify(cache).getAccessor(PROFILE_A, ICanonicalTypeAccessor.class);
        Mockito.verify(cache).getAccessor(PROFILE_B, ICanonicalTypeAccessor.class);
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class));
    }

    @Test
    public void getProfileShouldReturnImmutableList() {
        registerCanonicalAccessor(PROFILE_A);
        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, componentWithProfiles(PROFILE_A));

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        try {
            profiles.add(Mockito.mock(ICanonicalTypeAccessor.class));
            fail("expected the returned profile list to be immutable");
        } catch (UnsupportedOperationException expected) {
            assertThat(expected, notNullValue());
        }

        try {
            profiles.set(0, null);
            fail("expected the returned profile list to be immutable");
        } catch (UnsupportedOperationException expected) {
            assertThat(expected, notNullValue());
        }
    }

    @Test
    public void getProfileShouldBuildFreshListsButKeepContentStable() {
        registerCanonicalAccessor(PROFILE_A);
        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, componentWithProfiles(PROFILE_A));

        ImmutableList<ICanonicalTypeAccessor> firstCall = accessor.getProfile();
        ImmutableList<ICanonicalTypeAccessor> secondCall = accessor.getProfile();

        assertEquals(firstCall, secondCall);
        assertThat(secondCall, sameInstance(not(firstCall)));
        assertThat(secondCall, contains(firstCall.get(0)));
    }

    @Test
    public void getProfileShouldReflectProfilesAddedAfterConstruction() {
        TypeRefComponent component = new TypeRefComponent();
        ElementTypeRefComponentAccessorR4 accessor = new ElementTypeRefComponentAccessorR4(cache, component);

        assertThat(accessor.getProfile(), is(empty()));

        ICanonicalTypeAccessor added = registerCanonicalAccessor(PROFILE_B);
        component.addProfile(PROFILE_B);

        assertThat(accessor.getProfile(), contains(added));
    }

    @Test
    public void getProfileShouldReturnEmptyListAfterAllProfilesWereRemoved() {
        TypeRefComponent component = componentWithProfiles(PROFILE_A);
        ElementTypeRefComponentAccessorR4 accessor = new ElementTypeRefComponentAccessorR4(cache, component);

        assertThat(accessor.getProfile(), hasSize(1));

        component.setProfile(new ArrayList<String>());
        assertThat(accessor.getProfile(), is(empty()));

        component.setProfile(null);
        assertThat(accessor.getProfile(), is(empty()));
    }

    @Test
    public void getProfileShouldTreatEmptyProfileUrlAsValidEntry() {
        ICanonicalTypeAccessor expected = registerCanonicalAccessor("");
        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, componentWithProfiles(""));

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertThat(profiles, hasSize(1));
        assertThat(profiles.get(0), sameInstance(expected));
    }

    @Test
    public void getProfileShouldThrowNullPointerExceptionWhenCacheReturnsNull() {
        // a fresh cache mock returns null for unknown model objects
        IAccessorCache emptyCache = Mockito.mock(IAccessorCache.class);
        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(emptyCache, componentWithProfiles(PROFILE_A));

        try {
            accessor.getProfile();
            fail("expected a NullPointerException because the cache returned no accessor");
        } catch (NullPointerException expected) {
            assertThat(expected, notNullValue());
        }
    }

    @Test
    public void getProfileShouldCombineCodeAndProfilesIndependently() {
        ICanonicalTypeAccessor canonicalAccessor = registerCanonicalAccessor(PROFILE_B);
        TypeRefComponent component = componentWithCode("value");
        component.addProfile(PROFILE_B);

        ElementTypeRefComponentAccessorR4 accessor = new ElementTypeRefComponentAccessorR4(cache, component);

        assertThat(accessor.getCode(), is(Optional.of("value")));
        assertThat(accessor.getProfile(), contains(canonicalAccessor));
    }

    @Test
    public void accessorsWrappingEquivalentComponentsShouldBehaveIdentically() {
        registerCanonicalAccessor(PROFILE_A);
        ElementTypeRefComponentAccessorR4 first = new ElementTypeRefComponentAccessorR4(cache,
                componentWithProfiles(PROFILE_A));
        ElementTypeRefComponentAccessorR4 second = new ElementTypeRefComponentAccessorR4(cache,
                componentWithProfiles(PROFILE_A));

        assertEquals(first.getCode(), second.getCode());
        assertEquals(first.getProfile(), second.getProfile());
    }

    // ------------------------------------------------------------------
    // equals / hashCode contract (Lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void equalsShouldBeReflexiveAndHashStable() {
        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, componentWithCode("code"));

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    @Test
    public void equalsShouldReturnFalseForNullAndForeignTypes() {
        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, componentWithCode("code"));

        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new TypeRefComponent()));
        assertFalse(accessor.equals("code"));
    }

    @Test
    public void hashCodeShouldBeNullSafeAcrossDifferentWrappers() {
        ElementTypeRefComponentAccessorR4 first =
                new ElementTypeRefComponentAccessorR4(cache, componentWithCode("one"));
        ElementTypeRefComponentAccessorR4 second =
                new ElementTypeRefComponentAccessorR4(cache, componentWithCode("two"));

        assertThat(first.hashCode(), not(nullValue()));
        assertThat(second.hashCode(), not(is(first.hashCode())));
    }
}
