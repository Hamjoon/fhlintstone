package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR5;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR5
// public ImmutableList<ICanonicalTypeAccessor> getProfile()
public class ElementTypeRefComponentAccessorR5_getProfile_2_SBTest {

    @Test
    public void testGetProfile() {
        // Arrange: a type ref component that carries no profile at all
        ElementDefinition.TypeRefComponent typeRefComponent = new ElementDefinition.TypeRefComponent();
        assertFalse(typeRefComponent.hasProfile());

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(typeRefComponent, cache);

        // Act & Assert: without profiles an empty (never null) list is returned
        ImmutableList<ICanonicalTypeAccessor> emptyProfile = accessor.getProfile();
        assertNotNull(emptyProfile);
        assertThat(emptyProfile, Matchers.hasSize(0));

        // Arrange: now add two profiles that have to be resolved through the cache
        CanonicalType patientProfile = new CanonicalType("http://hl7.org/fhir/StructureDefinition/Patient");
        CanonicalType observationProfile = new CanonicalType("http://hl7.org/fhir/StructureDefinition/Observation");
        typeRefComponent.addProfile(patientProfile);
        typeRefComponent.addProfile(observationProfile);
        assertTrue(typeRefComponent.hasProfile());

        ICanonicalTypeAccessor patientAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        ICanonicalTypeAccessor observationAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(patientProfile, ICanonicalTypeAccessor.class)).thenReturn(patientAccessor);
        Mockito.when(cache.getAccessor(observationProfile, ICanonicalTypeAccessor.class)).thenReturn(observationAccessor);

        // Act
        ImmutableList<ICanonicalTypeAccessor> profile = accessor.getProfile();

        // Assert: every profile is mapped to its cached accessor in the original order
        assertNotNull(profile);
        assertThat(profile, Matchers.hasSize(2));
        assertThat(profile.get(0), Matchers.sameInstance(patientAccessor));
        assertThat(profile.get(1), Matchers.sameInstance(observationAccessor));
        assertThat(profile, Matchers.contains(patientAccessor, observationAccessor));
    }
}
