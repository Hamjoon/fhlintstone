package the.name.space.fhlintstone.dependencies;

import org.hl7.fhir.instance.model.api.IBaseResource;

/**
 * Utility to generate a {@link IDependencyGraph}.
 */
public interface IDependencyGraphBuilder {

	/**
	 * Adds a resource to the base set from which the dependency graph is generated
	 * @param resource
	 * @throws DependencyException
	 */
	void addResource(IBaseResource resource) throws DependencyException;

	/**
	 * Creates the dependency graph.
	 * @return the dependency graph
	 * @throws DependencyException
	 */
	IDependencyGraph build() throws DependencyException;

}
