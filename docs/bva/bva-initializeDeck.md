# BVA Analysis for GAME

## Method 1: ```public void initializeDeck(int numberOfPlayers)

### Step 1-3 Results
|        | Input                      | (if more to consider for input)                   | Output                                            |
| ------ | -------------------------- | ------------------------------------------------- | ------------------------------------------------- |
| Step 1 | `numberOfPlayers`          | Affects number of `DEFUSE` cards inserted         | Total insertions into the deck for each card type |
| Step 2 | Integer                    | Domain: {0, 1, 2, 3, 4, 5}                        | Number of insertions per card type                |
| Step 3 | 0 (min), 1, **3**, 5 (max) | Edge values affect `DEFUSE = 5 - numberOfPlayers` | Insert call count map for each card type          |


### Step 4:
##### each-choice

| Test Case   | System under test (`numberOfPlayers`) | Expected output (insert count per type)             | Implemented?   |
|-------------| ------------------------------------- | --------------------------------------------------- | -------------- |
| Test Case 1 | `numberOfPlayers = 3`                 | `DEFUSE = 2`, others as specified in implementation | ✅   |





## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
