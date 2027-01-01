package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import java.util.Optional;
import org.hl7.fhir.r5.model.ElementDefinition.TypeRefComponent;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ElementTypeRefComponentAccessorR5}.
 */
public class ElementTypeRefComponentAccessorR5Test {

    private static final String CODE = "someCode";
    private static final String OTHER_CODE = "another-code-123";
    private static final String PROFILE_ONE = "http://example.com/StructureDefinition/one";
    private static final String PROFILE_TWO = "http://example.com/StructureDefinition/two";

    /**
     * Creates a fresh (mocked) accessor cache. The cache is only used as a
     * registry/handover point for nested accessors, therefore a stubbed
     * instance is sufficient here.
     */
    private static IAccessorCache newCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    private static ICanonicalTypeAccessor newCanonicalAccessor() {
        return Mockito.mock(ICanonicalTypeAccessor.class);
    }

    @Test
    public void testImplementsExpectedInterfaces() {
        IAccessorCache cache = newCache();
        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(cache, new TypeRefComponent());

        assertNotNull(accessor);
        assertTrue(accessor instanceof IElementTypeRefComponentAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof ElementAccessorR5);
    }

    @Test
    public void testGetCodeWithoutCodeReturnsEmptyOptional() {
        IAccessorCache cache = newCache();
        TypeRefComponent typeRefComponent = new TypeRefComponent();

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(cache, typeRefComponent);

        Optional<String> code = accessor.getCode();
        assertNotNull(code);
        assertFalse(code.isPresent());
        assertEquals(Optional.empty(), code);
    }

    @Test
    public void testGetCodeWithCodeReturnsValue() {
        IAccessorCache cache = newCache();
        TypeRefComponent typeRefComponent = new TypeRefComponent();
        typeRefComponent.setCode(CODE);

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(cache, typeRefComponent);

        Optional<String> code = accessor.getCode();
        assertNotNull(code);
        assertTrue(code.isPresent());
        assertEquals(CODE, code.get());
        assertEquals(Optional.of(CODE), code);
    }

    @Test
    public void testGetCodeReflectsChangedUnderlyingComponent() {
        IAccessorCache cache = newCache();
        TypeRefComponent typeRefComponent = new TypeRefComponent();

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(cache, typeRefComponent);

        assertFalse(accessor.getCode().isPresent());

        typeRefComponent.setCode(OTHER_CODE);
        assertEquals(Optional.of(OTHER_CODE), accessor.getCode());

        typeRefComponent.setCode(CODE);
        assertEquals(Optional.of(CODE), accessor.getCode());
    }

    @Test
    public void testGetProfileWithoutProfilesReturnsEmptyList() {
        IAccessorCache cache = newCache();
        TypeRefComponent typeRefComponent = new TypeRefComponent();

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(cache, typeRefComponent);

        ImmutableList<ICanonicalTypeAccessor> profile = accessor.getProfile();
        assertNotNull(profile);
        assertTrue(profile.isEmpty());
        assertEquals(ImmutableList.of(), profile);

        Mockito.verifyNoInteractions(cache);
    }

    @Test
    public void testGetProfileWithSingleProfile() {
        IAccessorCache cache = newCache();
        ICanonicalTypeAccessor expected = newCanonicalAccessor();
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(expected);

        TypeRefComponent typeRefComponent = new TypeRefComponent();
        typeRefComponent.addProfile(PROFILE_ONE);

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(cache, typeRefComponent);

        ImmutableList<ICanonicalTypeAccessor> profile = accessor.getProfile();
        assertNotNull(profile);
        assertEquals(1, profile.size());
        assertSame(expected, profile.get(0));

        Mockito.verify(cache, Mockito.times(1))
                .getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class));
    }

    @Test
    public void testGetProfileWithMultipleProfilesKeepsOrder() {
        IAccessorCache cache = newCache();
        ICanonicalTypeAccessor first = newCanonicalAccessor();
        ICanonicalTypeAccessor second = newCanonicalAccessor();
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(first, second);

        TypeRefComponent typeRefComponent = new TypeRefComponent();
        typeRefComponent.addProfile(PROFILE_ONE);
        typeRefComponent.addProfile(PROFILE_TWO);

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(cache, typeRefComponent);

        ImmutableList<ICanonicalTypeAccessor> profile = accessor.getProfile();
        assertNotNull(profile);
        assertEquals(2, profile.size());
        assertSame(first, profile.get(0));
        assertSame(second, profile.get(1));
        assertNotSame(profile.get(0), profile.get(1));

        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class));
    }

    @Test
    public void testGetProfileIsIndependentOfCachedListModification() {
        IAccessorCache cache = newCache();
        ICanonicalTypeAccessor expected = newCanonicalAccessor();
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(expected);

        TypeRefComponent typeRefComponent = new TypeRefComponent();
        typeRefComponent.addProfile(PROFILE_ONE);

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(cache, typeRefComponent);

        ImmutableList<ICanonicalTypeAccessor> profile = accessor.getProfile();
        assertEquals(1, profile.size());

        // modifying the underlying model afterwards must not change the
        // already created immutable result
        typeRefComponent.getProfile().clear();
        assertEquals(1, profile.size());
        assertSame(expected, profile.get(0));
    }

    @Test
    public void testCodeAndProfileAreIndependent() {
        IAccessorCache cache = newCache();
        ICanonicalTypeAccessor expected = newCanonicalAccessor();
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(expected);

        TypeRefComponent typeRefComponent = new TypeRefComponent();
        typeRefComponent.setCode(CODE);
        typeRefComponent.addProfile(PROFILE_ONE);

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(cache, typeRefComponent);

        assertEquals(Optional.of(CODE), accessor.getCode());

        ImmutableList<ICanonicalTypeAccessor> profile = accessor.getProfile();
        assertEquals(1, profile.size());
        assertSame(expected, profile.get(0));

        // reading one must not influence the other
        assertEquals(Optional.of(CODE), accessor.getCode());
        assertEquals(1, accessor.getProfile().size());
    }
}
