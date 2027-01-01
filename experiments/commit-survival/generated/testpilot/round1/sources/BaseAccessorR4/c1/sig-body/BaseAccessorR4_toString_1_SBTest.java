package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.model.BaseAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class BaseAccessorR4_toString_1_SBTest {

    @Test
    public void testToString() {
        // The wrapped ("base") accessor whose toString() must be delegated to.
        final Accessor base = Mockito.mock(Accessor.class);
        Mockito.when(base.toString()).thenReturn("mocked-base-accessor");

        final BaseAccessorR4 accessor = new BaseAccessorR4(base);

        // toString() simply forwards to the base accessor.
        assertThat(accessor.toString(), Matchers.equalTo("mocked-base-accessor"));
        assertThat(accessor.toString(), Matchers.is(base.toString()));

        // Repeated calls keep delegating to the same base accessor.
        assertThat(accessor.toString(), Matchers.is(Matchers.not(Matchers.nullValue())));
        Mockito.verify(base, Mockito.atLeastOnce()).toString();
    }
}
