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
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Optional;

import javax.inject.Inject;
import javax.inject.Named;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import com.google.common.collect.ImmutableList;

import the.name.space.fhlintstone.accessors.IAccessorProvider;
import the.name.space.fhlintstone.accessors.codesystem.ICodeSystemAccessor;
import the.name.space.fhlintstone.accessors.valueset.IConceptSetComponentAccessor;
import the.name.space.fhlintstone.accessors.valueset.IValueSetAccessor;
import the.name.space.fhlintstone.generator.GeneratorException;
import the.name.space.fhlintstone.packages.AmbiguousResourceURIException;
import the.name.space.fhlintstone.packages.FhirResourceType;
import the.name.space.fhlintstone.packages.IPackageRegistry;

/**
 * Default implementation of {@link IConstantGenerator}.
 */
@Named
public class ConstantGenerator implements IConstantGenerator {

	final XLogger logger = XLoggerFactory.getXLogger(ConstantGenerator.class);

	private final IPackageRegistry packageRegistry;
	private final IAccessorProvider accessorProvider;

	/**
	 * Constructor for dependency injection.
	 *
	 * @param packageRegistry  the {@link IPackageRegistry} to use
	 * @param accessorProvider the {@link IAccessorProvider} to use
	 */
	@Inject
	public ConstantGenerator(IPackageRegistry packageRegistry, IAccessorProvider accessorProvider) {
		super();
		this.packageRegistry = packageRegistry;
		this.accessorProvider = accessorProvider;
	}

	@Override
	public ImmutableList<EnumConstant> generateEnumConstants(IValueSetAccessor valueSetAccessor)
			throws GeneratorException {
		this.logger.entry(valueSetAccessor);
		final var valueSetUrl = valueSetAccessor.getUrl().orElseThrow();
		final var result = new ArrayList<EnumConstant>();
		// TODO consider using expansions if present (the current use cases don't...)
		final var compose = valueSetAccessor.getCompose();
		// see https://www.hl7.org/fhir/valueset.html#compositions on how to interpret
		// the values

		if (compose.isPresent()) {
			final var includes = compose.get().getInclude();
			if (!includes.isEmpty()) {
				generateEnumConstantsForIncludes(valueSetAccessor, includes, result);
			}

			final var excludes = compose.get().getExclude();
			if (!excludes.isEmpty()) {
				// TODO support exclude statements for value sets
				this.logger
					.throwing(new GeneratorException(String
						.format("The ValueSet %s uses exclusions, which are currently not supported", valueSetUrl)));
			}
		}
		return this.logger.exit(ImmutableList.copyOf(result));
	}

	/**
	 * Processes the include statements and generates the corresponding constants.
	 *
	 * @param accessor
	 * @param includes
	 * @param constants
	 * @throws GeneratorException
	 */
	private void generateEnumConstantsForIncludes(IValueSetAccessor accessor,
			ImmutableList<IConceptSetComponentAccessor> includes, ArrayList<EnumConstant> constants)
			throws GeneratorException {
		this.logger.entry();
		final var valueSetUrl = accessor.getUrl().orElseThrow();
		for (final var include : includes) {
			final var valueSets = include.getValueSet();
			if (!valueSets.isEmpty()) {
				// TODO support includes with value sets
				throw this.logger
					.throwing(new GeneratorException(String
						.format("The ValueSet %s includes values from other value sets, which is currently not supported",
								valueSetUrl)));
			}
			final var filters = include.getFilter();
			if (!filters.isEmpty()) {
				// TODO support includes with filters
				throw this.logger
					.throwing(new GeneratorException(String
						.format("The ValueSet %s uses filters, which are currently not supported", valueSetUrl)));
			}
			final var system = include.getSystem();
			if (system.isPresent()) {
				final var codeSystem = loadCodeSystem(accessor, system.get());
				final var valueSetConcepts = include.getConcept();
				if (!valueSetConcepts.isEmpty()) {
					// concept: Only the enumerated codes are selected
					for (final var concept : valueSetConcepts) {
						constants
							.add(EnumConstant
								.builder()
								.withConstantName(convertCodeToConstantName(concept.getCode().orElseThrow()))
								.withCode(concept.getCode().orElseThrow())
								.withDisplay(
										Optional.ofNullable(concept.getDisplay().orElse("(no description available)")))
								.withSystem(codeSystem.getUrl().orElseThrow())
								.build());
					}
				} else {
					// no concept or filter: All codes defined by the code system, independent of
					// code status, are included
					final var codeSystemConcepts = codeSystem.getConcept();
					for (final var concept : codeSystemConcepts) {
						constants
							.add(EnumConstant
								.builder()
								.withConstantName(convertCodeToConstantName(concept.getCode().orElseThrow()))
								.withCode(concept.getCode().orElseThrow())
								.withDisplay(
										Optional.ofNullable(concept.getDisplay().orElse("(no description available)")))
								.withSystem(codeSystem.getUrl().orElseThrow())
								.build());
					}
				}
			}
		}
		this.logger.exit();
	}

	/**
	 * Obtains a code system from the package registry.
	 *
	 * @param accessor
	 * @param systemURL
	 * @return
	 * @throws GeneratorException
	 */
	private ICodeSystemAccessor loadCodeSystem(IValueSetAccessor accessor, String systemURL) throws GeneratorException {
		this.logger.entry(systemURL);
		final var valueSetUrl = accessor.getUrl().orElseThrow();
		Optional<IBaseResource> system = Optional.empty();
		try {
			system = this.packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, new URI(systemURL));
			if (system.isEmpty()) {
				this.logger
					.throwing(new GeneratorException(String
						.format("The ValueSet %s references the CodeSystem %s which is not available", valueSetUrl,
								systemURL)));
			}
		} catch (final AmbiguousResourceURIException e) {
			throw this.logger
				.throwing(new GeneratorException(String
					.format("The ValueSet %s references the CodeSystem %s which is ambiguous", valueSetUrl, systemURL),
						e));
		} catch (final URISyntaxException e) {
			throw this.logger
				.throwing(new GeneratorException(String
					.format("The ValueSet %s uses the invalid CodeSystem reference %s", valueSetUrl, systemURL)));
		}
		return this.logger.exit(this.accessorProvider.provideCodeSystemAccessor(system.orElseThrow()));
	}

	/**
	 * Determines the constant name for the value.
	 *
	 * @param code
	 * @return
	 */
	private String convertCodeToConstantName(String code) {
		// TODO add option to generate constant from display text instead
		// (see e.g. MaritalStatus / http://hl7.org/fhir/ValueSet/marital-status)
		this.logger.entry(code);
		var constantName = code.replaceAll("[-\\.]", "_").toUpperCase();
		final char c = constantName.charAt(0);
		if (c >= '0' && c <= '9') {
			constantName = "_" + constantName;
		}
		return this.logger.exit(constantName);
	}

}
