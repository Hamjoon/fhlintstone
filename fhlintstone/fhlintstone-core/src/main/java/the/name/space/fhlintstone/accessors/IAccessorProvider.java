package the.name.space.fhlintstone.accessors;

import org.hl7.fhir.instance.model.api.IBaseResource;

import the.name.space.fhlintstone.accessors.codesystem.ICodeSystemAccessor;
import the.name.space.fhlintstone.accessors.dependencies.IDependencyResourceVisitor;
import the.name.space.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import the.name.space.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import the.name.space.fhlintstone.accessors.utilities.IProfileUtilities;
import the.name.space.fhlintstone.accessors.valueset.IValueSetAccessor;

/**
 * Factory to provide accessor implementations.
 */
public interface IAccessorProvider {

	/**
	 * Provides an {@link IStructureDefinitionAccessor} for a StructureDefinition
	 * resource.
	 *
	 * @param resource the {@link IBaseResource} that contains the
	 *                 StructureDefinition
	 * @return the {@link IStructureDefinitionAccessor} wrapping the
	 *         StructureDefinition
	 */
	IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource);

	/**
	 * Provides an {@link IValueSetAccessor} for a ValueSet resource.
	 *
	 * @param resource the {@link IBaseResource} that contains the ValueSet
	 * @return the {@link IValueSetAccessor} wrapping the ValueSet
	 */
	IValueSetAccessor provideValueSetAccessor(IBaseResource resource);

	/**
	 * Provides an {@link ICodeSystemAccessor} for a CodeSystem resource.
	 *
	 * @param resource the {@link IBaseResource} that contains the CodeSystem
	 * @return the {@link ICodeSystemAccessor} wrapping the CodeSystem
	 */
	ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource);

	/**
	 * Provides an {@link IDependencyResourceVisitor} to determine the dependencies
	 * of a number of resources.
	 *
	 * @return the {@link IDependencyResourceVisitor} for the current FHIR version
	 */
	IDependencyResourceVisitor provideDependencyResourceVisitor();

	/**
	 * Provides an {@link IFrameworkTypeLocator} to determine HAPI framework
	 * implementations of FHIR resources.
	 *
	 * @return the {@link IFrameworkTypeLocator} for the current FHIR version
	 */
	IFrameworkTypeLocator provideFrameworkTypeLocator();

	/**
	 * Provides an {@link IProfileUtilities} to use existing profile utility
	 * implementations.
	 *
	 * @return the {@link IProfileUtilities} for the current FHIR version
	 */
	IProfileUtilities provideProfileUtilities();
}
