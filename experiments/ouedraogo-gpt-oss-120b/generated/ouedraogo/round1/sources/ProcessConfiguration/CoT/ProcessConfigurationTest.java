package de.fhlintstone.process.config;

import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.PackageSourceConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import org.junit.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ProcessConfigurationTest {

    // -------------------------------------------------------------------------
    //  Public methods extracted from ProcessConfiguration
    // -------------------------------------------------------------------------
    // 1. FhirVersionEnum getFhirVersion()
    // 2. String getOutputPath()
    // 3. Optional<String> getDefaultNamespace()
    // 4. ImmutableList<PackageSourceConfiguration> getPackageSources()
    // 5. ImmutableList<ValueSetEnumConfiguration> getValueSetEnums()
    // 6. ImmutableList<StructureDefinitionClassConfiguration> getStructureDefinitionClasses()
    // 7. Optional<StructureDefinitionClassConfiguration> getStructureDefinition(URI structureDefinitionURI)

    // -------------------------------------------------------------------------
    //  Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testBuilderAndGetters_basicFields() {
        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.DSTU3)
                .withOutputPath("/tmp/generated")
                .withDefaultNamespace(Optional.of("http://example.org/default"))
                .withPackageSources(new PackageSourceConfiguration())
                .withValueSetEnums(new ValueSetEnumConfiguration())
                .withStructureDefinitionClasses(new StructureDefinitionClassConfiguration())
                .build();

        assertEquals(FhirVersionEnum.DSTU3, config.getFhirVersion());
        assertEquals("/tmp/generated", config.getOutputPath());
        assertTrue(config.getDefaultNamespace().isPresent());
        assertEquals("http://example.org/default", config.getDefaultNamespace().get());

        // Immutable lists should contain exactly one element each
        assertThat(config.getPackageSources(), hasSize(1));
        assertThat(config.getValueSetEnums(), hasSize(1));
        assertThat(config.getStructureDefinitionClasses(), hasSize(1));
    }

    @Test
    public void testDefaultNamespace_absentWhenNotSet() {
        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .build(); // no defaultNamespace supplied

        assertNotNull(config.getDefaultNamespace());
        assertFalse(config.getDefaultNamespace().isPresent());
    }

    @Test
    public void testImmutableLists_cannotBeModified() {
        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4B)
                .withOutputPath("out")
                .withPackageSources(new PackageSourceConfiguration())
                .withValueSetEnums(new ValueSetEnumConfiguration())
                .withStructureDefinitionClasses(new StructureDefinitionClassConfiguration())
                .build();

        // The returned lists are Guava ImmutableList – attempts to modify must fail
        assertThrows(UnsupportedOperationException.class, () -> config.getPackageSources().add(new PackageSourceConfiguration()));
        assertThrows(UnsupportedOperationException.class, () -> config.getValueSetEnums().remove(0));
        assertThrows(UnsupportedOperationException.class, () -> config.getStructureDefinitionClasses().clear());
    }

    // -------------------------------------------------------------------------
    //  Edge‑case & exception handling tests for getStructureDefinition(...)
    // -------------------------------------------------------------------------

    @Test
    public void testGetStructureDefinition_found() throws Exception {
        URI uriA = new URI("http://example.org/StructureA");
        URI uriB = new URI("http://example.org/StructureB");

        // Assume StructureDefinitionClassConfiguration has a constructor that accepts the URI.
        StructureDefinitionClassConfiguration cfgA = new StructureDefinitionClassConfiguration(uriA);
        StructureDefinitionClassConfiguration cfgB = new StructureDefinitionClassConfiguration(uriB);

        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .withStructureDefinitionClasses(cfgA, cfgB)
                .build();

        Optional<StructureDefinitionClassConfiguration> result = config.getStructureDefinition(uriA);
        assertTrue(result.isPresent());
        assertSame(cfgA, result.get());
    }

    @Test
    public void testGetStructureDefinition_notFound() throws Exception {
        URI known = new URI("http://example.org/Known");
        URI unknown = new URI("http://example.org/Unknown");

        StructureDefinitionClassConfiguration knownCfg = new StructureDefinitionClassConfiguration(known);

        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .withStructureDefinitionClasses(knownCfg)
                .build();

        Optional<StructureDefinitionClassConfiguration> result = config.getStructureDefinition(unknown);
        assertFalse(result.isPresent());
    }

    @Test(expected = NullPointerException.class)
    public void testGetStructureDefinition_nullArgument() {
        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R5)
                .withOutputPath("out")
                .build();

        // Passing null should trigger a NPE inside the stream filter
        config.getStructureDefinition(null);
    }

    @Test
    public void testGetStructureDefinition_duplicateUris_returnsAnyOne() throws Exception {
        URI dupUri = new URI("http://example.org/Duplicate");

        StructureDefinitionClassConfiguration first = new StructureDefinitionClassConfiguration(dupUri);
        StructureDefinitionClassConfiguration second = new StructureDefinitionClassConfiguration(dupUri);

        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .withStructureDefinitionClasses(first, second)
                .build();

        Optional<StructureDefinitionClassConfiguration> result = config.getStructureDefinition(dupUri);
        assertTrue(result.isPresent());
        // The result must be either the first or the second instance
        assertThat(result.get(), anyOf(is(first), is(second)));
    }
}
