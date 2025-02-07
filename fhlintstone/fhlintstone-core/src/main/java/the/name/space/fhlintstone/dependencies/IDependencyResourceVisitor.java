package the.name.space.fhlintstone.dependencies;

import org.hl7.fhir.instance.model.api.IBaseResource;

/**
 * Worker to visit a resource and determine its dependencies.
 */
public interface IDependencyResourceVisitor {

	/**
	 * Visit a resource and determine its dependencies.
	 *
	 * @param resource  the {@link IBaseResource} to visit
	 * @param collector the {@link IDependencyCollector} to send any dependencies to
	 * @throws DependencyException
	 */
	void visit(IBaseResource resource, IDependencyCollector collector) throws DependencyException;

}
