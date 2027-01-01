# Consistency checks

```json
{
  "transition_identity": true,
  "alive_within_denominator": true,
  "never_failed_at_most_alive": true,
  "never_failed_nonincreasing": true,
  "index_zero_from_anchor": true,
  "frozen": {
    "dev": 812,
    "ouedraogo": 11665,
    "ktester": 7531,
    "testpilot": 2741
  },
  "passing_at_t": {
    "dev": 798,
    "ouedraogo": 4296,
    "ktester": 5300,
    "testpilot": 1194
  },
  "frozen_sha256": "f93ad20ab2da7ab46222c82f373134ffa1e4a39f75770fb75b7ec4b81007b9e3",
  "raw_records": 324,
  "expected_raw_records": 324,
  "raw_count_matches": true,
  "missing_records": [],
  "build_fail_indices": [],
  "measured_raw_records": 324,
  "derived_raw_records": 0,
  "expected_measured_raw_records": 324,
  "expected_derived_raw_records": 0,
  "skipped_indices": [
    2,
    3,
    6,
    40,
    41,
    44,
    45,
    51,
    54,
    56,
    61,
    63,
    64,
    65,
    66,
    70,
    71,
    72,
    74
  ]
}
```

Coverage: identical executable line sets across all 4 groups at 47 indices. Required indices: 47. Missing measurements: 0 (enumerated in coverage-consistency.json).

## Four-group checks

| Check | Dev | Ouédraogo | KTester | TestPilot |
|---|---:|---:|---:|---:|
| Frozen methods | 812 | 11665 | 7531 | 2741 |
| Passing at t (fixed denominator) | 798 | 4296 | 5300 | 1194 |
| Passing at the last index | 672 | 3269 | 4549 | 1122 |
| Survival records | 80 | 80 | 80 | 80 |
| Coverage records | 62 | 62 | 62 | 62 |
| Matching executable universes | 47 | 47 | 47 | 47 |
