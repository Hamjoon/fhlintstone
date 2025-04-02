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

import com.google.common.collect.ImmutableList;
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
import org.fhlintstone.accessors.codesystem.IConceptDefinitionComponentAccessor;
import org.fhlintstone.accessors.valueset.IConceptReferenceComponentAccessor;
import org.fhlintstone.accessors.valueset.IConceptSetComponentAccessor;
import org.fhlintstone.accessors.valueset.IValueSetAccessor;
import org.fhlintstone.fhir.FhirUtilities;
import org.fhlintstone.generator.GeneratorException;
import org.fhlintstone.packages.AmbiguousResourceURIException;
import org.fhlintstone.packages.FhirResourceType;
import org.fhlintstone.packages.IPackageRegistry;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

/**
 * Default implementation of {@link IConstantGenerator}.
 */
@Named
public class ConstantGenerator implements IConstantGenerator {

    private static final Pattern HYPHEN_DOT_PATTERN = Pattern.compile("[-.]");

    final XLogger logger = XLoggerFactory.getXLogger(ConstantGenerator.class);

    private final IPackageRegistry packageRegistry;
    private final IAccessorProvider accessorProvider;
    private final IFilterCalculator filterCalculator;

    /**
     * Constructor for dependency injection.
     *
     * @param packageRegistry  the {@link IPackageRegistry} to use
     * @param accessorProvider the {@link IAccessorProvider} to use
     * @param filterCalculator the {@link IFilterCalculator} to use
     */
    @Inject
    public ConstantGenerator(
            IPackageRegistry packageRegistry, IAccessorProvider accessorProvider, IFilterCalculator filterCalculator) {
        super();
        this.packageRegistry = packageRegistry;
        this.accessorProvider = accessorProvider;
        this.filterCalculator = filterCalculator;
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
                throw this.logger.throwing(new GeneratorException(String.format(
                        "The ValueSet %s uses exclusions, which are currently not supported", valueSetUrl)));
            }
        }
        return this.logger.exit(ImmutableList.copyOf(result));
    }

    /**
     * Processes the include statements and generates the corresponding constants.
     *
     * @see <a href=
     *      "https://www.hl7.org/fhir/valueset.html#compositions">https://www.hl7.org/fhir/valueset.html#compositions</a>
     *      for the rules implemented.
     *
     * @param accessor The value set to process
     * @param includes The list of includes of the value set
     * @throws GeneratorException If referenced code system or value sets cannot be
     *                            loaded
     * @return A set of the collected enums
     */
    private Set<EnumConstant> generateEnumConstantsForIncludes(
            IValueSetAccessor accessor, ImmutableList<IConceptSetComponentAccessor> includes)
            throws GeneratorException {
        this.logger.entry();
        final var valueSetUrl = accessor.getUrl().orElseThrow();
        final var constants = new HashSet<EnumConstant>();

        for (final var include : includes) {
            final Set<EnumConstant> includeConstants;
            final var valueSetConstants = collectReferencedValueSetConstants(valueSetUrl, include);
            final var codeSystemConstants = collectCodeSystemConstants(valueSetUrl, include);

            final var valueSetReferences = include.getValueSet();
            final var codeSystemReference = include.getSystem();
            // If referenced value sets AND a code system are present, an intersection with
            // the code system must be created
            if (!valueSetReferences.isEmpty() && codeSystemReference.isPresent()) {
                valueSetConstants.retainAll(codeSystemConstants);
                includeConstants = valueSetConstants;
            } else if (codeSystemReference.isPresent()) {
                includeConstants = codeSystemConstants;
            } else {
                includeConstants = valueSetConstants;
            }
            constants.addAll(includeConstants);
        }
        return this.logger.exit(constants);
    }

    /**
     * Collect all enum constants in a concept set by referenced value sets
     *
     * @param valueSetUrl        The URI of the value set being processed
     * @param conceptSetAccessor The conceptSet (i.e. include/exclude) for the value
     *                           set
     * @return A list of enum constants, empty if no referenced value sets are
     *         present
     * @throws GeneratorException If at least one referenced value set cannot be
     *                            loaded from the package registry
     */
    private Set<EnumConstant> collectReferencedValueSetConstants(
            String valueSetUrl, IConceptSetComponentAccessor conceptSetAccessor) throws GeneratorException {
        this.logger.entry(conceptSetAccessor);
        Set<EnumConstant> result = new HashSet<>();

        final var valueSetReferences = conceptSetAccessor.getValueSet();
        if (!valueSetReferences.isEmpty()) {
            var isFirst = true;
            for (final var valueSetReference : valueSetReferences) {
                final var referencedValueSet =
                        loadValueSet(valueSetUrl, valueSetReference.getValue().orElseThrow());
                final var valueSetEnumConstants = new HashSet<>(generateEnumConstants(referencedValueSet));
                // If multiple value sets are present, an intersection must be created
                if (isFirst) {
                    result = valueSetEnumConstants;
                    isFirst = false;
                } else {
                    result.retainAll(valueSetEnumConstants);
                }
            }
        }
        return this.logger.exit(result);
    }

    /**
     * Collect all enum constants in a concept set by the referenced code system.
     * This can either be values defined by filters, concepts, or the whole code
     * system
     *
     * @param valueSetUrl        The URI of the value set being processed
     * @param conceptSetAccessor The conceptSet (i.e. include/exclude) for the value
     *                           set
     * @return A list of enum constants defined by the code system section of the
     *         value set
     * @throws GeneratorException If the referenced code system cannot be loaded
     *                            from the package registry
     */
    private Set<EnumConstant> collectCodeSystemConstants(
            String valueSetUrl, IConceptSetComponentAccessor conceptSetAccessor) throws GeneratorException {
        this.logger.entry(conceptSetAccessor);
        Set<EnumConstant> result = new HashSet<>();

        final var codeSystemUrl = conceptSetAccessor.getSystem();
        if (codeSystemUrl.isPresent()) {
            final var codeSystem = loadCodeSystem(valueSetUrl, codeSystemUrl.get());

            // Only one filters OR concept can be present
            final var filters = conceptSetAccessor.getFilter();
            if (!filters.isEmpty()) {
                var isFirst = true;
                for (final var filter : filters) {
                    final var filteredConcepts =
                            this.filterCalculator.getMatchingConcepts(valueSetUrl, filter, codeSystem);
                    final var filterEnumConstants =
                            getConstantsFromConcepts(List.of(), filteredConcepts, codeSystemUrl.get());
                    // If multiple filters are present, an intersection must be created
                    if (isFirst) {
                        result = filterEnumConstants;
                        isFirst = false;
                    } else {
                        result.retainAll(filterEnumConstants);
                    }
                }
            } else {
                final var valueSetConcepts = conceptSetAccessor.getConcept();

                if (!valueSetConcepts.isEmpty()) {
                    // concept: Only the enumerated codes are selected
                    result = getConstantsFromConcepts(valueSetConcepts, List.of(), codeSystemUrl.get());
                } else {
                    // no concept or filter: All codes defined by the code system, independent of
                    // code status, are included
                    // Flatten the code system concepts for enum generation
                    // By default a hierarchical code system is only returning the first layer
                    final var codeSystemConcepts = FhirUtilities.flattenConceptHierarchy(codeSystem.getConcept());
                    result = getConstantsFromConcepts(List.of(), codeSystemConcepts, codeSystemUrl.get());
                }
            }
        }
        return this.logger.exit(result);
    }

    /**
     * Generate enum constants for all value set and code system concepts provided
     *
     * @param valueSetConcepts   The list of value set concepts
     * @param codeSystemConcepts The list of code system concepts. The concepts must
     *                           be flattened.
     * @param codeSystemUrl      The URI of the code system of the value set
     * @return A set of the collected constants
     */
    private Set<EnumConstant> getConstantsFromConcepts(
            List<IConceptReferenceComponentAccessor> valueSetConcepts,
            List<IConceptDefinitionComponentAccessor> codeSystemConcepts,
            String codeSystemUrl) {
        this.logger.entry(valueSetConcepts, codeSystemConcepts);
        final Set<EnumConstant> constants = new HashSet<>();

        for (final var concept : valueSetConcepts) {
            constants.add(EnumConstant.builder()
                    .withConstantName(
                            convertCodeToConstantName(concept.getCode().orElseThrow()))
                    .withCode(concept.getCode().orElseThrow())
                    .withDisplay(Optional.of(concept.getDisplay().orElse("(no description available)")))
                    .withSystem(codeSystemUrl)
                    .build());
        }

        for (final var concept : codeSystemConcepts) {
            constants.add(EnumConstant.builder()
                    .withConstantName(
                            convertCodeToConstantName(concept.getCode().orElseThrow()))
                    .withCode(concept.getCode().orElseThrow())
                    .withDisplay(Optional.of(concept.getDisplay().orElse("(no description available)")))
                    .withSystem(codeSystemUrl)
                    .build());
        }
        return this.logger.exit(constants);
    }

    /**
     * Obtains a code system from the package registry.
     *
     * @param valueSetUrl   The URI of the value set in processing
     * @param codeSystemUrl The URI of the code system to load
     * @return The loaded code system
     * @throws GeneratorException If the code system cannot be loaded
     */
    private ICodeSystemAccessor loadCodeSystem(String valueSetUrl, String codeSystemUrl) throws GeneratorException {
        this.logger.entry(codeSystemUrl);
        final var codeSystem = loadResource(valueSetUrl, codeSystemUrl, FhirResourceType.CODE_SYSTEM);
        return this.logger.exit(this.accessorProvider.provideCodeSystemAccessor(codeSystem));
    }

    /**
     * Obtains a value set from the package registry.
     *
     * @param valueSetUrl           The URI of the value set in processing
     * @param referencedValueSetUrl The URI of the referenced value set to load
     * @return The loaded value set
     * @throws GeneratorException If the referenced value set cannot be loaded
     */
    private IValueSetAccessor loadValueSet(String valueSetUrl, String referencedValueSetUrl) throws GeneratorException {
        this.logger.entry(referencedValueSetUrl);
        final var valueSet = loadResource(valueSetUrl, referencedValueSetUrl, FhirResourceType.VALUE_SET);
        return this.logger.exit(this.accessorProvider.provideValueSetAccessor(valueSet));
    }

    /**
     * Loads a generic resource from the package registry.
     *
     * @param valueSetUrl  The URI of the value set in processing
     * @param resourceUrl  The URI of the resource to load
     * @param resourceType The type of the resource to load
     * @return The loaded resource
     * @throws GeneratorException If the resource cannot be loaded
     */
    private IBaseResource loadResource(String valueSetUrl, String resourceUrl, FhirResourceType resourceType)
            throws GeneratorException {
        Optional<IBaseResource> resource;
        try {
            resource = this.packageRegistry.getUniqueResource(resourceType, new URI(resourceUrl));
            if (resource.isEmpty()) {
                throw this.logger.throwing(new GeneratorException(String.format(
                        "The ValueSet %s references the %s %s which is not available",
                        valueSetUrl, resourceType, resourceUrl)));
            }
        } catch (final AmbiguousResourceURIException e) {
            throw this.logger.throwing(new GeneratorException(
                    String.format(
                            "The ValueSet %s references the %s %s which is ambiguous",
                            valueSetUrl, resourceType, resourceUrl),
                    e));
        } catch (final URISyntaxException e) {
            throw this.logger.throwing(new GeneratorException(
                    String.format(
                            "The ValueSet %s uses the invalid %s reference %s", valueSetUrl, resourceType, resourceUrl),
                    e));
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
