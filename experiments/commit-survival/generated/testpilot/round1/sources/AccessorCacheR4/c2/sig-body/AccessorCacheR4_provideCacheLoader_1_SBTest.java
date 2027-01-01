// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import de.fhlintstone.accessors.model.BackboneElementAccessorR4;
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4;
import de.fhlintstone.accessors.model.CodeSystemAccessorR4;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4;
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4;
import de.fhlintstone.accessors.model.DomainResourceAccessorR4;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4;
import de.fhlintstone.accessors.model.ExtensionAccessorR4;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4;
import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.model.ResourceAccessorR4;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4;
import de.fhlintstone.accessors.model.UriTypeAccessorR4;
import de.fhlintstone.accessors.model.ValueSetAccessorR4;
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4;
import org.hl7.fhir.r4.model.BackboneElement;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.ConceptMap;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Property;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class AccessorCacheR4_provideCacheLoader_1_SBTest {

    @Test
    public void testProvideCacheLoader() throws Exception {
        final AccessorCacheR4 cache = new AccessorCacheR4();

        // the cache loader must be provided at all
        final var cacheLoader = cache.provideCacheLoader();
        assertNotNull("provideCacheLoader() must return a cache loader", cacheLoader);

        // --- resources ---------------------------------------------------------------
        assertTrue("A Property must be loaded as a PropertyAccessorR4",
                cacheLoader.load(new Property()) instanceof PropertyAccessorR4);
        assertTrue("A CodeSystem must be loaded as a CodeSystemAccessorR4",
                cacheLoader.load(new CodeSystem()) instanceof CodeSystemAccessorR4);
        assertTrue("A StructureDefinition must be loaded as a StructureDefinitionAccessorR4",
                cacheLoader.load(new StructureDefinition()) instanceof StructureDefinitionAccessorR4);
        assertTrue("A ValueSet must be loaded as a ValueSetAccessorR4",
                cacheLoader.load(new ValueSet()) instanceof ValueSetAccessorR4);
        assertTrue("A DomainResource must be loaded as a DomainResourceAccessorR4",
                cacheLoader.load(new Patient()) instanceof DomainResourceAccessorR4);
        assertTrue("A Resource must be loaded as a ResourceAccessorR4",
                cacheLoader.load(new Bundle()) instanceof ResourceAccessorR4);

        // --- components --------------------------------------------------------------
        assertTrue("A ConceptDefinitionComponent must be loaded as a ConceptDefinitionComponentAccessorR4",
                cacheLoader.load(new ConceptMap.ConceptDefinitionComponent())
                        instanceof ConceptDefinitionComponentAccessorR4);
        assertTrue("A ConceptPropertyComponent must be loaded as a ConceptPropertyComponentAccessorR4",
                cacheLoader.load(new ConceptMap.ConceptPropertyComponent())
                        instanceof ConceptPropertyComponentAccessorR4);
        assertTrue("A ConceptReferenceComponent must be loaded as a ConceptReferenceComponentAccessorR4",
                cacheLoader.load(new ConceptMap.ConceptReferenceComponent())
                        instanceof ConceptReferenceComponentAccessorR4);
        assertTrue("A ConceptSetComponent must be loaded as a ConceptSetComponentAccessorR4",
                cacheLoader.load(new ConceptMap.ConceptSetComponent())
                        instanceof ConceptSetComponentAccessorR4);
        assertTrue("A ConceptSetFilterComponent must be loaded as a ConceptSetFilterComponentAccessorR4",
                cacheLoader.load(new ConceptMap.ConceptSetFilterComponent())
                        instanceof ConceptSetFilterComponentAccessorR4);
        assertTrue("A StructureDefinition.DifferentialComponent must be loaded as a "
                        + "StructureDefinitionDifferentialComponentAccessorR4",
                cacheLoader.load(new StructureDefinition.DifferentialComponent())
                        instanceof StructureDefinitionDifferentialComponentAccessorR4);
        assertTrue("A StructureDefinition.SnapshotComponent must be loaded as a "
                        + "StructureDefinitionSnapshotComponentAccessorR4",
                cacheLoader.load(new StructureDefinition.SnapshotComponent())
                        instanceof StructureDefinitionSnapshotComponentAccessorR4);
        assertTrue("A ValueSet.ComposeComponent must be loaded as a ValueSetComposeComponentAccessorR4",
                cacheLoader.load(new ValueSet.ComposeComponent())
                        instanceof ValueSetComposeComponentAccessorR4);

        // --- backbone elements / element definitions ---------------------------------
        assertTrue("A BackboneElement must be loaded as a BackboneElementAccessorR4",
                cacheLoader.load(new BackboneElement()) instanceof BackboneElementAccessorR4);
        assertTrue("An ElementDefinition must be loaded as a ElementDefinitionAccessorR4",
                cacheLoader.load(new ElementDefinition()) instanceof ElementDefinitionAccessorR4);
        assertTrue("An ElementDefinition.BindingComponent must be loaded as a "
                        + "ElementDefinitionBindingComponentAccessorR4",
                cacheLoader.load(new ElementDefinition.BindingComponent())
                        instanceof ElementDefinitionBindingComponentAccessorR4);

        // --- data types --------------------------------------------------------------
        assertTrue("An Extension must be loaded as a ExtensionAccessorR4",
                cacheLoader.load(new Extension()) instanceof ExtensionAccessorR4);
        assertTrue("A CanonicalType must be loaded as a CanonicalTypeAccessorR4",
                cacheLoader.load(new CanonicalType()) instanceof CanonicalTypeAccessorR4);
        assertTrue("A UriType must be loaded as a UriTypeAccessorR4",
                cacheLoader.load(new UriType()) instanceof UriTypeAccessorR4);
        assertTrue("Any other primitive type must be loaded as a PrimitiveTypeAccessorR4",
                cacheLoader.load(new StringType()) instanceof PrimitiveTypeAccessorR4);

        // --- unsupported keys --------------------------------------------------------
        final Object unsupportedKey = new Object();
        try {
            cacheLoader.load(unsupportedKey);
            fail("Loading an unsupported key type must not succeed");
        } catch (final Exception expected) {
            // an unsupported object type must be rejected by the cache loader
            assertNotNull("The cache loader must signal the unsupported key type", expected);
        }
    }
}
