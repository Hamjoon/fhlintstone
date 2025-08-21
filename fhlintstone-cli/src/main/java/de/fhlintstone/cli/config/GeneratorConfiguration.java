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

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.cli.GenerateCodeCommand;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.PackageSourceConfiguration;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.XSlf4j;

/**
 * The root element of the configuration file used by
 * {@link GenerateCodeCommand}.
 */
@XSlf4j
@XmlRootElement(name = "configuration")
@Data
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
public class GeneratorConfiguration {

    /**
     * The FHIR version to use.
     */
    @XmlElement(name = "fhirVersion", required = true)
    private FhirVersionEnum fhirVersion;

    /**
     * The output path.
     */
    @XmlElement(name = "outputPath", required = true)
    private String outputPath;

    /**
     * The default namespace.
     */
    @XmlElement(name = "defaultNamespace")
    private String defaultNamespace;

    /**
     * The list of package sources to use for generation.
     */
    @XmlElementWrapper(name = "packageSources")
    @XmlElement(name = "packageSource")
    private List<PackageSource> packageSources = new ArrayList<>();

    /**
     * The list of ValueSet generation rules.
     */
    @XmlElementWrapper(name = "valueSetEnums")
    @XmlElement(name = "valueSetEnum")
    private List<ValueSetEnum> valueSetEnums = new ArrayList<>();

    /**
     * The list of StructureDefinition generation rules.
     */
    @XmlElementWrapper(name = "structureDefinitionClasses")
    @XmlElement(name = "structureDefinitionClass")
    private List<StructureDefinitionClass> structureDefinitionClasses = new ArrayList<>();

    /**
     * Converts the configuration to the {@link ProcessConfiguration} used by the
     * core library.
     *
     * @return the {@link ProcessConfiguration} representation of this object
     */
    public ProcessConfiguration toProcessorConfiguration() {
        logger.entry();
        final var packageSourcesConfiguration = new ArrayList<PackageSourceConfiguration>();
        for (final var packageSource : this.packageSources) {
            packageSourcesConfiguration.add(PackageSourceConfiguration.builder()
                    .withSourceFile(Optional.of(new File(packageSource.getSourceFile())))
                    .build());
        }
        final var valueSetEnumConfigurations = new ArrayList<ValueSetEnumConfiguration>();
        for (final var valueSetEnum : this.valueSetEnums) {
            valueSetEnumConfigurations.add(ValueSetEnumConfiguration.builder()
                    .withValueSet(valueSetEnum.getValueSet())
                    .withTargetNamespace(Optional.ofNullable(valueSetEnum.getTargetNamespace()))
                    .withEnumName(valueSetEnum.getEnumName())
                    .build());
        }
        final var structureDefinitionClassConfigurations = new ArrayList<StructureDefinitionClassConfiguration>();
        for (final var structureDefinitionClass : this.structureDefinitionClasses) {
            final var structureDefinitionClassBuilder = StructureDefinitionClassConfiguration.builder()
                    .withStructureDefinition(structureDefinitionClass.getStructureDefinition())
                    .withTargetNamespace(Optional.ofNullable(structureDefinitionClass.getTargetNamespace()))
                    .withClassName(structureDefinitionClass.getClassName())
                    .withInstantiation(structureDefinitionClass.getInstantiation())
                    .withUseVersion(structureDefinitionClass.useVersion());
            for (final var nestedClass : structureDefinitionClass.getNestedClasses()) {
                structureDefinitionClassBuilder.withNestedClass(NestedClassConfiguration.builder()
                        .withElementId(nestedClass.getElementId())
                        .withClassName(nestedClass.getClassName())
                        .withSuperClass(nestedClass.getSuperClass())
                        .withInstantiation(nestedClass.getInstantiation())
                        .build());
            }
            structureDefinitionClassConfigurations.add(structureDefinitionClassBuilder.build());
        }
        final var result = ProcessConfiguration.builder()
                .withFhirVersion(this.fhirVersion)
                .withOutputPath(this.outputPath)
                .withDefaultNamespace(Optional.ofNullable(this.defaultNamespace))
                .withPackageSources(packageSourcesConfiguration)
                .withValueSetEnums(valueSetEnumConfigurations)
                .withStructureDefinitionClasses(structureDefinitionClassConfigurations)
                .build();
        return logger.exit(result);
    }
}
