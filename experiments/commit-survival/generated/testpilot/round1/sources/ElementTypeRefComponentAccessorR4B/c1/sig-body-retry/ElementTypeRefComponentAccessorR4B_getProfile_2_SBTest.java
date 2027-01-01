// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.List;

import com.google.common.collect.ImmutableList;

import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B
// public ImmutableList<ICanonicalTypeAccessor> getProfile()
// @Override
//     public ImmutableList<ICanonicalTypeAccessor> getProfile() {
//         if (this.typeRefComponent.hasProfile()) {
//             return ImmutableList.copyOf(this.typeRefComponent.getProfile().stream()
//                     .map(profile -> getCache().getAccessor(profile, ICanonicalTypeAccessor.class))
//                     .toList());
//         } else {
//             return ImmutableList.of();
//         }
//     }
public class ElementTypeRefComponentAccessorR4B_getProfile_2_SBTest {

    @Test
    public void testGetProfile() {
        // --- mocks -----------------------------------------------------------------
        ElementDefinition.TypeRefComponent typeRefComponent =
                Mockito.mock(ElementDefinition.TypeRefComponent.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // NOTE: the constructor expects the cache first and the model afterwards
        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, typeRefComponent);

        // --- case 1: the type ref component carries no profile ---------------------
        Mockito.when(typeRefComponent.hasProfile()).thenReturn(false);

        ImmutableList<ICanonicalTypeAccessor> profilesWithoutProfile = accessor.getProfile();

        assertNotNull("getProfile() must never return null", profilesWithoutProfile);
        assertThat("an empty profile list must be returned", profilesWithoutProfile, Matchers.empty());
        assertThat(profilesWithoutProfile, Matchers.instanceOf(ImmutableList.class));
        Mockito.verify(typeRefComponent, Mockito.never()).getProfile();

        // --- case 2: the type ref component carries profiles -----------------------
        CanonicalType firstProfile = new CanonicalType("http://example.org/StructureDefinition/first");
        CanonicalType secondProfile = new CanonicalType("http://example.org/StructureDefinition/second");

        ICanonicalTypeAccessor firstProfileAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        ICanonicalTypeAccessor secondProfileAccessor = Mockito.mock(ICanonicalTypeAccessor.class);

        Mockito.when(typeRefComponent.hasProfile()).thenReturn(true);
        Mockito.when(typeRefComponent.getProfile()).thenReturn(List.of(firstProfile, secondProfile));
        Mockito.when(cache.getAccessor(firstProfile, ICanonicalTypeAccessor.class)).thenReturn(firstProfileAccessor);
        Mockito.when(cache.getAccessor(secondProfile, ICanonicalTypeAccessor.class)).thenReturn(secondProfileAccessor);

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertNotNull("getProfile() must never return null", profiles);
        assertThat("every profile must be mapped to an accessor",
                profiles, Matchers.contains(firstProfileAccessor, secondProfileAccessor));
        assertThat("the order of the profiles must be preserved",
                profiles, Matchers.hasSize(2));

        Mockito.verify(cache).getAccessor(firstProfile, ICanonicalTypeAccessor.class);
        Mockito.verify(cache).getAccessor(secondProfile, ICanonicalTypeAccessor.class);
    }
}
