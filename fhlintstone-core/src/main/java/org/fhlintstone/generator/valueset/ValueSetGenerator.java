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

import ca.uhn.fhir.context.FhirVersionEnum;
import java.net.URI;
import javax.inject.Inject;
import javax.inject.Named;
import org.fhlintstone.accessors.IAccessorProvider;
import org.fhlintstone.accessors.valueset.IValueSetAccessor;
import org.fhlintstone.generator.GeneratorException;
import org.fhlintstone.generator.IGeneratedTypeNameRegistry;
import org.fhlintstone.packages.AmbiguousResourceURIException;
import org.fhlintstone.packages.FhirResourceType;
import org.fhlintstone.packages.IPackageRegistry;
import org.fhlintstone.process.config.ProcessConfiguration;
import org.fhlintstone.process.config.ValueSetEnumConfiguration;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

/**
 * Default implementation of {@link IValueSetGenerator}.
 */
@Named
public class ValueSetGenerator implements IValueSetGenerator {

    final XLogger logger = XLoggerFactory.getXLogger(ValueSetGenerator.class);

    private final IPackageRegistry packageRegistry;
    private final IAccessorProvider accessorProvider;
    private final IGeneratedTypeNameRegistry generatedTypeNameRegistry;
    private final IConstantGenerator constantGenerator;
    private final ICodeEmitter codeEmitter;

    /**
     * Constructor for dependency injection.
     *
     * @param packageRegistry           the {@link IPackageRegistry} to use
     * @param accessorProvider          the {@link IAccessorProvider} to use
     * @param generatedTypeNameRegistry the {@link IGeneratedTypeNameRegistry} to
     *                                  use
     * @param constantGenerator         the {@link IConstantGenerator} to use
     * @param codeEmitter               the {@link ICodeEmitter} to use
     */
    @Inject
    public ValueSetGenerator(
            IPackageRegistry packageRegistry,
            IAccessorProvider accessorProvider,
            IGeneratedTypeNameRegistry generatedTypeNameRegistry,
            IConstantGenerator constantGenerator,
            ICodeEmitter codeEmitter) {
        super();
        this.packageRegistry = packageRegistry;
        this.accessorProvider = accessorProvider;
        this.generatedTypeNameRegistry = generatedTypeNameRegistry;
        this.constantGenerator = constantGenerator;
        this.codeEmitter = codeEmitter;
    }

    @Override
    public void generate(ProcessConfiguration globalConfiguration, ValueSetEnumConfiguration vsConfiguration)
            throws GeneratorException {
        this.logger.entry(vsConfiguration);
        final var qualifiedName = this.generatedTypeNameRegistry.getEnumName(vsConfiguration.getValueSet());
        if (qualifiedName.isPresent()) {
            final var accessor =
                    createValueSetAccessor(globalConfiguration.getFhirVersion(), vsConfiguration.getValueSet());
            this.logger.info(
                    "Generating enum {} for ValueSet {}",
                    qualifiedName.get().canonicalName(),
                    vsConfiguration.getValueSet());
            final var enumData = EnumData.builder()
                    .withClassName(qualifiedName.get())
                    .withValueSetName(accessor.getName().orElseThrow())
                    .withValueSetURL(accessor.getUrl().orElseThrow())
                    .withDescription(accessor.getDescription())
                    .withCodingType(accessor.getCodingType())
                    .withOutputPath(globalConfiguration.getOutputPath())
                    .withEnumConstants(this.constantGenerator.generateEnumConstants(accessor))
                    .build();
            this.codeEmitter.generate(enumData);
        } else {
            this.logger.info("No configuration to generate an enum for ValueSet {}", vsConfiguration.getValueSet());
        }
        this.logger.exit();
    }

    /**
     * Creates the wrapper that provides release-independent access to the ValueSet
     * information.
     *
     * @param fhirVersion
     * @param valueSetURI
     * @return
     * @throws GeneratorException
     */
    private IValueSetAccessor createValueSetAccessor(FhirVersionEnum fhirVersion, URI valueSetURI)
            throws GeneratorException {
        this.logger.entry(fhirVersion, valueSetURI);
        try {
            final var valueSetResource =
                    this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, valueSetURI);
            if (valueSetResource.isEmpty()) {
                throw this.logger.throwing(new GeneratorException(
                        String.format("Unable to locate resource for ValueSet URI %s", valueSetURI)));
            }
            if (!fhirVersion.equals(valueSetResource.get().getStructureFhirVersionEnum())) {
                throw this.logger.throwing(new GeneratorException(
                        String.format("FHIR version mismatch for ValueSet URI %s", valueSetURI)));
            }
            final var result = this.accessorProvider.provideValueSetAccessor(valueSetResource.get());
            return this.logger.exit(result);
        } catch (final AmbiguousResourceURIException e) {
            throw this.logger.throwing(
                    new GeneratorException(String.format("The ValueSet URI %s is ambiguous", valueSetURI), e));
        }
    }
}
