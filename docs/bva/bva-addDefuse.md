# BVA Analysis for Player

## Method 1: ```public void addDefuse(Card defuse)```
### Step 1-3 Results
| Step | Input                                        | Output                                 |
| ---- | -------------------------------------------- | -------------------------------------- |
| 1    | A `Card` object passed to method             | Either added to `hand` or throws       |
| 2    | Card type: only `CardType.DEFUSE` is allowed | Return: `void` (side-effect)           |
| 3    | `CardType.DEFUSE`                            | ✅ Should add to list successfully      |
|      | Non-DEFUSE (e.g., `SKIP`)                    | ❌ Should throw exception               |
|      | `null` card or `null` cardType               | ❌ Should throw NPE or validation error |


### Step 4:
##### All-combination or each-choice: each-choice

| Test Case ID | System under Test                                      | Expected Output / Behavior                         | Implemented?      |
| ------------ | ------------------------------------------------------ | -------------------------------------------------- | ----------------- |
| TC-01        | Pass a valid `CardType.DEFUSE` card                    | ✅ Card is added to player hand                     | ✅  |
| TC-02        | Pass a `CardType.SKIP` card                            | ❌ Exception thrown: "Must Add Defuse"              | ✅  |





## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
