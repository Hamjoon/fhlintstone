// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CodeSystemAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.CodeSystemAccessorR5
// public Optional<String> getUrl()
public class CodeSystemAccessorR5_getUrl_2_STest {

    @Test
    public void testGetUrl() {
        // The accessor is driven by the accessor cache, so hand it a mock cache
        // that simply delivers no (cached) data.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(cache);

        Optional<String> url = accessor.getUrl();

        // getUrl() always answers with an Optional - either a value or empty,
        // but never null.
        assertThat("getUrl() must return an Optional, never null",
                url, Matchers.notNullValue());

        // Sanity check: the returned object really is an Optional<String>.
        assertThat(url, Matchers.instanceOf(Optional.class));
    }
}
