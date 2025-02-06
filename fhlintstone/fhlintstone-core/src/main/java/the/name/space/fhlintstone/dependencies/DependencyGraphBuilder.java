package the.name.space.fhlintstone.dependencies;

import java.net.URI;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Named;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import com.google.common.base.Strings;
import com.palantir.javapoet.ClassName;

import the.name.space.fhlintstone.dependencies.IDependency.Origin;
import the.name.space.fhlintstone.packages.AmbiguousResourceURIException;
import the.name.space.fhlintstone.packages.IPackageRegistry;
import the.name.space.fhlintstone.process.IContextProvider;
import the.name.space.fhlintstone.utilities.IResourceUtilities;

/**
 * Default implementation of {@link IDependencyGraphBuilder}.
 */
@Named
public class DependencyGraphBuilder implements IDependencyGraphBuilder {

	final XLogger logger = XLoggerFactory.getXLogger(DependencyGraphBuilder.class);

	private final IContextProvider contextProvider;
	private final IResourceUtilities resourceUtilities;
	private final IPackageRegistry packageRegistry;

	private final List<INode> resourceNodes = new ArrayList<>();

	/**
	 * Constructor for dependency injection.
	 *
	 * @param contextProvider   the {@link IContextProvider} to use
	 * @param resourceUtilities the {@link IResourceUtilities} instance to use
	 * @param packageRegistry   the {@link IPackageRegistry} to use
	 */
	@Inject
	public DependencyGraphBuilder(IContextProvider contextProvider, IResourceUtilities resourceUtilities,
			IPackageRegistry packageRegistry) {
		super();
		this.contextProvider = contextProvider;
		this.resourceUtilities = resourceUtilities;
		this.packageRegistry = packageRegistry;
	}

	@Override
	public void addResource(IBaseResource resource) throws DependencyException {
		this.resourceNodes.add(createNode(resource));
	}

	@Override
	public IDependencyGraph build() throws DependencyException {
		return new InternalDependencyGraphBuilder().build(this.resourceNodes);
	}

	private INode createNode(URI resourceURI) {
		this.logger.entry(resourceURI);
		final var frameworkClass = determineFrameworkClass(resourceURI);
		return this.logger.exit(Node.builder().withResourceURI(resourceURI).withFrameworkClass(frameworkClass).build());
	}

	private INode createNode(IBaseResource resource) throws DependencyException {
		this.logger.entry(resource);
		try {
			final var uriContents = DependencyGraphBuilder.this.resourceUtilities.readResourceURI(resource);
			if (uriContents.uri().isEmpty()) {
				throw this.logger.throwing(new DependencyException("Unable to determine URI for resource"));
			}
			final var frameworkClass = determineFrameworkClass(resource);
			return this.logger.exit(Node.builder().withResource(Optional.of(resource))
					.withResourceURI(uriContents.uri().orElseThrow()).withFrameworkClass(frameworkClass).build());
		} catch (final IllegalArgumentException e) {
			throw this.logger.throwing(new DependencyException("Unable to create node for resource", e));
		}
	}

	private Optional<ClassName> determineFrameworkClass(URI resourceURI) {
		this.logger.entry(resourceURI);
		final var uriString = resourceURI.toString();
		final var prefix = "http://hl7.org/fhir/StructureDefinition/";
		if (uriString.startsWith(prefix)) {
			final var name = uriString.substring(prefix.length());
			final var elementDefinition = this.contextProvider.getElementDefinition(name);
			if (elementDefinition.isPresent()) {
				return this.logger.exit(Optional.of(ClassName.get(elementDefinition.get().getImplementingClass())));
			}
			final var resourceDefinition = this.contextProvider.getResourceDefinition(name);
			if (resourceDefinition.isPresent()) {
				return this.logger.exit(Optional.of(ClassName.get(resourceDefinition.get().getImplementingClass())));
			}
		}
		return this.logger.exit(Optional.empty());
	}

	private Optional<ClassName> determineFrameworkClass(IBaseResource resource) {
		this.logger.entry(resource);
		final var uriContents = this.resourceUtilities.readResourceURI(resource);
		if (uriContents.uri().isPresent()) {
			return determineFrameworkClass(uriContents.uri().get());
		}
		return this.logger.exit(Optional.empty());
	}

	private class InternalDependencyGraphBuilder implements IDependencyCollector {

		final XLogger logger = XLoggerFactory.getXLogger(DependencyGraphBuilder.class);

		private IDependencyResourceVisitor visitor;

		private final Map<URI, INode> nodes = new HashMap<>();
		private final Set<IDependency> dependencies = new HashSet<>();

		private final Deque<INode> remainingNodes = new LinkedList<>();

		private INode currentNode = null;

		public InternalDependencyGraphBuilder() throws DependencyException {
			final var fhirVersion = DependencyGraphBuilder.this.contextProvider.getFhirVersion()
					.orElseThrow(() -> new DependencyException("FHIR version has not been set"));
			switch (fhirVersion) {
				case R4:
					this.visitor = new DependencyResourceVisitorR4();
					break;
				case R4B:
					this.visitor = new DependencyResourceVisitorR4B();
					break;
				case R5:
					this.visitor = new DependencyResourceVisitorR5();
					break;
				default:
					// TODO introduce new exception to make it easier to locate version switch
					// statements
					throw this.logger.throwing(new DependencyException(
							String.format("FHIR version %s is not yet supported", fhirVersion)));
			}
		}

		public IDependencyGraph build(List<INode> initialNodes) throws DependencyException {
			this.logger.entry();
			this.remainingNodes.addAll(initialNodes);
			while (!this.remainingNodes.isEmpty()) {
				this.currentNode = this.remainingNodes.removeFirst();
				this.nodes.put(this.currentNode.getResourceURI(), this.currentNode);
				final Optional<IBaseResource> resource = this.currentNode.getResource();
				if (resource.isPresent()) {
					this.visitor.visit(resource.get(), this);
				}
			}
			// TODO deal with duplicate dependencies
			return this.logger.exit(new DependencyGraph(this.nodes.values(), this.dependencies));
		}

		@Override
		public void collect(String dependency, Origin origin) throws DependencyException {
			collect(dependency, origin, null);
		}

		@Override
		public void collect(String dependency, Origin origin, String fallback) throws DependencyException {
			this.logger.entry(dependency, origin, fallback);
			if (this.currentNode == null) {
				throw new IllegalStateException("Current node not set (implementation error)");
			}
			final INode dependencyNode = findOrCreateNode(dependency);
			final Optional<INode> fallbackNode = Strings.isNullOrEmpty(fallback) ? Optional.empty()
					: Optional.of(findOrCreateNode(fallback));
			this.dependencies.add(Dependency.builder().withDependent(this.currentNode).withDependency(dependencyNode)
					.withOrigin(origin).withFallback(fallbackNode).build());
			this.logger.exit();
		}

		/**
		 * Attempts to find an existing node for the resource URI. Will create a new
		 * node if necessary and enqueue it for later visitation.
		 *
		 * @param resourceURI
		 * @return
		 * @throws DependencyException
		 */
		private INode findOrCreateNode(String resourceURI) throws DependencyException {
			this.logger.entry(resourceURI);

			final var uriContents = DependencyGraphBuilder.this.resourceUtilities.parseResourceURI(resourceURI);
			if (uriContents.uri().isEmpty()) {
				throw this.logger.throwing(
						new DependencyException(String.format("Resource URI %s cannot be parsed", resourceURI)));
			}
			final var uri = uriContents.uri().orElseThrow();
			INode node;
			if (this.nodes.containsKey(uri)) {
				node = this.nodes.get(uri);
			} else {
				try {
					final var dependencyResource = DependencyGraphBuilder.this.packageRegistry.getUniqueResource(uri);
					if (dependencyResource.isEmpty()) {
						this.logger.warn("Unable to resolve resource {}", resourceURI);
						node = createNode(uri);
					} else {
						node = createNode(dependencyResource.get());
					}
				} catch (final AmbiguousResourceURIException e) {
					this.logger.warn("Unable to resolve resource {} unambiguously", resourceURI, e);
					node = createNode(uri);
				}
				this.nodes.put(uri, node);

				// do not descend the dependency path any further once we've found a HAPI
				// implementation for the type
				if (node.getFrameworkClass().isEmpty()) {
					this.remainingNodes.addLast(node);
				}
			}
			return node;
		}

	}

}
