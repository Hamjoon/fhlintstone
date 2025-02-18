Extension: TestExtensionString
Id: test-extension-string
Context: Patient
Title: "String Extension"
Description: "Optional String Extension"
* ^url = "http://the.name.space/fhlintstone/test/pkg0012/test-extension-string"
* value[x] 0..1
* value[x] only string

Extension: TestExtensionDate
Id: test-extension-date
Context: Patient
Title: "Date Extension"
Description: "Optional Date Extension"
* ^url = "http://the.name.space/fhlintstone/test/pkg0012/test-extension-date"
* value[x] 0..1
* value[x] only date

Extension: TestExtensionInteger
Id: test-extension-integer
Context: Patient
Title: "Integer Extension"
Description: "Mandatory Integer Extension"
* ^url = "http://the.name.space/fhlintstone/test/pkg0012/test-extension-integer"
* value[x] 1..1
* value[x] only integer

Extension: TestExtensionBoolean
Id: test-extension-boolean
Context: Patient
Title: "Boolean Extension"
Description: "Mandatory Boolean Extension"
* ^url = "http://the.name.space/fhlintstone/test/pkg0012/test-extension-boolean"
* value[x] 1..1
* value[x] only boolean
