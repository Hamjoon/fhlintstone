// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.packages.AmbiguousResourceURIException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.URI;

public class AmbiguousResourceURIException_getURI_1_SBDTest {

    @Test
    public void testGetURI() {
        URI ambiguousURI = URI.create("file:/ambiguous/resource");

        AmbiguousResourceURIException exception =
                new AmbiguousResourceURIException(ambiguousURI);

        // getURI() must return exactly the URI the exception was created with
        assertThat(exception.getURI(), Matchers.sameInstance(ambiguousURI));
        assertThat(exception.getURI(), Matchers.equalTo(ambiguousURI));
        assertThat(exception.getURI().toString(), Matchers.is("file:/ambiguous/resource"));
    }
}
