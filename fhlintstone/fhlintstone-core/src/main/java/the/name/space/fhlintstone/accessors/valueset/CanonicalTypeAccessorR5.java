package the.name.space.fhlintstone.accessors.valueset;

import java.util.Objects;

import org.hl7.fhir.r5.model.CanonicalType;

/**
 * Implementation of {@link ICanonicalTypeAccessor} for FHIR version R5. i.e.
 * wrapping {@link CanonicalType}.
 */
public final class CanonicalTypeAccessorR5 extends ICanonicalTypeAccessor {

	private final CanonicalType type;

	/**
	 * Creates a new wrapper.
	 *
	 * @param type the {@link CanonicalType} to wrap
	 */
	public CanonicalTypeAccessorR5(CanonicalType type) {
		this.type = type;
	}

	@Override
	public String toString() {
		return this.type.toString();
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.type);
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
		final CanonicalTypeAccessorR5 other = (CanonicalTypeAccessorR5) obj;
		return Objects.equals(this.type, other.type);
	}
}
