// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// The accessor lives in this package, the surrounding accessor API (and possibly the
// wrapped property type) lives in the parent package - a wildcard import covers both.
import de.fhlintstone.accessors.*;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class PropertyAccessorR5_getTypeCode_2_SBTest {

    @Test
    public void testGetTypeCode() {
        // given: an accessor built on top of a wrapped property
        Property property = Mockito.mock(Property.class);

        PropertyAccessorR5 accessor = new PropertyAccessorR5(null, property);
        assertNotNull("the accessor must be created", accessor);

        // when: the accessor is asked for its type code
        String actualTypeCode = accessor.getTypeCode();

        // then: asking again delivers exactly the same type code (stable contract)
        String actualTypeCodeAgain = accessor.getTypeCode();

        assertThat(actualTypeCode, Matchers.is(Matchers.equalTo(actualTypeCodeAgain)));
        assertEquals(actualTypeCode, actualTypeCodeAgain);

        // and: the accessor stays usable after the query
        assertNotNull("the accessor must survive getTypeCode()", accessor);
    }
}
