package de.fhlintstone.demo;

import ca.uhn.fhir.model.api.annotation.Block;
import ca.uhn.fhir.model.api.annotation.Child;
import ca.uhn.fhir.model.api.annotation.Description;
import ca.uhn.fhir.model.api.annotation.Extension;
import ca.uhn.fhir.model.api.annotation.ResourceDef;
import ca.uhn.fhir.util.ElementUtil;
import jakarta.annotation.Generated;
import java.util.ArrayList;
import java.util.List;
import org.hl7.fhir.exceptions.FHIRException;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Property;
import org.hl7.fhir.r4.model.StringType;

/**
 * Representation of the HL7 FHIR StructureDefinition GeneralPatient.
 * (http://fhlintstone.de/demo/StructureDefinition/GeneralPatient|0.1.0)
 * Profile of the standard Patient to demonstrate some capabilities.
 */
@Generated(
		value = "fhlintstone",
		date = "2025-10-06T19:58:36.658852500Z"
)
@ResourceDef(
		profile = "http://fhlintstone.de/demo/StructureDefinition/GeneralPatient|0.1.0"
)
public abstract class GeneralPatient extends Patient {
	/**
	 * Phonetic Letter
	 *
	 * The formal definition of the PhoneticLetter Extension.
	 */
	@Child(
			name = "phonetic",
			max = -1
	)
	@Extension(
			url = "http://fhlintstone.de/StructureDefinition/PhoneticLetterExtension"
	)
	@Description(
			value = "The formal definition of the PhoneticLetter Extension.",
			shortDefinition = "Phonetic Letter"
	)
	private List<StringType> phonetic;

	/**
	 * Inherited constructor.
	 * @see Patient#Patient()
	 */
	public GeneralPatient() {
		super();
	}

	/**
	 * Creates a new Patient.extension:phonetic entry and adds it to the list of existing entries.
	 * This method will create a new list if necessary.
	 * @return the newly created Patient.extension:phonetic entry
	 */
	public StringType addPhonetic() {
		StringType t = new StringType();
		if (this.phonetic == null) {
			this.phonetic = new ArrayList<StringType>();
		}
		this.phonetic.add(t);
		return t;
	}

	/**
	 * Adds an existing Patient.extension:phonetic entry to the list of existing entries.
	 * This method will create a new list if necessary.
	 * @param value the existing value to add to the element Patient.extension:phonetic
	 * @return the parent GeneralPatient object to allow for method chaining
	 */
	public GeneralPatient addPhonetic(StringType value) {
		if (value == null) {
			return this;
		}
		if (this.phonetic == null) {
			this.phonetic = new ArrayList<StringType>();
		}
		this.phonetic.add(value);
		return this;
	}

	/**
	 * Retrieves the list of entries of the element Patient.extension:phonetic.
	 * This method will create a new empty list if necessary.
	 * @return the list of entries of the element Patient.extension:phonetic
	 */
	public List<StringType> getPhonetic() {
		if (this.phonetic == null) {
			this.phonetic = new ArrayList<StringType>();
		}
		return this.phonetic;
	}

	/**
	 * Retrieves the first entry in the list of entries of the element Patient.extension:phonetic.
	 * This method will create a new list if necessary and will also create
	 * a new Patient.extension:phonetic element if the list is empty.
	 * @return the first entry in the list of Patient.extension:phonetic entries
	 */
	public StringType getPhoneticFirstRep() {
		if (this.getPhonetic().isEmpty()) {
			addPhonetic();
		}
		return getPhonetic().get(0);
	}

	/**
	 * Determines whether the element Patient.extension:phonetic is present and contains at least one value.
	 * This method will return <code>false</code> if the list only contains empty items.
	 * @return <code>true</code> if the element Patient.extension:phonetic is present and contains a value
	 */
	public boolean hasPhonetic() {
		if (this.phonetic == null) {
			return false;
		}
		for (var item : this.phonetic) {
			if (!item.isEmpty()) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Changes the value of the element Patient.extension:phonetic.
	 * @param value the new value of the element Patient.extension:phonetic
	 * @return the parent GeneralPatient object to allow for method chaining
	 */
	public GeneralPatient setPhonetic(List<StringType> value) {
		this.phonetic = value;
		return this;
	}

	/**
	 * @see Base#addChild(String)
	 */
	public Base addChild(String name) throws FHIRException {
		if (name.equals("phonetic")) {
			return addPhonetic();
		}
		return super.addChild(name);
	}

	/**
	 * @param dst the destination object to which values should be copied
	 * @see Patient#copyValues(Patient)
	 */
	public void copyValues(GeneralPatient dst) {
		super.copyValues(dst);
		if (phonetic != null) {
			dst.phonetic = new ArrayList<StringType>();
			for (var entry : phonetic) {
				dst.phonetic.add(entry.copy());
			}
		}
	}

	@Override
	public boolean equalsDeep(Base other) {
		if (!super.equalsDeep(other)) {
			return false;
		}
		if (!(other instanceof GeneralPatient castOther)) {
			return false;
		}
		if (!compareDeep(this.phonetic, castOther.phonetic, true)) {
			return false;
		}
		return true;
	}

	@Override
	public boolean equalsShallow(Base other) {
		if (!super.equalsShallow(other)) {
			return false;
		}
		if (!(other instanceof GeneralPatient)) {
			return false;
		}
		var castOther = (GeneralPatient) other;
		if (!compareValues(this.phonetic, castOther.phonetic, true)) {
			return false;
		}
		return true;
	}

	@Override
	public boolean isEmpty() {
		return super.isEmpty() && ElementUtil.isEmpty(phonetic);
	}

	@Override
	public Property getNamedProperty(int hash, String name, boolean checkValid) {
		switch(hash) {
			case -1280088992:
				// phonetic
				return new Property("phonetic", "string", "The formal definition of the PhoneticLetter Extension.", 0, -1, this.phonetic);
			default:
				return super.getNamedProperty(hash, name, checkValid);
		}
	}

	@Override
	public Base[] getProperty(int hash, String name, boolean checkValid) throws FHIRException {
		switch(hash) {
			case -1280088992:
				// phonetic
				return this.phonetic == null ? new Base[0] : this.phonetic.toArray(new Base[this.phonetic.size()]);
			default:
				return super.getProperty(hash, name, checkValid);
		}
	}

	@Override
	public String[] getTypesForProperty(int hash, String name) throws FHIRException {
		switch(hash) {
			case -1280088992:
				// phonetic
				return new String[] { "string" };
			default:
				return super.getTypesForProperty(hash, name);
		}
	}

	@Override
	protected void listChildren(List<Property> children) {
		super.listChildren(children);
		children.add(new Property("phonetic", "string", "The formal definition of the PhoneticLetter Extension.", 0, -1, this.phonetic));
	}

	@Override
	public Base makeProperty(int hash, String name) throws FHIRException {
		switch(hash) {
			case -1280088992:
				// phonetic
				return addPhonetic();
			default:
				return super.makeProperty(hash, name);
		}
	}

	@Override
	public void removeChild(String name, Base value) throws FHIRException {
		switch(name) {
			case "phonetic":
				this.getPhonetic().remove(castToString(value));
				break;
			default:
				super.removeChild(name, value);
		}
	}

	/**
	 * @see Base#setProperty(int, String, Base)
	 */
	public Base setProperty(int hash, String name, Base value) throws FHIRException {
		switch(hash) {
			case -1280088992:
				// phonetic
				this.getPhonetic().add(castToString(value));
				return value;
			default:
				return super.setProperty(name, value);
		}
	}

	/**
	 * @see Base#setProperty(int, String, Base)
	 */
	public Base setProperty(String name, Base value) throws FHIRException {
		switch(name) {
			case "phonetic":
				this.getPhonetic().add(castToString(value));
				return value;
			default:
				return super.setProperty(name, value);
		}
	}

	@Override
	public String fhirType() {
		return "GeneralPatient";
	}

	/**
	 * Representation of the element Patient.communication:preferred.
	 */
	@Block
	public static class PreferredCommunicationComponent extends Patient.PatientCommunicationComponent {
		/**
		 * Inherited constructor.
		 * @see PatientCommunicationComponent#PatientCommunicationComponent()
		 */
		public PreferredCommunicationComponent() {
			super();
		}

		/**
		 * Inherited constructor.
		 * @see PatientCommunicationComponent#PatientCommunicationComponent(CodeableConcept)
		 * @param arg0 see constructor of superclass
		 */
		public PreferredCommunicationComponent(CodeableConcept arg0) {
			super(arg0);
		}

		/**
		 * @see Patient.PatientCommunicationComponent#copy()
		 */
		public PreferredCommunicationComponent copy() {
			var dst = new PreferredCommunicationComponent();
			copyValues(dst);
			return dst;
		}
	}
}
