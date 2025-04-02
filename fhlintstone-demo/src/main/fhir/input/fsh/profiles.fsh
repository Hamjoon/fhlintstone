Profile: GeneralPatient
Id: prof-general-patient
Parent: Patient
Title: "General Profile of Patient"
Description: "Profile of the standard Patient to demonstrate some capabilities."
* ^url = "http://fhlintstone.org/demo/StructureDefinition/GeneralPatient"
* identifier 1..*                               // make the identifier mandatory
* name 1..1                                     // restrict then name to exactly one entry
* extension contains
    PhoneticLetterExtension named phonetic 0..* // add an extension to hold a number of phonetic letters
* extension[PhoneticLetterExtension]
  * ^definition = "The formal definition of the PhoneticLetter Extension."
  * ^short = "Phonetic Letter"
  * ^comment = "A comment on the PhoneticLetter Extension."

Profile: SpecializedPatient
Id: prof-specialized-patient
Parent: GeneralPatient
Title: "Specilaized Profile of Patient"
Description: "Profile of the General Patient to demonstrate some more capabilities."
* ^url = "http://fhlintstone.org/demo/StructureDefinition/SpecializedPatient"
* meta 1..1
* meta.profile 1..1                  // enforce the profile in the metadata
* meta.profile = "http://fhlintstone.org/demo/StructureDefinition/SpecializedPatient" (exactly)
* address ..1                        // restrict the address to at-most a single entry
* photo 0..0                         // suppress the photo entirely
* extension contains
    ColorExtension named color 0..1  // add an extension to hold some color information
* extension[ColorExtension]
  * ^definition = "The formal definition of the Color Extension."
  * ^short = "Color choices"
  * ^comment = "A comment on the Color Extension."
