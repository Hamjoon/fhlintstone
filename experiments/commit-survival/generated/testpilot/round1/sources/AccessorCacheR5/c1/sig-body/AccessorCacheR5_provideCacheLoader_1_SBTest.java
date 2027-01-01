// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import de.fhlintstone.accessors.AccessorCacheR5;
import de.fhlintstone.accessors.model.CodeSystemAccessorR5;
import de.fhlintstone.accessors.model.ElementAccessorR5;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.model.ExtensionAccessorR5;
import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.Element;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.Property;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

// de.fhlintstone.accessors.AccessorCacheR5
// protected CacheLoader<Object, IAccessor> provideCacheLoader()
public class AccessorCacheR5_provideCacheLoader_1_SBTest {

    @Test
    public void testProvideCacheLoader() throws Exception {
        // The cache under test is created reflectively, so that the test also works
        // when the default constructor of the cache is not publicly accessible.
        final Constructor<AccessorCacheR5> constructor = AccessorCacheR5.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        final AccessorCacheR5 cache = constructor.newInstance();

        final var cacheLoader = cache.provideCacheLoader();
        assertNotNull("provideCacheLoader() must deliver a cache loader.", cacheLoader);

        // every supported model type has to be mapped onto its dedicated accessor
        assertThat(cacheLoader.load(new Property()), Matchers.instanceOf(PropertyAccessorR5.class));
        assertThat(cacheLoader.load(new CodeSystem()), Matchers.instanceOf(CodeSystemAccessorR5.class));
        assertThat(cacheLoader.load(new StructureDefinition()),
                Matchers.instanceOf(StructureDefinitionAccessorR5.class));
        assertThat(cacheLoader.load(new ValueSet()), Matchers.instanceOf(ValueSetAccessorR5.class));
        assertThat(cacheLoader.load(new ElementDefinition()),
                Matchers.instanceOf(ElementDefinitionAccessorR5.class));
        assertThat(cacheLoader.load(new Extension()), Matchers.instanceOf(ExtensionAccessorR5.class));
        assertThat(cacheLoader.load(new Element()), Matchers.instanceOf(ElementAccessorR5.class));

        // keys that are not part of the model must be rejected
        try {
            cacheLoader.load(new Object());
            fail("Loading an unsupported key type must be rejected.");
        } catch (final Exception exception) {
            assertNotNull("The unsupported key type must be reported with an exception.", exception);
        }
    }
}
