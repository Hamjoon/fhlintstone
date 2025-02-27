package the.name.space.fhlintstone.dependencies;

import java.net.URI;
import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;

import com.palantir.javapoet.TypeName;

/**
 * A node in a dependency graph. A node is based on an {@link IBaseResource} and
 * carries some additional information required to process the dependency tree.
 */
public interface INode {

	/**
	 * Returns the URI identifying the resource.
	 *
	 * @return the URI identifying the resource
	 */
	URI getResourceURI();

	/**
	 * Returns the FHIR resource represented by the node, if it can be resolved.
	 *
	 * @return the FHIR resource represented by the node
	 */
	Optional<IBaseResource> getResource();

	/**
	 * Returns the name of the HAPI FHIR type that implements the resource, if it
	 * exists.
	 *
	 * @return the name of the HAPI FHIR type that implements the resource, if it
	 *         exists
	 */
	Optional<TypeName> getFrameworkType();

}
