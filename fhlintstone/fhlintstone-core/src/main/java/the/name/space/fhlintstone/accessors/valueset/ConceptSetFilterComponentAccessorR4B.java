package the.name.space.fhlintstone.accessors.valueset;

import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;

/**
 * Implementation of {@link IConceptSetFilterComponentAccessor} for FHIR version
 * R4B. i.e. wrapping {@link ConceptSetFilterComponent}.
 */
public class ConceptSetFilterComponentAccessorR4B implements IConceptSetFilterComponentAccessor {

	private final ConceptSetFilterComponent component;

	/**
	 * Creates a new wrapper
	 *
	 * @param component the {@link ConceptSetFilterComponent} to wrap
	 */
	public ConceptSetFilterComponentAccessorR4B(ConceptSetFilterComponent component) {
		super();
		this.component = component;
	}

	@Override
	public String toString() {
		return this.component.toString();
	}
}
