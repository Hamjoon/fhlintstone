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
package de.fhlintstone.cli.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.process.config.StructureClassInstantiation;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@Tag("UnitTest")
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
        final String sourceFileName = "the-source-file.tgz";

        final var configIn = new GeneratorConfiguration();
        final var packageSourceIn = new PackageSource();
        packageSourceIn.setSourceFile(sourceFileName);
        configIn.setPackageSources(List.of(packageSourceIn));
        final var configOut = configIn.toProcessorConfiguration();
        final var packageSourcesOut = configOut.getPackageSources();
        assertEquals(1, packageSourcesOut.size());
        final var packageSourceFileOut = packageSourcesOut.getFirst().getSourceFile();
        assertTrue(packageSourceFileOut.isPresent());
        assertEquals(sourceFileName, packageSourceFileOut.get().getName());
    }

    @Test
    void test_ValueSetEnums_MustBeTransferred() throws URISyntaxException {
        final String enumName = "MyTestEnum";
        final String namespaceName = "foo.bar.baz";
        final String uri = "http://fhlintstone.de/myTestUri";
        final var valueSetUri = new URI(uri);

        final var configIn = new GeneratorConfiguration();
        final var valueSetEnumIn = new ValueSetEnum();
        valueSetEnumIn.setValueSet(valueSetUri);
        valueSetEnumIn.setEnumName(enumName);
        valueSetEnumIn.setTargetNamespace(namespaceName);
        configIn.setValueSetEnums(List.of(valueSetEnumIn));

        final var configOut = configIn.toProcessorConfiguration();
        final var valueSetEnumsOut = configOut.getValueSetEnums();

        assertEquals(1, valueSetEnumsOut.size());
        final var valueSetOut = valueSetEnumsOut.getFirst();
        assertEquals(valueSetUri, valueSetOut.getValueSet());
        assertEquals(enumName, valueSetOut.getEnumName());
        assertTrue(valueSetOut.getTargetNamespace().isPresent());
        assertEquals(namespaceName, valueSetOut.getTargetNamespace().get());
    }

    @ParameterizedTest
    @EnumSource(StructureClassInstantiation.class)
    void test_StructureDefinitions_MustBeTransferred(StructureClassInstantiation instantiation)
            throws URISyntaxException {
        final String className = "MyTestClass";
        final String namespaceName = "foo.bar.baz";
        final String uri = "http://fhlintstone.de/myTestUri";
        final boolean useVersion = true;
        final var structureDefinitionUri = new URI(uri);

        final var configIn = new GeneratorConfiguration();
        final var structureDefinitionsClassIn = new StructureDefinitionClass();
        structureDefinitionsClassIn.setStructureDefinition(structureDefinitionUri);
        structureDefinitionsClassIn.setClassName(className);
        structureDefinitionsClassIn.setTargetNamespace(namespaceName);
        structureDefinitionsClassIn.setInstantiation(instantiation);
        structureDefinitionsClassIn.useVersion(useVersion);
        configIn.setStructureDefinitionClasses(List.of(structureDefinitionsClassIn));

        final var configOut = configIn.toProcessorConfiguration();
        final var structureDefinitionsClassOut = configOut.getStructureDefinitionClasses();

        assertEquals(1, structureDefinitionsClassOut.size());
        final var structureDefinitionClassOut = structureDefinitionsClassOut.getFirst();
        assertEquals(structureDefinitionUri, structureDefinitionClassOut.getStructureDefinition());
        assertEquals(className, structureDefinitionClassOut.getClassName());
        assertTrue(structureDefinitionClassOut.getTargetNamespace().isPresent());
        assertEquals(
                namespaceName, structureDefinitionClassOut.getTargetNamespace().get());
        assertEquals(instantiation, structureDefinitionClassOut.getInstantiation());
        assertEquals(useVersion, structureDefinitionClassOut.useVersion());
    }

    @ParameterizedTest
    @EnumSource(StructureClassInstantiation.class)
    void test_NestedClasses_MustBeTransferred(StructureClassInstantiation instantiation) throws URISyntaxException {
        final String className = "MyTestClass";
        final String namespaceName = "foo.bar.baz";
        final String uri = "http://fhlintstone.de/myTestUri";
        final var structureDefinitionUri = new URI(uri);

        final var nestedClass = new NestedClass();
        final String nestedElementId = "The.Element.Id";
        final String nestedSuperClass = "The.Super.Class";
        final String nestedClassName = "MyNestedClass";
        nestedClass.setElementId(nestedElementId);
        nestedClass.setClassName(nestedClassName);
        nestedClass.setSuperClass(nestedSuperClass);
        nestedClass.setInstantiation(instantiation);

        final var configIn = new GeneratorConfiguration();
        final var structureDefinitionsClassIn = new StructureDefinitionClass();
        structureDefinitionsClassIn.setStructureDefinition(structureDefinitionUri);
        structureDefinitionsClassIn.setClassName(className);
        structureDefinitionsClassIn.setTargetNamespace(namespaceName);
        structureDefinitionsClassIn.setInstantiation(StructureClassInstantiation.DEFAULT);
        structureDefinitionsClassIn.setNestedClasses(List.of(nestedClass));
        configIn.setStructureDefinitionClasses(List.of(structureDefinitionsClassIn));

        final var configOut = configIn.toProcessorConfiguration();

        assertThat(configOut.getStructureDefinitionClasses()).singleElement().satisfies(structureDefinitionClassOut -> {
            assertThat(structureDefinitionClassOut.getNestedClasses())
                    .singleElement()
                    .satisfies(nestedClassOut -> {
                        assertThat(nestedClassOut.getElementId()).isEqualTo(nestedElementId);
                        assertThat(nestedClassOut.getClassName()).isEqualTo(nestedClassName);
                        assertThat(nestedClassOut.getSuperClass()).isEqualTo(nestedSuperClass);
                        assertThat(nestedClassOut.getInstantiation()).isEqualTo(instantiation);
                    });
        });
    }

    @Test
    void test_DefaultNamespace_MustBeTransferred() {
        final String namespaceName = "foo.bar.baz";

        final var configIn = new GeneratorConfiguration();
        configIn.setDefaultNamespace(namespaceName);
        final var configOut = configIn.toProcessorConfiguration();
        final var defaultNamespaceOut = configOut.getDefaultNamespace();
        assertTrue(defaultNamespaceOut.isPresent());
        assertEquals(namespaceName, defaultNamespaceOut.get());
    }
}
