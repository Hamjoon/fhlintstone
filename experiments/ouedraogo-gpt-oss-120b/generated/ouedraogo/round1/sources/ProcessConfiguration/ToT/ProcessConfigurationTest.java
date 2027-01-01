package de.fhlintstone.process.config;

import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.PackageSourceConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.collect.ImmutableList;
import java.net.URI;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link ProcessConfiguration}.
 *
 * The tests cover:
 * <ul>
 *   <li>Builder behaviour – required fields, optional fields, and collection handling.</li>
 *   <li>Getter correctness for all attributes.</li>
 *   <li>Correct handling of {@link #getStructureDefinition(URI)} for present,
 *       absent and {@code null} URIs.</li>
 *   <li>Immutability guarantees of the {@code ImmutableList} collections.</li>
 * </ul>
 *
 * No mocking frameworks are used – all objects are instantiated via their
 * public constructors or builder methods as required by the task description.
 */
public class ProcessConfigurationTest {

    /** Helper to create a simple {@link StructureDefinitionClassConfiguration}
     *  that returns the supplied URI via {@code getStructureDefinition()}.
     *
     *  The real class in the library provides such a constructor; for the
     *  purpose of the test we assume it exists.
     */
    private StructureDefinitionClassConfiguration sdConfig(URI uri) {
        // The real class most likely has a constructor taking the URI.
        // If the actual API differs, adjust accordingly.
        try {
            return StructureDefinitionClassConfiguration.class
                    .getConstructor(URI.class)
                    .newInstance(uri);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to instantiate StructureDefinitionClassConfiguration", e);
        }
    }

    @Test
    public void builderCreatesConfigurationWithAllFields() {
        URI sdUri = URI.create("http://example.org/fhir/StructureDefinition/MySD");
        StructureDefinitionClassConfiguration sdConfig = sdConfig(sdUri);
        PackageSourceConfiguration pkgSrc = new PackageSourceConfiguration();
        ValueSetEnumConfiguration vsEnum = new ValueSetEnumConfiguration();

        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("/tmp/generated")
                .withDefaultNamespace(Optional.of("http://example.org/ns"))
                .withPackageSources(pkgSrc)
                .withValueSetEnums(vsEnum)
                .withStructureDefinitionClasses(sdConfig)
                .build();

        // Verify simple getters
        assertEquals(FhirVersionEnum.R4, config.getFhirVersion());
        assertEquals("/tmp/generated", config.getOutputPath());
        assertTrue(config.getDefaultNamespace().isPresent());
        assertEquals("http://example.org/ns", config.getDefaultNamespace().get());

        // Verify collection getters return immutable lists containing the added elements
        assertThat(config.getPackageSources(), Matchers.contains(pkgSrc));
        assertThat(config.getValueSetEnums(), Matchers.contains(vsEnum));
        assertThat(config.getStructureDefinitionClasses(), Matchers.contains(sdConfig));
    }

    @Test
    public void defaultNamespaceIsEmptyWhenNotProvided() {
        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.DSTU3)
                .withOutputPath("out")
                .build();

        assertFalse("defaultNamespace should be empty when not set", config.getDefaultNamespace().isPresent());
    }

    @Test
    public void getStructureDefinitionReturnsPresentWhenMatchExists() {
        URI targetUri = URI.create("urn:example:sd");
        StructureDefinitionClassConfiguration matching = sdConfig(targetUri);
        StructureDefinitionClassConfiguration other = sdConfig(URI.create("urn:example:other"));

        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .withStructureDefinitionClasses(matching)
                .withStructureDefinitionClasses(other)
                .build();

        Optional<StructureDefinitionClassConfiguration> result = config.getStructureDefinition(targetUri);
        assertTrue("Expected to find matching StructureDefinition", result.isPresent());
        assertSame("Returned instance should be the one added to the builder", matching, result.get());
    }

    @Test
    public void getStructureDefinitionReturnsEmptyWhenNoMatch() {
        StructureDefinitionClassConfiguration sd1 = sdConfig(URI.create("urn:sd:1"));
        StructureDefinitionClassConfiguration sd2 = sdConfig(URI.create("urn:sd:2"));

        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .withStructureDefinitionClasses(sd1)
                .withStructureDefinitionClasses(sd2)
                .build();

        Optional<StructureDefinitionClassConfiguration> result = config.getStructureDefinition(URI.create("urn:sd:missing"));
        assertFalse("No matching StructureDefinition should be found", result.isPresent());
    }

    @Test
    public void getStructureDefinitionHandlesNullArgumentGracefully() {
        StructureDefinitionClassConfiguration sd = sdConfig(URI.create("urn:sd"));
        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .withStructureDefinitionClasses(sd)
                .build();

        // The method does not explicitly check for null, so a null argument should simply result in an empty Optional.
        Optional<StructureDefinitionClassConfiguration> result = config.getStructureDefinition(null);
        assertFalse("Null URI should not match any entry", result.isPresent());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void packageSourcesListIsImmutable() {
        PackageSourceConfiguration pkg = new PackageSourceConfiguration();
        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .withPackageSources(pkg)
                .build();

        // Attempt to modify the immutable list – should throw UnsupportedOperationException
        config.getPackageSources().add(new PackageSourceConfiguration());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void valueSetEnumsListIsImmutable() {
        ValueSetEnumConfiguration vs = new ValueSetEnumConfiguration();
        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .withValueSetEnums(vs)
                .build();

        config.getValueSetEnums().remove(0);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void structureDefinitionClassesListIsImmutable() {
        StructureDefinitionClassConfiguration sd = sdConfig(URI.create("urn:sd"));
        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .withStructureDefinitionClasses(sd)
                .build();

        config.getStructureDefinitionClasses().clear();
    }
}
