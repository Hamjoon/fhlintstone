package the.name.space.fhlintstone.dependencies;

import java.net.URI;
import java.util.Optional;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;

import the.name.space.fhlintstone.dependencies.IDependency.Origin;

/**
 * A dependency graph of FHIR resources.
 */
public interface IDependencyGraph {

	/**
	 * Returns the nodes that make up the dependency graph.
	 * @return the nodes that make up the dependency graph
	 */
	ImmutableList<INode> getNodes();

	/**
	 * Returns the node associated with a certain resource URI, if present
	 * @param resourceURI the resource URI to search for
	 * @return the node associated with the resource
	 */
	Optional<INode> getNode(URI resourceURI);

	/**
	 * Returns the dependencies between the nodes of the graph.
	 * @return the dependencies between the nodes of the graph
	 */
	ImmutableList<IDependency> getDependencies();

	/**
	 * Returns the dependencies (the outgoing relationships) of a node
	 * @param node the dependent
	 * @return the list of dependencies
	 */
	ImmutableList<IDependency> getDependencies(INode node);

	/**
	 * Returns the dependents (the incoming relationships) of a node
	 * @param node the dependency
	 * @return the list of dependents
	 */
	ImmutableList<IDependency> getDependents(INode node);

	/**
	 * Returns a set of all {@link Origin}s specified by incoming dependency relationships.
	 * This answers the question "In which roles is this node referred to by other (dependent) nodes?"
	 * @param node the node to query
	 * @return the set of {@link Origin}s
	 */
	ImmutableSet<IDependency.Origin> getDependentOrigins(INode node);

	/**
	 * Returns an ordered list to traverse the dependency graph from dependency to dependents, i.e. in the
	 * order implementations would have to be generated.
	 * @return the ordered list of nodes
	 * @throws IllegalStateException if the list cannot be created, e.g. if the graph is not acyclic
	 */
	ImmutableList<INode> getOrderedNodeList() throws IllegalStateException;

}
