# BVA Analysis for Deck

## Method 1: ```insertCard(CardType cardType, int numberOfCards, boolean bottom)```
### Step 1-3 Results
|        | Input                 | (if more to consider for input)             | Output                                        |
| ------ | --------------------- | ------------------------------------------- | --------------------------------------------- |
| Step 1 | `numberOfCards`       | Range: 0 to maxDeckSize (10 in this test)   | Cards inserted to correct positions           |
| Step 2 | Integer, Boolean      | `numberOfCards ∈ [0, 10]`, `bottom ∈ {T,F}` | Cards order in deck (bottom first, top later) |
| Step 3 | 2 cards top, 2 bottom | Top → `false`, Bottom → `true`              | CardTypes: ATTACK first, SHUFFLE later        |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case | System under test (`numberOfCards`, `bottom`) | Expected deck order (index → CardType)                    | Implemented? |
|-----------|-----------------------------------------------|-----------------------------------------------------------|--------------|
| Case 1    | Insert 2 at top (`bottom=false`)              | Deck ends with \[SHUFFLE, SHUFFLE]                        | ✅            |
| Case 2    | Insert 2 at bottom (`bottom=true`)            | Deck starts with \[ATTACK, ATTACK]                        | ✅            |
| Case 3    | Insert 4 at top (bottom=false)                | Throws UnsupportedOperationException(DECK_FULL_EXCEPTION) | ✅            |
| Case 4    | Insert 3 at top (bottom=false)                | Deck ends with [NOPE, NOPE, NOPE]                         | ✅            |



## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
