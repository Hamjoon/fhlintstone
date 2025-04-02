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
import java.util.Objects;
import javax.inject.Inject;
import javax.inject.Named;
import org.fhlintstone.accessors.codesystem.CodeSystemAccessorR4;
import org.fhlintstone.accessors.codesystem.CodeSystemAccessorR4B;
import org.fhlintstone.accessors.codesystem.CodeSystemAccessorR5;
import org.fhlintstone.accessors.codesystem.ICodeSystemAccessor;
import org.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4;
import org.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4B;
import org.fhlintstone.accessors.dependencies.DependencyResourceVisitorR5;
import org.fhlintstone.accessors.dependencies.IDependencyResourceVisitor;
import org.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import org.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import org.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import org.fhlintstone.accessors.structuredefinition.StructureDefinitionAccessorR4;
import org.fhlintstone.accessors.structuredefinition.StructureDefinitionAccessorR4B;
import org.fhlintstone.accessors.structuredefinition.StructureDefinitionAccessorR5;
import org.fhlintstone.accessors.valueset.IValueSetAccessor;
import org.fhlintstone.accessors.valueset.ValueSetAccessorR4;
import org.fhlintstone.accessors.valueset.ValueSetAccessorR4B;
import org.fhlintstone.accessors.valueset.ValueSetAccessorR5;
import org.fhlintstone.process.IContextProvider;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

/**
 * Default implementation of {@link IAccessorProvider}.
 */
@Named
public final class AccessorProvider implements IAccessorProvider {

    final XLogger logger = XLoggerFactory.getXLogger(AccessorProvider.class);

    private final IContextProvider contextProvider;

    /**
     * Constructor for dependency injection.
     *
     * @param contextProvider the {@link IContextProvider} to use
     */
    @Inject
    public AccessorProvider(IContextProvider contextProvider) {
        super();
        this.contextProvider = contextProvider;
    }

    @Override
    public IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource) {
        this.logger.entry(resource);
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
                throw this.logger.throwing(new UnsupportedFHIRVersionException(fhirVersion));
        }
        return this.logger.exit(result);
    }

    @Override
    public IValueSetAccessor provideValueSetAccessor(IBaseResource resource) {
        this.logger.entry(resource);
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
                throw this.logger.throwing(new UnsupportedFHIRVersionException(fhirVersion));
        }
        return this.logger.exit(result);
    }

    @Override
    public ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource) {
        this.logger.entry(resource);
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
                throw this.logger.throwing(new UnsupportedFHIRVersionException(fhirVersion));
        }
        return this.logger.exit(result);
    }

    @Override
    public IDependencyResourceVisitor provideDependencyResourceVisitor() {
        this.logger.entry();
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
                throw this.logger.throwing(new UnsupportedFHIRVersionException(fhirVersion));
        }
        return this.logger.exit(result);
    }

    @Override
    public IFrameworkTypeLocator provideFrameworkTypeLocator() {
        this.logger.entry();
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
                throw this.logger.throwing(new UnsupportedFHIRVersionException(fhirVersion));
        }
        return this.logger.exit(result);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.contextProvider);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final AccessorProvider other = (AccessorProvider) obj;
        return Objects.equals(this.contextProvider, other.contextProvider);
    }
}
