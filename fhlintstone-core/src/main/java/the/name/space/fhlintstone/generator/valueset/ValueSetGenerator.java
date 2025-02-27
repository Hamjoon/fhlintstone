package the.name.space.fhlintstone.generator.valueset;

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

import java.net.URI;

import javax.inject.Inject;
import javax.inject.Named;
import javax.lang.model.SourceVersion;

import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import com.google.common.base.Strings;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;

import ca.uhn.fhir.context.FhirVersionEnum;
import the.name.space.fhlintstone.accessors.IAccessorProvider;
import the.name.space.fhlintstone.accessors.valueset.IValueSetAccessor;
import the.name.space.fhlintstone.generator.GeneratorException;
import the.name.space.fhlintstone.packages.AmbiguousResourceURIException;
import the.name.space.fhlintstone.packages.FhirResourceType;
import the.name.space.fhlintstone.packages.IPackageRegistry;
import the.name.space.fhlintstone.process.config.ProcessConfiguration;
import the.name.space.fhlintstone.process.config.ValueSetEnumConfiguration;

/**
 * Default implementation of {@link IValueSetGenerator}.
 */
@Named
public class ValueSetGenerator implements IValueSetGenerator {

	final XLogger logger = XLoggerFactory.getXLogger(ValueSetGenerator.class);

	private final IPackageRegistry packageRegistry;
	private final IAccessorProvider accessorProvider;
	private final IConstantGenerator constantGenerator;
	private final ICodeEmitter codeEmitter;

	/**
	 * Constructor for dependency injection.
	 *
	 * @param packageRegistry   the {@link IPackageRegistry} to use
	 * @param accessorProvider  the {@link IAccessorProvider} to use
	 * @param constantGenerator the {@link IConstantGenerator} to use
	 * @param codeEmitter       the {@link ICodeEmitter} to use
	 */
	@Inject
	public ValueSetGenerator(IPackageRegistry packageRegistry, IAccessorProvider accessorProvider,
			IConstantGenerator constantGenerator, ICodeEmitter codeEmitter) {
		super();
		this.packageRegistry = packageRegistry;
		this.accessorProvider = accessorProvider;
		this.constantGenerator = constantGenerator;
		this.codeEmitter = codeEmitter;
	}

	@Override
	public TypeName generate(ProcessConfiguration globalConfiguration, ValueSetEnumConfiguration vsConfiguration)
			throws GeneratorException {
		this.logger.entry(vsConfiguration);
		final var accessor = createValueSetAccessor(globalConfiguration.getFhirVersion(),
				vsConfiguration.getValueSet());
		final var qualifiedName = determineEnumName(globalConfiguration, vsConfiguration);
		this.logger
			.info("Generating enum {} for ValueSet {}", qualifiedName.canonicalName(), vsConfiguration.getValueSet());
		final var enumData = EnumData
			.builder()
			.withClassName(qualifiedName)
			.withValueSetName(accessor.getName().orElseThrow())
			.withValueSetURL(accessor.getUrl().orElseThrow())
			.withDescription(accessor.getDescription())
			.withCodingType(accessor.getCodingType())
			.withOutputPath(globalConfiguration.getOutputPath())
			.withEnumConstants(this.constantGenerator.generateEnumConstants(accessor))
			.build();
		this.codeEmitter.generate(enumData);
		return this.logger.exit(qualifiedName);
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
			final var valueSetResource = this.packageRegistry
				.getUniqueResource(FhirResourceType.VALUE_SET, valueSetURI);
			if (valueSetResource.isEmpty()) {
				throw this.logger
					.throwing(new GeneratorException(
							String.format("Unable to locate resource for ValueSet URI %s", valueSetURI)));
			}
			if (!fhirVersion.equals(valueSetResource.get().getStructureFhirVersionEnum())) {
				throw this.logger
					.throwing(new GeneratorException(
							String.format("FHIR version mismatch for ValueSet URI %s", valueSetURI)));
			}
			final var result = this.accessorProvider.provideValueSetAccessor(valueSetResource.get());
			return this.logger.exit(result);
		} catch (final AmbiguousResourceURIException e) {
			throw this.logger
				.throwing(new GeneratorException(String.format("The ValueSet URI %s is ambiguous", valueSetURI), e));
		}
	}

	/**
	 * Determines the fully-qualified target enum name.
	 *
	 * @param globalConfiguration
	 * @param vsConfiguration
	 * @return
	 * @throws GeneratorException
	 */
	private ClassName determineEnumName(ProcessConfiguration globalConfiguration,
			ValueSetEnumConfiguration vsConfiguration) throws GeneratorException {
		this.logger.entry(vsConfiguration);
		var namespace = "";
		final var localNamespace = vsConfiguration.getTargetNamespace();
		if (localNamespace.isPresent()) {
			namespace = localNamespace.get();
		} else {
			final var globalNamespace = globalConfiguration.getDefaultNamespace();
			if (globalNamespace.isPresent()) {
				namespace = globalNamespace.get();
			} else {
				throw this.logger
					.throwing(new GeneratorException(
							"The target namespace must be specified (either as global default or for each ValueSet individually."));
			}
		}
		final var name = vsConfiguration.getEnumName();
		if (Strings.isNullOrEmpty(name)) {
			throw this.logger.throwing(new GeneratorException("The target enum name must be specified."));
		} else {
			if (!SourceVersion.isName(name)) {
				throw this.logger
					.throwing(new GeneratorException(
							String.format("The target enum name %s is not a valid Java type name.", name)));
			}
		}
		return this.logger.exit(ClassName.get(namespace, name));
	}

}
