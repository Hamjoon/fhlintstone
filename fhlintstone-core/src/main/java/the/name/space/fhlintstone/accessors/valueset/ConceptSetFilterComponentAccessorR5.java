package the.name.space.fhlintstone.accessors.valueset;

import java.util.Objects;

import org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent;

/**
 * Implementation of {@link IConceptSetFilterComponentAccessor} for FHIR version
 * R4. i.e. wrapping {@link ConceptSetFilterComponent}.
 */
public final class ConceptSetFilterComponentAccessorR5 implements IConceptSetFilterComponentAccessor {

	private final ConceptSetFilterComponent component;

	/**
	 * Creates a new wrapper
	 *
	 * @param component the {@link ConceptSetFilterComponent} to wrap
	 */
	public ConceptSetFilterComponentAccessorR5(ConceptSetFilterComponent component) {
		super();
		this.component = component;
	}

	@Override
	public String toString() {
		return this.component.toString();
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.component);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		final ConceptSetFilterComponentAccessorR5 other = (ConceptSetFilterComponentAccessorR5) obj;
		return Objects.equals(this.component, other.component);
	}
}
