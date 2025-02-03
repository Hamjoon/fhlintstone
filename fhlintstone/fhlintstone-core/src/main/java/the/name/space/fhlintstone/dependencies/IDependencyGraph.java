package the.name.space.fhlintstone.dependencies;

import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;

import com.google.common.collect.ImmutableList;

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
	 * Returns the node associated with a certain resource, if present
	 * @param resource the resource to search for
	 * @return the node associated with the resource
	 */
	Optional<INode> getNode(IBaseResource resource);

	/**
	 * Returns the dependencies between the nodes of the graph.
	 * @return the dependencies between the nodes of the graph
	 */
	ImmutableList<IDependency> getDependencies();

	/**
	 * Returns an ordered list to traverse the dependency graph from dependency to dependents, i.e. in the
	 * order implementations would have to be generated.
	 * @return the ordered list of nodes
	 * @throws IllegalStateException if the list cannot be created, e.g. if the graph is not acyclic
	 */
	ImmutableList<INode> getOrderedNodeList() throws IllegalStateException;

}
