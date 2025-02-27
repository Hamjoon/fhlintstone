package the.name.space.fhlintstone.cli.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import ca.uhn.fhir.context.FhirVersionEnum;

class GeneratorConfigurationTest {

	@ParameterizedTest
	@EnumSource(FhirVersionEnum.class)
	void test_FhirVersion_MustBeTransferred(FhirVersionEnum theVersion) {
		final var configIn = new GeneratorConfiguration();
		configIn.setFhirVersion(theVersion);
		final var configOut = configIn.toProcessorConfiguration();
		assertEquals(theVersion, configOut.getFhirVersion());
	}

	@Test
	void test_PackageSources_MustBeTransferred() {
		final var configIn = new GeneratorConfiguration();
		final var packageSourceIn = new PackageSource();
		packageSourceIn.setSourceFile("the-source-file.tgz");
		configIn.setPackageSources(List.of(packageSourceIn));
		final var configOut = configIn.toProcessorConfiguration();
		final var packageSourcesOut = configOut.getPackageSources();
		assertEquals(1, packageSourcesOut.size());
		final var packageSourceFileOut = packageSourcesOut.getFirst().getSourceFile();
		assertTrue(packageSourceFileOut.isPresent());
		assertEquals("the-source-file.tgz", packageSourceFileOut.get().getName());
	}

	// TODO add unit test for ValueSets
	// TODO add unit test for StructureDefinitions

	@Test
	void test_DefaultNamespace_MustBeTransferred() {
		final var configIn = new GeneratorConfiguration();
		configIn.setDefaultNamespace("foo.bar.baz");
		final var configOut = configIn.toProcessorConfiguration();
		final var defaultNamespaceOut = configOut.getDefaultNamespace();
		assertTrue(defaultNamespaceOut.isPresent());
		assertEquals("foo.bar.baz", defaultNamespaceOut.get());
	}

}
