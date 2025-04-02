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
package org.fhlintstone.accessors.structuredefinition;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import org.fhlintstone.accessors.extension.ExtensionAccessorR4B;
import org.fhlintstone.accessors.extension.IExtensionAccessor;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

/**
 * Implementation of {@link IStructureDefinitionAccessor} for FHIR version R4B.
 * i.e. wrapping {@link StructureDefinition}.
 */
public final class StructureDefinitionAccessorR4B implements IStructureDefinitionAccessor {

    final XLogger logger = XLoggerFactory.getXLogger(StructureDefinitionAccessorR4B.class);

    private final StructureDefinition structureDefinition;

    /**
     * Casting constructor.
     *
     * @param resource the resource (assumed to be a {@link StructureDefinition})
     */
    public StructureDefinitionAccessorR4B(IBaseResource resource) {
        if (resource instanceof final StructureDefinition sd) {
            this.structureDefinition = sd;
        } else {
            throw new IllegalArgumentException(String.format(
                    "Expected type org.hl7.fhir.r4b.model.StructureDefinition, actual type %s",
                    resource.getClass().getCanonicalName()));
        }
    }

    /**
     * Returns the wrapped {@link StructureDefinition}. Do not use outside of the
     * accessor packages.
     *
     * @return the wrapped {@link StructureDefinition}
     */
    public StructureDefinition getStructureDefinition() {
        return this.structureDefinition;
    }

    @Override
    public Optional<String> getName() {
        if (this.structureDefinition.hasName()) {
            return Optional.of(this.structureDefinition.getName());
        } else {
            return Optional.empty();
        }
    }

    @Override
    public Optional<String> getUrl() {
        if (this.structureDefinition.hasUrl()) {
            return Optional.of(this.structureDefinition.getUrl());
        } else {
            return Optional.empty();
        }
    }

    @Override
    public Optional<String> getDescription() {
        if (this.structureDefinition.hasDescription()) {
            return Optional.of(this.structureDefinition.getDescription());
        } else {
            return Optional.empty();
        }
    }

    @Override
    public Optional<String> getType() {
        if (this.structureDefinition.hasType()) {
            return Optional.of(this.structureDefinition.getType());
        } else {
            return Optional.empty();
        }
    }

    @Override
    public Optional<String> getBaseDefinition() {
        if (this.structureDefinition.hasBaseDefinition()) {
            return Optional.of(this.structureDefinition.getBaseDefinition());
        } else {
            return Optional.empty();
        }
    }

    @SuppressWarnings("java:S4738") // Java supplier does not support memoization
    private final Supplier<IStructureDefinitionSnapshotComponentAccessor> snapshotSupplier =
            Suppliers.memoize(() -> new StructureDefinitionSnapshotComponentAccessorR4B(this.getStructureDefinition()));

    @Override
    public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot() {
        if (this.structureDefinition.hasDescription()) {
            return Optional.of(this.snapshotSupplier.get());
        } else {
            return Optional.empty();
        }
    }

    @SuppressWarnings("java:S4738") // Java supplier does not support memoization
    private final Supplier<IStructureDefinitionDifferentialComponentAccessor> differentialSupplier = Suppliers.memoize(
            () -> new StructureDefinitionDifferentialComponentAccessorR4B(this.getStructureDefinition()));

    @Override
    public Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential() {
        if (this.structureDefinition.hasDescription()) {
            return Optional.of(this.differentialSupplier.get());
        } else {
            return Optional.empty();
        }
    }

    @SuppressWarnings("java:S4738") // Java supplier does not support memoization
    private final Supplier<ImmutableList<IExtensionAccessor>> extensionsSupplier = Suppliers.memoize(() -> {
        if (getStructureDefinition().hasExtension()) {
            return ImmutableList.copyOf(getStructureDefinition().getExtension().stream()
                    .map(ext -> new ExtensionAccessorR4B(ext))
                    .collect(Collectors.toList()));
        } else {
            return ImmutableList.of();
        }
    });

    @Override
    public ImmutableList<IExtensionAccessor> getExtensions() {
        return this.extensionsSupplier.get();
    }

    @SuppressWarnings("java:S4738") // Java supplier does not support memoization
    private final Supplier<ImmutableList<IExtensionAccessor>> modifierExtensionsSupplier = Suppliers.memoize(() -> {
        if (getStructureDefinition().hasModifierExtension()) {
            return ImmutableList.copyOf(getStructureDefinition().getModifierExtension().stream()
                    .map(ext -> new ExtensionAccessorR4B(ext))
                    .collect(Collectors.toList()));
        } else {
            return ImmutableList.of();
        }
    });

    @Override
    public ImmutableList<IExtensionAccessor> getModifierExtensions() {
        return this.modifierExtensionsSupplier.get();
    }

    @Override
    public String toString() {
        return this.structureDefinition.toString();
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.structureDefinition);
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
        final StructureDefinitionAccessorR4B other = (StructureDefinitionAccessorR4B) obj;
        return Objects.equals(this.structureDefinition, other.structureDefinition);
    }
}
