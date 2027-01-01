package de.fhlintstone.process.config;

import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.PackageSourceConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.collect.ImmutableList;
import java.net.URI;
import java.util.Optional;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link ProcessConfiguration}.
 *
 * The tests verify:
 * <ul>
 *   <li>Builder creation with all fields supplied.</li>
 *   <li>Default handling of the {@code defaultNamespace} optional.</li>
 *   <li>Correct population of the singular list fields.</li>
 *   <li>The behaviour of {@link ProcessConfiguration#getStructureDefinition(URI)} for
 *       matching, non‑matching and empty cases.</li>
 * </ul>
 */
public class ProcessConfigurationTest {

    /**
     * Helper that creates a {@link StructureDefinitionClassConfiguration} instance
     * and injects the supplied {@link URI} via reflection.
     *
     * The real {@code StructureDefinitionClassConfiguration} class (outside the
     * scope of this kata) contains a {@code getStructureDefinition()} method that
     * returns the URI stored in a private field.  Because the test environment does
     * not expose a public setter, reflection is used to initialise the field.
     */
    private static StructureDefinitionClassConfiguration createStructureDefConfig(URI uri) throws Exception {
        StructureDefinitionClassConfiguration cfg = new StructureDefinitionClassConfiguration();

        // Try to locate a field of type java.net.URI – the real class stores the
        // URI in a private field (commonly named "structureDefinition").
        Field targetField = null;
        for (Field f : StructureDefinitionClassConfiguration.class.getDeclaredFields()) {
            if (f.getType().equals(URI.class)) {
                targetField = f;
                break;
            }
        }
        if (targetField == null) {
            // If the field cannot be found, fail fast – the test cannot continue.
            throw new IllegalStateException("Unable to locate URI field in StructureDefinitionClassConfiguration");
        }

        targetField.setAccessible(true);
        targetField.set(cfg, uri);
        return cfg;
    }

    @Test
    public void testBuilderCreatesConfigurationWithAllFields() {
        // Arrange expected values
        FhirVersionEnum expectedVersion = FhirVersionEnum.R4;
        String expectedOutputPath = "/tmp/generated";
        Optional<String> expectedNamespace = Optional.of("http://example.org/ns");

        PackageSourceConfiguration pkgSrc = new PackageSourceConfiguration();
        ValueSetEnumConfiguration vsEnum = new ValueSetEnumConfiguration();

        // The StructureDefinitionClassConfiguration does not expose a public API to set
        // its URI, but for the purpose of this test we only need to verify that the
        // builder stores the instance; the actual URI handling is covered in a dedicated test.
        StructureDefinitionClassConfiguration sdClass = new StructureDefinitionClassConfiguration();

        // Act – build the configuration using the Lombok builder
        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(expectedVersion)
                .withOutputPath(expectedOutputPath)
                .withDefaultNamespace(expectedNamespace)
                .withPackageSource(pkgSrc)
                .withValueSetEnum(vsEnum)
                .withStructureDefinitionClass(sdClass)
                .build();

        // Assert – all getters return the values supplied to the builder
        assertEquals(expectedVersion, config.getFhirVersion());
        assertEquals(expectedOutputPath, config.getOutputPath());
        assertEquals(expectedNamespace, config.getDefaultNamespace());

        // The singular collection getters return ImmutableList instances containing the
        // elements we added via the builder.
        ImmutableList<PackageSourceConfiguration> pkgList = config.getPackageSources();
        assertThat(pkgList, Matchers.contains(pkgSrc));

        ImmutableList<ValueSetEnumConfiguration> vsList = config.getValueSetEnums();
        assertThat(vsList, Matchers.contains(vsEnum));

        ImmutableList<StructureDefinitionClassConfiguration> sdList = config.getStructureDefinitionClasses();
        assertThat(sdList, Matchers.contains(sdClass));
    }

    @Test
    public void testDefaultNamespaceIsEmptyWhenNotSet() {
        // Build a configuration without calling withDefaultNamespace()
        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.DSTU3)
                .withOutputPath("out")
                .build();

        // The defaultNamespace field should be Optional.empty()
        assertTrue("defaultNamespace should be empty", config.getDefaultNamespace().isEmpty());
    }

    @Test
    public void testGetStructureDefinitionFoundAndNotFound() throws Exception {
        // Prepare two distinct URIs
        URI matchingUri = new URI("http://example.org/StructureDefinition/Patient");
        URI nonMatchingUri = new URI("http://example.org/StructureDefinition/Observation");

        // Create a StructureDefinitionClassConfiguration that holds the matching URI
        StructureDefinitionClassConfiguration matchingConfig = createStructureDefConfig(matchingUri);

        // Build a ProcessConfiguration that contains the matching configuration
        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .withStructureDefinitionClass(matchingConfig)
                .build();

        // 1. Positive case – the URI is present
        Optional<StructureDefinitionClassConfiguration> found = config.getStructureDefinition(matchingUri);
        assertTrue("Expected to find a StructureDefinitionClassConfiguration for the matching URI", found.isPresent());
        assertSame("Returned instance should be the one added to the builder", matchingConfig, found.get());

        // 2. Negative case – a different URI is not present
        Optional<StructureDefinitionClassConfiguration> notFound = config.getStructureDefinition(nonMatchingUri);
        assertFalse("Did not expect to find a configuration for a non‑matching URI", notFound.isPresent());
    }

    @Test
    public void testGetStructureDefinitionWhenNoStructureDefinitionsPresent() throws Exception {
        // Build a configuration with an empty list of StructureDefinitionClassConfiguration
        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .build();

        URI anyUri = new URI("http://example.org/StructureDefinition/Any");
        Optional<StructureDefinitionClassConfiguration> result = config.getStructureDefinition(anyUri);
        assertFalse("Expected empty result when no structure definitions have been configured", result.isPresent());
    }
}
