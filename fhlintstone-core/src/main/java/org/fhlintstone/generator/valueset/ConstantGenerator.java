package org.fhlintstone.generator.valueset;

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
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

import javax.inject.Inject;
import javax.inject.Named;

import org.fhlintstone.accessors.IAccessorProvider;
import org.fhlintstone.accessors.codesystem.ICodeSystemAccessor;
import org.fhlintstone.accessors.valueset.IConceptReferenceComponentAccessor;
import org.fhlintstone.accessors.valueset.IConceptSetComponentAccessor;
import org.fhlintstone.accessors.valueset.IValueSetAccessor;
import org.fhlintstone.generator.GeneratorException;
import org.fhlintstone.packages.AmbiguousResourceURIException;
import org.fhlintstone.packages.FhirResourceType;
import org.fhlintstone.packages.IPackageRegistry;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import com.google.common.collect.ImmutableList;

/**
 * Default implementation of {@link IConstantGenerator}.
 */
@Named
public class ConstantGenerator implements IConstantGenerator {

	private static final Pattern HYPHEN_DOT_PATTERN = Pattern.compile("[-.]");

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
		Set<EnumConstant> result = Set.of();
		// TODO #19 consider using expansions if present (the current use cases
		// don't...)
		final var compose = valueSetAccessor.getCompose();
		// see https://www.hl7.org/fhir/valueset.html#compositions on how to interpret
		// the values

		if (compose.isPresent()) {
			final var includes = compose.get().getInclude();
			if (!includes.isEmpty()) {
				result = generateEnumConstantsForIncludes(valueSetAccessor, includes);
			}

			final var excludes = compose.get().getExclude();
			if (!excludes.isEmpty()) {
				// TODO #18 support exclude statements for value sets
				throw this.logger
					.throwing(new GeneratorException(String
						.format("The ValueSet %s uses exclusions, which are currently not supported", valueSetUrl)));
			}
		}
		return this.logger.exit(ImmutableList.copyOf(result));
	}

	/**
	 * Processes the include statements and generates the corresponding constants.
	 * @see <a href="https://www.hl7.org/fhir/valueset.html#compositions">https://www.hl7.org/fhir/valueset.html#compositions</a>
	 * for the rules implemented.
	 *
	 * @param accessor
	 * @param includes
	 * @throws GeneratorException
	 * @return A set of the collected enums
	 */
	private Set<EnumConstant> generateEnumConstantsForIncludes(IValueSetAccessor accessor,
			ImmutableList<IConceptSetComponentAccessor> includes)
			throws GeneratorException {
		this.logger.entry();
		final var valueSetUrl = accessor.getUrl().orElseThrow();
		var constants = new HashSet<EnumConstant>();

		for (final var include : includes) {
			final var includeValueSets = include.getValueSet();
			Set<EnumConstant> includeConstants = Set.of();
			var isFirstCollection = true;
			if (!includeValueSets.isEmpty()) {
				for (final var valueSetReference : includeValueSets) {
					final var referencedValueSet = loadValueSet(valueSetUrl, valueSetReference.getValue().orElseThrow());
					final var valueSetEnumConstants = new HashSet<>(generateEnumConstants(referencedValueSet));
					if (isFirstCollection) {
						includeConstants = valueSetEnumConstants;
						isFirstCollection = false;
					}
					//create an intersection of the values in both value sets
					else includeConstants.retainAll(valueSetEnumConstants);
				}
			}
			final var filters = include.getFilter();
			if (!filters.isEmpty()) {
				// TODO #21 support includes with filters
				throw this.logger
					.throwing(new GeneratorException(String
						.format("The ValueSet %s uses filters, which are currently not supported", valueSetUrl)));
			}
			final var system = include.getSystem();
			if (system.isPresent()) {
				final var codeSystemEnumConstants = collectCodeSystemEnumConstants(
						valueSetUrl, include.getConcept(), system.get()
				);
				if (isFirstCollection) {
					includeConstants = codeSystemEnumConstants;
				}
				//create an intersection of the values in all value sets and the code system
				else includeConstants.retainAll(codeSystemEnumConstants);
			}
			constants.addAll(includeConstants);
		}
		return this.logger.exit(constants);
	}

	/**
	 * Add all constants defined by the code system in a value sets
	 * If concepts are defined in the value all of them are used, otherwise all codes from the code system are used
	 *
	 * @param valueSetUrl The URI string of the value set that is worked on
	 * @param valueSetConcepts The list of value set concepts
	 * @param codeSystemUri The URI of the code system of the value set
	 * @throws GeneratorException
	 * @return A set of the collected constants
	 */
	private Set<EnumConstant> collectCodeSystemEnumConstants(
			String valueSetUrl, List<IConceptReferenceComponentAccessor> valueSetConcepts, String codeSystemUri
	)  throws GeneratorException {
		final var codeSystem = loadCodeSystem(valueSetUrl, codeSystemUri);
		Set<EnumConstant> constants = new HashSet<>();

		if (!valueSetConcepts.isEmpty()) {
			// concept: Only the enumerated codes are selected
			for (final var concept : valueSetConcepts) {
				constants
						.add(EnumConstant
								.builder()
								.withConstantName(convertCodeToConstantName(concept.getCode().orElseThrow()))
								.withCode(concept.getCode().orElseThrow())
								.withDisplay(
										Optional.of(concept.getDisplay().orElse("(no description available)")))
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
										Optional.of(concept.getDisplay().orElse("(no description available)")))
								.withSystem(codeSystem.getUrl().orElseThrow())
								.build());
			}
		}
		return constants;
	}

	/**
	 * Obtains a code system from the package registry.
	 *
	 * @param valueSetUrl
	 * @param codeSystemUrl
	 * @return
	 * @throws GeneratorException
	 */
	private ICodeSystemAccessor loadCodeSystem(String valueSetUrl, String codeSystemUrl) throws GeneratorException {
		this.logger.entry(codeSystemUrl);
		final var codeSystem = loadResource(valueSetUrl, codeSystemUrl, FhirResourceType.CODE_SYSTEM);
		return this.logger.exit(this.accessorProvider.provideCodeSystemAccessor(codeSystem));
	}

	/**
	 * Obtains a value set from the package registry.
	 *
	 * @param valueSetUrl
	 * @param referencedValueSetUrl
	 * @return
	 * @throws GeneratorException
	 */
	private IValueSetAccessor loadValueSet(String valueSetUrl, String referencedValueSetUrl) throws GeneratorException {
		this.logger.entry(referencedValueSetUrl);
		final var valueSet = loadResource(valueSetUrl, referencedValueSetUrl, FhirResourceType.VALUE_SET);
		return this.logger.exit(this.accessorProvider.provideValueSetAccessor(valueSet));
	}

	/**
	 * Loads a generic resource from the package registry.
	 *
	 * @param valueSetUrl
	 * @param resourceUrl
	 * @param resourceType
	 * @return
	 * @throws GeneratorException
	 */
	private IBaseResource loadResource(String valueSetUrl, String resourceUrl, FhirResourceType resourceType)
			throws GeneratorException {
		Optional<IBaseResource> resource;
		try {
			resource = this.packageRegistry.getUniqueResource(resourceType, new URI(resourceUrl));
			if (resource.isEmpty()) {
				throw this.logger
						.throwing(new GeneratorException(String
								.format("The ValueSet %s references the %s %s which is not available", valueSetUrl,
										resourceType, resourceUrl)));
			}
		} catch (final AmbiguousResourceURIException e) {
			throw this.logger
					.throwing(new GeneratorException(String
							.format("The ValueSet %s references the %s %s which is ambiguous", valueSetUrl, resourceType,
									resourceUrl), e));
		} catch (final URISyntaxException e) {
			throw this.logger
					.throwing(new GeneratorException(String
							.format("The ValueSet %s uses the invalid %s reference %s", valueSetUrl, resourceType, resourceUrl), e));
		}
		return this.logger.exit(resource.orElseThrow());
	}

	/**
	 * Determines the constant name for the value.
	 *
	 * @param code
	 * @return
	 */
	private String convertCodeToConstantName(String code) {
		// TODO #9 add option to generate constant from display text instead
		// (see e.g. MaritalStatus / http://hl7.org/fhir/ValueSet/marital-status)
		this.logger.entry(code);
		var constantName = HYPHEN_DOT_PATTERN.matcher(code).replaceAll("_").toUpperCase();
		final char c = constantName.charAt(0);
		if (c >= '0' && c <= '9') {
			constantName = "_" + constantName;
		}
		return this.logger.exit(constantName);
	}
}
