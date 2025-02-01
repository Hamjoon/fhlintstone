package the.name.space.fhlintstone.packages;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PackageRegistryTest {

	@ParameterizedTest
	@CsvSource({
		"test-data-pkg0001.tgz, the.name.space.fhlintstone.test.pkg0001, 0.1.0, http://the.name.space/fhlintstone/test/pkg0001",
		"test-data-pkg0002.tgz, the.name.space.fhlintstone.test.pkg0002, 0.1.0, http://the.name.space/fhlintstone/test/pkg0002",
		"test-data-pkg0003.tgz, the.name.space.fhlintstone.test.pkg0003, 0.1.0, http://the.name.space/fhlintstone/test/pkg0003",
		"test-data-pkg0004.tgz, the.name.space.fhlintstone.test.pkg0004, 0.1.0, #"
	})
	void test_Register_MustAcceptValidFile(String fileName, String packageName, String packageVersion, String canonicalURL) throws Exception {
		final var packageFile = new File(String.format("target/maven-shared-archive-resources/%s", fileName));
		final var registry = new PackageRegistry();
		final var fhirPackage = registry.register(packageFile);
		assertEquals(packageFile, fhirPackage.getSourceFile());
		assertEquals(packageName, fhirPackage.getName());
		assertEquals(packageVersion, fhirPackage.getVersion());
		final var fhirCanonicalURL = fhirPackage.getCanonicalURL();
		if (canonicalURL.equals("#")) {
			assertTrue(fhirCanonicalURL.isEmpty());
		} else {
			assertEquals(canonicalURL, fhirCanonicalURL.orElseThrow().toString());
		}
	}

	@ParameterizedTest
	@CsvSource({
		"test-data-pkg0001.tgz, hl7.fhir.r4.core, 4.0.1",
		"test-data-pkg0002.tgz, hl7.fhir.r4.core, 4.0.1",
		"test-data-pkg0002.tgz, the.name.space.fhlintstone.test.pkg0001, 0.1.0",
		"test-data-pkg0003.tgz, hl7.fhir.r4.core, 4.0.1",
	})
	void test_Register_MustTransferDependencies(String fileName, String dependency, String version) throws Exception {
		final var packageFile = new File(String.format("target/maven-shared-archive-resources/%s", fileName));
		final var registry = new PackageRegistry();
		final var fhirPackage = registry.register(packageFile);
		final var dependencies = fhirPackage.getDependencies();
		assertTrue(dependencies.containsKey(dependency));
		assertEquals(version, dependencies.get(dependency));
	}

	@Test
	void test_Register_MustFailOnInvalidFile() {
		final var invalidPackageFile = new File("target/test-classes/not_a_package_file.tgz");
		assertTrue(invalidPackageFile.exists());
		final var registry = new PackageRegistry();
		assertThrows(PackageFileException.class, () -> {
			registry.register(invalidPackageFile);
		});
	}

	@Test
	void test_Register_MustFailOnNonexistentFile() {
		final var invalidPackageFile = new File("target/maven-shared-archive-resources/THIS_FILE_DOES_NOT_EXIST");
		assertFalse(invalidPackageFile.exists());
		final var registry = new PackageRegistry();
		assertThrows(PackageFileException.class, () -> {
			registry.register(invalidPackageFile);
		});
	}

	@Test
	void test_Register_MustFailOnDirectory() {
		final var invalidPackageFile = new File("target/maven-shared-archive-resources");
		assertTrue(invalidPackageFile.isDirectory());
		final var registry = new PackageRegistry();
		assertThrows(PackageFileException.class, () -> {
			registry.register(invalidPackageFile);
		});
	}

}
