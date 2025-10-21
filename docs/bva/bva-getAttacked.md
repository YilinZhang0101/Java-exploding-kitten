# BVA Analysis for Game

## Method 1: ```public boolean getAttacked()```
### Step 1-3 Results
| Step | Input                             | (More Consideration)                   | Output            |
| ---- | --------------------------------- | -------------------------------------- | ----------------- |
| 1    | `attacked` internal boolean field | initial value (default state)          | boolean (`false`) |
| 2    | boolean (categorical)             | default: `false`, manually set: `true` | boolean           |
| 3    | `attacked = false` (boundary)     | no external modification               | expected: `false` |

### Step 4:
##### All-combination or each-choice: Each-Choice

|             | System Under Test                              | Expected Output | Implemented?    |
| ----------- | ---------------------------------------------- | --------------- |-----------------|
| Test Case 1 | Create Game without calling `setAttacked()`    | `false`         | ✅ Yes           |

## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
