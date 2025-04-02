//
// Demonstration of a Simple Extension attached to Patient (in this case, the GeneralPatient).
//
Extension: PhoneticLetterExtension
Id: ext-phonetic-letter
Context: Patient
Title: "Phonetic Letters"
Description: "Phonetic letters assigned to a Patient"
* ^url = "http://fhlintstone.org/StructureDefinition/PhoneticLetterExtension"

* value[x] 1..1
* value[x] only string
* value[x] from PhoneticAlphabetVS (required)
