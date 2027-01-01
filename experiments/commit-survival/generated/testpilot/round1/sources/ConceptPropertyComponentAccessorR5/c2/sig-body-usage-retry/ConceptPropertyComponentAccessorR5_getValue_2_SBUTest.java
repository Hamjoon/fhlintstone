package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.Coding;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptPropertyComponentAccessorR5_getValue_2_SBUTest {

    @Test
    public void testGetValue() {
        // --- given a property that actually carries a value -------------------
        // "ConceptProperty" is not a top level FHIR type; the component belongs
        // to CodeSystem (CodeSystem.concept.property.value[x]).
        final CodeSystem.ConceptPropertyComponent property = new CodeSystem.ConceptPropertyComponent();
        property.setValueCoding(new Coding());

        final ITypeAccessor expectedAccessor = Mockito.mock(ITypeAccessor.class);
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(expectedAccessor);

        final ConceptPropertyComponentAccessorR5 sut =
                new ConceptPropertyComponentAccessorR5(property, cache);

        // --- when -----------------------------------------------
        final Optional<ITypeAccessor> value = sut.getValue();

        // --- then the accessor of the wrapped value is handed out --------------
        assertThat(value, Matchers.equalTo(Optional.of(expectedAccessor)));
        Mockito.verify(cache).getAccessor(property.getValueCoding(), ITypeAccessor.class);

        // --- given a property without a value ---------------------
        final IAccessorCache untouchedCache = Mockito.mock(IAccessorCache.class);
        final ConceptPropertyComponentAccessorR5 emptySut =
                new ConceptPropertyComponentAccessorR5(new CodeSystem.ConceptPropertyComponent(), untouchedCache);

        // --- when / then an empty optional is returned and the cache is not used
        assertThat(emptySut.getValue(), Matchers.equalTo(Optional.empty()));
        Mockito.verifyNoMoreInteractions(untouchedCache);
    }
}
