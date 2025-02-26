package the.name.space.fhlintstone.generator.structuredefinition;

/**
 * Describes the relationship between an ElementDefinition in a
 * StructureDefinition (the "current structure") and the ElementDefinition with
 * the same ID in the base structure.
 */
public enum ElementBaseRelationship {

	/**
	 * The element was added to the structure.
	 *
	 * The current structure is derived from a base structure; the snapshot of the
	 * base structure does NOT contain an element with the same ID.
	 */
	ADDED,

	/**
	 * The element was changed in the structure.
	 *
	 * The current structure is derived from a base structure; both the snapshot of
	 * the base structure and the differential of the current structure contain an
	 * element with the same ID.
	 */
	CHANGED,

	/**
	 * The element remains unchanged in the structure.
	 *
	 * The current structure is derived from a base structure; both the the snapshot
	 * of the base structure and the snapshot of the current structure contain an
	 * element with the ID, but the differential of the current structure does not.
	 */
	UNCHANGED,

	/**
	 * The element tree was built without a base structure.
	 *
	 * The current structure either does not derive from a base structure or the
	 * base structure was not provided when building the element tree.
	 */
	NO_BASE

}
