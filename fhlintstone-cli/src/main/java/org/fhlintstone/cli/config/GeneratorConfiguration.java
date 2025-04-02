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
package org.fhlintstone.cli.config;

import ca.uhn.fhir.context.FhirVersionEnum;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.fhlintstone.cli.GenerateCodeCommand;
import org.fhlintstone.process.config.PackageSourceConfiguration;
import org.fhlintstone.process.config.ProcessConfiguration;
import org.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import org.fhlintstone.process.config.ValueSetEnumConfiguration;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

/**
 * The root element of the configuration file used by
 * {@link GenerateCodeCommand}.
 */
@XmlRootElement(name = "configuration")
public class GeneratorConfiguration {

    final XLogger logger = XLoggerFactory.getXLogger(GeneratorConfiguration.class);

    private FhirVersionEnum fhirVersion;
    private String outputPath;
    private String defaultNamespace;
    private List<PackageSource> packageSources = new ArrayList<>();
    private List<ValueSetEnum> valueSetEnums = new ArrayList<>();
    private List<StructureDefinitionClass> structureDefinitionClasses = new ArrayList<>();

    /**
     * Returns the FHIR version to use.
     * @return the FHIR version to use
     */
    @XmlElement(name = "fhirVersion", required = true)
    public FhirVersionEnum getFhirVersion() {
        return this.fhirVersion;
    }

    /**
     * Sets the FHIR version to use.
     * @param fhirVersion the FHIR version to use
     */
    public void setFhirVersion(FhirVersionEnum fhirVersion) {
        this.fhirVersion = fhirVersion;
    }

    /**
     * Returns the output path.
     * @return the output path
     */
    @XmlElement(name = "outputPath", required = true)
    public String getOutputPath() {
        return this.outputPath;
    }

    /**
     * Changes the output path.
     * @param outputPath the output path to set
     */
    public void setOutputPath(String outputPath) {
        this.outputPath = outputPath;
    }

    /**
     * Returns the default namespace.
     * @return the default namespace
     */
    @XmlElement(name = "defaultNamespace")
    public String getDefaultNamespace() {
        return this.defaultNamespace;
    }

    /**
     * Changes the default namespace.
     * @param defaultNamespace the default namespace to set
     */
    public void setDefaultNamespace(String defaultNamespace) {
        this.defaultNamespace = defaultNamespace;
    }

    /**
     * Returns the list of package sources to use for generation.
     * @return the list of package sources to use for generation
     */
    @XmlElementWrapper(name = "packageSources")
    @XmlElement(name = "packageSource")
    public List<PackageSource> getPackageSources() {
        return this.packageSources;
    }

    /**
     * Sets the list of package sources to use for generation.
     * @param packageSources the list of package sources to use for generation.
     */
    public void setPackageSources(List<PackageSource> packageSources) {
        this.packageSources = packageSources;
    }

    /**
     * Returns the list of ValueSet generation rules.
     * @return the list of ValueSet generation rules
     */
    @XmlElementWrapper(name = "valueSetEnums")
    @XmlElement(name = "valueSetEnum")
    public List<ValueSetEnum> getValueSetEnums() {
        return this.valueSetEnums;
    }

    /**
     * Changes the ValueSet generation rules.
     * @param valueSetEnums the ValueSet generation rules to set
     */
    public void setValueSetEnums(List<ValueSetEnum> valueSetEnums) {
        this.valueSetEnums = valueSetEnums;
    }

    /**
     * Returns the list of StructureDefinition generation rules.
     * @return the list of StructureDefinition generation rules
     */
    @XmlElementWrapper(name = "structureDefinitionClasses")
    @XmlElement(name = "structureDefinitionClass")
    public List<StructureDefinitionClass> getStructureDefinitionClasses() {
        return this.structureDefinitionClasses;
    }

    /**
     * Changes the StructureDefinition generation rules.
     * @param structureDefinitionClasses the StructureDefinition generation rules to set
     */
    public void setStructureDefinitionClasses(List<StructureDefinitionClass> structureDefinitionClasses) {
        this.structureDefinitionClasses = structureDefinitionClasses;
    }

    /**
     * Converts the configuration to the {@link ProcessConfiguration} used by the
     * core library.
     *
     * @return the {@link ProcessConfiguration} representation of this object
     */
    public ProcessConfiguration toProcessorConfiguration() {
        this.logger.entry();
        final var packageSourcesConfiguration = new ArrayList<PackageSourceConfiguration>();
        for (final var packageSource : this.packageSources) {
            packageSourcesConfiguration.add(PackageSourceConfiguration.builder()
                    .withSourceFile(new File(packageSource.getSourceFile()))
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
            structureDefinitionClassConfigurations.add(StructureDefinitionClassConfiguration.builder()
                    .withStructureDefinition(structureDefinitionClass.getStructureDefinition())
                    .withTargetNamespace(Optional.ofNullable(structureDefinitionClass.getTargetNamespace()))
                    .withClassName(structureDefinitionClass.getClassName())
                    .withInstantiation(structureDefinitionClass.getInstantiation())
                    .build());
        }
        final var result = ProcessConfiguration.builder()
                .withFhirVersion(this.fhirVersion)
                .withOutputPath(this.outputPath)
                .withDefaultNamespace(Optional.ofNullable(this.defaultNamespace))
                .withPackageSources(packageSourcesConfiguration)
                .withValueSetEnums(valueSetEnumConfigurations)
                .withStructureDefinitionClasses(structureDefinitionClassConfigurations)
                .build();
        return this.logger.exit(result);
    }
}
