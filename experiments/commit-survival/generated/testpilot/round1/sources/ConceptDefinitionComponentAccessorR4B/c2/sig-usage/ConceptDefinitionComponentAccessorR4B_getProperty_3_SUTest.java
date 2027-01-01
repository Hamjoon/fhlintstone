// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.List;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptDefinitionComponentAccessorR4B_getProperty_3_SUTest {

    @Test
    public void testGetProperty() {
        // the accessor is created through its cache, therefore a (mocked) cache is sufficient here
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptDefinitionComponentAccessorR4B accessor = new ConceptDefinitionComponentAccessorR4B(cache);

        // when the accessor is asked for its properties ...
        List<?> properties = accessor.getProperty();

        // ... it must never hand out null, but a (possibly empty) list of property accessors
        assertThat("getProperty() must always return a list of property accessors",
                properties, Matchers.notNullValue());

        // the delivered properties must be stable, i.e. repeated calls return the same amount of entries
        assertEquals("repeated calls of getProperty() must return the same properties",
                properties.size(), accessor.getProperty().size());
    }
}
