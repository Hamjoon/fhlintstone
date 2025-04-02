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
package org.fhlintstone.generator.valueset;

import static org.assertj.core.api.Assertions.assertThat;

import ca.uhn.fhir.context.FhirVersionEnum;
import java.io.File;
import java.net.URI;
import org.fhlintstone.accessors.AccessorProvider;
import org.fhlintstone.accessors.IAccessorProvider;
import org.fhlintstone.packages.IPackageRegistry;
import org.fhlintstone.packages.PackageRegistry;
import org.fhlintstone.process.ContextProvider;
import org.fhlintstone.utilities.ResourceUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ConstantGeneratorIT {

    private IPackageRegistry packageRegistry;
    private IAccessorProvider accessorProvider;
    private IConstantGenerator constantGenerator;

    @BeforeEach
    void setUp() {
        final var contextProvider = new ContextProvider();
        contextProvider.setFhirVersion(FhirVersionEnum.R4);
        final var resourceUtilities = new ResourceUtilities();
        this.accessorProvider = new AccessorProvider(contextProvider);
        this.packageRegistry = new PackageRegistry(contextProvider, resourceUtilities);
        final var filterCalculator = new FilterCalculator();
        this.constantGenerator = new ConstantGenerator(this.packageRegistry, this.accessorProvider, filterCalculator);
    }

    /*
     * Test usage of test package 0003 The test package contains one include with a
     * whole code system So there should be constants generated for the whole code
     * system
     */
    @Test
    void test_GenerateEnumConstants_ValueSetIncludingWholeCodeSystem() throws Exception {
        // SETUP
        this.packageRegistry.register(new File("target/maven-shared-archive-resources/test-data-pkg0003.tgz"));
        final var valueSetResource =
                this.packageRegistry.getUniqueResource(new URI("http://fhlintstone.org/test/pkg0003/letters"));
        final var valueSetAccessor = this.accessorProvider.provideValueSetAccessor(valueSetResource.orElseThrow());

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
        final var systemNames =
                generatedConstants.stream().map(EnumConstant::getSystem).toList();
        assertThat(systemNames).containsOnly("http://fhlintstone.org/test/pkg0003/cs/letters");
    }

    /*
     * Test usage of test package 0014 The test package contains two includes -
     * First include contains two referenced ValueSets with the intersection of code
     * "C" - Seconds include contains one referenced ValueSet and a CodeSystem
     * concept with the intersection of code "D" So there should be constants
     * generated for the union of (C, D).
     */
    @Test
    void test_GenerateEnumConstants_ComplexValueSetWithIntersections() throws Exception {
        // SETUP
        this.packageRegistry.register(new File("target/maven-shared-archive-resources/test-data-pkg0014.tgz"));
        final var valueSetResource = this.packageRegistry.getUniqueResource(
                new URI("http://fhlintstone.org/test/pkg0014/referenced-value-sets"));
        final var valueSetAccessor = this.accessorProvider.provideValueSetAccessor(valueSetResource.orElseThrow());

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
        final var systemNames =
                generatedConstants.stream().map(EnumConstant::getSystem).toList();
        assertThat(systemNames).containsOnly("http://fhlintstone.org/test/pkg0014/cs/letters");
    }

    /*
     * Test usage of test package 0015 The test package contains a hierarchical code
     * system and two filter The result should be only "Grandchild" because it's the
     * only code matching both filters
     */
    @Test
    void test_GenerateEnumConstants_ValueSetWithFilters() throws Exception {
        // SETUP
        this.packageRegistry.register(new File("target/maven-shared-archive-resources/test-data-pkg0015.tgz"));
        final var valueSetResource = this.packageRegistry.getUniqueResource(
                new URI("http://fhlintstone.org/test/pkg0015/filtered-value-set"));
        final var valueSetAccessor = this.accessorProvider.provideValueSetAccessor(valueSetResource.orElseThrow());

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
        final var systemNames =
                generatedConstants.stream().map(EnumConstant::getSystem).toList();
        assertThat(systemNames).containsOnly("http://fhlintstone.org/test/pkg0015/cs/hierarchy");
    }
}
