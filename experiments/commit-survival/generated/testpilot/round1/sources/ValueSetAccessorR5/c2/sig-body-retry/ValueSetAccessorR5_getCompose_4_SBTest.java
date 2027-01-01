package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ValueSetAccessorR5
// public Optional<IValueSetComposeComponentAccessor> getCompose()
// @Override
//     public Optional<IValueSetComposeComponentAccessor> getCompose() {
//         if (this.valueSet.hasCompose()) {
//             return Optional.of(
//                     getCache().getAccessor(this.valueSet.getCompose(), IValueSetComposeComponentAccessor.class));
//         } else {
//             return Optional.empty();
//         }
//     }
public class ValueSetAccessorR5_getCompose_4_SBTest {

    @Test
    public void testGetCompose() {
        // arrange: a value set without a compose element plus a mocked accessor cache
        org.hl7.fhir.r5.model.ValueSet valueSet = new org.hl7.fhir.r5.model.ValueSet();
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        // the constructor expects the cache first and the resource second
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, valueSet);

        // act + assert: no compose element -> empty optional
        assertFalse("value set must not have a compose element", valueSet.hasCompose());
        Optional<IValueSetComposeComponentAccessor> withoutCompose = accessor.getCompose();
        assertNotNull("result must never be null", withoutCompose);
        assertThat(withoutCompose, Matchers.equalTo(Optional.empty()));

        // arrange: add a compose element and the accessor the cache hands out for it
        org.hl7.fhir.r5.model.ValueSet.ValueSetComposeComponent compose =
                new org.hl7.fhir.r5.model.ValueSet.ValueSetComposeComponent();
        valueSet.setCompose(compose);

        IValueSetComposeComponentAccessor expected =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(cache.getAccessor(compose, IValueSetComposeComponentAccessor.class))
                .thenReturn(expected);

        // act + assert: compose element present -> wrapped accessor from the cache
        assertTrue("value set must have a compose element", valueSet.hasCompose());
        Optional<IValueSetComposeComponentAccessor> withCompose = accessor.getCompose();
        assertNotNull("result must never be null", withCompose);
        assertTrue("compose accessor must be present", withCompose.isPresent());
        assertSame("the cached compose accessor must be returned", expected, withCompose.get());

        Mockito.verify(cache).getAccessor(compose, IValueSetComposeComponentAccessor.class);
    }
}
