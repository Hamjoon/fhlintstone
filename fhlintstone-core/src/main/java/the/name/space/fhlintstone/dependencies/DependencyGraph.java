package the.name.space.fhlintstone.dependencies;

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
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Multimap;
import com.google.common.collect.MultimapBuilder;

import the.name.space.fhlintstone.dependencies.IDependency.Origin;

/**
 * Default implementation of {@link IDependencyGraph}.
 */
public final class DependencyGraph implements IDependencyGraph {

	final XLogger logger = XLoggerFactory.getXLogger(DependencyGraph.class);

	private final ImmutableList<INode> nodes;
	private final ImmutableList<IDependency> dependencies;

	/**
	 * Creates a new {@link DependencyGraph}. Only intended to be used within the
	 * package.
	 *
	 * @param nodes
	 * @param dependencies
	 */
	DependencyGraph(Collection<INode> nodes, Collection<IDependency> dependencies) {
		super();
		this.nodes = ImmutableList.copyOf(nodes);
		this.dependencies = ImmutableList.copyOf(dependencies);
		checkConsistency();
	}

	@Override
	public ImmutableList<INode> getNodes() {
		return this.nodes;
	}

	@SuppressWarnings("java:S4738") // Java supplier does not support memoization
	private final Supplier<Multimap<URI, INode>> indexByResourceURISupplier = Suppliers.memoize(() -> {
		this.logger.entry();
		final Multimap<URI, INode> map = MultimapBuilder.hashKeys().arrayListValues().build();
		for (final var node : this.getNodes()) {
			map.put(node.getResourceURI(), node);
		}
		return this.logger.exit(map);
	});

	@Override
	public Optional<INode> getNode(URI resourceURI) {
		this.logger.entry(resourceURI);
		final var index = this.indexByResourceURISupplier.get();
		if (index.containsKey(resourceURI)) {
			final var entries = index.get(resourceURI);
			switch (entries.size()) {
				case 0:
					return this.logger.exit(Optional.empty());
				case 1:
					return this.logger.exit(entries.stream().findAny());
				default:
					throw new IllegalStateException(
							"Multiple nodes found for a single resource - something went wrong during the construction of the dependency graph");
			}
		} else {
			return this.logger.exit(Optional.empty());
		}
	}

	@Override
	public ImmutableList<IDependency> getDependencies() {
		return this.dependencies;
	}

	@SuppressWarnings("java:S4738") // Java supplier does not support memoization
	private final Supplier<ImmutableList<INode>> orderedListSupplier = Suppliers.memoize(() -> {
		this.logger.entry();
		final var result = new ArrayList<INode>();

		final var remainingNodes = new ArrayList<INode>(this.getNodes());
		final var remainingDependencies = new ArrayList<IDependency>(this.getDependencies());

		while (!remainingNodes.isEmpty()) {
			final var dependentNodes = remainingDependencies
				.stream()
				.map(IDependency::getDependent)
				.collect(Collectors.toSet());
			final var processedNodes = new HashSet<INode>();
			for (final var node : remainingNodes) {
				if (!dependentNodes.contains(node)) {
					remainingDependencies.removeIf(dep -> dep.getDependency() == node);
					result.add(node);
					processedNodes.add(node);
				}
			}
			remainingNodes.removeAll(processedNodes);
			if (processedNodes.isEmpty()) {
				// no objects without dependencies were found in the last iteration
				logUnresolvedDependencies(remainingNodes, remainingDependencies);
				throw this.logger
					.throwing(new IllegalStateException(
							"Unable to resolve any more dependencies - is the dependency graph acyclic?"));
			}
		}

		return this.logger.exit(ImmutableList.copyOf(result));
	});

	private void checkConsistency() {
		// sanity check: all nodes referred to by dependencies must be part of the graph
		for (final var dep : this.dependencies) {
			if (!this.nodes.contains(dep.getDependency())) {
				throw new IllegalStateException(
						String.format("%s contains dependency node that is not in the node list", dep));
			}
			if (!this.nodes.contains(dep.getDependent())) {
				throw new IllegalStateException(
						String.format("%s contains dependent node that is not in the node list", dep));
			}
			final Optional<INode> fallback = dep.getFallback();
			if (fallback.isPresent() && !this.nodes.contains(fallback.get())) {
				throw new IllegalStateException(
						String.format("%s contains fallback node that is not in the node list", dep));
			}

		}
	}

	private void logUnresolvedDependencies(final ArrayList<INode> remainingNodes,
			final ArrayList<IDependency> remainingDependencies) {
		this.logger.entry();
		this.logger.error("Unable to resolve any more dependencies - is the dependency graph acyclic?");
		this.logger.info("Remaining nodes:");
		var maxURILength = 0;
		for (final var node : remainingNodes) {
			this.logger.info("  {}", node.getResourceURI());
			maxURILength = Math.max(maxURILength, node.getResourceURI().toString().length());
		}
		this.logger.info("Remaining dependencies:");
		remainingDependencies.sort((o1, o2) -> {
			final var c1 = o1.getDependent().getResourceURI().compareTo(o2.getDependent().getResourceURI());
			if (c1 == 0) {
				return o1.getDependency().getResourceURI().compareTo(o2.getDependency().getResourceURI());
			} else {
				return c1;
			}
		});
		for (final var dependency : remainingDependencies) {
			this.logger
				.info("  {} --> {}", padString(dependency.getDependent().getResourceURI().toString(), maxURILength),
						dependency.getDependency().getResourceURI().toString());
		}
		this.logger.exit();
	}

	@Override
	public ImmutableList<INode> getOrderedNodeList() throws IllegalStateException {
		return this.orderedListSupplier.get();
	}

	private final LoadingCache<INode, ImmutableList<IDependency>> nodeDependenciesCache = CacheBuilder
		.newBuilder()
		.build(new CacheLoader<>() {
			@Override
			public ImmutableList<IDependency> load(INode node) throws Exception {
				return ImmutableList
					.copyOf(DependencyGraph.this.dependencies.stream().filter(d -> d.getDependent() == node).toList());
			}
		});

	@Override
	public ImmutableList<IDependency> getDependencies(INode node) {
		try {
			return this.nodeDependenciesCache.get(node);
		} catch (final ExecutionException e) {
			this.logger.error("Error determining dependencies of {}", node.getResourceURI(), e);
			return ImmutableList.of();
		}
	}

	private final LoadingCache<INode, ImmutableList<IDependency>> nodeDependentsCache = CacheBuilder
		.newBuilder()
		.build(new CacheLoader<>() {
			@Override
			public ImmutableList<IDependency> load(INode node) throws Exception {
				return ImmutableList
					.copyOf(DependencyGraph.this.dependencies.stream().filter(d -> d.getDependency() == node).toList());
			}
		});

	@Override
	public ImmutableList<IDependency> getDependents(INode node) {
		try {
			return this.nodeDependentsCache.get(node);
		} catch (final ExecutionException e) {
			this.logger.error("Error determining dependents of {}", node.getResourceURI(), e);
			return ImmutableList.of();
		}
	}

	private final LoadingCache<INode, ImmutableSet<Origin>> nodeDependentsOriginsCache = CacheBuilder
		.newBuilder()
		.build(new CacheLoader<>() {
			@Override
			public ImmutableSet<Origin> load(INode node) throws Exception {
				return ImmutableSet
					.copyOf(DependencyGraph.this.nodeDependentsCache
						.get(node)
						.stream()
						.map(d -> d.getOrigin())
						.collect(Collectors.toSet()));
			}
		});

	@Override
	public ImmutableSet<Origin> getDependentOrigins(INode node) {
		try {
			return this.nodeDependentsOriginsCache.get(node);
		} catch (final ExecutionException e) {
			this.logger.error("Error determining origins of {}", node.getResourceURI(), e);
			return ImmutableSet.of();
		}
	}

	private String padString(String input, int length) {
		final StringBuilder stringBuilder = new StringBuilder();
		stringBuilder.append("%");
		stringBuilder.append(length);
		stringBuilder.append(".");
		stringBuilder.append(length);
		stringBuilder.append("s");
		return String.format(stringBuilder.toString(), input);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.dependencies, this.nodes);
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
		final DependencyGraph other = (DependencyGraph) obj;
		return Objects.equals(this.dependencies, other.dependencies) && Objects.equals(this.nodes, other.nodes);
	}

}
