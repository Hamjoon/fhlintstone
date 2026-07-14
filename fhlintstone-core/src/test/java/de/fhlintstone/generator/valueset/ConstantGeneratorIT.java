/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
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
 *
 */
package de.fhlintstone.generator.valueset;

import static org.assertj.core.api.Assertions.assertThat;

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.fhir.ResourceUtilities;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.packages.PackageFileException;
import de.fhlintstone.packages.PackageRegistry;
import de.fhlintstone.process.ContextProvider;
import de.fhlintstone.process.IContextProvider;
import java.io.File;
import java.net.URI;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("IntegrationTest")
class ConstantGeneratorIT {

    static IContextProvider contextProvider;
    static IResourceUtilities resourceUtilities;
    static IAccessorProvider accessorProvider;
    static IPackageRegistry packageRegistry;

    private IConstantGenerator constantGenerator;

    @BeforeAll
    static void loadPackages() throws PackageFileException {
        // loading the packages takes a really long time, so this is only done once for the entire test class
        contextProvider = new ContextProvider();
        contextProvider.setFhirVersion(FhirVersionEnum.R4);
        resourceUtilities = new ResourceUtilities();
        packageRegistry = new PackageRegistry(contextProvider, resourceUtilities);
        accessorProvider = new AccessorProvider(contextProvider, packageRegistry);
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0003.tgz");
        registerFile("test-data-pkg0014.tgz");
        registerFile("test-data-pkg0015.tgz");
        registerFile("test-data-pkg0027.tgz");
    }

    private static void registerFile(String fileName) throws PackageFileException {
        packageRegistry.register(new File(String.format("target/maven-shared-archive-resources/%s", fileName)));
    }

    @BeforeEach
    void setUp() {
        final var filterCalculator = new FilterCalculator();
        this.constantGenerator = new ConstantGenerator(packageRegistry, accessorProvider, filterCalculator);
    }

    /*
     * Test usage of test package 0003 The test package contains one include with a
     * whole code system So there should be constants generated for the whole code
     * system
     */
    @Test
    void test_GenerateEnumConstants_ValueSetIncludingWholeCodeSystem() throws Exception {
        // SETUP
        final var valueSetResource =
                packageRegistry.getUniqueResource(new URI("http://fhlintstone.de/test/pkg0003/letters"));
        final var valueSetAccessor = accessorProvider.provideValueSetAccessor(valueSetResource.orElseThrow());

        // TEST
        final var generatedConstants = this.constantGenerator.generateEnumConstants(valueSetAccessor);

        // VERIFY
        assertThat(generatedConstants).hasSize(26);
        final var constantCodes =
                generatedConstants.stream().map(EnumConstant::getCode).toList();
        assertThat(constantCodes)
                .containsOnly(
                        "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M", "N", "O", "P", "Q", "R", "S",
                        "T", "U", "V", "W", "X", "Y", "Z");
        final var constantNames =
                generatedConstants.stream().map(EnumConstant::getConstantName).toList();
        assertThat(constantNames)
                .containsOnly(
                        "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M", "N", "O", "P", "Q", "R", "S",
                        "T", "U", "V", "W", "X", "Y", "Z");
        final var constantDisplay = generatedConstants.stream()
                .map(EnumConstant::getDisplay)
                .map(display -> display.orElse("missing display"))
                .toList();
        assertThat(constantDisplay)
                .containsOnly(
                        "Alfa",
                        "Bravo",
                        "Charlie",
                        "Delta",
                        "Echo",
                        "Foxtrot",
                        "Golf",
                        "Hotel",
                        "India",
                        "Juliett",
                        "Kilo",
                        "Lima",
                        "Mike",
                        "November",
                        "Oscar",
                        "Papa",
                        "Quebec",
                        "Romeo",
                        "Sierra",
                        "Tango",
                        "Uniform",
                        "Victor",
                        "Whiskey",
                        "Xray",
                        "Yankee",
                        "Zulu");
        final var systemNames =
                generatedConstants.stream().map(EnumConstant::getSystem).toList();
        assertThat(systemNames).containsOnly("http://fhlintstone.de/test/pkg0003/cs/letters");
    }

    /*
     * Test usage of test package 0014 The test package contains two includes -
     * First include contains two referenced ValueSets with the intersection of code
     * "C" - Second include contains one referenced ValueSet and a CodeSystem
     * concept with the intersection of code "D" So there should be constants
     * generated for the union of (C, D).
     *
     * Furthermore, the referenced value set containing code C contains an additional display "My custom display" which
     * should be selected. Code D doesn't contain an additional display and should take the display "Delta"
     * from the code system.
     */
    @Test
    void test_GenerateEnumConstants_ComplexValueSetWithIntersections() throws Exception {
        // SETUP
        final var valueSetResource =
                packageRegistry.getUniqueResource(new URI("http://fhlintstone.de/test/pkg0014/referenced-value-sets"));
        final var valueSetAccessor = accessorProvider.provideValueSetAccessor(valueSetResource.orElseThrow());

        // TEST
        final var generatedConstants = this.constantGenerator.generateEnumConstants(valueSetAccessor);

        // VERIFY
        assertThat(generatedConstants).hasSize(2);
        final var constantCodes =
                generatedConstants.stream().map(EnumConstant::getCode).toList();
        assertThat(constantCodes).containsOnly("C", "D");
        final var constantNames =
                generatedConstants.stream().map(EnumConstant::getConstantName).toList();
        assertThat(constantNames).containsOnly("C", "D");
        final var constantDisplay = generatedConstants.stream()
                .map(EnumConstant::getDisplay)
                .map(display -> display.orElse("missing display"))
                .toList();
        assertThat(constantDisplay).containsOnly("My custom display", "Delta");
        final var systemNames =
                generatedConstants.stream().map(EnumConstant::getSystem).toList();
        assertThat(systemNames).containsOnly("http://fhlintstone.de/test/pkg0014/cs/letters");
    }

    /*
     * Test usage of test package 0015 The test package contains a hierarchical code
     * system and two filter The result should be only "Grandchild" because it's the
     * only code matching both filters
     */
    @Test
    void test_GenerateEnumConstants_ValueSetWithFilters() throws Exception {
        // SETUP
        final var valueSetResource =
                packageRegistry.getUniqueResource(new URI("http://fhlintstone.de/test/pkg0015/filtered-value-set"));
        final var valueSetAccessor = accessorProvider.provideValueSetAccessor(valueSetResource.orElseThrow());

        // TEST
        final var generatedConstants = this.constantGenerator.generateEnumConstants(valueSetAccessor);

        // VERIFY
        assertThat(generatedConstants).hasSize(1);
        final var constantCodes =
                generatedConstants.stream().map(EnumConstant::getCode).toList();
        assertThat(constantCodes).containsOnly("Grandchild");
        final var constantNames =
                generatedConstants.stream().map(EnumConstant::getConstantName).toList();
        assertThat(constantNames).containsOnly("GRANDCHILD");
        final var constantDisplay = generatedConstants.stream()
                .map(EnumConstant::getDisplay)
                .map(display -> display.orElse("missing display"))
                .toList();
        assertThat(constantDisplay).containsOnly("Grandchild");
        final var systemNames =
                generatedConstants.stream().map(EnumConstant::getSystem).toList();
        assertThat(systemNames).containsOnly("http://fhlintstone.de/test/pkg0015/cs/hierarchy");
    }

    @Test
    void test_GenerateEnumConstants_UsesCodeSystemVersion_WhenIncludeHasNoVersion() throws Exception {
        // SETUP
        final var valueSetResource =
                packageRegistry.getUniqueResource(new URI("http://fhlintstone.de/test/pkg0027/letters"));
        final var valueSetAccessor = accessorProvider.provideValueSetAccessor(valueSetResource.orElseThrow());

        // TEST
        final var generatedConstants = this.constantGenerator.generateEnumConstants(valueSetAccessor);

        // VERIFY
        assertThat(generatedConstants).hasSize(3);
        final var constantCodes =
                generatedConstants.stream().map(EnumConstant::getCode).toList();
        assertThat(constantCodes).containsOnly("D", "E", "F");
        final var constantVersions = generatedConstants.stream()
                .map(EnumConstant::getVersion)
                .map(version -> version.orElse("missing version"))
                .toList();
        assertThat(constantVersions).containsOnly("2.0.0");
    }

    @Test
    void test_GenerateEnumConstants_IncludeVersionTakesPrecedenceOverCodeSystemVersion() throws Exception {
        // SETUP
        final var valueSetResource =
                packageRegistry.getUniqueResource(new URI("http://fhlintstone.de/test/pkg0027/letters-pinned"));
        final var valueSetAccessor = accessorProvider.provideValueSetAccessor(valueSetResource.orElseThrow());

        // TEST
        final var generatedConstants = this.constantGenerator.generateEnumConstants(valueSetAccessor);

        // VERIFY
        assertThat(generatedConstants).hasSize(3);
        final var constantCodes =
                generatedConstants.stream().map(EnumConstant::getCode).toList();
        assertThat(constantCodes).containsOnly("D", "E", "F");
        final var constantVersions = generatedConstants.stream()
                .map(EnumConstant::getVersion)
                .map(version -> version.orElse("missing version"))
                .toList();
        assertThat(constantVersions).containsOnly("1.0.0");
    }

    /*
     * Test usage of test package 0003. The CodeSystem of this package does not
     * carry an explicit "^version" rule in its FSH definition, and its
     * ValueSet include does not pin a compose.include.version either.
     *
     * This verifies the version fallback for a CodeSystem
     * that only carries the *implicit* SUSHI package-default version.
     */
    @Test
    void test_GenerateEnumConstants_VersionReflectsImplicitPackageDefaultVersion_WhenNoExplicitVersionIsSet()
            throws Exception {
        // SETUP
        final var valueSetResource =
                packageRegistry.getUniqueResource(new URI("http://fhlintstone.de/test/pkg0003/letters"));
        final var valueSetAccessor = accessorProvider.provideValueSetAccessor(valueSetResource.orElseThrow());

        // TEST
        final var generatedConstants = this.constantGenerator.generateEnumConstants(valueSetAccessor);

        // VERIFY
        assertThat(generatedConstants).hasSize(26);
        final var constantVersions = generatedConstants.stream()
                .map(EnumConstant::getVersion)
                .map(version -> version.orElse("missing version"))
                .toList();
        assertThat(constantVersions).containsOnly("0.1.0");
    }
}
