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
package org.fhlintstone.accessors;

import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import java.net.URI;
import javax.inject.Inject;
import javax.inject.Named;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.extern.slf4j.XSlf4j;
import org.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4;
import org.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4B;
import org.fhlintstone.accessors.dependencies.DependencyResourceVisitorR5;
import org.fhlintstone.accessors.dependencies.IDependencyResourceVisitor;
import org.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import org.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import org.fhlintstone.accessors.model.CodeSystemAccessorR4;
import org.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import org.fhlintstone.accessors.model.CodeSystemAccessorR5;
import org.fhlintstone.accessors.model.ICodeSystemAccessor;
import org.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.fhlintstone.accessors.model.IValueSetAccessor;
import org.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import org.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import org.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import org.fhlintstone.accessors.model.ValueSetAccessorR4;
import org.fhlintstone.accessors.model.ValueSetAccessorR4B;
import org.fhlintstone.accessors.model.ValueSetAccessorR5;
import org.fhlintstone.packages.AmbiguousResourceURIException;
import org.fhlintstone.packages.IPackageRegistry;
import org.fhlintstone.process.IContextProvider;
import org.hl7.fhir.instance.model.api.IBaseResource;

/**
 * Default implementation of {@link IAccessorProvider}.
 */
@Named
@EqualsAndHashCode
@XSlf4j
public final class AccessorProvider implements IAccessorProvider {

    @Getter(AccessLevel.PRIVATE)
    private final IContextProvider contextProvider;

    @Getter(AccessLevel.PRIVATE)
    private final IPackageRegistry packageRegistry;

    /**
     * Constructor for dependency injection.
     *
     * @param contextProvider the {@link IContextProvider} to use
     * @param packageRegistry the {@link IPackageRegistry} to use
     */
    @Inject
    public AccessorProvider(IContextProvider contextProvider, IPackageRegistry packageRegistry) {
        super();
        this.contextProvider = contextProvider;
        this.packageRegistry = packageRegistry;
    }

    @Override
    public IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource) {
        logger.entry(resource);
        IStructureDefinitionAccessor result;
        final FhirVersionEnum fhirVersion =
                this.contextProvider.getFhirVersion().orElseThrow();
        switch (fhirVersion) {
            case R4:
                result = new StructureDefinitionAccessorR4(resource);
                break;
            case R4B:
                result = new StructureDefinitionAccessorR4B(resource);
                break;
            case R5:
                result = new StructureDefinitionAccessorR5(resource);
                break;
            default:
                throw logger.throwing(new UnsupportedFHIRVersionException(fhirVersion));
        }
        return logger.exit(result);
    }

    @Override
    public IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws UnresolvableURIException {
        logger.entry(uri);
        final var resource = resolveResource(uri);
        final var accessor = provideStructureDefinitionAccessor(resource);
        return logger.exit(accessor);
    }

    @Override
    public IValueSetAccessor provideValueSetAccessor(IBaseResource resource) {
        logger.entry(resource);
        IValueSetAccessor result;
        final FhirVersionEnum fhirVersion =
                this.contextProvider.getFhirVersion().orElseThrow();
        switch (fhirVersion) {
            case R4:
                result = new ValueSetAccessorR4(resource);
                break;
            case R4B:
                result = new ValueSetAccessorR4B(resource);
                break;
            case R5:
                result = new ValueSetAccessorR5(resource);
                break;
            default:
                throw logger.throwing(new UnsupportedFHIRVersionException(fhirVersion));
        }
        return logger.exit(result);
    }

    @Override
    public IValueSetAccessor provideValueSetAccessor(URI uri) throws UnresolvableURIException {
        logger.entry(uri);
        final var resource = resolveResource(uri);
        final var accessor = provideValueSetAccessor(resource);
        return logger.exit(accessor);
    }

    @Override
    public ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource) {
        logger.entry(resource);
        ICodeSystemAccessor result;
        final FhirVersionEnum fhirVersion =
                this.contextProvider.getFhirVersion().orElseThrow();
        switch (fhirVersion) {
            case R4:
                result = new CodeSystemAccessorR4(resource);
                break;
            case R4B:
                result = new CodeSystemAccessorR4B(resource);
                break;
            case R5:
                result = new CodeSystemAccessorR5(resource);
                break;
            default:
                throw logger.throwing(new UnsupportedFHIRVersionException(fhirVersion));
        }
        return logger.exit(result);
    }

    @Override
    public ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws UnresolvableURIException {
        logger.entry(uri);
        final var resource = resolveResource(uri);
        final var accessor = provideCodeSystemAccessor(resource);
        return logger.exit(accessor);
    }

    @Override
    public IDependencyResourceVisitor provideDependencyResourceVisitor() {
        logger.entry();
        // TODO #37 cache these instances - do not create a new instance every time
        IDependencyResourceVisitor result;
        final FhirVersionEnum fhirVersion =
                this.contextProvider.getFhirVersion().orElseThrow();
        switch (fhirVersion) {
            case R4:
                result = new DependencyResourceVisitorR4();
                break;
            case R4B:
                result = new DependencyResourceVisitorR4B();
                break;
            case R5:
                result = new DependencyResourceVisitorR5();
                break;
            default:
                throw logger.throwing(new UnsupportedFHIRVersionException(fhirVersion));
        }
        return logger.exit(result);
    }

    @Override
    public IFrameworkTypeLocator provideFrameworkTypeLocator() {
        logger.entry();
        IFrameworkTypeLocator result;
        // TODO #37 cache these instances - do not create a new instance every time
        final FhirVersionEnum fhirVersion =
                this.contextProvider.getFhirVersion().orElseThrow();
        switch (fhirVersion) {
            case R4:
                result = new FrameworkTypeLocatorR4(this.contextProvider);
                break;
                // TODO #15 provide type locator for release R4B
                // TODO #15 provide type locator for release R5
            default:
                throw logger.throwing(new UnsupportedFHIRVersionException(fhirVersion));
        }
        return logger.exit(result);
    }

    private IBaseResource resolveResource(URI uri) {
        logger.entry(uri);
        try {
            final var resource = this.packageRegistry.getUniqueResource(uri);
            if (!resource.isPresent()) {
                throw logger.throwing(
                        new UnresolvableURIException(String.format("Resource URI %s cannot be resolved", uri)));
            }
            return logger.exit(resource.get());
        } catch (final AmbiguousResourceURIException e) {
            throw logger.throwing(new UnresolvableURIException(String.format("Resource URI %s is not unique", uri), e));
        }
    }

    @SuppressWarnings("java:S4738") // Java supplier does not support memoization
    private final Supplier<IAccessorCache> cacheSupplier = Suppliers.memoize(() -> {
        logger.entry();
        IAccessorCache result;
        final FhirVersionEnum fhirVersion =
                getContextProvider().getFhirVersion().orElseThrow();
        switch (fhirVersion) {
            case R4:
                result = new AccessorCacheR4();
                break;
            case R4B:
                result = new AccessorCacheR4B();
                break;
            case R5:
                result = new AccessorCacheR5();
                break;
            default:
                throw logger.throwing(new UnsupportedFHIRVersionException(fhirVersion));
        }
        return logger.exit(result);
    });
}
