package the.name.space.fhlintstone.accessors.valueset;

import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent;

/**
 * Implementation of {@link IConceptSetFilterComponentAccessor} for FHIR version
 * R5. i.e. wrapping {@link ConceptSetFilterComponent}.
 */
public class ConceptSetFilterComponentAccessorR4 implements IConceptSetFilterComponentAccessor {

	private final ConceptSetFilterComponent component;

	/**
	 * Creates a new wrapper
	 *
	 * @param component the {@link ConceptSetFilterComponent} to wrap
	 */
	public ConceptSetFilterComponentAccessorR4(ConceptSetFilterComponent component) {
		super();
		this.component = component;
	}

	@Override
	public String toString() {
		return this.component.toString();
	}
}
