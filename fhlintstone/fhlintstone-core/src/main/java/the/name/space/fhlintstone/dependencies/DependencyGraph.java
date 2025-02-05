package the.name.space.fhlintstone.dependencies;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Multimap;
import com.google.common.collect.MultimapBuilder;

/**
 * Default implementation of {@link IDependencyGraph}.
 */
public class DependencyGraph implements IDependencyGraph {

	final XLogger logger = XLoggerFactory.getXLogger(DependencyGraph.class);

	private ImmutableList<INode> nodes = ImmutableList.of();
	private ImmutableList<IDependency> dependencies  = ImmutableList.of();

	/**
	 * Creates a new {@link DependencyGraph}. Only intended to be used within the package.
	 * @param nodes
	 * @param dependencies
	 */
	DependencyGraph(Collection<INode> nodes, Collection<IDependency> dependencies) {
		super();
		this.nodes = ImmutableList.copyOf(nodes);
		this.dependencies = ImmutableList.copyOf(dependencies);
	}

	@Override
	public ImmutableList<INode> getNodes() {
		return this.nodes;
	}

	@SuppressWarnings("java:S4738") // Java supplier does not support memoization
	private final Supplier<Multimap<URI, INode>> indexByResourceURISupplier = Suppliers.memoize(() -> {
		this.logger.entry();
		final Multimap<URI, INode> map = MultimapBuilder.hashKeys().arrayListValues().build();
		for (final var node: this.nodes) {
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
			switch(entries.size()) {
			case 0:
				return this.logger.exit(Optional.empty());
			case 1:
				return this.logger.exit(entries.stream().findAny());
			default:
				throw new IllegalStateException("Multiple nodes found for a single resource - something went wrong during the construction of the dependency graph");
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

		final var remainingNodes = new ArrayList<INode>(this.nodes);
		final var remainingDependencies = new ArrayList<IDependency>(this.dependencies);

		while (!remainingNodes.isEmpty()) {
			final var dependentNodes = remainingDependencies.stream().map(IDependency::getDependent).collect(Collectors.toSet());
			final var processedNodes = new HashSet<INode>();
			for (final var node: remainingNodes) {
				if (!dependentNodes.contains(node)) {
					remainingDependencies.removeIf(dep -> dep.getDependency() == node);
					result.add(node);
					processedNodes.add(node);
				}
			}
			remainingNodes.removeAll(processedNodes);
			if (processedNodes.isEmpty()) {
				// no objects without dependencies were found in the last iteration
				throw this.logger.throwing(new IllegalStateException(
						"Unable to resolve any more dependencies - is the dependency graph acyclic?"));
			}
		}

		return this.logger.exit(ImmutableList.copyOf(result));
	});

	@Override
	public ImmutableList<INode> getOrderedNodeList() throws IllegalStateException {
		return this.orderedListSupplier.get();
	}

}
