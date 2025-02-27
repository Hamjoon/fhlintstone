package the.name.space.fhlintstone.generator.structuredefinition;

import the.name.space.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;

/**
 * Examines the snapshot of a StructureDefinition and creates an
 * {@link IElementTree} that represents the structure of the ElementDefinitions.
 */
public interface IElementTreeBuilder {

	/**
	 * Creates an {@link IElementTree} that represents the structure of the
	 * ElementDefinitions, without using a base structure.
	 *
	 * @param structureDefinition the {@link IStructureDefinitionAccessor} to
	 *                            examine
	 * @return the {@link IElementTree} that represents the structure of the
	 *         ElementDefinitions
	 */
	IElementTree buildElementTree(IStructureDefinitionAccessor structureDefinition);

	/**
	 * Creates an {@link IElementTree} that represents the structure of the
	 * ElementDefinitions, including references to a base structure.
	 *
	 * @param structureDefinition the {@link IStructureDefinitionAccessor} to
	 *                            examine
	 * @param baseStructure       the {@link IStructureDefinitionAccessor} of the
	 *                            base structure
	 * @return the {@link IElementTree} that represents the structure of the
	 *         ElementDefinitions
	 */
	IElementTree buildElementTree(IStructureDefinitionAccessor structureDefinition,
			IStructureDefinitionAccessor baseStructure);

}
