package de.fhlintstone.process.config;

import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.PackageSourceConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import com.google.common.collect.ImmutableList;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ProcessConfigurationTest {

    /**
     * Verify that the builder correctly sets all supplied values and that the generated getters
     * return the same values.
     */
    @Test
    public void testBuilderCreatesConfigurationWithProvidedValues() {
        // arrange
        FhirVersionEnum version = FhirVersionEnum.R4;
        String outputPath = "/tmp/generated";
        Optional<String> namespace = Optional.of("http://example.org/ns");

        PackageSourceConfiguration pkg1 = new PackageSourceConfiguration();
        PackageSourceConfiguration pkg2 = new PackageSourceConfiguration();

        ValueSetEnumConfiguration vs1 = new ValueSetEnumConfiguration();

        StructureDefinitionClassConfiguration sd1 = Mockito.mock(StructureDefinitionClassConfiguration.class);
        StructureDefinitionClassConfiguration sd2 = Mockito.mock(StructureDefinitionClassConfiguration.class);

        // act
        ProcessConfiguration cfg = ProcessConfiguration.builder()
                .withFhirVersion(version)
                .withOutputPath(outputPath)
                .withDefaultNamespace(namespace)
                .addPackageSource(pkg1)
                .addPackageSource(pkg2)
                .addValueSetEnum(vs1)
                .addStructureDefinitionClass(sd1)
                .addStructureDefinitionClass(sd2)
                .build();

        // assert
        assertEquals(version, cfg.getFhirVersion());
        assertEquals(outputPath, cfg.getOutputPath());
        assertThat(cfg.getDefaultNamespace(), is(namespace));

        assertThat(cfg.getPackageSources(), containsInAnyOrder(pkg1, pkg2));
        assertThat(cfg.getValueSetEnums(), contains(vs1));
        assertThat(cfg.getStructureDefinitionClasses(), containsInAnyOrder(sd1, sd2));
    }

    /**
     * When the builder is used without explicitly setting the default namespace,
     * the getter must return Optional.empty().
     */
    @Test
    public void testDefaultNamespaceIsEmptyWhenNotSet() {
        ProcessConfiguration cfg = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .build();

        assertNotNull(cfg.getDefaultNamespace());
        assertFalse(cfg.getDefaultNamespace().isPresent());
    }

    /**
     * The {@code getStructureDefinition} method should return an {@link Optional}
     * containing the matching configuration when the URI exists in the list.
     */
    @Test
    public void testGetStructureDefinitionReturnsPresentWhenMatch() throws Exception {
        // arrange
        URI targetUri = new URI("http://example.org/StructureDefinition/Foo");
        StructureDefinitionClassConfiguration matching = Mockito.mock(StructureDefinitionClassConfiguration.class);
        Mockito.when(matching.getStructureDefinition()).thenReturn(targetUri);

        StructureDefinitionClassConfiguration other = Mockito.mock(StructureDefinitionClassConfiguration.class);
        Mockito.when(other.getStructureDefinition()).thenReturn(new URI("http://example.org/StructureDefinition/Bar"));

        ProcessConfiguration cfg = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .addStructureDefinitionClass(matching)
                .addStructureDefinitionClass(other)
                .build();

        // act
        Optional<StructureDefinitionClassConfiguration> result = cfg.getStructureDefinition(targetUri);

        // assert
        assertTrue(result.isPresent());
        assertSame(matching, result.get());
    }

    /**
     * When the supplied URI does not match any configured {@link StructureDefinitionClassConfiguration},
     * the method must return {@link Optional#empty()}.
     */
    @Test
    public void testGetStructureDefinitionReturnsEmptyWhenNoMatch() throws Exception {
        // arrange
        URI nonExisting = new URI("http://example.org/StructureDefinition/NotThere");
        StructureDefinitionClassConfiguration cfg1 = Mockito.mock(StructureDefinitionClassConfiguration.class);
        Mockito.when(cfg1.getStructureDefinition()).thenReturn(new URI("http://example.org/StructureDefinition/Alpha"));

        ProcessConfiguration cfg = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .addStructureDefinitionClass(cfg1)
                .build();

        // act
        Optional<StructureDefinitionClassConfiguration> result = cfg.getStructureDefinition(nonExisting);

        // assert
        assertFalse(result.isPresent());
    }

    /**
     * Passing {@code null} as the URI argument should safely return {@link Optional#empty()}
     * (the implementation never dereferences the argument).
     */
    @Test
    public void testGetStructureDefinitionWithNullArgumentReturnsEmpty() {
        // arrange
        StructureDefinitionClassConfiguration any = Mockito.mock(StructureDefinitionClassConfiguration.class);
        ProcessConfiguration cfg = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .addStructureDefinitionClass(any)
                .build();

        // act
        Optional<StructureDefinitionClassConfiguration> result = cfg.getStructureDefinition(null);

        // assert
        assertFalse(result.isPresent());
    }

    /**
     * The collections returned by the getters are immutable. Attempting to modify them
     * must throw {@link UnsupportedOperationException}.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testImmutablePackageSourcesListIsUnmodifiable() {
        ProcessConfiguration cfg = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .addPackageSource(new PackageSourceConfiguration())
                .build();

        cfg.getPackageSources().add(new PackageSourceConfiguration()); // should fail
    }

    /**
     * The {@code @Singular} builder methods correctly accumulate multiple entries.
     */
    @Test
    public void testBuilderSingularAddMethodsAccumulateElements() {
        PackageSourceConfiguration pkgA = new PackageSourceConfiguration();
        PackageSourceConfiguration pkgB = new PackageSourceConfiguration();

        ValueSetEnumConfiguration vsA = new ValueSetEnumConfiguration();
        ValueSetEnumConfiguration vsB = new ValueSetEnumConfiguration();

        StructureDefinitionClassConfiguration sdA = Mockito.mock(StructureDefinitionClassConfiguration.class);
        StructureDefinitionClassConfiguration sdB = Mockito.mock(StructureDefinitionClassConfiguration.class);

        ProcessConfiguration cfg = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .addPackageSource(pkgA)
                .addPackageSource(pkgB)
                .addValueSetEnum(vsA)
                .addValueSetEnum(vsB)
                .addStructureDefinitionClass(sdA)
                .addStructureDefinitionClass(sdB)
                .build();

        assertThat(cfg.getPackageSources(), containsInAnyOrder(pkgA, pkgB));
        assertThat(cfg.getValueSetEnums(), containsInAnyOrder(vsA, vsB));
        assertThat(cfg.getStructureDefinitionClasses(), containsInAnyOrder(sdA, sdB));
    }
}
