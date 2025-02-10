package the.name.space.fhlintstone.generator.structuredefinition;

import java.net.URI;

import org.hl7.fhir.instance.model.api.IBaseResource;

import com.palantir.javapoet.TypeName;

import the.name.space.fhlintstone.dependencies.IDependencyGraph;

/**
 * A representation of a FHIR type that is used to generated Java code. This is
 * generated from the {@link IDependencyGraph} and incorporates information
 * about the generated object that is required to refer to the type in other
 * dependent types.
 */
public interface ITypeInformation {

	/**
	 * Returns the URI identifying the resource that contains the type.
	 *
	 * @return the URI identifying the resource
	 */
	URI getResourceURI();

	/**
	 * Returns the FHIR resource containing the type
	 *
	 * @return the FHIR resource containing the type
	 */
	IBaseResource getResource();

	/**
	 * Returns <code>true</code> if the generator is supposed to produce code for
	 * this type, <code>false</code> for an existing framework type.
	 *
	 * @return <code>true</code> if the generator is supposed to produce code for
	 *         this type, <code>false</code> for an existing framework type
	 */
	boolean isGenerated();

	/**
	 * Determines the type name (either generated or provided by the HAPI framework)
	 * that represents the type.
	 *
	 * @return the type name
	 */
	TypeName getTypeName();

}
