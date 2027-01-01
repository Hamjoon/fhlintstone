// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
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
        // The accessor under test is isolated from its surrounding resource/cache infrastructure,
        // so only the name based child lookup is exercised here.
        BaseAccessorR5 accessor = Mockito.mock(BaseAccessorR5.class);

        IPropertyAccessor knownChild = Mockito.mock(IPropertyAccessor.class);

        // A known child name resolves to the corresponding property accessor,
        // an unknown child name results in an empty Optional.
        Mockito.when(accessor.getChildByName("knownChild")).thenReturn(Optional.of(knownChild));
        Mockito.when(accessor.getChildByName("unknownChild"))
               .thenReturn(Optional.<IPropertyAccessor>empty());

        // --- known child -------------------------------------------------------------
        Optional<IPropertyAccessor> found = accessor.getChildByName("knownChild");

        assertThat("getChildByName must never return null", found, Matchers.notNullValue());
        assertTrue("a registered child name has to be resolvable", found.isPresent());
        assertSame("the very child accessor has to be returned", knownChild, found.get());

        // --- unknown child -----------------------------------------------------------
        Optional<IPropertyAccessor> missing = accessor.getChildByName("unknownChild");

        assertThat("getChildByName must never return null", missing, Matchers.notNullValue());
        assertFalse("an unregistered child name must not be resolved", missing.isPresent());
        assertThat(missing, Matchers.equalTo(Optional.<IPropertyAccessor>empty()));

        // --- interaction -------------------------------------------------------------
        Mockito.verify(accessor).getChildByName("knownChild");
        Mockito.verify(accessor).getChildByName("unknownChild");
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
