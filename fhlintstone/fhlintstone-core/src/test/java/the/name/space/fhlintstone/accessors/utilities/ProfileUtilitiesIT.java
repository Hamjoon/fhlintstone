package the.name.space.fhlintstone.accessors.utilities;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import ca.uhn.fhir.context.FhirVersionEnum;
import the.name.space.fhlintstone.accessors.AccessorProvider;
import the.name.space.fhlintstone.accessors.IAccessorProvider;
import the.name.space.fhlintstone.accessors.structuredefinition.IElementDefinitionAccessor;
import the.name.space.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import the.name.space.fhlintstone.packages.AmbiguousResourceURIException;
import the.name.space.fhlintstone.packages.IPackageRegistry;
import the.name.space.fhlintstone.packages.PackageFileException;
import the.name.space.fhlintstone.packages.PackageRegistry;
import the.name.space.fhlintstone.process.ContextProvider;
import the.name.space.fhlintstone.process.IContextProvider;
import the.name.space.fhlintstone.utilities.IResourceUtilities;
import the.name.space.fhlintstone.utilities.ResourceUtilities;

class ProfileUtilitiesIT {

	private IContextProvider contextProvider;
	private IAccessorProvider accessorProvider;
	private IPackageRegistry packageRegistry;
	private IResourceUtilities resourceUtilitites;

	@BeforeEach
	void setUp() throws Exception {
		this.contextProvider = new ContextProvider();
		this.contextProvider.setFhirVersion(FhirVersionEnum.R4);
		this.accessorProvider = new AccessorProvider(this.contextProvider);
		this.resourceUtilitites = new ResourceUtilities();
		this.packageRegistry = new PackageRegistry(this.contextProvider, this.accessorProvider,
				this.resourceUtilitites);
	}

	@AfterEach
	void tearDown() throws Exception {
	}

	@Test
	void test_GenerateSnapshot_WithSimpleExtensions()
			throws PackageFileException, AmbiguousResourceURIException, URISyntaxException {
		registerFile("hl7.fhir.r4.core-4.0.1.tgz");
		registerFile("test-data-pkg0010.tgz");
		final var baseStructure = getAccessor("http://hl7.org/fhir/StructureDefinition/Patient");
		final var derivedStructure = getAccessor("http://the.name.space/fhlintstone/test/pkg0010/test-patient");

		final var url = "http://the.name.space/fhlintstone/test/pkg0010";
		final var webUrl = "http://the.name.space/fhlintstone/test/pkg0010";
		final var profileName = "http://the.name.space/fhlintstone/test/pkg0010";

		final var profileUtilities = this.accessorProvider.provideProfileUtilities();
		profileUtilities.generateSnapshot(baseStructure, derivedStructure, url, webUrl, profileName);

		assertSnapshotContains(derivedStructure, "Patient");
		assertSnapshotContains(derivedStructure, "Patient.name");
		assertSnapshotContains(derivedStructure, "Patient.extension:stringExt");
		assertSnapshotContains(derivedStructure, "Patient.extension:dateExt");
		assertSnapshotContains(derivedStructure, "Patient.extension:integerExt");
		assertSnapshotContains(derivedStructure, "Patient.telecom");
		assertSnapshotContains(derivedStructure, "Patient.multipleBirth[x]");
		assertSnapshotContains(derivedStructure, "Patient.contact.relationship");
	}

	@Test
	void test_GenerateSnapshot_WithComplexExtensions()
			throws PackageFileException, AmbiguousResourceURIException, URISyntaxException {
		registerFile("hl7.fhir.r4.core-4.0.1.tgz");
		registerFile("test-data-pkg0011.tgz");
		final var baseStructure = getAccessor("http://hl7.org/fhir/StructureDefinition/Patient");
		final var derivedStructure = getAccessor("http://the.name.space/fhlintstone/test/pkg0011/test-patient");

		final var url = "http://the.name.space/fhlintstone/test/pkg0011";
		final var webUrl = "http://the.name.space/fhlintstone/test/pkg0011";
		final var profileName = "http://the.name.space/fhlintstone/test/pkg0011";

		final var profileUtilities = this.accessorProvider.provideProfileUtilities();
		profileUtilities.generateSnapshot(baseStructure, derivedStructure, url, webUrl, profileName);

		assertSnapshotContains(derivedStructure, "Patient");
		assertSnapshotContains(derivedStructure, "Patient.name");
		assertSnapshotContains(derivedStructure, "Patient.extension:singleExt");
		assertSnapshotContains(derivedStructure, "Patient.extension:multipleExt");
		assertSnapshotContains(derivedStructure, "Patient.telecom");
		assertSnapshotContains(derivedStructure, "Patient.multipleBirth[x]");
		assertSnapshotContains(derivedStructure, "Patient.contact.relationship");
	}

	@Test
	@Disabled("see https://github.com/hapifhir/hapi-fhir/issues/5826")
	void test_GenerateSnapshot_WithExtensionsOfStringType()
			throws PackageFileException, AmbiguousResourceURIException, URISyntaxException {
		registerFile("hl7.fhir.r4.core-4.0.1.tgz");
		registerFile("test-data-pkg0012.tgz");
		final var baseStructure = getAccessor("http://hl7.org/fhir/StructureDefinition/Address");
		final var derivedStructure = getAccessor("http://the.name.space/fhlintstone/test/pkg0012/test-address");

		final var url = "http://the.name.space/fhlintstone/test/pkg0011";
		final var webUrl = "http://the.name.space/fhlintstone/test/pkg0011";
		final var profileName = "http://the.name.space/fhlintstone/test/pkg0011";

		final var profileUtilities = this.accessorProvider.provideProfileUtilities();
		profileUtilities.generateSnapshot(baseStructure, derivedStructure, url, webUrl, profileName);

		assertSnapshotContains(derivedStructure, "Address");
		assertSnapshotContains(derivedStructure, "Address.type");
		assertSnapshotContains(derivedStructure, "Address.line.extension:stringExt");
		assertSnapshotContains(derivedStructure, "Address.line.extension:dateExt");
		assertSnapshotContains(derivedStructure, "Address.line.extension:integerExt");
		assertSnapshotContains(derivedStructure, "Address.line.extension:booleanExt");
		assertSnapshotContains(derivedStructure, "Address.period");
	}

	void registerFile(String fileName) throws PackageFileException {
		this.packageRegistry.register(new File(String.format("target/maven-shared-archive-resources/%s", fileName)));
	}

	private IStructureDefinitionAccessor getAccessor(String uri)
			throws AmbiguousResourceURIException, URISyntaxException {
		final var resource = this.packageRegistry.getUniqueResource(new URI(uri));
		return this.accessorProvider.provideStructureDefinitionAccessor(resource.get());
	}

	private void assertSnapshotContains(IStructureDefinitionAccessor accessor, String id) {
		final var snapshot = accessor.getSnapshot();
		assertTrue(snapshot.isPresent());
		final var elements = snapshot.get().getElement();
		final Optional<IElementDefinitionAccessor> element = elements
			.stream()
			.filter(e -> e.getId().orElseThrow().equals(id))
			.findFirst();
		if (element.isEmpty()) {
			fail(String.format("Element %s is missing from snapshot", id));
		}
		// TODO implement check of type
	}

}
