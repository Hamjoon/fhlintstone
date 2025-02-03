package the.name.space.fhlintstone.dependencies;

import java.util.Optional;

/**
 * A relationship between two {@link INode}, representing a dependency.
 */
public interface IDependency {

	/**
	 * Describes the origin of the dependency, i.e. which attribute or relationship motivates the dependency.
	 */
	enum Origin {
		/**
		 * The dependent <a href="https://hl7.org/fhir/structuredefinition-definitions.html">StructureDefinition</a>
		 * uses the dependency as a
		 * <a href="https://hl7.org/fhir/structuredefinition-definitions.html#StructureDefinition.baseDefinition">baseDefinition</a>.
		 */
		BASE_DEFINITION;
	}

	/**
	 * Returns the dependent, i.e. the node that depends on the dependency node.
	 * @return the dependent
	 */
	INode getDependent();

	/**
	 * Returns the dependency, i.e. the node that the dependent depends upon.
	 * @return the dependency
	 */
	INode getDependency();

	/**
	 * Return the origin of the dependency, i.e. which attribute or relationship motivates the dependency.
	 * @return the origin of the dependency.
	 */
	Origin getOrigin();

	/**
	 * Returns the fallback dependency if it exists. This can be set to store an alternate implementation if the
	 * actual dependency cannot be satisfied (i.e. use a "raw" Coding if a ValueSet implementation is not available).
	 * @return the fallback dependency if it exists
	 */
	Optional<INode> getFallback();

}
