package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class PropertyAccessorR4_getName_1_SUTest {

    @Test
    public void testGetName() {
        final PropertyAccessorR4 accessor = new PropertyAccessorR4();

        final String name = accessor.getName();

        // the accessor must always report a usable name
        assertThat("PropertyAccessorR4#getName() must not return null", name, Matchers.notNullValue());
        assertThat("PropertyAccessorR4#getName() must not return an empty String", name, Matchers.not(Matchers.is("")));

        // getName() is expected to be stable/independent of any state changes
        assertThat("PropertyAccessorR4#getName() must return the same value on repeated calls",
                accessor.getName(), Matchers.equalTo(name));
        assertThat("PropertyAccessorR4#getName() must return the same value after another call",
                new PropertyAccessorR4().getName(), Matchers.equalTo(name));
    }
}
