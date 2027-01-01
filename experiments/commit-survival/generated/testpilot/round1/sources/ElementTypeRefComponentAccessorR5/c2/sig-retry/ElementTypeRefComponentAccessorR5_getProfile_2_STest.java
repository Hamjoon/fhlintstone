// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.ElementDefinition;

// de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR5
// public ImmutableList<ICanonicalTypeAccessor> getProfile()
public class ElementTypeRefComponentAccessorR5_getProfile_2_STest {

    @Test
    public void testGetProfile() {
        // build the wrapped R5 model object with two canonical profiles
        // (the "type" component of an ElementDefinition is the nested type
        //  ElementDefinition.TypeRefComponent, which carries the profile list)
        ElementDefinition.TypeRefComponent component = new ElementDefinition.TypeRefComponent();
        component.addProfile(new CanonicalType("http://hl7.org/fhir/StructureDefinition/Patient"));
        component.addProfile(new CanonicalType("http://hl7.org/fhir/StructureDefinition/Encounter"));

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(component, Mockito.mock(IAccessorCache.class));

        ImmutableList<ICanonicalTypeAccessor> profile = accessor.getProfile();

        // the accessor must never return null
        assertNotNull("getProfile() returned null", profile);

        // every configured profile has to be exposed exactly once
        assertThat(profile, Matchers.hasSize(2));
        assertThat(profile, Matchers.not(Matchers.nullValue()));
        assertFalse(profile.contains(null));

        // an unconfigured component yields an empty (but non-null) list
        ElementDefinition.TypeRefComponent emptyComponent = new ElementDefinition.TypeRefComponent();
        ElementTypeRefComponentAccessorR5 emptyAccessor =
                new ElementTypeRefComponentAccessorR5(emptyComponent, Mockito.mock(IAccessorCache.class));

        ImmutableList<ICanonicalTypeAccessor> emptyProfile = emptyAccessor.getProfile();
        assertNotNull("getProfile() returned null for an empty component", emptyProfile);
        assertThat(emptyProfile, Matchers.empty());
    }
}
