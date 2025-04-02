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
package org.fhlintstone.fhir;

import ca.uhn.fhir.model.api.annotation.Block;
import ca.uhn.fhir.model.api.annotation.DatatypeDef;
import ca.uhn.fhir.model.api.annotation.ResourceDef;
import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import java.net.URI;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import javax.inject.Inject;
import javax.inject.Named;
import org.fhlintstone.accessors.IAccessorProvider;
import org.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import org.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import org.fhlintstone.generator.GeneratorException;
import org.fhlintstone.packages.AmbiguousResourceURIException;
import org.fhlintstone.packages.FhirResourceType;
import org.fhlintstone.packages.IPackageRegistry;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

/**
 * Default implementation of {@link IStructureDefinitionIntrospector}.
 */
@Named
public class StructureDefinitionIntrospector implements IStructureDefinitionIntrospector {

    final XLogger logger = XLoggerFactory.getXLogger(StructureDefinitionIntrospector.class);

    private final IAccessorProvider accessorProvider;
    private final IPackageRegistry packageRegistry;

    /**
     * Constructor for dependency injection.
     *
     * @param accessorProvider the {@link IAccessorProvider} to use
     * @param packageRegistry  the {@link IPackageRegistry} to use
     */
    @Inject
    public StructureDefinitionIntrospector(IAccessorProvider accessorProvider, IPackageRegistry packageRegistry) {
        super();
        this.accessorProvider = accessorProvider;
        this.packageRegistry = packageRegistry;
    }

    private IAccessorProvider getAccessorProvider() {
        return this.accessorProvider;
    }

    private final LoadingCache<IStructureDefinitionAccessor, ExtensionType> extensionTypeCache =
            CacheBuilder.newBuilder().build(new CacheLoader<IStructureDefinitionAccessor, ExtensionType>() {
                @Override
                public ExtensionType load(IStructureDefinitionAccessor accessor) throws Exception {
                    return getExtensionTypeForCache(accessor);
                }
            });

    @Override
    public ExtensionType getExtensionType(IStructureDefinitionAccessor accessor) throws GeneratorException {
        try {
            return this.extensionTypeCache.get(accessor);
        } catch (final ExecutionException e) {
            throw new GeneratorException(
                    String.format(
                            "Unable to determine extension type of StructureDefinition %s",
                            accessor.getName().orElseThrow()),
                    e);
        }
    }

    private ExtensionType getExtensionTypeForCache(IStructureDefinitionAccessor accessor) {
        this.logger.entry(accessor);
        final var url = accessor.getUrl()
                .orElseThrow(() -> this.logger.throwing(
                        new IllegalArgumentException("Unable to determine URL of StructureDefinition")));
        final var type = accessor.getType()
                .orElseThrow(() -> this.logger.throwing(
                        new IllegalArgumentException("Unable to determine type of StructureDefinition")));
        if (type.equals("Extension")) {

            final var snapshot = accessor.getSnapshot();
            final var differential = accessor.getDifferential();
            if (snapshot.isPresent()) {
                return this.logger.exit(getExtensionTypeFromSnapshot(accessor));
            } else if (differential.isPresent()) {
                return this.logger.exit(getExtensionTypeFromDifferential(accessor));
            } else {
                throw new IllegalArgumentException(
                        String.format("StructureDefinition %s does not have snapshot or differential view", url));
            }
        } else {
            return this.logger.exit(ExtensionType.NONE);
        }
    }

    private ExtensionType getExtensionTypeFromSnapshot(IStructureDefinitionAccessor accessor) {
        this.logger.entry(accessor);
        final var url = accessor.getUrl().orElseThrow();
        final var elements = accessor.getSnapshot().orElseThrow().getElement();
        if (elements.isEmpty()) {
            throw this.logger.throwing(
                    new IllegalStateException(String.format("StructureDefinition %s has empty snapshot", url)));
        } else {
            // https://hl7.org/fhir/elementdefinition.html#min-max:
            // "In StructureDefinition.snapshot: min and max are always required" -
            // hence the liberal use of .orElseThrow
            final var extensionsElement = elements.stream()
                    .filter(e -> e.getId().orElseThrow().equals("Extension.extension"))
                    .findFirst()
                    .orElseThrow(() -> this.logger.throwing(new IllegalArgumentException(
                            String.format("Extension.extension is missing in StructureDefinition %s", url))));
            final var valueElement = elements.stream()
                    .filter(e -> e.getId().orElseThrow().equals("Extension.value[x]"))
                    .findFirst()
                    .orElseThrow(() -> this.logger.throwing(new IllegalArgumentException(
                            String.format("Extension.value[x] is missing in StructureDefinition %s", url))));
            final var maxExtensions = extensionsElement.getMax().orElseThrow();
            final var maxValues = valueElement.getMax().orElseThrow();
            return mapMaxValuesToExtensionType(url, maxExtensions, maxValues);
        }
    }

    private ExtensionType getExtensionTypeFromDifferential(IStructureDefinitionAccessor accessor) {
        this.logger.entry(accessor);
        final var url = accessor.getUrl().orElseThrow();
        final var elements = accessor.getDifferential().orElseThrow().getElement();
        if (elements.isEmpty()) {
            throw this.logger.throwing(
                    new IllegalStateException(String.format("StructureDefinition %s has empty differential", url)));
        } else {
            // https://hl7.org/fhir/elementdefinition.html#min-max:
            // "If there is no StructureDefinition.baseDefinition: min and max are always
            // required. Otherwise, in StructureDefinition.differential: min and max are
            // always optional; if they are not present, they default to the min and max
            // from the base definition."

            // FIXME #6 implement the min/max access logic documented above
            // for now, the values from Extension and Element are hard-coded here

            final var extensionsElement = elements.stream()
                    .filter(e -> e.getId().orElseThrow().equals("Extension.extension"))
                    .findFirst();
            final var maxExtensions = extensionsElement.isPresent()
                    ? extensionsElement.get().getMax().orElse("*")
                    : "*";

            final var valueElement = elements.stream()
                    .filter(e -> e.getId().orElseThrow().equals("Extension.value[x]"))
                    .findFirst();
            final var maxValues =
                    valueElement.isPresent() ? valueElement.get().getMax().orElse("1") : "1";

            return mapMaxValuesToExtensionType(url, maxExtensions, maxValues);
        }
    }

    private ExtensionType mapMaxValuesToExtensionType(String url, final String maxExtensions, final String maxValues) {
        // simple extensions have the value[x] element unrestricted and the extension
        // element restricted to ..0
        if (!maxValues.equals("0") && maxExtensions.equals("0")) {
            return this.logger.exit(ExtensionType.SIMPLE);
        }

        // complex extensions have the value[x] element restricted to ..0 and an
        // unrestricted extension element
        if (maxValues.equals("0") && !maxExtensions.equals("0")) {
            return this.logger.exit(ExtensionType.COMPLEX);
        }

        // any other constellation should not occur
        throw this.logger.throwing(new IllegalStateException(
                String.format("Unable to determine whether extension %s is simple or complex", url)));
    }

    @Override
    public Optional<ClassAnnotation> getClassAnnotationForFrameworkType(final TypeName frameworkType) {
        this.logger.entry(frameworkType);
        Optional<ClassAnnotation> classAnnotation = Optional.empty();
        if (frameworkType instanceof final ClassName frameworkClass) {
            final String frameworkClassName = frameworkClass.reflectionName();
            try {
                final var theClass = Class.forName(frameworkClassName);
                if (theClass.getAnnotation(ResourceDef.class) != null) {
                    classAnnotation = Optional.of(ClassAnnotation.RESOURCE);
                } else if (theClass.getAnnotation(DatatypeDef.class) != null) {
                    classAnnotation = Optional.of(ClassAnnotation.DATATYPE);
                } else if (theClass.getAnnotation(Block.class) != null) {
                    classAnnotation = Optional.of(ClassAnnotation.BLOCK);
                }
            } catch (final ClassNotFoundException e) {
                this.logger.warn(
                        "Unable to load framework class {}, assuming no annotation present", frameworkClassName, e);
            }
        } else {
            this.logger.warn("Unable to handle framework type {}, assuming no annotation present", frameworkType);
        }
        return this.logger.exit(classAnnotation);
    }

    @SuppressWarnings("java:S4738") // Java supplier does not support memoization
    private final Supplier<IFrameworkTypeLocator> frameworkTypeLocatorSupplier = Suppliers.memoize(() -> {
        return this.getAccessorProvider().provideFrameworkTypeLocator();
    });

    @Override
    public Optional<ClassAnnotation> getClassAnnotation(IStructureDefinitionAccessor structureDefinition)
            throws GeneratorException {
        this.logger.entry(structureDefinition);
        if (getExtensionType(structureDefinition) != ExtensionType.NONE) {
            // If this element is an extension, for now always generate a @Block annotation.
            return this.logger.exit(Optional.of(ClassAnnotation.BLOCK));
        } else {
            // Inherit the annotation type from the parent type. In order to do so, we need
            // to trace back (possibly through multiple levels of derivation) to its
            // framework type.
            return this.logger.exit(getClassAnnotationRecursively(structureDefinition));
        }
    }

    private Optional<ClassAnnotation> getClassAnnotationRecursively(IStructureDefinitionAccessor structureDefinition)
            throws GeneratorException {
        this.logger.entry(structureDefinition);
        // check whether the StructureDefinition is represented by a framework type
        final var structureDefinitionURI =
                URI.create(structureDefinition.getUrl().orElseThrow());
        final var frameworkType =
                this.frameworkTypeLocatorSupplier.get().determineFrameworkType(structureDefinitionURI);
        if (frameworkType.isPresent()) {
            return this.logger.exit(getClassAnnotationForFrameworkType(frameworkType.get()));
        } else {
            // not a framework type - check the base definition
            final var baseDefinition = structureDefinition.getBaseDefinition();
            if (baseDefinition.isEmpty()) {
                this.logger.warn(
                        "Unable to determine class annotation for {} because the StructureDefinition does not have a baseDefinition",
                        structureDefinition.getUrl().orElse("(unknown)"));
                return this.logger.exit(Optional.empty());
            } else {
                // check whether the base type is a framework type
                final var baseDefinitionURI = URI.create(baseDefinition.get());
                final var baseFrameworkType =
                        this.frameworkTypeLocatorSupplier.get().determineFrameworkType(baseDefinitionURI);
                if (baseFrameworkType.isPresent()) {
                    return this.logger.exit(getClassAnnotationForFrameworkType(baseFrameworkType.get()));
                } else {
                    // nope - get the accessor for the base and move on to the next iteration
                    try {
                        final var baseResource = this.packageRegistry.getUniqueResource(
                                FhirResourceType.STRUCTURE_DEFINITION, baseDefinitionURI);
                        if (baseResource.isPresent()) {
                            final var baseAccessor =
                                    this.accessorProvider.provideStructureDefinitionAccessor(baseResource.get());
                            return this.logger.exit(getClassAnnotationRecursively(baseAccessor));
                        } else {
                            this.logger.warn(
                                    "Unable to determine class annotation for {} because {} cannot be resolved",
                                    structureDefinition.getUrl().orElse("(unknown)"),
                                    baseDefinitionURI);
                            return this.logger.exit(Optional.empty());
                        }
                    } catch (final AmbiguousResourceURIException e) {
                        throw this.logger.throwing(new GeneratorException(
                                String.format(
                                        "Ambiguous resource encountered when resolving bases of StructureDefinition %s",
                                        structureDefinition.getUrl().orElse("(unknown)")),
                                e));
                    }
                }
            }
        }
    }
}
