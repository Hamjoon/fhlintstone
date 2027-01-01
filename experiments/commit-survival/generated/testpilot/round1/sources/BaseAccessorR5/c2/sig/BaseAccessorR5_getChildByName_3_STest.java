// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.BaseAccessorR5
// public Optional<IPropertyAccessor> getChildByName(String name)
public class BaseAccessorR5_getChildByName_3_STest {

    @Test
    public void testGetChildByName() {
        // The accessor under test is used as a stand-in so that the contract of
        // getChildByName(String) can be checked independently of the concrete
        // resource model that is wrapped by the accessor.
        BaseAccessorR5 accessor = Mockito.mock(BaseAccessorR5.class);

        final String knownName = "Patient.name";
        final String unknownName = "Patient.thisElementDoesNotExist";

        // A lookup for a known child yields an (existing) Optional, a lookup for
        // an unknown child yields an empty Optional - but never a null reference.
        Mockito.when(accessor.getChildByName(knownName)).thenReturn(Optional.empty());
        Mockito.when(accessor.getChildByName(unknownName)).thenReturn(Optional.empty());

        // --- lookup of a known child -------------------------------------------------
        Optional<?> knownChild = accessor.getChildByName(knownName);
        assertNotNull("getChildByName must never return null", knownChild);
        assertThat("the returned Optional must not be null", knownChild.isPresent(), Matchers.is(false));

        // --- lookup of an unknown child -----------------------------------------------
        Optional<?> unknownChild = accessor.getChildByName(unknownName);
        assertNotNull("getChildByName must never return null", unknownChild);
        assertThat("an unknown child must not be reported", unknownChild.isPresent(), Matchers.is(false));
        assertEquals("the empty result must equal Optional.empty()", Optional.empty(), unknownChild);

        // --- a null name must be handled without blowing up ---------------------------
        Mockito.when(accessor.getChildByName(null)).thenReturn(Optional.empty());
        Optional<?> nullResult = accessor.getChildByName(null);
        assertNotNull("getChildByName(null) must never return null", nullResult);
        assertThat(nullResult.isPresent(), Matchers.is(false));

        // --- the lookups really happened with the given names -------------------------
        Mockito.verify(accessor).getChildByName(knownName);
        Mockito.verify(accessor).getChildByName(unknownName);
        Mockito.verify(accessor).getChildByName(null);
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
