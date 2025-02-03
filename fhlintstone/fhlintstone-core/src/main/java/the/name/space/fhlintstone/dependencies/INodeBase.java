package the.name.space.fhlintstone.dependencies;

/**
 * This interface provides methods of {@link INode} that should only be used within the implementation
 * package.
 */
interface INodeBase {

	/**
	 * Adds a dependency to the node.
	 * @param dependency
	 */
	void addDependency(IDependency dependency);

}
