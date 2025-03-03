package org.fhlintstone.generator.structuredefinition.fhir;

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

import java.io.File;
import java.net.URI;

import org.fhlintstone.accessors.AccessorProvider;
import org.fhlintstone.accessors.IAccessorProvider;
import org.fhlintstone.generator.GeneratorException;
import org.fhlintstone.generator.structuredefinition.fhir.ExtensionType;
import org.fhlintstone.generator.structuredefinition.fhir.StructureDefinitionIntrospector;
import org.fhlintstone.packages.AmbiguousResourceURIException;
import org.fhlintstone.packages.IPackageRegistry;
import org.fhlintstone.packages.PackageFileException;
import org.fhlintstone.packages.PackageRegistry;
import org.fhlintstone.process.ContextProvider;
import org.fhlintstone.process.IContextProvider;
import org.fhlintstone.utilities.IResourceUtilities;
import org.fhlintstone.utilities.ResourceUtilities;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

import ca.uhn.fhir.context.FhirVersionEnum;

class StructureDefinitionIntrospectorIT {

	IContextProvider contextProvider;

	IResourceUtilities resourceUtilities;

	IPackageRegistry packageRegistry;

	IAccessorProvider accessorProvider;

	MockitoSession mockito;

	@BeforeEach
	public void setup() {
		this.mockito = Mockito.mockitoSession().initMocks(this).strictness(Strictness.STRICT_STUBS).startMocking();
		this.contextProvider = new ContextProvider();
		this.contextProvider.setFhirVersion(FhirVersionEnum.R4);
		this.resourceUtilities = new ResourceUtilities();
		this.accessorProvider = new AccessorProvider(this.contextProvider);
		this.packageRegistry = new PackageRegistry(this.contextProvider, this.accessorProvider, this.resourceUtilities);
	}

	@AfterEach
	public void tearDown() {
		this.mockito.finishMocking();
	}

	@ParameterizedTest
	@CsvSource({
			"test-data-pkg0010.tgz, http://fhlintstone.org/test/pkg0010/test-patient, NONE",
			"test-data-pkg0010.tgz, http://fhlintstone.org/test/pkg0010/test-extension-string, SIMPLE",
			"test-data-pkg0010.tgz, http://fhlintstone.org/test/pkg0010/test-extension-date, SIMPLE",
			"test-data-pkg0010.tgz, http://fhlintstone.org/test/pkg0010/test-extension-integer, SIMPLE",
			"test-data-pkg0010.tgz, http://fhlintstone.org/test/pkg0010/test-extension-boolean, SIMPLE",
			"test-data-pkg0011.tgz, http://fhlintstone.org/test/pkg0011/test-patient, NONE",
			"test-data-pkg0011.tgz, http://fhlintstone.org/test/pkg0011/test-extension-single, COMPLEX",
			"test-data-pkg0011.tgz, http://fhlintstone.org/test/pkg0011/test-extension-multiple, COMPLEX" })
	void testGetExtensionType(String fileName, String resourceURI, String expectedExtensionType)
			throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
		final var packageFile = new File(String.format("target/maven-shared-archive-resources/%s", fileName));
		this.packageRegistry.register(packageFile);
		final var resource = this.packageRegistry.getUniqueResource(URI.create(resourceURI)).orElseThrow();
		final var accessor = this.accessorProvider.provideStructureDefinitionAccessor(resource);

		final var introspector = new StructureDefinitionIntrospector();
		final var type = introspector.getExtensionType(accessor);
		assertEquals(ExtensionType.valueOf(expectedExtensionType), type);
	}

}
