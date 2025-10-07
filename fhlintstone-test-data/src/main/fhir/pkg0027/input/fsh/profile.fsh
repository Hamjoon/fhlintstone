Profile: TestPatientV1
Id: test-patient-v1
Parent: Patient
Title: "Test Patient"
Description: "Test Patient with adaptations to existing components"
* ^url = "http://fhlintstone.de/test/pkg0027/test-patient"
* ^version = "20240530"

// enforce the profile in the metadata
* meta 1..1
* meta.profile 1..1
* meta.profile = "http://fhlintstone.de/test/pkg0027/test-patient" (exactly)

Profile: TestPatientV2
Id: test-patient-v2
Parent: Patient
Title: "Test Patient"
Description: "Test Patient with adaptations to existing components"
* ^url = "http://fhlintstone.de/test/pkg0027/test-patient"
* ^version = "20250201"

// enforce the profile in the metadata
* meta 1..1
* meta.profile 1..1
* meta.profile = "http://fhlintstone.de/test/pkg0027/test-patient" (exactly)

// make the identifier mandatory
* identifier 1..*
