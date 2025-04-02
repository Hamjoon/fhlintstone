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
package org.fhlintstone.maven.plugin;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.base.Strings;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.inject.Inject;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.fhlintstone.process.IProcessor;
import org.fhlintstone.process.ProcessException;
import org.fhlintstone.process.config.PackageSourceConfiguration;
import org.fhlintstone.process.config.ProcessConfiguration;
import org.fhlintstone.process.config.StructureClassInstantiation;
import org.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import org.fhlintstone.process.config.ValueSetEnumConfiguration;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

/**
 * Goal to generate the source code according to the configuration.
 */
@Mojo(name = "generate-code", defaultPhase = LifecyclePhase.GENERATE_SOURCES)
public class CodeGeneratorMojo extends AbstractMojo {

    final XLogger logger = XLoggerFactory.getXLogger(CodeGeneratorMojo.class);

    private final IProcessor processor;

    /**
     * The FHIR base version to use. Among other things, this controls the
     * {@link FhirContext} instantiation.
     */
    @Parameter(name = "fhirVersion", required = true)
    private FhirVersionEnum fhirVersion;

    /**
     * The output path to use for code generation.
     */
    @Parameter(name = "outputPath", required = true)
    private String outputPath;

    /**
     * The default namespace to use for code generation.
     */
    @Parameter(name = "defaultNamespace", required = false)
    private String defaultNamespace;

    /**
     * The list of package sources to use for generation.
     */
    @Parameter(name = "packageSources", required = true)
    private final List<PackageSource> packageSources = new ArrayList<>();

    /**
     * The list of ValueSet enum generator rules to use.
     */
    @Parameter(name = "valueSetEnums", required = false)
    private final List<ValueSetEnum> valueSetEnums = new ArrayList<>();

    /**
     * The list of StructureDefinition class generator rules to use.
     */
    @Parameter(name = "structureDefinitionClasses", required = false)
    private final List<StructureDefinitionClass> structureDefinitionClasses = new ArrayList<>();

    /**
     * Constructor for dependency injection.
     *
     * @param processor the {@link IProcessor} to use
     */
    @Inject
    public CodeGeneratorMojo(IProcessor processor) {
        super();
        this.processor = processor;
    }

    @Override
    public void execute() throws MojoExecutionException {
        this.logger.entry();

        final var packageSourceConfigurations = new ArrayList<PackageSourceConfiguration>();
        for (final var packageSource : this.packageSources) {
            packageSourceConfigurations.add(PackageSourceConfiguration.builder()
                    .withSourceFile(packageSource.getSourceFile())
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
            final var instantiationString = structureDefinitionClass.getInstantiation();
            final var instantiationEnum = Strings.isNullOrEmpty(instantiationString)
                    ? StructureClassInstantiation.DEFAULT
                    : StructureClassInstantiation.fromString(instantiationString);
            structureDefinitionClassConfigurations.add(StructureDefinitionClassConfiguration.builder()
                    .withStructureDefinition(structureDefinitionClass.getStructureDefinition())
                    .withTargetNamespace(Optional.ofNullable(structureDefinitionClass.getTargetNamespace()))
                    .withClassName(structureDefinitionClass.getClassName())
                    .withInstantiation(instantiationEnum)
                    .build());
        }
        final var config = ProcessConfiguration.builder()
                .withFhirVersion(this.fhirVersion)
                .withOutputPath(this.outputPath)
                .withDefaultNamespace(Optional.ofNullable(this.defaultNamespace))
                .withPackageSources(packageSourceConfigurations)
                .withValueSetEnums(valueSetEnumConfigurations)
                .withStructureDefinitionClasses(structureDefinitionClassConfigurations)
                .build();
        try {
            this.processor.execute(config);
        } catch (final ProcessException e) {
            throw new MojoExecutionException(e.getMessage(), e);
        }
        this.logger.exit();
    }
}
