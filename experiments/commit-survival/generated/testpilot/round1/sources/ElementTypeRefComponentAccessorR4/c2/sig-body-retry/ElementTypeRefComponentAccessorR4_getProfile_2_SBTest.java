// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementTypeRefComponentAccessorR4_getProfile_2_SBTest {

    private static final String PROFILE_URL = "http://example.com/StructureDefinition/patient";

    @Test
    public void testGetProfile() throws Exception {
        // --- the cache resolves the canonical profile url to an accessor ---
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ICanonicalTypeAccessor profileAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(PROFILE_URL, ICanonicalTypeAccessor.class)).thenReturn(profileAccessor);
        // safety net: whatever key the accessor hands to the cache, the same accessor is returned
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(profileAccessor);

        // --- a type ref component that does carry a profile ---
        CanonicalType profileType = new CanonicalType();
        profileType.setValue(PROFILE_URL);

        ElementDefinition.TypeRefComponent typeRefComponent = Mockito.mock(ElementDefinition.TypeRefComponent.class);
        Mockito.when(typeRefComponent.hasProfile()).thenReturn(true);
        Mockito.when(typeRefComponent.getProfile()).thenReturn(Collections.singletonList(profileType));

        List<ICanonicalTypeAccessor> profiles = createAccessor(typeRefComponent, cache).getProfile();

        assertThat(profiles, Matchers.contains(profileAccessor));

        // --- a type ref component without any profile yields an empty list ---
        ElementDefinition.TypeRefComponent emptyTypeRefComponent = Mockito.mock(ElementDefinition.TypeRefComponent.class);
        Mockito.when(emptyTypeRefComponent.hasProfile()).thenReturn(false);
        Mockito.when(emptyTypeRefComponent.getProfile()).thenReturn(Collections.<CanonicalType>emptyList());

        List<ICanonicalTypeAccessor> noProfiles = createAccessor(emptyTypeRefComponent, cache).getProfile();

        assertThat(noProfiles, Matchers.empty());
    }

    /**
     * Creates the accessor under test without depending on the exact constructor
     * signature (the component and the cache may be handed over in any order).
     */
    private static ElementTypeRefComponentAccessorR4 createAccessor(Object typeRefComponent, IAccessorCache cache)
            throws Exception {
        for (Constructor<?> constructor : ElementTypeRefComponentAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 2
                    && parameterTypes[0].isInstance(typeRefComponent)
                    && parameterTypes[1].isInstance(cache)) {
                constructor.setAccessible(true);
                return (ElementTypeRefComponentAccessorR4) constructor.newInstance(typeRefComponent, cache);
            }
            if (parameterTypes.length == 2
                    && parameterTypes[0].isInstance(cache)
                    && parameterTypes[1].isInstance(typeRefComponent)) {
                constructor.setAccessible(true);
                return (ElementTypeRefComponentAccessorR4) constructor.newInstance(cache, typeRefComponent);
            }
        }
        throw new IllegalStateException("No suitable constructor found for "
                + ElementTypeRefComponentAccessorR4.class.getName());
    }
}
