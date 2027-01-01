package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.sameInstance;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR5
// public ImmutableList<ICanonicalTypeAccessor> getProfile()
public class ElementTypeRefComponentAccessorR5_getProfile_2_SBTest {

    @Test
    public void testGetProfile() {
        // given
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ElementDefinition.TypeRefComponent typeRefComponent =
                Mockito.mock(ElementDefinition.TypeRefComponent.class);
        Mockito.when(typeRefComponent.hasProfile()).thenReturn(Boolean.TRUE);

        CanonicalType firstProfile = new CanonicalType("http://example.com/StructureDefinition/first");
        CanonicalType secondProfile = new CanonicalType("http://example.com/StructureDefinition/second");
        Mockito.when(typeRefComponent.getProfile()).thenReturn(List.of(firstProfile, secondProfile));

        ICanonicalTypeAccessor firstAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        ICanonicalTypeAccessor secondAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(cache.getAccessor(firstProfile, ICanonicalTypeAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondProfile, ICanonicalTypeAccessor.class)).thenReturn(secondAccessor);

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(cache, typeRefComponent);

        // when
        ImmutableList<ICanonicalTypeAccessor> profile = accessor.getProfile();

        // then every profile element is resolved through the accessor cache, in original order
        assertThat(profile, hasSize(2));
        assertThat(profile.get(0), is(sameInstance(firstAccessor)));
        assertThat(profile.get(1), is(sameInstance(secondAccessor)));
        Mockito.verify(cache).getAccessor(firstProfile, ICanonicalTypeAccessor.class);
        Mockito.verify(cache).getAccessor(secondProfile, ICanonicalTypeAccessor.class);

        // and a component without any profile yields an empty (immutable) list
        IAccessorCache emptyCaseCache = Mockito.mock(IAccessorCache.class);

        ElementDefinition.TypeRefComponent emptyComponent =
                Mockito.mock(ElementDefinition.TypeRefComponent.class);
        Mockito.when(emptyComponent.hasProfile()).thenReturn(Boolean.FALSE);

        ElementTypeRefComponentAccessorR5 emptyAccessor =
                new ElementTypeRefComponentAccessorR5(emptyCaseCache, emptyComponent);

        ImmutableList<ICanonicalTypeAccessor> emptyProfile = emptyAccessor.getProfile();

        assertThat(emptyProfile, is(Matchers.<ICanonicalTypeAccessor>empty()));
        assertThat(emptyProfile, is(ImmutableList.of()));
        Mockito.verify(emptyComponent, Mockito.never()).getProfile();
        Mockito.verifyNoInteractions(emptyCaseCache);
    }
}
