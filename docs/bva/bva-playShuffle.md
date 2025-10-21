# BVA Analysis for Game

## Method 1: ```public void playShuffle()```
## Step 1–3 Results

| Step    | Input                     | (More Details)                       | Output / Side Effect                                                   |
|---------|---------------------------|--------------------------------------|------------------------------------------------------------------------|
| Step 1  | `numberOfShuffles` (int)  | 0, 4                                 | `deck.shuffleDeck()` is called N times                                 |
| Step 2  | Bounded Integer           | Lower bound (0), typical value (4)   | Method returns void, deck reordered N times, 1 SHUFFLE card removed    |
| Step 3  | 0, 4                      | Covers edge (0) and near typical (4) | Deck unchanged (0) or shuffled (4), 1 SHUFFLE card removed from player |

---

## Step 4: Test Case Design (Each-Choice Based on Implemented Tests)

| Test Case | Input `numberOfShuffles` | Input `playerIndex`                                  | Deck Before                   | Expected Output / Side Effect                                                                                 | Implemented        |
|-----------|---------------------------|-------------------------------------------------------|-------------------------------|---------------------------------------------------------------------------------------------------------------|--------------------|
| TC1       | 0                         | 1                                                     | [CardA, CardB, CardC, CardD]  | Deck remains unchanged, `shuffleDeck()` called 0 times, SHUFFLE card removed from player                      | ✅                  |
| TC2       | 4                         | 0                                                     | [ATTACK, SKIP, SHUFFLE]       | Deck reordered, `shuffleDeck()` called 4 times, SHUFFLE card removed from player                              | ✅                  |
| TC3       | 2                         | 0                                                     | [any, any]                    | `shuffleDeck()` called exactly 2 times, player removes 1 SHUFFLE card (index 0)                               | ✅                  |
| TC4       | —                         | playerIndex = -1 (negative index)                     | —                             | Throws UnsupportedOperationException with `INVALID_PLAYER_INDEX_EXCEPTION` for invalid negative index         | ✅                  |
| TC5       | —                         | playerIndex = numberOfPlayers (out-of-bound index=1)  | —                             | Throws UnsupportedOperationException with `INVALID_PLAYER_INDEX_EXCEPTION` for invalid out-of-bound index     | ✅                  |

---
 
## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.


