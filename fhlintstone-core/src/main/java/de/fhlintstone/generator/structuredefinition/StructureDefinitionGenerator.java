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
package de.fhlintstone.generator.structuredefinition;

import de.fhlintstone.fhir.dependencies.IDependencyGraph;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.structuredefinition.code.ICodeEmitter;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformationBuilder;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformationConverter;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.process.config.ProcessConfiguration;
import java.util.Optional;
import javax.inject.Inject;
import javax.inject.Named;
import lombok.extern.slf4j.XSlf4j;

/**
 * Default implementation of {@link IStructureDefinitionGenerator}.
 */
@Named
@XSlf4j
public class StructureDefinitionGenerator implements IStructureDefinitionGenerator {

    private final ITypeInformationBuilder typeInformationBuilder;
    private final ITypeInformationConverter typeInformationConverter;
    private final ICodeEmitter codeEmitter;

    /**
     * Constructor for dependency injection.
     *
     * @param typeInformationBuilder   the {@link ITypeInformationBuilder} to use
     * @param typeInformationConverter the {@link ITypeInformationConverter} to use
     * @param codeEmitter              the {@link ICodeEmitter} to use
     */
    @Inject
    public StructureDefinitionGenerator(
            ITypeInformationBuilder typeInformationBuilder,
            ITypeInformationConverter typeInformationConverter,
            ICodeEmitter codeEmitter) {
        super();
        this.typeInformationBuilder = typeInformationBuilder;
        this.typeInformationConverter = typeInformationConverter;
        this.codeEmitter = codeEmitter;
    }

    @Override
    public boolean generate(ProcessConfiguration globalConfiguration, IDependencyGraph dependencyGraph) {
        logger.entry();
        var result = true;
        final var structureDefinitionNodes = dependencyGraph.getOrderedNodeList().stream()
                .filter(n -> n.getResourceType().isPresent()
                        && n.getResourceType().get().equals(FhirResourceType.STRUCTURE_DEFINITION))
                .toList();
        for (final var node : structureDefinitionNodes) {
            Optional<ITypeInformation> typeInformation = Optional.empty();
            try {
                typeInformation = this.typeInformationBuilder.buildTypeInformation(globalConfiguration, node);
            } catch (final GeneratorException e) {
                logger.error("Unable to generate StructureDefinition type information", e);
                result = false;
            }
            if (typeInformation.isPresent() && typeInformation.get().isGenerated()) {
                try {
                    logger.info(
                            "Generating class {} for StructureDefinition {}",
                            typeInformation.get().getTypeName(),
                            typeInformation.get().getResourceURI());
                    final var topLevelClass = this.typeInformationConverter.buildGeneratorModel(
                            globalConfiguration, typeInformation.get());
                    this.codeEmitter.generate(topLevelClass);
                } catch (final GeneratorException e) {
                    logger.error(
                            "Unable to generate StructureDefinition class {}",
                            typeInformation.get().getTypeName(),
                            e);
                    result = false;
                }
            }
        }
        return logger.exit(result);
    }
}
