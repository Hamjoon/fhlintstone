package the.name.space.fhlintstone.generator.structuredefinition;

import java.net.URI;
import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;

import com.palantir.javapoet.TypeName;

import the.name.space.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import the.name.space.fhlintstone.dependencies.IDependencyGraph;
import the.name.space.fhlintstone.process.config.StructureDefinitionClassConfiguration;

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
	 * Returns a wrapper to access the StructureDefinition contents.
	 *
	 * @return a wrapper to access the StructureDefinition contents
	 */
	IStructureDefinitionAccessor getAccessor();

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

	/**
	 * Determines the {@link ClassAnnotation} which either has been applied to the
	 * framework type or is to be added to the generated type.
	 * 
	 * @return the {@link ClassAnnotation}
	 */
	Optional<ClassAnnotation> getClassAnnotation();

	/**
	 * Returns the configuration entry for the type, if present.
	 *
	 * @return the configuration entry for the type, if present
	 */
	Optional<StructureDefinitionClassConfiguration> getConfiguration();

	/**
	 * Returns the parent type this type is derived from.
	 *
	 * @return the parent type this type is derived from
	 */
	Optional<ITypeInformation> getParentType();

}
