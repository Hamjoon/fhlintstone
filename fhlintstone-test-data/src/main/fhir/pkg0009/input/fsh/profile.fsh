Profile: TestPatient
Id: test-patient
Parent: Patient
Title: "Test Patient"
Description: "Test Patient with adaptations to existing components"
* ^url = "http://fhlintstone.org/test/pkg0009/test-patient"

// enforce the profile in the metadata
* meta 1..1
* meta.profile 1..1
* meta.profile = "http://fhlintstone.org/test/pkg0009/test-patient" (exactly)

// make the identifier mandatory
* identifier 1..*

// restrict then name to exactly one entry
* name 1..1

// restrict the address to at-most a single entry
* address ..1

// restrict the photo entirely
* photo 0..0

// enforce the contact relationship without changing the contact element
* contact.relationship 1..*
