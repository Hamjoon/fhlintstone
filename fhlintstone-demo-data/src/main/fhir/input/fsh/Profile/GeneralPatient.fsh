//
// The GeneralPatient is a derivation of the default Patient to serve as a basis to create the SpecializedPatient.
// This is mainly to demonstrate the generation of the inheritance hierarchy and the handling of stacked profiles.
//
Profile: GeneralPatient
Id: prof-general-patient
Parent: Patient
Title: "General Profile of Patient"
Description: "Profile of the standard Patient to demonstrate some capabilities."
* ^url = "http://fhlintstone.org/demo/StructureDefinition/GeneralPatient"

// make the identifier mandatory
* identifier 1..*

// restrict then name to exactly one entry
* name 1..1                                     

// add an extension to hold a number of phonetic letters
* extension contains
    PhoneticLetterExtension named phonetic 0..* 
* extension[phonetic]
  * ^definition = "The formal definition of the PhoneticLetter Extension."
  * ^short      = "Phonetic Letter"
  * ^comment    = "A comment on the PhoneticLetter Extension."

// specify slicing of the communication information and define a preferred language
* communication
  * ^slicing.discriminator.type = #pattern
  * ^slicing.discriminator.path = "preferred"
  * ^slicing.rules              = #open
  * ^slicing.ordered            = false
* communication contains preferred 0..1
* communication[preferred]
  * ^short = "Preferred Communication Language"
  * ^definition = "The patient's preferred communication language."
  * id = "http://fhlintstone.org/demo/StructureDefinition/SpecializedPatient#preferredCommunication" (exactly)
  * preferred 1..1
  * preferred = true (exactly)
  * language from $CommonLanguages (required)
