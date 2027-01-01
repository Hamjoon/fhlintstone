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
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Comprehensive unit tests for {@link ProcessConfiguration}.
 */
public class ProcessConfigurationTest {

    @Test
    public void testBuilderAndGetters_AllFieldsSet() throws Exception {
        // Arrange – create objects for the singular collections
        PackageSourceConfiguration pkg1 = new PackageSourceConfiguration();
        PackageSourceConfiguration pkg2 = new PackageSourceConfiguration();

        ValueSetEnumConfiguration vs1 = new ValueSetEnumConfiguration();

        StructureDefinitionClassConfiguration sd1 = Mockito.mock(StructureDefinitionClassConfiguration.class);
        StructureDefinitionClassConfiguration sd2 = Mockito.mock(StructureDefinitionClassConfiguration.class);
        URI sdUri1 = new URI("http://example.org/StructureDefinition/One");
        URI sdUri2 = new URI("http://example.org/StructureDefinition/Two");
        Mockito.when(sd1.getStructureDefinition()).thenReturn(sdUri1);
        Mockito.when(sd2.getStructureDefinition()).thenReturn(sdUri2);

        // Act – build the configuration
        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.DSTU3)
                .withOutputPath("target/generated")
                .withDefaultNamespace(Optional.of("http://example.org/default"))
                .withPackageSource(pkg1)
                .withPackageSource(pkg2)
                .withValueSetEnum(vs1)
                .withStructureDefinitionClass(sd1)
                .withStructureDefinitionClass(sd2)
                .build();

        // Assert – getters return the values supplied to the builder
        assertEquals(FhirVersionEnum.DSTU3, config.getFhirVersion());
        assertEquals("target/generated", config.getOutputPath());
        assertTrue(config.getDefaultNamespace().isPresent());
        assertEquals("http://example.org/default", config.getDefaultNamespace().get());

        ImmutableList<PackageSourceConfiguration> pkgList = config.getPackageSources();
        assertThat(pkgList, containsInAnyOrder(pkg1, pkg2));

        ImmutableList<ValueSetEnumConfiguration> vsList = config.getValueSetEnums();
        assertThat(vsList, contains(vs1));

        ImmutableList<StructureDefinitionClassConfiguration> sdList = config.getStructureDefinitionClasses();
        assertThat(sdList, containsInAnyOrder(sd1, sd2));
    }

    @Test
    public void testDefaultNamespace_NotSet_UsesEmptyOptional() {
        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .build();

        Optional<String> ns = config.getDefaultNamespace();
        assertNotNull(ns);
        assertFalse(ns.isPresent());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPackageSourcesList_IsImmutable() {
        PackageSourceConfiguration pkg = new PackageSourceConfiguration();

        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4B)
                .withOutputPath("out")
                .withPackageSource(pkg)
                .build();

        // Attempt to mutate the returned ImmutableList – should throw
        config.getPackageSources().add(new PackageSourceConfiguration());
    }

    @Test
    public void testGetStructureDefinition_Found() throws Exception {
        URI targetUri = new URI("http://example.org/StructureDefinition/Target");
        StructureDefinitionClassConfiguration matching = Mockito.mock(StructureDefinitionClassConfiguration.class);
        Mockito.when(matching.getStructureDefinition()).thenReturn(targetUri);

        StructureDefinitionClassConfiguration other = Mockito.mock(StructureDefinitionClassConfiguration.class);
        Mockito.when(other.getStructureDefinition()).thenReturn(new URI("http://example.org/StructureDefinition/Other"));

        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R5)
                .withOutputPath("out")
                .withStructureDefinitionClass(matching)
                .withStructureDefinitionClass(other)
                .build();

        Optional<StructureDefinitionClassConfiguration> result = config.getStructureDefinition(targetUri);
        assertTrue(result.isPresent());
        assertSame(matching, result.get());
    }

    @Test
    public void testGetStructureDefinition_NotFound() throws Exception {
        URI existingUri = new URI("http://example.org/StructureDefinition/Existing");
        StructureDefinitionClassConfiguration existing = Mockito.mock(StructureDefinitionClassConfiguration.class);
        Mockito.when(existing.getStructureDefinition()).thenReturn(existingUri);

        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R5)
                .withOutputPath("out")
                .withStructureDefinitionClass(existing)
                .build();

        URI missingUri = new URI("http://example.org/StructureDefinition/Missing");
        Optional<StructureDefinitionClassConfiguration> result = config.getStructureDefinition(missingUri);
        assertFalse(result.isPresent());
    }

    @Test(expected = NullPointerException.class)
    public void testGetStructureDefinition_NullArgument() {
        ProcessConfiguration config = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .build();

        // This should throw NPE because the method does not guard against null
        config.getStructureDefinition(null);
    }
}
