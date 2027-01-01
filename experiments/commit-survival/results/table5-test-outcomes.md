# Table 5. Test outcomes

Methods are the group's methods passing at t. Always pass: passes at every evaluated commit. Recovered: did not pass at one or more evaluated commits and passes at the last one. Broken at end: does not pass at the last evaluated commit, split by its state there. Broken commits: evaluated commits where a method did not pass, over methods with at least one.

| Group | Methods | Always pass | Recovered | Broken at end | Compile failure | Run failure | Absent | Broken commits: median | min | max |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| Dev | 798 | 672 (84.2%) | 0 (0.0%) | 126 (15.8%) | 122 | 4 | 0 | 45 | 8 | 59 |
| Ouédraogo | 4296 | 3269 (76.1%) | 0 (0.0%) | 1027 (23.9%) | 1018 | 9 | 0 | 43 | 8 | 56 |
| KTester | 5300 | 4546 (85.8%) | 3 (0.1%) | 751 (14.2%) | 578 | 172 | 1 | 41 | 1 | 56 |
| TestPilot | 1194 | 1119 (93.7%) | 3 (0.3%) | 72 (6.0%) | 60 | 12 | 0 | 41 | 1 | 56 |
