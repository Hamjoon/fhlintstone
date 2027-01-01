package de.fhlintstone.accessors;

import de.fhlintstone.accessors.model.BackboneElementAccessorR4;
import de.fhlintstone.accessors.model.BackboneTypeAccessorR4;
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4;
import de.fhlintstone.accessors.model.CodeSystemAccessorR4;
import de.fhlintstone.accessors.model.DomainResourceAccessorR4;
import de.fhlintstone.accessors.model.ElementAccessorR4;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.model.ExtensionAccessorR4;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import de.fhlintstone.accessors.model.UriTypeAccessorR4;
import de.fhlintstone.accessors.model.ValueSetAccessorR4;
import org.hl7.fhir.r4.model.BackboneElement;
import org.hl7.fhir.r4.model.BackboneType;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class AccessorCacheR4_provideCacheLoader_1_SBTest {

    @Test
    public void testProvideCacheLoader() throws Exception {
        final AccessorCacheR4 cache = new AccessorCacheR4();

        final var cacheLoader = cache.provideCacheLoader();
        assertNotNull("provideCacheLoader() must deliver a cache loader", cacheLoader);

        // resources
        assertThat(cacheLoader.load(new CodeSystem()), instanceOf(CodeSystemAccessorR4.class));
        assertThat(cacheLoader.load(new StructureDefinition()), instanceOf(StructureDefinitionAccessorR4.class));
        assertThat(cacheLoader.load(new ValueSet()), instanceOf(ValueSetAccessorR4.class));
        // Patient is a DomainResource (and no MetadataResource in R4)
        assertThat(cacheLoader.load(new Patient()), instanceOf(DomainResourceAccessorR4.class));

        // elements / backbone elements
        // Element, BackboneElement and BackboneType are abstract, therefore minimal
        // concrete subclasses are used - they still resolve to the very same accessors.
        assertThat(cacheLoader.load(new ElementDefinition()), instanceOf(ElementDefinitionAccessorR4.class));
        assertThat(cacheLoader.load(new Extension()), instanceOf(ExtensionAccessorR4.class));
        assertThat(cacheLoader.load(new BackboneElement() {
        }), instanceOf(BackboneElementAccessorR4.class));
        assertThat(cacheLoader.load(new BackboneType() {
        }), instanceOf(BackboneTypeAccessorR4.class));
        assertThat(cacheLoader.load(new Element() {
        }), instanceOf(ElementAccessorR4.class));

        // primitive types
        assertThat(cacheLoader.load(new CanonicalType()), instanceOf(CanonicalTypeAccessorR4.class));
        assertThat(cacheLoader.load(new UriType()), instanceOf(UriTypeAccessorR4.class));
        assertThat(cacheLoader.load(new StringType()), instanceOf(PrimitiveTypeAccessorR4.class));

        // every delivered loader must be a separate instance
        assertTrue("the cache loader must not be reused", cache.provideCacheLoader() != cacheLoader);

        // unsupported keys must not be resolvable
        boolean rejected = false;
        try {
            cacheLoader.load(new Object());
        } catch (final Throwable expected) {
            rejected = true;
            assertNotNull("the rejection must carry a reason", expected);
        }
        assertTrue("an unsupported key type must be rejected", rejected);
    }
}
