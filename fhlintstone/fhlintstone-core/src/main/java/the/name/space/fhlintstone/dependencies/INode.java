package the.name.space.fhlintstone.dependencies;

import java.net.URI;
import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;

import the.name.space.fhlintstone.packages.FhirResourceType;

/**
 * A node in a dependency graph. A node is based on an {@link IBaseResource} and carries some additional information
 * required to process the dependency tree.
 */
public interface INode extends INodeBase {

	/**
	 * Returns the FHIR resource represented by the node.
	 * @return the FHIR resource represented by the node
	 */
	IBaseResource getResource();

	/**
	 * Returns the {@link FhirResourceType} of the resource.
	 * @return the {@link FhirResourceType} of the resource
	 */
	FhirResourceType getResourceType();

	/**
	 * Returns the URI identifying the resource.
	 * @return the URI identifying the resource
	 */
	URI getResourceURI();

	/**
	 * Returns the name of the HAPI FHIR class that implements the resource, if it exists.
	 * @return the name of the HAPI FHIR class that implements the resource, if it exists
	 */
	Optional<ClassName> getFrameworkClass();

	/**
	 * Returns the dependencies of the resource.
	 * @return the dependencies of the resource
	 */
	ImmutableList<IDependency> getDependencies();
}
