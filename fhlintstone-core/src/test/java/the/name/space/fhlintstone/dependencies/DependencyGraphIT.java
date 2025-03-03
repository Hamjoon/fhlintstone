package the.name.space.fhlintstone.dependencies;

/*-
 * #%L
 * Fhlintstone FHIR implementation generator
 * %%
 * Copyright (C) 2025 Fhlintstone authors and contributors
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *      http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * #L%
 */

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.net.URI;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.google.common.collect.ImmutableList;

import ca.uhn.fhir.context.FhirVersionEnum;
import the.name.space.fhlintstone.accessors.AccessorProvider;
import the.name.space.fhlintstone.accessors.IAccessorProvider;
import the.name.space.fhlintstone.packages.IPackageRegistry;
import the.name.space.fhlintstone.packages.PackageRegistry;
import the.name.space.fhlintstone.process.ContextProvider;
import the.name.space.fhlintstone.process.IContextProvider;
import the.name.space.fhlintstone.utilities.IResourceUtilities;
import the.name.space.fhlintstone.utilities.ResourceUtilities;

class DependencyGraphIT {

	private IContextProvider contextProvider;
	private IResourceUtilities resourceUtilities;
	private IPackageRegistry packageRegistry;
	private IAccessorProvider accessorProvider;
	private IDependencyGraphBuilder dependencyGraphBuilder;

	@BeforeEach
	void setUp() {
		this.contextProvider = new ContextProvider();
		this.contextProvider.setFhirVersion(FhirVersionEnum.R4);
		this.resourceUtilities = new ResourceUtilities();
		this.accessorProvider = new AccessorProvider(this.contextProvider);
		this.packageRegistry = new PackageRegistry(this.contextProvider, this.accessorProvider, this.resourceUtilities);
		this.dependencyGraphBuilder = new DependencyGraphBuilder(this.packageRegistry, this.accessorProvider,
				this.resourceUtilities);
	}

	@Test
	void test_BuildDependencyGraph_ForSimpleExtensions_CheckCount() throws Exception {
		this.packageRegistry.register(new File("target/maven-shared-archive-resources/hl7.fhir.r4.core-4.0.1.tgz"));
		this.packageRegistry.register(new File("target/maven-shared-archive-resources/test-data-pkg0010.tgz"));
		final var resource = this.packageRegistry
			.getUniqueResource(new URI("http://the.name.space/fhlintstone/test/pkg0010/test-patient"));
		this.dependencyGraphBuilder.addResource(resource.orElseThrow());
		final var dependencyGraph = this.dependencyGraphBuilder.build();

		assertEquals(32, dependencyGraph.getNodes().size());
		assertEquals(40, dependencyGraph.getDependencies().size());
	}

	@ParameterizedTest
	@CsvSource({
			"http://hl7.org/fhir/StructureDefinition/Patient, org.hl7.fhir.r4.model.Patient",
			"http://hl7.org/fhir/StructureDefinition/Extension, org.hl7.fhir.r4.model.Extension",
			"http://the.name.space/fhlintstone/test/pkg0010/test-extension-boolean, -",
			"http://the.name.space/fhlintstone/test/pkg0010/test-extension-string, -",
			"http://the.name.space/fhlintstone/test/pkg0010/test-extension-integer, -",
			"http://the.name.space/fhlintstone/test/pkg0010/test-extension-date, -",
			"http://the.name.space/fhlintstone/test/pkg0010/test-patient, -" })
	void test_BuildDependencyGraph_ForSimpleExtensions_CheckNodes(String resourceURI, String frameworkClass)
			throws Exception {
		this.packageRegistry.register(new File("target/maven-shared-archive-resources/hl7.fhir.r4.core-4.0.1.tgz"));
		this.packageRegistry.register(new File("target/maven-shared-archive-resources/test-data-pkg0010.tgz"));
		final var resource = this.packageRegistry
			.getUniqueResource(new URI("http://the.name.space/fhlintstone/test/pkg0010/test-patient"));
		this.dependencyGraphBuilder.addResource(resource.orElseThrow());
		final var dependencyGraph = this.dependencyGraphBuilder.build();

		final ImmutableList<IDependencyNode> dependencyNodes = dependencyGraph.getNodes();
		final var node = dependencyNodes.stream().filter(n -> n.getResourceURI().toString().equals(resourceURI)).findAny();
		assertTrue(node.isPresent());
		if (frameworkClass.equals("-")) {
			assertTrue(node.get().getFrameworkType().isEmpty());
		} else {
			assertEquals(frameworkClass, node.get().getFrameworkType().get().toString());
		}
	}

	@Test
	void test_BuildDependencyGraph_ForComplexExtensions_CheckCount() throws Exception {
		this.packageRegistry.register(new File("target/maven-shared-archive-resources/hl7.fhir.r4.core-4.0.1.tgz"));
		this.packageRegistry.register(new File("target/maven-shared-archive-resources/test-data-pkg0011.tgz"));
		final var resource = this.packageRegistry
			.getUniqueResource(new URI("http://the.name.space/fhlintstone/test/pkg0011/test-patient"));
		this.dependencyGraphBuilder.addResource(resource.orElseThrow());
		final var dependencyGraph = this.dependencyGraphBuilder.build();

		assertEquals(52, dependencyGraph.getNodes().size());
		assertEquals(96, dependencyGraph.getDependencies().size());
	}

	@ParameterizedTest
	@CsvSource({
			"http://hl7.org/fhir/StructureDefinition/Patient, org.hl7.fhir.r4.model.Patient",
			"http://hl7.org/fhir/StructureDefinition/Extension, org.hl7.fhir.r4.model.Extension",
			"http://hl7.org/fhir/StructureDefinition/Period, org.hl7.fhir.r4.model.Period",
			"http://hl7.org/fhir/StructureDefinition/CodeableConcept, org.hl7.fhir.r4.model.CodeableConcept",
			"http://hl7.org/fhir/StructureDefinition/Coding, org.hl7.fhir.r4.model.Coding",
			"http://hl7.org/fhir/StructureDefinition/Quantity, org.hl7.fhir.r4.model.Quantity",
			"http://the.name.space/fhlintstone/test/pkg0011/test-extension-single, -",
			"http://the.name.space/fhlintstone/test/pkg0011/test-extension-multiple, -",
			"http://the.name.space/fhlintstone/test/pkg0011/test-patient, -" })
	void test_BuildDependencyGraph_ForComplexExtensions_CheckNodes(String resourceURI, String frameworkClass)
			throws Exception {
		this.packageRegistry.register(new File("target/maven-shared-archive-resources/hl7.fhir.r4.core-4.0.1.tgz"));
		this.packageRegistry.register(new File("target/maven-shared-archive-resources/test-data-pkg0011.tgz"));
		final var resource = this.packageRegistry
			.getUniqueResource(new URI("http://the.name.space/fhlintstone/test/pkg0011/test-patient"));
		this.dependencyGraphBuilder.addResource(resource.orElseThrow());
		final var dependencyGraph = this.dependencyGraphBuilder.build();

		final ImmutableList<IDependencyNode> dependencyNodes = dependencyGraph.getNodes();
		final var node = dependencyNodes.stream().filter(n -> n.getResourceURI().toString().equals(resourceURI)).findAny();
		assertTrue(node.isPresent());
		if (frameworkClass.equals("-")) {
			assertTrue(node.get().getFrameworkType().isEmpty());
		} else {
			assertEquals(frameworkClass, node.get().getFrameworkType().get().toString());
		}
	}

}
