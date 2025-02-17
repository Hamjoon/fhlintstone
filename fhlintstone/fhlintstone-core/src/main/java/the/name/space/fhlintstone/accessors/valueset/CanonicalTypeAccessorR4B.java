package the.name.space.fhlintstone.accessors.valueset;

import org.hl7.fhir.r4b.model.CanonicalType;

/**
 * Implementation of {@link ICanonicalTypeAccessor} for FHIR version R4B. i.e.
 * wrapping {@link CanonicalType}.
 */
public class CanonicalTypeAccessorR4B extends ICanonicalTypeAccessor {

	private final CanonicalType type;

	/**
	 * Creates a new wrapper.
	 *
	 * @param type the {@link CanonicalType} to wrap
	 */
	public CanonicalTypeAccessorR4B(CanonicalType type) {
		this.type = type;
	}

	@Override
	public String toString() {
		return this.type.toString();
	}
}
