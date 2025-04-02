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
package org.fhlintstone.fhir.elements;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.ImmutableList;
import jakarta.annotation.Generated;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import org.fhlintstone.accessors.structuredefinition.IElementDefinitionAccessor;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

/**
 * Default implementation of {@link IElementTreeNode}.
 */
public final class ElementTreeNode implements IElementTreeNode {

    final XLogger logger = XLoggerFactory.getXLogger(ElementTreeNode.class);

    private final IElementTree tree;
    private final IElementDefinitionAccessor snapshotElement;
    private final String localName;
    private final Optional<String> sliceName;
    private final Optional<IElementDefinitionAccessor> differentialElement;
    private final Optional<IElementDefinitionAccessor> baseElement;
    private final ElementBaseRelationship baseRelationship;
    private final Optional<IElementTreeNode> parent;

    private final List<IElementTreeNode> children = new ArrayList<>();
    private final List<IElementTreeNode> slices = new ArrayList<>();

    @Override
    public IElementTree getTree() {
        return this.tree;
    }

    @SuppressWarnings("java:S4738") // Java supplier does not support memoization
    private final Supplier<String> idSupplier = Suppliers.memoize(() -> {
        this.logger.entry();
        final var id = getSnapshotElement().getId();
        if (id.isPresent()) {
            return this.logger.exit(id.get());
        } else {
            throw this.logger.throwing(new IllegalStateException("Element.id is missing"));
        }
    });

    @Override
    public String getId() {
        return this.idSupplier.get();
    }

    @Override
    public String getLocalName() {
        return this.localName;
    }

    @Override
    public Optional<String> getSliceName() {
        return this.sliceName;
    }

    @Override
    public IElementDefinitionAccessor getSnapshotElement() {
        return this.snapshotElement;
    }

    @Override
    public Optional<IElementDefinitionAccessor> getDifferentialElement() {
        return this.differentialElement;
    }

    @Override
    public Optional<IElementDefinitionAccessor> getBaseElement() {
        return this.baseElement;
    }

    @Override
    public ElementBaseRelationship getBaseRelationship() {
        return this.baseRelationship;
    }

    @Override
    public Optional<IElementTreeNode> getParent() {
        return this.parent;
    }

    private enum NodeListKey {
        CHILDREN,
        SLICES
    }

    private final LoadingCache<NodeListKey, ImmutableList<IElementTreeNode>> nodeListCache = CacheBuilder.newBuilder()
            .build(new CacheLoader<NodeListKey, ImmutableList<IElementTreeNode>>() {
                @Override
                public ImmutableList<IElementTreeNode> load(NodeListKey key) throws Exception {
                    ElementTreeNode.this.logger.entry(key);
                    switch (key) {
                        case CHILDREN:
                            return ElementTreeNode.this.logger.exit(
                                    ImmutableList.copyOf(ElementTreeNode.this.children));
                        case SLICES:
                            return ElementTreeNode.this.logger.exit(ImmutableList.copyOf(ElementTreeNode.this.slices));
                        default:
                            throw ElementTreeNode.this.logger.throwing(new IllegalArgumentException());
                    }
                }
            });

    @Override
    public ImmutableList<IElementTreeNode> getChildren() {
        this.logger.entry();
        try {
            return this.logger.exit(this.nodeListCache.get(NodeListKey.CHILDREN));
        } catch (final ExecutionException e) {
            throw this.logger.throwing(new RuntimeException("Unable to create immutable list of children", e));
        }
    }

    private final LoadingCache<String, Optional<IElementTreeNode>> childByLocalNameCache = CacheBuilder.newBuilder()
            .build(new CacheLoader<String, Optional<IElementTreeNode>>() {
                @Override
                public Optional<IElementTreeNode> load(String key) throws Exception {
                    ElementTreeNode.this.logger.entry(key);
                    return ElementTreeNode.this.logger.exit(getChildren().stream()
                            .filter(n -> n.getLocalName().equals(key))
                            .findFirst());
                }
            });

    @Override
    public Optional<IElementTreeNode> getChild(String localName) {
        this.logger.entry(localName);
        try {
            return this.logger.exit(this.childByLocalNameCache.get(localName));
        } catch (final ExecutionException e) {
            throw this.logger.throwing(new RuntimeException("Unable to access cache of children by localName", e));
        }
    }

    void addChild(IElementTreeNode node) {
        this.logger.entry(node);
        this.children.add(node);
        this.nodeListCache.invalidate(NodeListKey.CHILDREN);
        this.childByLocalNameCache.invalidate(node.getLocalName());
        this.logger.exit();
    }

    @Override
    public ImmutableList<IElementTreeNode> getSlices() {
        this.logger.entry();
        try {
            return this.logger.exit(this.nodeListCache.get(NodeListKey.SLICES));
        } catch (final ExecutionException e) {
            throw this.logger.throwing(new RuntimeException("Unable to create immutable list of slices", e));
        }
    }

    private final LoadingCache<String, Optional<IElementTreeNode>> sliceByNameCache = CacheBuilder.newBuilder()
            .build(new CacheLoader<String, Optional<IElementTreeNode>>() {
                @Override
                public Optional<IElementTreeNode> load(String key) throws Exception {
                    ElementTreeNode.this.logger.entry(key);
                    return ElementTreeNode.this.logger.exit(getSlices().stream()
                            .filter(n -> n.getSliceName().orElse("").equals(key))
                            .findFirst());
                }
            });

    @Override
    public Optional<IElementTreeNode> getSlice(String name) {
        this.logger.entry(this.localName);
        try {
            return this.logger.exit(this.sliceByNameCache.get(name));
        } catch (final ExecutionException e) {
            throw this.logger.throwing(new RuntimeException("Unable to access cache of slices by name", e));
        }
    }

    void addSlice(IElementTreeNode node) {
        this.logger.entry(node);
        final var sliceName = node.getSliceName()
                .orElseThrow(() -> new IllegalArgumentException("Nodes added as slice must have a slice name set"));
        this.slices.add(node);
        this.nodeListCache.invalidate(NodeListKey.SLICES);
        this.sliceByNameCache.invalidate(sliceName);
        this.logger.exit();
    }

    @Override
    public String toString() {
        return "ElementTreeNode [snapshotElement=" + this.snapshotElement + ", localName=" + this.localName
                + ", sliceName=" + this.sliceName + "]";
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                this.baseElement,
                this.baseRelationship,
                this.children,
                this.differentialElement,
                this.localName,
                this.parent,
                this.sliceName,
                this.slices,
                this.snapshotElement,
                this.tree);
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
        final ElementTreeNode other = (ElementTreeNode) obj;
        return Objects.equals(this.baseElement, other.baseElement)
                && this.baseRelationship == other.baseRelationship
                && Objects.equals(this.children, other.children)
                && Objects.equals(this.differentialElement, other.differentialElement)
                && Objects.equals(this.localName, other.localName)
                && Objects.equals(this.parent, other.parent)
                && Objects.equals(this.sliceName, other.sliceName)
                && Objects.equals(this.slices, other.slices)
                && Objects.equals(this.snapshotElement, other.snapshotElement)
                && Objects.equals(this.tree, other.tree);
    }

    @Generated("SparkTools")
    private ElementTreeNode(Builder builder) {
        this.tree = builder.tree;
        this.snapshotElement = builder.snapshotElement;
        this.localName = builder.localName;
        this.sliceName = builder.sliceName;
        this.differentialElement = builder.differentialElement;
        this.baseElement = builder.baseElement;
        this.baseRelationship = builder.baseRelationship;
        this.parent = builder.parent;
    }

    /**
     * Creates builder to build {@link ElementTreeNode}.
     *
     * @return created builder
     */
    @Generated("SparkTools")
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder to build {@link ElementTreeNode}.
     */
    @Generated("SparkTools")
    public static final class Builder {
        private IElementTree tree;
        private IElementDefinitionAccessor snapshotElement;
        private String localName;
        private Optional<String> sliceName = Optional.empty();
        private Optional<IElementDefinitionAccessor> differentialElement = Optional.empty();
        private Optional<IElementDefinitionAccessor> baseElement = Optional.empty();
        private ElementBaseRelationship baseRelationship;
        private Optional<IElementTreeNode> parent = Optional.empty();

        private Builder() {}

        /**
         * Builder method for tree parameter.
         *
         * @param tree field to set
         * @return builder
         */
        public Builder withTree(IElementTree tree) {
            this.tree = tree;
            return this;
        }

        /**
         * Builder method for snapshotElement parameter.
         *
         * @param snapshotElement field to set
         * @return builder
         */
        public Builder withSnapshotElement(IElementDefinitionAccessor snapshotElement) {
            this.snapshotElement = snapshotElement;
            return this;
        }

        /**
         * Builder method for localName parameter.
         *
         * @param localName field to set
         * @return builder
         */
        public Builder withLocalName(String localName) {
            this.localName = localName;
            return this;
        }

        /**
         * Builder method for sliceName parameter.
         *
         * @param sliceName field to set
         * @return builder
         */
        public Builder withSliceName(Optional<String> sliceName) {
            this.sliceName = sliceName;
            return this;
        }

        /**
         * Builder method for differentialElement parameter.
         *
         * @param differentialElement field to set
         * @return builder
         */
        public Builder withDifferentialElement(Optional<IElementDefinitionAccessor> differentialElement) {
            this.differentialElement = differentialElement;
            return this;
        }

        /**
         * Builder method for baseElement parameter.
         *
         * @param baseElement field to set
         * @return builder
         */
        public Builder withBaseElement(Optional<IElementDefinitionAccessor> baseElement) {
            this.baseElement = baseElement;
            return this;
        }

        /**
         * Builder method for baseRelationship parameter.
         *
         * @param baseRelationship field to set
         * @return builder
         */
        public Builder withBaseRelationship(ElementBaseRelationship baseRelationship) {
            this.baseRelationship = baseRelationship;
            return this;
        }

        /**
         * Builder method for parent parameter.
         *
         * @param parent field to set
         * @return builder
         */
        public Builder withParent(Optional<IElementTreeNode> parent) {
            this.parent = parent;
            return this;
        }

        /**
         * Builder method of the builder.
         *
         * @return built class
         */
        public ElementTreeNode build() {
            return new ElementTreeNode(this);
        }
    }
}
