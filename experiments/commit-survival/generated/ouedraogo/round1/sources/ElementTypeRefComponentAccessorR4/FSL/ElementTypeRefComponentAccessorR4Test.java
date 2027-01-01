package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.hl7.fhir.r4.model.DataTypeEntry;
import org.hl7.fhir.r4.model.ElementDefinition.TypeRefComponent;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;

/**
 * Tests for {@link ElementTypeRefComponentAccessorR4}.
 */
public class ElementTypeRefComponentAccessorR4Test {

    /**
     * Helper creating a {@link DataTypeEntry} carrying the given URL.
     */
    private static DataTypeEntry dataTypeEntry(final String url) {
        final DataTypeEntry entry = new DataTypeEntry();
        entry.setValue(url);
        return entry;
    }

    @Test
    public void testConstructorCreatesWrapper() {
        final IAccessorCache cache = mock(IAccessorCache.class);
        final TypeRefComponent component = new TypeRefComponent();

        final ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, component);

        assertNotNull(accessor);
        assertThat(accessor, instanceOf(IElementTypeRefComponentAccessor.class));
        assertThat(accessor, instanceOf(IElementAccessor.class));
        assertThat(accessor, instanceOf(IBaseAccessor.class));
    }

    @Test
    public void testGetCodeReturnsEmptyIfNoCodePresent() {
        final IAccessorCache cache = mock(IAccessorCache.class);
        final TypeRefComponent component = new TypeRefComponent();
        final ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, component);

        final Optional<String> code = accessor.getCode();

        assertThat(code, notNullValue());
        assertFalse(code.isPresent());
        assertEquals(Optional.empty(), code);
    }

    @Test
    public void testGetCodeReturnsStableEmptyResult() {
        final IAccessorCache cache = mock(IAccessorCache.class);
        final ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, new TypeRefComponent());

        assertEquals(accessor.getCode(), accessor.getCode());
        assertEquals(Optional.empty(), accessor.getCode());
    }

    @Test
    public void testGetProfileReturnsEmptyListIfNoProfilesPresent() {
        final IAccessorCache cache = mock(IAccessorCache.class);
        final TypeRefComponent component = new TypeRefComponent();
        assertFalse(component.hasProfile());

        final ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, component);

        assertNotNull(accessor.getProfile());
        assertTrue(accessor.getProfile().isEmpty());
        assertEquals(0, accessor.getProfile().size());
        assertThat(accessor.getProfile(), hasSize(0));
    }

    @Test
    public void testGetProfileEmptyListIsImmutable() {
        final IAccessorCache cache = mock(IAccessorCache.class);
        final ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, new TypeRefComponent());

        try {
            accessor.getProfile().add(mock(ICanonicalTypeAccessor.class));
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }

        assertEquals(accessor.getProfile(), accessor.getProfile());
    }

    @Test
    public void testGetProfileResolvesSingleProfileThroughCache() {
        final IAccessorCache cache = mock(IAccessorCache.class);
        final ICanonicalTypeAccessor profileAccessor = mock(ICanonicalTypeAccessor.class);
        final DataTypeEntry entry = dataTypeEntry("http://example.org/StructureDefinition/patient");

        final TypeRefComponent component = new TypeRefComponent();
        component.addProfile(entry);
        assertTrue(component.hasProfile());

        when(cache.getAccessor(entry, ICanonicalTypeAccessor.class)).thenReturn(profileAccessor);

        final ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, component);

        assertThat(accessor.getProfile(), hasSize(1));
        assertSame(profileAccessor, accessor.getProfile().get(0));
        assertEquals(accessor.getProfile(), accessor.getProfile());
    }

    @Test
    public void testGetProfilePreservesOrderOfMultipleProfiles() {
        final IAccessorCache cache = mock(IAccessorCache.class);
        final ICanonicalTypeAccessor firstAccessor = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor secondAccessor = mock(ICanonicalTypeAccessor.class);

        final DataTypeEntry first = dataTypeEntry("http://example.org/StructureDefinition/first");
        final DataTypeEntry second = dataTypeEntry("http://example.org/StructureDefinition/second");

        final TypeRefComponent component = new TypeRefComponent();
        component.addProfile(first);
        component.addProfile(second);

        when(cache.getAccessor(first, ICanonicalTypeAccessor.class)).thenReturn(firstAccessor);
        when(cache.getAccessor(second, ICanonicalTypeAccessor.class)).thenReturn(secondAccessor);

        final ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, component);

        assertThat(accessor.getProfile(), hasSize(2));
        assertSame(firstAccessor, accessor.getProfile().get(0));
        assertSame(secondAccessor, accessor.getProfile().get(1));
        assertNotSame(accessor.getProfile().get(0), accessor.getProfile().get(1));
    }

    @Test
    public void testGetProfilePopulatedListIsImmutable() {
        final IAccessorCache cache = mock(IAccessorCache.class);
        final ICanonicalTypeAccessor profileAccessor = mock(ICanonicalTypeAccessor.class);
        final DataTypeEntry entry = dataTypeEntry("http://example.org/StructureDefinition/foo");

        final TypeRefComponent component = new TypeRefComponent();
        component.addProfile(entry);

        when(cache.getAccessor(entry, ICanonicalTypeAccessor.class)).thenReturn(profileAccessor);

        final ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, component);

        try {
            accessor.getProfile().remove(0);
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }

        assertThat(accessor.getProfile(), hasSize(1));
    }

    @Test
    public void testTwoWrappersAroundSameComponentBehaveIdentically() {
        final IAccessorCache cache = mock(IAccessorCache.class);
        final ICanonicalTypeAccessor profileAccessor = mock(ICanonicalTypeAccessor.class);
        final DataTypeEntry entry = dataTypeEntry("http://example.org/StructureDefinition/bar");

        final TypeRefComponent component = new TypeRefComponent();
        component.addProfile(entry);

        when(cache.getAccessor(entry, ICanonicalTypeAccessor.class)).thenReturn(profileAccessor);

        final ElementTypeRefComponentAccessorR4 first =
                new ElementTypeRefComponentAccessorR4(cache, component);
        final ElementTypeRefComponentAccessorR4 second =
                new ElementTypeRefComponentAccessorR4(cache, component);

        assertEquals(first.getCode(), second.getCode());
        assertEquals(first.getProfile(), second.getProfile());
        assertSame(first.getProfile().get(0), second.getProfile().get(0));
    }
}
