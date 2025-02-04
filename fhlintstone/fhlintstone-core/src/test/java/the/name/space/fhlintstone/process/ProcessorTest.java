package the.name.space.fhlintstone.process;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

import com.google.common.collect.ImmutableList;

import ca.uhn.fhir.context.FhirVersionEnum;
import the.name.space.fhlintstone.generator.GeneratorException;
import the.name.space.fhlintstone.generator.valueset.IValueSetGenerator;
import the.name.space.fhlintstone.packages.IPackageRegistry;
import the.name.space.fhlintstone.packages.PackageFileException;

class ProcessorTest {

	@Mock
	IContextProvider contextProvider;

	@Mock
	IPackageRegistry packageRegistry;

	@Mock
	IValueSetGenerator valueSetGenerator;

	MockitoSession mockito;

	@BeforeEach
	public void setup() {
		this.mockito = Mockito.mockitoSession()
				.initMocks(this)
				.strictness(Strictness.STRICT_STUBS)
				.startMocking();
	}

	@AfterEach
	public void tearDown() {
		this.mockito.finishMocking();
	}

	@Test
	void test_Execute_MustTransferFhirVersion() throws ProcessException {
		when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());
		final var packageFile = new File("target/maven-shared-archive-resources/test-data-pkg0001.tgz");
		final var packageSource = PackageSourceConfiguration.builder().withSourceFile(packageFile).build();

		final var configuration = ProcessConfiguration.builder()
				.withFhirVersion(FhirVersionEnum.R4)
				.withPackageSources(List.of(packageSource))
				.build();

		final var processor = new Processor(this.contextProvider, this.packageRegistry, this.valueSetGenerator);
		processor.execute(configuration);
		verify(this.contextProvider).setFhirVersion(FhirVersionEnum.R4);
	}

	@Test
	void test_Execute_WithoutPackages_MustThrowException() {
		final var configuration = ProcessConfiguration.builder()
				.withFhirVersion(FhirVersionEnum.R4)
				.build();

		final var processor = new Processor(this.contextProvider, this.packageRegistry, this.valueSetGenerator);
		assertThrows(ProcessException.class, () -> {
			processor.execute(configuration);
		});
	}

	@Test
	@Disabled("Exceptions changed to warnings for the time being")
	// TODO re-work this test to check for warnings or find a way to configure ignored dependencies
	void test_Execute_WithMissingDependencies_MustThrowException() {
		when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of("foo.bar"));

		final var packageFile = new File("target/maven-shared-archive-resources/test-data-pkg0001.tgz");
		final var packageSource = PackageSourceConfiguration.builder().withSourceFile(packageFile).build();

		final var configuration = ProcessConfiguration.builder()
				.withFhirVersion(FhirVersionEnum.R4)
				.withPackageSources(List.of(packageSource))
				.build();

		final var processor = new Processor(this.contextProvider, this.packageRegistry, this.valueSetGenerator);
		assertThrows(ProcessException.class, () -> {
			processor.execute(configuration);
		});
	}

	@Test
	void test_Execute_MustTransferPackageSource() throws ProcessException, PackageFileException {
		when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());

		final var packageFile = new File("target/maven-shared-archive-resources/test-data-pkg0001.tgz");
		final var packageSource = PackageSourceConfiguration.builder().withSourceFile(packageFile).build();

		final var configuration = ProcessConfiguration.builder()
				.withFhirVersion(FhirVersionEnum.R4)
				.withPackageSources(List.of(packageSource))
				.build();

		final var processor = new Processor(this.contextProvider, this.packageRegistry, this.valueSetGenerator);
		processor.execute(configuration);
		verify(this.packageRegistry).register(packageFile);
	}

	@Test
	void test_Execute_MustCallValueSetGenerator() throws URISyntaxException, ProcessException, GeneratorException {
		when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());
		final var packageFile = new File("target/maven-shared-archive-resources/test-data-pkg0001.tgz");
		final var packageSource = PackageSourceConfiguration.builder().withSourceFile(packageFile).build();

		final var valueSetEnumConfig = ValueSetEnumConfiguration.builder()
				.withValueSet(new URI("http://the.name.space/fhlintstone/test/pkg0003/letters"))
				.withEnumName("Dummy")
				.build();

		final var configuration = ProcessConfiguration.builder()
				.withFhirVersion(FhirVersionEnum.R4)
				.withPackageSources(List.of(packageSource))
				.withValueSetEnums(List.of(valueSetEnumConfig))
				.build();

		final var processor = new Processor(this.contextProvider, this.packageRegistry, this.valueSetGenerator);
		processor.execute(configuration);
		verify(this.valueSetGenerator).generate(configuration, valueSetEnumConfig);
	}

}
