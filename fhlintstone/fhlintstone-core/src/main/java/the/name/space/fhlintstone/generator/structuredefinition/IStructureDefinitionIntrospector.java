package the.name.space.fhlintstone.generator.structuredefinition;

import java.util.Optional;

import com.palantir.javapoet.TypeName;

import the.name.space.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import the.name.space.fhlintstone.generator.GeneratorException;

/**
 * Provides several complex operations to gather information on FHIR
 * StructureDefinitions.
 */
public interface IStructureDefinitionIntrospector {

	/**
	 * Determines the {@link ExtensionType} of a StructureDefinition.
	 *
	 * @param accessor
	 * @return the {@link ExtensionType} of the StructureDefinition
	 * @throws GeneratorException
	 */
	ExtensionType getExtensionType(IStructureDefinitionAccessor accessor) throws GeneratorException;

	/**
	 * Determines the {@link ClassAnnotation} from an existing framework type.
	 *
	 * @param frameworkType the type to examine
	 * @return the {@link ClassAnnotation}, if any
	 */
	Optional<ClassAnnotation> getClassAnnotationForFrameworkType(TypeName frameworkType);

}
