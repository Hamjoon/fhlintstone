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
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import org.fhlintstone.accessors.structuredefinition.IElementDefinitionAccessor;
import org.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

/**
 * Default implementation of {@link IElementTree}.
 */
public final class ElementTree implements IElementTree {

    final XLogger logger = XLoggerFactory.getXLogger(ElementTree.class);

    private final IStructureDefinitionAccessor structureDefinitionAccessor;
    private final Optional<IStructureDefinitionAccessor> baseStructureDefinitionAccessor;
    private IElementTreeNode rootNode;

    /**
     * Constructor to use when no base structure is available.
     *
     * @param structureDefinitionAccessor the {@link IStructureDefinitionAccessor}
     *                                    described by the tree
     */
    public ElementTree(IStructureDefinitionAccessor structureDefinitionAccessor) {
        super();
        this.structureDefinitionAccessor = structureDefinitionAccessor;
        this.baseStructureDefinitionAccessor = Optional.empty();
    }

    /**
     * Constructor to use when a base structure is available.
     *
     * @param structureDefinitionAccessor     the
     *                                        {@link IStructureDefinitionAccessor}
     *                                        described by the tree
     * @param baseStructureDefinitionAccessor the
     *                                        {@link IStructureDefinitionAccessor}
     *                                        of the base structure
     */
    public ElementTree(
            IStructureDefinitionAccessor structureDefinitionAccessor,
            IStructureDefinitionAccessor baseStructureDefinitionAccessor) {
        super();
        this.structureDefinitionAccessor = structureDefinitionAccessor;
        this.baseStructureDefinitionAccessor = Optional.of(baseStructureDefinitionAccessor);
    }

    @Override
    public IStructureDefinitionAccessor getStructureDefinition() {
        return this.structureDefinitionAccessor;
    }

    @Override
    public Optional<IStructureDefinitionAccessor> getBaseStructureDefinition() {
        return this.baseStructureDefinitionAccessor;
    }

    @Override
    public IElementTreeNode getRootNode() {
        return this.rootNode;
    }

    void setRootNode(IElementTreeNode rootNode) {
        this.rootNode = rootNode;
    }

    @SuppressWarnings("java:S4738") // Java supplier does not support memoization
    private final Supplier<Map<IElementDefinitionAccessor, IElementTreeNode>> indexByElementSupplier =
            Suppliers.memoize(() -> {
                this.logger.entry();
                final var result = new HashMap<IElementDefinitionAccessor, IElementTreeNode>();
                visitAllNodes(node -> {
                    result.put(node.getSnapshotElement(), node);
                    final var differentialElement = node.getDifferentialElement();
                    if (differentialElement.isPresent()) {
                        result.put(differentialElement.get(), node);
                    }
                });
                return this.logger.exit(result);
            });

    @Override
    public IElementTreeNode getNode(IElementDefinitionAccessor element) throws IllegalArgumentException {
        this.logger.entry(element);
        final var index = this.indexByElementSupplier.get();
        if (index.containsKey(element)) {
            return this.logger.exit(index.get(element));
        } else {
            throw this.logger.throwing(new IllegalArgumentException("Element is not part of the element tree"));
        }
    }

    @SuppressWarnings("java:S4738") // Java supplier does not support memoization
    private final Supplier<Map<String, IElementTreeNode>> indexByIdSupplier = Suppliers.memoize(() -> {
        this.logger.entry();
        final var result = new HashMap<String, IElementTreeNode>();
        visitAllNodes(node -> result.put(node.getId(), node));
        return this.logger.exit(result);
    });

    @Override
    public Optional<IElementTreeNode> getNode(String id) {
        this.logger.entry(id);
        final var index = this.indexByIdSupplier.get();
        if (index.containsKey(id)) {
            return this.logger.exit(Optional.of(index.get(id)));
        } else {
            return this.logger.exit(Optional.empty());
        }
    }

    void visitAllNodes(Consumer<IElementTreeNode> visitor) {
        this.logger.entry();
        final Deque<IElementTreeNode> remainingNodes = new LinkedList<>();
        remainingNodes.add(this.rootNode);
        while (!remainingNodes.isEmpty()) {
            final var node = remainingNodes.removeFirst();
            remainingNodes.addAll(node.getChildren());
            remainingNodes.addAll(node.getSlices());
            visitor.accept(node);
        }
        this.logger.exit();
    }

    @Override
    public String toString() {
        return "ElementTree [structureDefinitionAccessor=" + this.structureDefinitionAccessor + ", rootNode="
                + this.rootNode + "]";
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.baseStructureDefinitionAccessor, this.rootNode, this.structureDefinitionAccessor);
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
        final ElementTree other = (ElementTree) obj;
        return Objects.equals(this.baseStructureDefinitionAccessor, other.baseStructureDefinitionAccessor)
                && Objects.equals(this.rootNode, other.rootNode)
                && Objects.equals(this.structureDefinitionAccessor, other.structureDefinitionAccessor);
    }
}
