package the.name.space.fhlintstone.dependencies;

import the.name.space.fhlintstone.dependencies.IDependency.Origin;

/**
 * This is the receiver interface to collect the dependencies that are determined when processing a resource.
 */
public interface IDependencyCollector {

	/**
	 * Collects a dependency of the object currently being processed.
	 * @param dependency the URL of the dependency
	 * @param origin the {@link Origin} of the relationship
	 * @throws DependencyException
	 */
	void collect(String dependency, Origin origin) throws DependencyException;

	/**
	 * Collects a dependency of the object currently being processed.
	 * @param dependency the URL of the dependency
	 * @param origin the {@link Origin} of the relationship
	 * @param fallback see {@link IDependency#getFallback()}
	 * @throws DependencyException
	 */
	void collect(String dependency, Origin origin, String fallback) throws DependencyException;
}
