// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import de.fhlintstone.accessors.model.CodeSystemAccessorR5;
import de.fhlintstone.accessors.model.DomainResourceAccessorR5;
import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.Property;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

public class AccessorCacheR5_provideCacheLoader_1_SBTest {

    @Test
    public void testProvideCacheLoader() throws Exception {
        final AccessorCacheR5 cache = new AccessorCacheR5();

        // the cache loader must be provided (and therefore must never be null)
        final var cacheLoader = cache.provideCacheLoader();
        assertNotNull("provideCacheLoader() must return a cache loader", cacheLoader);

        // Property has no no-arg constructor in this HAPI version, so it is created
        // via one of its available constructors: (name, url, type, min, max, value)
        final Property property = new Property("test",
                "http://example.com",
                "string",
                0,
                1,
                new StringType("test"));

        // the loader maps the supported model types onto their dedicated accessors
        assertThat(cacheLoader.load(property), Matchers.instanceOf(PropertyAccessorR5.class));
        assertThat(cacheLoader.load(new CodeSystem()), Matchers.instanceOf(CodeSystemAccessorR5.class));
        assertThat(cacheLoader.load(new StructureDefinition()),
                Matchers.instanceOf(StructureDefinitionAccessorR5.class));
        assertThat(cacheLoader.load(new ValueSet()), Matchers.instanceOf(ValueSetAccessorR5.class));
        assertThat(cacheLoader.load(new Patient()), Matchers.instanceOf(DomainResourceAccessorR5.class));

        // any other object type can not be accessed and therefore must be rejected
        try {
            cacheLoader.load(new Object());
            fail("loading an unsupported key type must be rejected");
        } catch (UnsupportedTypeException expected) {
            // expected behaviour
        }
    }
}
