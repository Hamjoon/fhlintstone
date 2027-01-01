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

import java.util.concurrent.atomic.AtomicInteger;

// de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR5
// public ImmutableList<ICanonicalTypeAccessor> getProfile()
public class ElementTypeRefComponentAccessorR5_getProfile_2_SBTest {

    private static final String PATIENT_PROFILE_URL = "http://hl7.org/fhir/StructureDefinition/Patient";
    private static final String OBSERVATION_PROFILE_URL = "http://hl7.org/fhir/StructureDefinition/Observation";

    @Test
    public void testGetProfile() {
        // Arrange: a type ref component that carries no profile at all
        ElementDefinition.TypeRefComponent typeRefComponent = new ElementDefinition.TypeRefComponent();
        assertFalse(typeRefComponent.hasProfile());

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(cache, typeRefComponent);

        // Act & Assert: without profiles an empty (never null) list is returned
        ImmutableList<ICanonicalTypeAccessor> emptyProfile = accessor.getProfile();
        assertNotNull(emptyProfile);
        assertThat(emptyProfile, Matchers.hasSize(0));

        // Arrange: now add two profiles that have to be resolved through the cache
        ElementDefinition.TypeRefComponent withProfiles = new ElementDefinition.TypeRefComponent();
        withProfiles.addProfile(PATIENT_PROFILE_URL);
        withProfiles.addProfile(OBSERVATION_PROFILE_URL);
        assertTrue(withProfiles.hasProfile());

        IAccessorCache profileCache = Mockito.mock(IAccessorCache.class);
        ElementTypeRefComponentAccessorR5 profiledAccessor =
                new ElementTypeRefComponentAccessorR5(profileCache, withProfiles);

        final ICanonicalTypeAccessor patientAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor observationAccessor = Mockito.mock(ICanonicalTypeAccessor.class);

        final AtomicInteger fallbackCounter = new AtomicInteger(0);
        Mockito.when(profileCache.getAccessor(Mockito.any(), Mockito.<Class<ICanonicalTypeAccessor>>any()))
                .thenAnswer(invocation -> {
                    Object target = invocation.getArguments()[0];
                    String url = (target instanceof CanonicalType) ? ((CanonicalType) target).getValue() : null;
                    if (PATIENT_PROFILE_URL.equals(url)) {
                        return patientAccessor;
                    }
                    if (OBSERVATION_PROFILE_URL.equals(url)) {
                        return observationAccessor;
                    }
                    return fallbackCounter.getAndIncrement() == 0 ? patientAccessor : observationAccessor;
                });

        // Act
        ImmutableList<ICanonicalTypeAccessor> profile = profiledAccessor.getProfile();

        // Assert: every profile is mapped to its cached accessor in the original order
        assertNotNull(profile);
        assertThat(profile, Matchers.hasSize(2));
        assertThat(profile.get(0), Matchers.sameInstance(patientAccessor));
        assertThat(profile.get(1), Matchers.sameInstance(observationAccessor));
        assertThat(profile, Matchers.contains(patientAccessor, observationAccessor));
    }
}
