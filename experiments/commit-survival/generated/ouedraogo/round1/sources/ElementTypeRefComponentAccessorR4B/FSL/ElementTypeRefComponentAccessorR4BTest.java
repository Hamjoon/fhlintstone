package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Optional;

import org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent;
import org.junit.Test;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;

/**
 * Tests for {@link ElementTypeRefComponentAccessorR4B}.
 */
public class ElementTypeRefComponentAccessorR4BTest {

    private static final String PROFILE_FIRST = "http://example.org/StructureDefinition/first";
    private static final String PROFILE_SECOND = "http://example.org/StructureDefinition/second";
    private static final String CODE_VALUE = "urn:oid:1.2.276.0.76";

    /**
     * Creates an accessor backed by a stubbed cache.
     */
    private static ElementTypeRefComponentAccessorR4B newAccessor(final IAccessorCache cache,
            final TypeRefComponent component) {
        return new ElementTypeRefComponentAccessorR4B(cache, component);
    }

    private static ElementTypeRefComponentAccessorR4B newAccessor(final TypeRefComponent component) {
        return newAccessor(Mockito.mock(IAccessorCache.class), component);
    }

    @Test
    public void testConstructorCreatesWrapperImplementingAllInterfaces() {
        TypeRefComponent component = new TypeRefComponent();

        ElementTypeRefComponentAccessorR4B accessor = newAccessor(component);

        assertNotNull(accessor);
        assertThat(accessor, instanceOf(IElementTypeRefComponentAccessor.class));
        assertThat(accessor, instanceOf(IElementAccessor.class));
        assertThat(accessor, instanceOf(IBaseAccessor.class));
    }

    @Test
    public void testGetCodeReturnsEmptyOptionalIfNoCodeIsSet() {
        TypeRefComponent component = new TypeRefComponent();
        assertFalse("precondition: component must not have a code", component.hasCode());

        Optional<String> code = newAccessor(component).getCode();

        assertThat(code, notNullValue());
        assertThat(code.isPresent(), is(false));
        assertThat(code, is(Optional.empty()));
    }

    @Test
    public void testGetCodeReturnsWrappedCodeIfCodeIsSet() {
        TypeRefComponent component = new TypeRefComponent();
        component.setCode(CODE_VALUE);
        assertTrue("precondition: component must have a code", component.hasCode());

        Optional<String> code = newAccessor(component).getCode();

        assertThat(code, notNullValue());
        assertThat(code.isPresent(), is(true));
        assertThat(code, is(Optional.of(CODE_VALUE)));
        assertEquals(CODE_VALUE, code.get());
    }

    @Test
    public void testGetCodeReflectsChangesOfTheWrappedComponent() {
        TypeRefComponent component = new TypeRefComponent();
        ElementTypeRefComponentAccessorR4B accessor = newAccessor(component);

        assertThat(accessor.getCode(), is(Optional.empty()));

        component.setCode(CODE_VALUE);
        assertThat(accessor.getCode(), is(Optional.of(CODE_VALUE)));

        component.setCode("urn:oid:9.9.9");
        assertThat(accessor.getCode(), is(Optional.of("urn:oid:9.9.9")));
    }

    @Test
    public void testGetProfileReturnsEmptyListIfNoProfileIsSet() {
        TypeRefComponent component = new TypeRefComponent();
        assertFalse("precondition: component must not have profiles", component.hasProfile());

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ImmutableList<ICanonicalTypeAccessor> profiles = newAccessor(cache, component).getProfile();

        assertThat(profiles, notNullValue());
        assertThat(profiles, empty());
        assertThat(profiles.size(), is(0));
        // no lookup may happen when there is nothing to map
        Mockito.verifyZeroInteractions(cache);
    }

    @Test
    public void testGetProfileMapsEveryProfileEntryThroughTheCache() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ICanonicalTypeAccessor first = Mockito.mock(ICanonicalTypeAccessor.class);
        ICanonicalTypeAccessor second = Mockito.mock(ICanonicalTypeAccessor.class);

        TypeRefComponent component = new TypeRefComponent();
        component.addProfile(PROFILE_FIRST);
        component.addProfile(PROFILE_SECOND);

        Mockito.when(cache.getAccessor(PROFILE_FIRST, ICanonicalTypeAccessor.class)).thenReturn(first);
        Mockito.when(cache.getAccessor(PROFILE_SECOND, ICanonicalTypeAccessor.class)).thenReturn(second);

        ImmutableList<ICanonicalTypeAccessor> profiles = newAccessor(cache, component).getProfile();

        assertThat(profiles, notNullValue());
        assertThat(profiles.size(), is(2));
        assertThat(profiles, contains(sameInstance(first), sameInstance(second)));

        Mockito.verify(cache).getAccessor(PROFILE_FIRST, ICanonicalTypeAccessor.class);
        Mockito.verify(cache).getAccessor(PROFILE_SECOND, ICanonicalTypeAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetProfileKeepsInsertionOrderForASingleProfile() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ICanonicalTypeAccessor only = Mockito.mock(ICanonicalTypeAccessor.class);

        TypeRefComponent component = new TypeRefComponent();
        component.addProfile(PROFILE_SECOND);

        Mockito.when(cache.getAccessor(PROFILE_SECOND, ICanonicalTypeAccessor.class)).thenReturn(only);

        ImmutableList<ICanonicalTypeAccessor> profiles = newAccessor(cache, component).getProfile();

        assertThat(profiles, contains(sameInstance(only)));
    }

    @Test
    public void testGetProfileReturnsConsistentResultOnRepeatedCalls() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ICanonicalTypeAccessor first = Mockito.mock(ICanonicalTypeAccessor.class);

        TypeRefComponent component = new TypeRefComponent();
        component.addProfile(PROFILE_FIRST);

        Mockito.when(cache.getAccessor(PROFILE_FIRST, ICanonicalTypeAccessor.class)).thenReturn(first);

        ElementTypeRefComponentAccessorR4B accessor = newAccessor(cache, component);
        ImmutableList<ICanonicalTypeAccessor> firstCall = accessor.getProfile();
        ImmutableList<ICanonicalTypeAccessor> secondCall = accessor.getProfile();

        assertThat(secondCall, equalTo(firstCall));
        assertThat(firstCall, contains(sameInstance(first)));
    }

    @Test
    public void testGetProfileResultIsUnmodifiable() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ICanonicalTypeAccessor first = Mockito.mock(ICanonicalTypeAccessor.class);

        TypeRefComponent component = new TypeRefComponent();
        component.addProfile(PROFILE_FIRST);

        Mockito.when(cache.getAccessor(PROFILE_FIRST, ICanonicalTypeAccessor.class)).thenReturn(first);

        ImmutableList<ICanonicalTypeAccessor> profiles = newAccessor(cache, component).getProfile();

        try {
            profiles.add(Mockito.mock(ICanonicalTypeAccessor.class));
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            profiles.remove(0);
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        assertThat(profiles, contains(sameInstance(first)));
    }

    @Test
    public void testGetProfileIsEmptyListForComponentWithoutProfilesEvenWithWorkingCache() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ImmutableList<ICanonicalTypeAccessor> profiles =
                newAccessor(cache, new TypeRefComponent()).getProfile();

        assertThat(profiles, is(not(nullValue())));
        assertThat(profiles, empty());
        assertThat(profiles.getProfileHashCodeStableCheck(), is(true));
    }

    @Test
    public void testObjectContractIsHonoured() {
        ElementTypeRefComponentAccessorR4B accessor = newAccessor(new TypeRefComponent());

        assertEquals("reflexive", accessor, accessor);
        assertEquals("stable hash code", accessor.hashCode(), accessor.hashCode());
        assertNotEquals("null is not equal", accessor, null);
        assertNotEquals("other types are not equal", accessor, new Object());
    }

    /**
     * Small helper to keep the "empty list" assertion readable.
     */
    private interface ProfileListProbe {
        boolean getProfileHashCodeStableCheck();
    }
}
