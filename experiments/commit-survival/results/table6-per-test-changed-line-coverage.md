# Table 6. Per-test changed-line coverage

Methods are the group's methods passing at t. A pair is one test method at one evaluated commit with at least one executable changed line, where the method ran (passing or failing). A pair touches when the method executes at least one of that commit's changed lines.

| Group | Union covered / executable | Pairs | Pairs touching | Mean coverage, all pairs | Mean coverage, touching pairs | Best single test, mean over commits | Methods with pairs, none touching | Methods without a pair |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Dev | 92 / 2261 (4.07%) | 27567 | 89 (0.3%) | 0.05% | 16.96% | 9.84% | 726 / 798 | 0 / 798 |
| Ouédraogo | 105 / 2261 (4.64%) | 140353 | 181 (0.1%) | 0.03% | 24.40% | 5.76% | 4127 / 4296 | 0 / 4296 |
| KTester | 94 / 2261 (4.16%) | 191336 | 403 (0.2%) | 0.03% | 14.89% | 7.73% | 4961 / 5300 | 0 / 5300 |
| TestPilot | 72 / 2261 (3.18%) | 44432 | 101 (0.2%) | 0.01% | 5.15% | 3.43% | 1112 / 1194 | 0 / 1194 |

The union is line-weighted over all commits. The per-test means are pair-weighted. A method without a pair was not observed at any commit with executable changed lines (its group's coverage was unavailable there, or the method did not run): whether it touches changed lines is unknown.
